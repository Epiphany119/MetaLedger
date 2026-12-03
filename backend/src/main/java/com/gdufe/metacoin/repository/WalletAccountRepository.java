package com.gdufe.metacoin.repository;

import com.gdufe.metacoin.entity.WalletAccount;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WalletAccountRepository extends JpaRepository<WalletAccount, Long> {

    Optional<WalletAccount> findByWalletAddressIgnoreCase(String walletAddress);
}
