package com.moneymap.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.moneymap.model.AlertView;

@Repository
public class AlertRepository {

    private final JdbcClient jdbc;

    public AlertRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Transactional
    public void replaceAll(String method, Map<Long, Double> scores) {
        jdbc.sql("DELETE FROM alerts").update();
        scores.forEach((transactionId, score) -> insert(transactionId, score, method));
    }

    public void insert(long transactionId, double score, String method) {
        jdbc.sql("""
                INSERT INTO alerts (transaction_id, score, method)
                VALUES (:transactionId, :score, :method)
                """)
                .param("transactionId", transactionId)
                .param("score", score)
                .param("method", method)
                .update();
    }
    public List<AlertView> findAll() {
        return jdbc.sql("""
                SELECT a.id AS alert_id, a.transaction_id, t.txn_date, t.description,
                       t.amount, t.category, a.score, a.method
                FROM alerts a
                JOIN transactions t ON t.id = a.transaction_id
                ORDER BY a.score DESC
                """)
                .query((rs, rowNum) -> new AlertView(
                        rs.getLong("alert_id"),
                        rs.getLong("transaction_id"),
                        rs.getObject("txn_date", LocalDate.class),
                        rs.getString("description"),
                        rs.getBigDecimal("amount"),
                        rs.getString("category"),
                        rs.getBigDecimal("score"),
                        rs.getString("method")))
                .list();
    }
}