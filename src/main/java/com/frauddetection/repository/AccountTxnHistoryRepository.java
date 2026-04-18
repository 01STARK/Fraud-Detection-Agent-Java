package com.frauddetection.repository;

import com.frauddetection.entity.AccountTxnHistory;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AccountTxnHistoryRepository extends JpaRepository<AccountTxnHistory, Long> {

    @Query("SELECT h.amount FROM AccountTxnHistory h WHERE h.accountId = :accountId ORDER BY h.createdAt DESC")
    List<Double> findRecentAmountsByAccountId(@Param("accountId") String accountId, Pageable pageable);

    void deleteByCreatedAtBefore(LocalDateTime cutoff);
}
