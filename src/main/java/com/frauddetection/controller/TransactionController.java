package com.frauddetection.controller;

import com.frauddetection.dto.AnalysisResponse;
import com.frauddetection.dto.TransactionRequest;
import com.frauddetection.entity.AuditLog;
import com.frauddetection.service.FraudDetectionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final FraudDetectionService fraudDetectionService;

    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResponse> analyze(@Valid @RequestBody TransactionRequest request) {
        AnalysisResponse response = fraudDetectionService.analyze(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<List<AuditLog>> getAuditLogs() {
        return ResponseEntity.ok(fraudDetectionService.getAuditLogs());
    }

    @GetMapping("/audit-logs/decision/{decision}")
    public ResponseEntity<List<AuditLog>> getByDecision(@PathVariable String decision) {
        return ResponseEntity.ok(fraudDetectionService.getAuditLogsByDecision(decision.toUpperCase()));
    }
}
