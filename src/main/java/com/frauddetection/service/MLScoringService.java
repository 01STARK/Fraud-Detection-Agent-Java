package com.frauddetection.service;

import com.frauddetection.ml.IsolationForest;
import com.frauddetection.ml.TransactionFeatures;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@Slf4j
public class MLScoringService {

    private IsolationForest model;

    @Value("${model.path:./data/isolation_forest.model}")
    private String modelPath;

    @PostConstruct
    public void initModel() {
        Path path = Paths.get(modelPath);
        if (Files.exists(path)) {
            loadModel(path);
        } else {
            trainAndSaveModel(path);
        }
    }

    private void loadModel(Path path) {
        log.info("Loading Isolation Forest model from {}", path);
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(path.toFile()))) {
            model = (IsolationForest) ois.readObject();
            log.info("Model loaded successfully.");
        } catch (Exception e) {
            log.warn("Failed to load model from {}, retraining: {}", path, e.getMessage());
            trainAndSaveModel(path);
        }
    }

    private void trainAndSaveModel(Path path) {
        log.info("Training Isolation Forest model on synthetic data...");
        Random rng = new Random(42L);
        List<double[]> rows = new ArrayList<>();

        // Normal transactions — history derived consistently from count
        for (int i = 0; i < 900; i++) {
            double amount = 10 + rng.nextDouble() * 4990;
            double hour = rng.nextInt(24);
            int senderCount = rng.nextInt(20);
            double senderMean = senderCount > 0 ? 50 + rng.nextDouble() * 2000 : 0;
            double senderMax = senderCount > 0 ? senderMean * (1 + rng.nextDouble()) : 0;
            double senderVol = senderMean * senderCount;
            int recvCount = rng.nextInt(15);
            double recvMean = recvCount > 0 ? 50 + rng.nextDouble() * 2000 : 0;
            double recvVol = recvMean * recvCount;
            rows.add(new double[]{amount, hour, senderCount, senderMean, senderMax, senderVol, recvCount, recvMean, recvVol, 0.0});
        }

        // Anomalous — near-CTR structuring, odd hours, new accounts
        for (int i = 0; i < 100; i++) {
            double amount = 9000 + rng.nextDouble() * 999;
            double hour = rng.nextInt(4);
            int senderCount = rng.nextInt(3);
            double senderMean = senderCount > 0 ? amount * 0.9 : 0;
            double senderMax = senderCount > 0 ? amount : 0;
            double senderVol = senderMean * senderCount;
            rows.add(new double[]{amount, hour, senderCount, senderMean, senderMax, senderVol, 1.0, amount, amount, 1.0});
        }

        double[][] data = rows.toArray(new double[0][]);
        model = new IsolationForest(100, 256, 42L);
        model.fit(data);
        log.info("Isolation Forest trained on {} examples.", data.length);
        saveModel(path);
    }

    private void saveModel(Path path) {
        try {
            Path parent = path.getParent();
            if (parent != null) Files.createDirectories(parent);
            try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path.toFile()))) {
                oos.writeObject(model);
                log.info("Model saved to {}", path);
            }
        } catch (IOException e) {
            log.warn("Could not save model to {}: {}", path, e.getMessage());
        }
    }

    public double score(TransactionFeatures features) {
        return model.score(features.toArray());
    }
}
