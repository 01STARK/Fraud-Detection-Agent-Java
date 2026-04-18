package com.frauddetection.repository;

import com.frauddetection.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    Optional<AuditLog> findByTxnId(String txnId);

    List<AuditLog> findByDecisionOrderByCreatedAtDesc(String decision);

    List<AuditLog> findBySenderOrderByCreatedAtDesc(String sender);
}
