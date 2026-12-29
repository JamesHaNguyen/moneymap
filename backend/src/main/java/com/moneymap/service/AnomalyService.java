package com.moneymap.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.moneymap.client.MlServiceClient;
import com.moneymap.model.Transaction;
import com.moneymap.repository.AlertRepository;
import com.moneymap.repository.TransactionRepository;
import com.moneymap.service.BaselineDetector.Anomaly;

@Service
public class AnomalyService {

    private static final Logger log = LoggerFactory.getLogger(AnomalyService.class);

    public record DetectionResult(String method, int alertsCreated) {
    }

    private final TransactionRepository transactions;
    private final AlertRepository alerts;
    private final MlServiceClient ml;
    private final BaselineDetector baseline = new BaselineDetector();

    public AnomalyService(TransactionRepository transactions, AlertRepository alerts, MlServiceClient ml) {
        this.transactions = transactions;
        this.alerts = alerts;
        this.ml = ml;
    }

    public DetectionResult detect() {
        List<Transaction> all = transactions.findAll();
        List<Anomaly> found;
        String method;
        try {
            found = detectWithMl(all);
            method = "ISOLATION_FOREST";
        } catch (RuntimeException e) {
            log.warn("ML service unavailable, using baseline detector: {}", e.getMessage());
            found = baseline.detect(all);
            method = "BASELINE";
        }
        Map<Long, Double> scores = new LinkedHashMap<>();
        for (Anomaly a : found) {
            scores.put(a.transactionId(), a.score());
        }
        alerts.replaceAll(method, scores);
        return new DetectionResult(method, scores.size());
    }   
        private List<Anomaly> detectWithMl(List<Transaction> all) {
        List<MlServiceClient.Row> rows = all.stream()
                .filter(t -> t.amount().signum() < 0 && t.category() != null)
                .map(t -> new MlServiceClient.Row(t.id(), t.amount().doubleValue(), t.category()))
                .toList();
        return ml.score(rows).stream()
                .filter(MlServiceClient.Score::isAnomaly)
                .map(s -> new Anomaly(s.id(), s.score()))
                .toList();
    }
}