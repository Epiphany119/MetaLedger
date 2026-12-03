package com.gdufe.metacoin.repository;

import com.gdufe.metacoin.entity.TokenTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenTransactionRepository extends JpaRepository<TokenTransaction, Long> {

    Optional<TokenTransaction> findByTxHash(String txHash);

    List<TokenTransaction> findAllByOrderByCreatedAtDesc();
}
