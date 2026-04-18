package com.frauddetection.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "txn_id", nullable = false)
    private String txnId;

    @Column(name = "sender")
    private String sender;

    @Column(name = "receiver")
    private String receiver;

    @Column(name = "amount")
    private double amount;

    @Column(name = "country")
    private String country;

    @Column(name = "category")
    private String category;

    @Column(name = "anomaly_score")
    private double anomalyScore;

    @Column(name = "risk_level")
    private String riskLevel;

    @Column(name = "decision")
    private String decision;

    @Column(name = "transaction_json", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String transactionJson;

    @Column(name = "analysis_json", columnDefinition = "jsonb")
    @JdbcTypeCode(SqlTypes.JSON)
    private String analysisJson;

    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}
