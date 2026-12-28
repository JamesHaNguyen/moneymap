package com.moneymap.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.moneymap.model.AlertView;
import com.moneymap.repository.AlertRepository;
import com.moneymap.service.AnomalyService;

@RestController
@RequestMapping("/api")
public class AnomalyController {

    private final AnomalyService service;
    private final AlertRepository alerts;

    public AnomalyController(AnomalyService service, AlertRepository alerts) {
        this.service = service;
        this.alerts = alerts;
    }

    @PostMapping("/anomalies/detect")
    public Map<String, Integer> detect() {
        return Map.of("alertsCreated", service.detect());
    }

    @GetMapping("/alerts")
    public List<AlertView> list() {
        return alerts.findAll();
    }
}