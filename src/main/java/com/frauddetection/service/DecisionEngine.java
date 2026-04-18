package com.frauddetection.service;

import com.frauddetection.ml.TransactionFeatures;
import org.springframework.stereotype.Component;

@Component
public class DecisionEngine {

    public record DecisionResult(String decision, String riskLevel) {}

    public DecisionResult decide(double anomalyScore, TransactionFeatures features) {
        double amount = features.getAmount();

        // Rule 1: extreme amounts — ML model was never trained above $10k
        if (amount >= 500_000) return new DecisionResult("BLOCK", "CRITICAL");
        if (amount >= 100_000) return new DecisionResult("FLAG_FOR_REVIEW", "HIGH");

        // Rule 2: near-CTR structuring ($9k-$10k) is always at least HIGH
        if (features.getNearCtrThreshold() == 1.0 && anomalyScore >= 0.54) {
            return new DecisionResult("FLAG_FOR_REVIEW", "HIGH");
        }

        // Rule 3: ML score decides the rest
        if (anomalyScore >= 0.72) return new DecisionResult("BLOCK", "CRITICAL");
        if (anomalyScore >= 0.62) return new DecisionResult("FLAG_FOR_REVIEW", "HIGH");
        if (anomalyScore >= 0.52) return new DecisionResult("MONITOR", "MEDIUM");
        return new DecisionResult("APPROVE", "LOW");
    }
}
