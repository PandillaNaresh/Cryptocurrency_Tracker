package com.cryptotracker.model;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * JPA Entity mapped to the `watchlist` table in MySQL.
 * Represents a cryptocurrency saved/starred by the user.
 */
@Entity
@Table(name = "watchlist")
public class WatchlistItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "coin_id", nullable = false, unique = true, length = 100)
    private String coinId;

    @Column(nullable = false, length = 20)
    private String symbol;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 255)
    private String note = "";

    @Column(name = "added_at", nullable = false, updatable = false)
    private LocalDateTime addedAt;

    public WatchlistItem() {
    }

    public WatchlistItem(String coinId, String symbol, String name, String note) {
        this.coinId = coinId;
        this.symbol = symbol;
        this.name = name;
        this.note = (note == null) ? "" : note;
    }

    @PrePersist
    protected void onCreate() {
        this.addedAt = LocalDateTime.now();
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

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getAddedAt() {
        return addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }
}
