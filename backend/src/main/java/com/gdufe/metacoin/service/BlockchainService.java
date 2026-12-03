package com.gdufe.metacoin.service;

import com.gdufe.metacoin.config.Web3jConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.web3j.abi.FunctionEncoder;
import org.web3j.abi.FunctionReturnDecoder;
import org.web3j.abi.TypeReference;
import org.web3j.abi.datatypes.Address;
import org.web3j.abi.datatypes.Function;
import org.web3j.abi.datatypes.Type;
import org.web3j.abi.datatypes.generated.Uint256;
import org.web3j.protocol.Web3j;
import org.web3j.protocol.core.DefaultBlockParameterName;
import org.web3j.protocol.core.methods.request.Transaction;
import org.web3j.protocol.core.methods.response.EthCall;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class BlockchainService {

    private static final Pattern ETH_ADDRESS_PATTERN = Pattern.compile("^0x[a-fA-F0-9]{40}$");
    private static final BigDecimal GWEI_DIVISOR = BigDecimal.TEN.pow(9);
    private static final BigDecimal ETHER_DIVISOR = BigDecimal.TEN.pow(18);

    private final Web3j web3j;
    private final Web3jConfig web3jConfig;

    public boolean isValidAddress(String address) {
        return address != null && ETH_ADDRESS_PATTERN.matcher(address.trim()).matches();
    }

    public String resolveContractAddress(String overrideAddress) {
        if (isValidAddress(overrideAddress)) {
            return overrideAddress.trim();
        }
        return web3jConfig.getContractAddress() == null ? "" : web3jConfig.getContractAddress().trim();
    }

    public boolean isNodeConnected() {
        try {
            return web3j.web3ClientVersion().send().getWeb3ClientVersion() != null;
        } catch (Exception ex) {
            log.debug("Ethereum node unavailable: {}", ex.getMessage());
            return false;
        }
    }

    public Long getChainId() {
        try {
            return web3j.ethChainId().send().getChainId().longValue();
        } catch (Exception ex) {
            return null;
        }
    }

    public Long getLatestBlockNumber() {
        try {
            return web3j.ethBlockNumber().send().getBlockNumber().longValue();
        } catch (Exception ex) {
            return null;
        }
    }

    public BigDecimal getGasPriceGwei() {
        try {
            BigInteger gasPriceWei = web3j.ethGasPrice().send().getGasPrice();
            return new BigDecimal(gasPriceWei)
                    .divide(GWEI_DIVISOR, 4, RoundingMode.HALF_UP);
        } catch (Exception ex) {
            return BigDecimal.ZERO;
        }
    }

    public BigDecimal getEthBalance(String walletAddress) {
        try {
            BigInteger wei = web3j.ethGetBalance(walletAddress, DefaultBlockParameterName.LATEST)
                    .send()
                    .getBalance();
            return new BigDecimal(wei)
                    .divide(ETHER_DIVISOR, 6, RoundingMode.HALF_UP);
        } catch (Exception ex) {
            return BigDecimal.ZERO;
        }
    }

    public BigInteger getTokenTotalSupplyWei(String contractAddress) {
        if (!isValidAddress(contractAddress)) {
            return BigInteger.ZERO;
        }
        try {
            Function function = new Function(
                    "totalSupply",
                    Collections.emptyList(),
                    List.of(new TypeReference<Uint256>() {})
            );
            return executeUint256Call(contractAddress, function);
        } catch (Exception ex) {
            log.warn("Failed to query totalSupply on {}: {}", contractAddress, ex.getMessage());
            return BigInteger.ZERO;
        }
    }

    public BigInteger getTokenBalanceWei(String contractAddress, String walletAddress) {
        if (!isValidAddress(contractAddress) || !isValidAddress(walletAddress)) {
            return BigInteger.ZERO;
        }
        try {
            Function function = new Function(
                    "balanceOf",
                    List.of(new Address(walletAddress)),
                    List.of(new TypeReference<Uint256>() {})
            );
            return executeUint256Call(contractAddress, function);
        } catch (Exception ex) {
            log.warn("Failed to query balanceOf({}) on {}: {}", walletAddress, contractAddress, ex.getMessage());
            return BigInteger.ZERO;
        }
    }

    public BigDecimal weiToToken(BigInteger weiValue) {
        if (weiValue == null || weiValue.equals(BigInteger.ZERO)) {
            return BigDecimal.ZERO;
        }
        BigDecimal divisor = BigDecimal.TEN.pow(web3jConfig.getDecimals());
        return new BigDecimal(weiValue).divide(divisor, 6, RoundingMode.DOWN).stripTrailingZeros();
    }

    @SuppressWarnings("rawtypes")
    private BigInteger executeUint256Call(String contractAddress, Function function) throws Exception {
        String encoded = FunctionEncoder.encode(function);
        Transaction ethCallTx = Transaction.createEthCallTransaction(
                "0x0000000000000000000000000000000000000000",
                contractAddress,
                encoded
        );
        EthCall response = web3j.ethCall(ethCallTx, DefaultBlockParameterName.LATEST).send();
        if (response.hasError() || response.getValue() == null || "0x".equals(response.getValue())) {
            return BigInteger.ZERO;
        }
        List<Type> decoded = FunctionReturnDecoder.decode(response.getValue(), function.getOutputParameters());
        if (decoded.isEmpty()) {
            return BigInteger.ZERO;
        }
        return (BigInteger) decoded.get(0).getValue();
    }
}
