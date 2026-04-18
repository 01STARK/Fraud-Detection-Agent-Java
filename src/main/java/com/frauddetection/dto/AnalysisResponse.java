package com.frauddetection.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@Builder
public class AnalysisResponse {

    private String txnId;
    private double anomalyScore;
    private String riskLevel;
    private String decision;
    private String explanation;
    private Map<String, Double> featureContributions;
    private LocalDateTime analyzedAt;
}
