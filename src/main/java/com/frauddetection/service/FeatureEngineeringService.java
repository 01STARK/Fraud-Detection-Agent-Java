package com.frauddetection.service;

import com.frauddetection.dto.TransactionRequest;
import com.frauddetection.entity.AccountTxnHistory;
import com.frauddetection.ml.TransactionFeatures;
import com.frauddetection.repository.AccountTxnHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class FeatureEngineeringService {

    private final AccountTxnHistoryRepository historyRepository;

    @Value("${history.max-per-account:100}")
    private int maxPerAccount;

    @Value("${history.retention-days:30}")
    private int retentionDays;

    @Transactional
    public TransactionFeatures engineer(TransactionRequest txn) {
        double amount = txn.getAmount();
        LocalDateTime ts = txn.getTimestamp() != null ? txn.getTimestamp() : LocalDateTime.now();
        double hour = ts.getHour();

        PageRequest limit = PageRequest.of(0, maxPerAccount);

        List<Double> senderHistory = historyRepository.findRecentAmountsByAccountId(txn.getSender(), limit);
        double senderTxnCount = senderHistory.size();
        double senderMeanAmt = mean(senderHistory);
        double senderMaxAmt = senderHistory.stream().mapToDouble(Double::doubleValue).max().orElse(amount);
        double senderTotalVol = senderHistory.stream().mapToDouble(Double::doubleValue).sum();

        List<Double> receiverHistory = historyRepository.findRecentAmountsByAccountId(txn.getReceiver(), limit);
        double receiverTxnCount = receiverHistory.size();
        double receiverMeanAmt = mean(receiverHistory);
        double receiverTotalVol = receiverHistory.stream().mapToDouble(Double::doubleValue).sum();

        double nearCtrThreshold = (amount >= 9000 && amount < 10000) ? 1.0 : 0.0;

        // Record after feature extraction so current txn is not in its own features
        historyRepository.save(AccountTxnHistory.builder().accountId(txn.getSender()).amount(amount).build());
        historyRepository.save(AccountTxnHistory.builder().accountId(txn.getReceiver()).amount(amount).build());

        return TransactionFeatures.builder()
                .amount(amount)
                .hour(hour)
                .senderTxnCount(senderTxnCount)
                .senderMeanAmt(senderMeanAmt)
                .senderMaxAmt(senderMaxAmt)
                .senderTotalVol(senderTotalVol)
                .receiverTxnCount(receiverTxnCount)
                .receiverMeanAmt(receiverMeanAmt)
                .receiverTotalVol(receiverTotalVol)
                .nearCtrThreshold(nearCtrThreshold)
                .build();
    }

    @Scheduled(cron = "0 0 2 * * *")
    public void purgeOldHistory() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(retentionDays);
        historyRepository.deleteByCreatedAtBefore(cutoff);
        log.info("Purged account history older than {} days", retentionDays);
    }

    private double mean(List<Double> values) {
        if (values.isEmpty()) return 0.0;
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }
}
