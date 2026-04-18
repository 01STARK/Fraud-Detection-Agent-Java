package com.frauddetection.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.frauddetection.dto.AnalysisResponse;
import com.frauddetection.dto.TransactionRequest;
import com.frauddetection.entity.AuditLog;
import com.frauddetection.ml.TransactionFeatures;
import com.frauddetection.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class FraudDetectionService {

    private final FeatureEngineeringService featureEngineeringService;
    private final MLScoringService mlScoringService;
    private final LLMExplanationService llmExplanationService;
    private final DecisionEngine decisionEngine;
    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AnalysisResponse analyze(TransactionRequest txn) {
        log.info("[STEP 1] Feature engineering for txn={}", txn.getTxnId());
        TransactionFeatures features = featureEngineeringService.engineer(txn);

        log.info("[STEP 2] ML anomaly scoring for txn={}", txn.getTxnId());
        double score = mlScoringService.score(features);

        log.info("[STEP 3] Decision engine for txn={} score={:.4f}", txn.getTxnId(), score);
        DecisionEngine.DecisionResult decision = decisionEngine.decide(score, features);

        log.info("[STEP 4] LLM explanation for txn={}", txn.getTxnId());
        String explanation = llmExplanationService.explain(txn, score, features);

        AnalysisResponse response = AnalysisResponse.builder()
                .txnId(txn.getTxnId())
                .anomalyScore(score)
                .riskLevel(decision.riskLevel())
                .decision(decision.decision())
                .explanation(explanation)
                .featureContributions(features.toMap())
                .analyzedAt(LocalDateTime.now())
                .build();

        log.info("[STEP 5] Persisting audit log for txn={}", txn.getTxnId());
        persistAuditLog(txn, response);

        log.info("[DONE] txn={} decision={} score={}", txn.getTxnId(), decision.decision(), score);
        return response;
    }

    public List<AuditLog> getAuditLogs() {
        return auditLogRepository.findAll();
    }

    public List<AuditLog> getAuditLogsByDecision(String decision) {
        return auditLogRepository.findByDecisionOrderByCreatedAtDesc(decision);
    }

    private void persistAuditLog(TransactionRequest txn, AnalysisResponse response) {
        try {
            AuditLog log = AuditLog.builder()
                    .txnId(txn.getTxnId())
                    .sender(txn.getSender())
                    .receiver(txn.getReceiver())
                    .amount(txn.getAmount())
                    .country(txn.getCountry())
                    .category(txn.getCategory())
                    .anomalyScore(response.getAnomalyScore())
                    .riskLevel(response.getRiskLevel())
                    .decision(response.getDecision())
                    .explanation(response.getExplanation())
                    .transactionJson(objectMapper.writeValueAsString(txn))
                    .analysisJson(objectMapper.writeValueAsString(response))
                    .build();
            auditLogRepository.save(log);
        } catch (Exception e) {
            this.log.error("Failed to persist audit log for txn={}: {}", txn.getTxnId(), e.getMessage());
        }
    }
}
