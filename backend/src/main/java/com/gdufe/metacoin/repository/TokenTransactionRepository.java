package com.gdufe.metacoin.repository;

import com.gdufe.metacoin.entity.TokenTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TokenTransactionRepository extends JpaRepository<TokenTransaction, Long> {

    Optional<TokenTransaction> findByTxHash(String txHash);

    List<TokenTransaction> findAllByOrderByCreatedAtDesc();

    @Query("""
            SELECT t FROM TokenTransaction t
            WHERE (:address IS NULL OR LOWER(t.fromAddress) = LOWER(:address) OR LOWER(t.toAddress) = LOWER(:address))
              AND (:txType IS NULL OR t.txType = :txType)
              AND (:keyword IS NULL OR LOWER(t.txHash) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(COALESCE(t.remark, '')) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY t.createdAt DESC
            """)
    List<TokenTransaction> searchTransactions(
            @Param("address") String address,
            @Param("txType") String txType,
            @Param("keyword") String keyword
    );
}
