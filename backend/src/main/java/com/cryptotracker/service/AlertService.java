package com.cryptotracker.service;

import com.cryptotracker.exception.CoinNotFoundException;
import com.cryptotracker.model.PriceAlert;
import com.cryptotracker.repository.PriceAlertRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service Layer for Price Alerts CRUD operations.
 */
@Service
public class AlertService {

    private final PriceAlertRepository alertRepository;

    public AlertService(PriceAlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    // READ: Get all alerts (newest first)
    public List<PriceAlert> getAllAlerts() {
        return alertRepository.findAllByOrderByCreatedAtDesc();
    }

    // CREATE: Save a new price alert
    public PriceAlert createAlert(PriceAlert alert) {
        if (alert.getCoinId() == null || alert.getCoinId().trim().isEmpty()) {
            throw new IllegalArgumentException("Please select a cryptocurrency.");
        }
        if (alert.getTargetPrice() == null || alert.getTargetPrice() <= 0) {
            throw new IllegalArgumentException("Target price must be greater than 0.");
        }

        String type = (alert.getAlertType() == null) ? "" : alert.getAlertType().trim().toUpperCase();
        if (!type.equals("ABOVE") && !type.equals("BELOW")) {
            throw new IllegalArgumentException("Alert type must be ABOVE or BELOW.");
        }

        alert.setCoinId(alert.getCoinId().trim().toLowerCase());
        alert.setSymbol(alert.getSymbol() == null ? "" : alert.getSymbol().trim().toUpperCase());
        alert.setCoinName(alert.getCoinName() == null ? alert.getCoinId() : alert.getCoinName().trim());
        alert.setAlertType(type);
        alert.setCurrency(alert.getCurrency() == null ? "usd" : alert.getCurrency().trim().toLowerCase());
        alert.setActive(true);

        return alertRepository.save(alert);
    }

    // UPDATE: Pause or resume an alert
    public PriceAlert toggleAlert(Long id) {
        PriceAlert alert = alertRepository.findById(id)
                .orElseThrow(() -> new CoinNotFoundException("Price alert with ID " + id + " not found."));

        alert.setActive(!Boolean.TRUE.equals(alert.getActive()));
        return alertRepository.save(alert);
    }

    // DELETE: Remove an alert by ID
    public void deleteAlert(Long id) {
        if (!alertRepository.existsById(id)) {
            throw new CoinNotFoundException("Price alert with ID " + id + " not found.");
        }
        alertRepository.deleteById(id);
    }
}
