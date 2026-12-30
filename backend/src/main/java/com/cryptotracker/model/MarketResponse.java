package com.cryptotracker.model;

import java.util.List;

/**
 * Wrapper response for market list API calls.
 * Tells the frontend whether the data came live from CoinGecko ("LIVE")
 * or from the backup fallback list ("DEMO") when offline or rate-limited.
 */
public class MarketResponse {

    private String source;
    private String currency;
    private String updatedAt;
    private List<CryptoCoin> coins;

    public MarketResponse() {
    }

    public MarketResponse(String source, String currency, String updatedAt, List<CryptoCoin> coins) {
        this.source = source;
        this.currency = currency;
        this.updatedAt = updatedAt;
        this.coins = coins;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    public List<CryptoCoin> getCoins() {
        return coins;
    }

    public void setCoins(List<CryptoCoin> coins) {
        this.coins = coins;
    }
}
