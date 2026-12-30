package com.cryptotracker.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * DTO (Data Transfer Object) representing a cryptocurrency returned
 * by the external CoinGecko REST API.
 *
 * Uses @JsonProperty to map snake_case JSON fields to Java camelCase fields.
 * Uses @JsonIgnoreProperties(ignoreUnknown = true) so extra JSON fields are safely ignored.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class CryptoCoin {

    private String id;
    private String symbol;
    private String name;
    private String image;

    @JsonProperty("current_price")
    private Double currentPrice;

    @JsonProperty("market_cap")
    private Double marketCap;

    @JsonProperty("market_cap_rank")
    private Integer marketCapRank;

    @JsonProperty("total_volume")
    private Double totalVolume;

    @JsonProperty("high_24h")
    private Double high24h;

    @JsonProperty("low_24h")
    private Double low24h;

    @JsonProperty("price_change_percentage_24h")
    private Double priceChangePercentage24h;

    @JsonProperty("circulating_supply")
    private Double circulatingSupply;

    @JsonProperty("sparkline_in_7d")
    private Sparkline sparklineIn7d;

    public CryptoCoin() {
    }

    public CryptoCoin(String id, String symbol, String name, String image,
                      Double currentPrice, Double marketCap, Integer marketCapRank,
                      Double totalVolume, Double high24h, Double low24h,
                      Double priceChangePercentage24h, Double circulatingSupply,
                      List<Double> sparklinePrices) {
        this.id = id;
        this.symbol = symbol;
        this.name = name;
        this.image = image;
        this.currentPrice = currentPrice;
        this.marketCap = marketCap;
        this.marketCapRank = marketCapRank;
        this.totalVolume = totalVolume;
        this.high24h = high24h;
        this.low24h = low24h;
        this.priceChangePercentage24h = priceChangePercentage24h;
        this.circulatingSupply = circulatingSupply;
        this.sparklineIn7d = new Sparkline(sparklinePrices);
    }

    // ---- Nested class for 7-day sparkline prices ----
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Sparkline {
        private List<Double> price;

        public Sparkline() {
        }

        public Sparkline(List<Double> price) {
            this.price = price;
        }

        public List<Double> getPrice() {
            return price;
        }

        public void setPrice(List<Double> price) {
            this.price = price;
        }
    }

    // ---- Getters and Setters ----

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Double getCurrentPrice() {
        return currentPrice;
    }

    public void setCurrentPrice(Double currentPrice) {
        this.currentPrice = currentPrice;
    }

    public Double getMarketCap() {
        return marketCap;
    }

    public void setMarketCap(Double marketCap) {
        this.marketCap = marketCap;
    }

    public Integer getMarketCapRank() {
        return marketCapRank;
    }

    public void setMarketCapRank(Integer marketCapRank) {
        this.marketCapRank = marketCapRank;
    }

    public Double getTotalVolume() {
        return totalVolume;
    }

    public void setTotalVolume(Double totalVolume) {
        this.totalVolume = totalVolume;
    }

    public Double getHigh24h() {
        return high24h;
    }

    public void setHigh24h(Double high24h) {
        this.high24h = high24h;
    }

    public Double getLow24h() {
        return low24h;
    }

    public void setLow24h(Double low24h) {
        this.low24h = low24h;
    }

    public Double getPriceChangePercentage24h() {
        return priceChangePercentage24h;
    }

    public void setPriceChangePercentage24h(Double priceChangePercentage24h) {
        this.priceChangePercentage24h = priceChangePercentage24h;
    }

    public Double getCirculatingSupply() {
        return circulatingSupply;
    }

    public void setCirculatingSupply(Double circulatingSupply) {
        this.circulatingSupply = circulatingSupply;
    }

    public Sparkline getSparklineIn7d() {
        return sparklineIn7d;
    }

    public void setSparklineIn7d(Sparkline sparklineIn7d) {
        this.sparklineIn7d = sparklineIn7d;
    }
}
