package com.moneymap.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.moneymap.model.Transaction;
import com.moneymap.repository.AlertRepository;
import com.moneymap.repository.TransactionRepository;
import com.moneymap.service.BaselineDetector.Anomaly;

@Service
public class AnomalyService {

    private static final String METHOD = "BASELINE";

    private final TransactionRepository transactions;
    private final AlertRepository alerts;
    private final BaselineDetector detector = new BaselineDetector();

    public AnomalyService(TransactionRepository transactions, AlertRepository alerts) {
        this.transactions = transactions;
        this.alerts = alerts;
    }

    @Transactional
    public int detect() {
        List<Transaction> all = transactions.findAll();
        List<Anomaly> found = detector.detect(all);
        alerts.deleteByMethod(METHOD);
        found.forEach(a -> alerts.insert(a.transactionId(), a.score(), METHOD));
        return found.size();
    }
}