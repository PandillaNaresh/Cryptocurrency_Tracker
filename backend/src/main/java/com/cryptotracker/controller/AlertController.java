package com.cryptotracker.controller;

import com.cryptotracker.model.PriceAlert;
import com.cryptotracker.service.AlertService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Price Alerts CRUD operations (stored in MySQL).
 * Base URL: http://localhost:8080/api/alerts
 */
@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    // GET /api/alerts  -> List all saved alerts
    @GetMapping
    public ResponseEntity<List<PriceAlert>> getAllAlerts() {
        return ResponseEntity.ok(alertService.getAllAlerts());
    }

    // POST /api/alerts  -> Create a new price alert
    @PostMapping
    public ResponseEntity<PriceAlert> createAlert(@RequestBody PriceAlert alert) {
        PriceAlert saved = alertService.createAlert(alert);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // PATCH /api/alerts/{id}/toggle  -> Pause or resume an alert
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<PriceAlert> toggleAlert(@PathVariable Long id) {
        return ResponseEntity.ok(alertService.toggleAlert(id));
    }

    // DELETE /api/alerts/{id}  -> Delete an alert
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteAlert(@PathVariable Long id) {
        alertService.deleteAlert(id);
        return ResponseEntity.ok(Collections.singletonMap("message", "Alert deleted."));
    }
}
