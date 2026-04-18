package com.frauddetection.ml;

import lombok.Builder;
import lombok.Data;

import java.util.LinkedHashMap;
import java.util.Map;

@Data
@Builder
public class TransactionFeatures {

    public static final String[] FEATURE_NAMES = {
        "amount",
        "hour",
        "sender_txn_count",
        "sender_mean_amt",
        "sender_max_amt",
        "sender_total_vol",
        "receiver_txn_count",
        "receiver_mean_amt",
        "receiver_total_vol",
        "near_ctr_threshold"
    };

    private double amount;
    private double hour;
    private double senderTxnCount;
    private double senderMeanAmt;
    private double senderMaxAmt;
    private double senderTotalVol;
    private double receiverTxnCount;
    private double receiverMeanAmt;
    private double receiverTotalVol;
    private double nearCtrThreshold;

    public double[] toArray() {
        return new double[]{
            amount, hour, senderTxnCount, senderMeanAmt, senderMaxAmt,
            senderTotalVol, receiverTxnCount, receiverMeanAmt, receiverTotalVol, nearCtrThreshold
        };
    }

    public Map<String, Double> toMap() {
        Map<String, Double> map = new LinkedHashMap<>();
        map.put("amount", amount);
        map.put("hour", hour);
        map.put("sender_txn_count", senderTxnCount);
        map.put("sender_mean_amt", senderMeanAmt);
        map.put("sender_max_amt", senderMaxAmt);
        map.put("sender_total_vol", senderTotalVol);
        map.put("receiver_txn_count", receiverTxnCount);
        map.put("receiver_mean_amt", receiverMeanAmt);
        map.put("receiver_total_vol", receiverTotalVol);
        map.put("near_ctr_threshold", nearCtrThreshold);
        return map;
    }
}
