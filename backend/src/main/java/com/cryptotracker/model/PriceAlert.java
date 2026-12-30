package com.cryptotracker.model;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * JPA Entity mapped to the `price_alerts` table in MySQL.
 * Lets users save a target price (ABOVE or BELOW) for any cryptocurrency.
 */
@Entity
@Table(name = "price_alerts")
public class PriceAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "coin_id", nullable = false, length = 100)
    private String coinId;

    @Column(name = "coin_name", nullable = false, length = 100)
    private String coinName;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Column(name = "target_price", nullable = false)
    private Double targetPrice;

    @Column(nullable = false, length = 10)
    private String currency = "usd";

    @Column(name = "alert_type", nullable = false, length = 10)
    private String alertType; // "ABOVE" or "BELOW"

    @Column(nullable = false)
    private Boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public PriceAlert() {
    }

    public PriceAlert(String coinId, String coinName, String symbol,
                      Double targetPrice, String currency, String alertType) {
        this.coinId = coinId;
        this.coinName = coinName;
        this.symbol = symbol;
        this.targetPrice = targetPrice;
        this.currency = (currency == null || currency.trim().isEmpty()) ? "usd" : currency.toLowerCase();
        this.alertType = alertType;
        this.active = true;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        if (this.active == null) {
            this.active = true;
        }
        if (this.currency == null || this.currency.trim().isEmpty()) {
            this.currency = "usd";
        }
    }

    // ---- Getters and Setters ----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCoinId() {
        return coinId;
    }

    public void setCoinId(String coinId) {
        this.coinId = coinId;
    }

    public String getCoinName() {
        return coinName;
    }

    public void setCoinName(String coinName) {
        this.coinName = coinName;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public Double getTargetPrice() {
        return targetPrice;
    }

    public void setTargetPrice(Double targetPrice) {
        this.targetPrice = targetPrice;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getAlertType() {
        return alertType;
    }

    public void setAlertType(String alertType) {
        this.alertType = alertType;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
