package com.gdufe.metacoin.service;

import com.gdufe.metacoin.config.Web3jConfig;
import com.gdufe.metacoin.dto.AddressBookRequest;
import com.gdufe.metacoin.dto.BalanceResponse;
import com.gdufe.metacoin.dto.TokenOverviewResponse;
import com.gdufe.metacoin.dto.TransferRecordRequest;
import com.gdufe.metacoin.entity.AddressBook;
import com.gdufe.metacoin.entity.TokenTransaction;
import com.gdufe.metacoin.entity.WalletAccount;
import com.gdufe.metacoin.repository.AddressBookRepository;
import com.gdufe.metacoin.repository.TokenTransactionRepository;
import com.gdufe.metacoin.repository.WalletAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class MetaCoinAppService {

    private final Web3jConfig web3jConfig;
    private final BlockchainService blockchainService;
    private final TokenTransactionRepository transactionRepository;
    private final AddressBookRepository addressBookRepository;
    private final WalletAccountRepository walletAccountRepository;

    public TokenOverviewResponse getOverview(String overrideContractAddress) {
        String contractAddress = blockchainService.resolveContractAddress(overrideContractAddress);
        boolean connected = blockchainService.isNodeConnected();

        BigDecimal totalSupply = BigDecimal.ZERO;
        if (connected && blockchainService.isValidAddress(contractAddress)) {
            BigInteger supplyWei = blockchainService.getTokenTotalSupplyWei(contractAddress);
            totalSupply = blockchainService.weiToToken(supplyWei);
        }

        return TokenOverviewResponse.builder()
                .tokenName(web3jConfig.getCoinName())
                .tokenSymbol(web3jConfig.getCoinSymbol())
                .decimals(web3jConfig.getDecimals())
                .contractAddress(contractAddress)
                .rpcUrl(web3jConfig.getRpcUrl())
                .nodeConnected(connected)
                .chainId(connected ? blockchainService.getChainId() : null)
                .latestBlockNumber(connected ? blockchainService.getLatestBlockNumber() : null)
                .gasPriceGwei(connected ? blockchainService.getGasPriceGwei() : BigDecimal.ZERO)
                .totalSupply(totalSupply)
                .recordedTxCount(transactionRepository.count())
                .trackedAccountCount(walletAccountRepository.count())
                .build();
    }

    @Transactional
    public BalanceResponse queryBalance(String address, String overrideContractAddress) {
        if (!blockchainService.isValidAddress(address)) {
            throw new IllegalArgumentException("无效的以太坊钱包地址: " + address);
        }
        String normalized = address.trim().toLowerCase(Locale.ROOT);
        String contractAddress = blockchainService.resolveContractAddress(overrideContractAddress);
        boolean connected = blockchainService.isNodeConnected();

        if (connected && blockchainService.isValidAddress(contractAddress)) {
            BigInteger balanceWei = blockchainService.getTokenBalanceWei(contractAddress, normalized);
            BigDecimal tokenBalance = blockchainService.weiToToken(balanceWei);
            BigDecimal ethBalance = blockchainService.getEthBalance(normalized);
            upsertWalletAccount(normalized, tokenBalance);

            return BalanceResponse.builder()
                    .address(normalized)
                    .contractAddress(contractAddress)
                    .tokenBalance(tokenBalance)
                    .tokenBalanceWei(balanceWei.toString())
                    .ethBalance(ethBalance)
                    .fromChain(true)
                    .build();
        }

        BigDecimal cached = walletAccountRepository.findByWalletAddressIgnoreCase(normalized)
                .map(WalletAccount::getLastKnownBalance)
                .orElse(BigDecimal.ZERO);

        return BalanceResponse.builder()
                .address(normalized)
                .contractAddress(contractAddress)
                .tokenBalance(cached)
                .tokenBalanceWei("0")
                .ethBalance(BigDecimal.ZERO)
                .fromChain(false)
                .build();
    }

    @Transactional
    public TokenTransaction recordTransaction(TransferRecordRequest request) {
        String txHash = request.getTxHash().trim().toLowerCase(Locale.ROOT);
        return transactionRepository.findByTxHash(txHash).orElseGet(() -> {
            String from = request.getFromAddress().trim().toLowerCase(Locale.ROOT);
            String to = request.getToAddress().trim().toLowerCase(Locale.ROOT);

            TokenTransaction entity = TokenTransaction.builder()
                    .txHash(txHash)
                    .fromAddress(from)
                    .toAddress(to)
                    .amount(request.getAmount())
                    .gasUsed(request.getGasUsed() == null ? 0L : request.getGasUsed())
                    .gasPriceGwei(request.getGasPriceGwei() == null ? BigDecimal.ZERO : request.getGasPriceGwei())
                    .blockNumber(request.getBlockNumber() == null ? 0L : request.getBlockNumber())
                    .status(request.getStatus() == null || request.getStatus().isBlank() ? "CONFIRMED" : request.getStatus())
                    .txType(request.getTxType() == null || request.getTxType().isBlank() ? "TRANSFER" : request.getTxType())
                    .remark(request.getRemark())
                    .build();

            return transactionRepository.save(entity);
        });
    }

    public List<TokenTransaction> listTransactions(String address, String txType, String keyword) {
        String cleanAddress = (address == null || address.isBlank()) ? null : address.trim().toLowerCase(Locale.ROOT);
        String cleanType = (txType == null || txType.isBlank() || "ALL".equalsIgnoreCase(txType)) ? null : txType.trim().toUpperCase(Locale.ROOT);
        String cleanKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim().toLowerCase(Locale.ROOT);

        List<TokenTransaction> all = transactionRepository.findAllByOrderByCreatedAtDesc();
        return all.stream()
                .filter(t -> cleanAddress == null
                        || (t.getFromAddress() != null && t.getFromAddress().toLowerCase(Locale.ROOT).equals(cleanAddress))
                        || (t.getToAddress() != null && t.getToAddress().toLowerCase(Locale.ROOT).equals(cleanAddress)))
                .filter(t -> cleanType == null
                        || (t.getTxType() != null && t.getTxType().equalsIgnoreCase(cleanType)))
                .filter(t -> cleanKeyword == null
                        || (t.getTxHash() != null && t.getTxHash().toLowerCase(Locale.ROOT).contains(cleanKeyword))
                        || (t.getRemark() != null && t.getRemark().toLowerCase(Locale.ROOT).contains(cleanKeyword)))
                .toList();
    }

    public TokenTransaction getTransactionByHash(String txHash) {
        return transactionRepository.findByTxHash(txHash.trim().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalArgumentException("未找到交易记录: " + txHash));
    }

    public List<AddressBook> listAddressBook(String ownerAddress) {
        if (ownerAddress == null || ownerAddress.isBlank()) {
            return addressBookRepository.findAllByOrderByCreatedAtDesc();
        }
        return addressBookRepository.findByOwnerAddressInOrderByCreatedAtDesc(
                List.of("GLOBAL", ownerAddress.trim().toLowerCase(Locale.ROOT))
        );
    }

    @Transactional
    public AddressBook addAddressBook(AddressBookRequest request) {
        String owner = (request.getOwnerAddress() == null || request.getOwnerAddress().isBlank())
                ? "GLOBAL"
                : request.getOwnerAddress().trim().toLowerCase(Locale.ROOT);

        AddressBook entry = AddressBook.builder()
                .ownerAddress(owner)
                .label(request.getLabel().trim())
                .walletAddress(request.getWalletAddress().trim())
                .note(request.getNote() == null ? "" : request.getNote().trim())
                .build();
        return addressBookRepository.save(entry);
    }

    @Transactional
    public void deleteAddressBook(Long id) {
        if (!addressBookRepository.existsById(id)) {
            throw new IllegalArgumentException("地址簿记录不存在: " + id);
        }
        addressBookRepository.deleteById(id);
    }

    private void upsertWalletAccount(String normalizedAddress, BigDecimal balance) {
        WalletAccount account = walletAccountRepository.findByWalletAddressIgnoreCase(normalizedAddress)
                .orElseGet(() -> WalletAccount.builder()
                        .walletAddress(normalizedAddress)
                        .lastKnownBalance(balance)
                        .build());
        account.setLastKnownBalance(balance);
        walletAccountRepository.save(account);
    }
}
