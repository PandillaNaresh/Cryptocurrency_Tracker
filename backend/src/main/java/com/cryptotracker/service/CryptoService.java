package com.cryptotracker.service;

import com.cryptotracker.exception.CoinNotFoundException;
import com.cryptotracker.model.CryptoCoin;
import com.cryptotracker.model.MarketResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Service Layer for fetching live cryptocurrency data.
 *
 * Responsibilities:
 *   1. Call CoinGecko external REST API using RestTemplate.
 *   2. Parse JSON responses into Java CryptoCoin objects.
 *   3. Cache responses briefly to avoid hitting API rate limits.
 *   4. Fall back to realistic sample data if offline or rate-limited.
 */
@Service
public class CryptoService {

    private final RestTemplate restTemplate;
    private final String apiBaseUrl;
    private final long cacheMillis;

    // Simple in-memory cache (key = currency, e.g. "usd" or "inr")
    private final Map<String, CachedData> cache = new ConcurrentHashMap<>();

    public CryptoService(RestTemplate restTemplate,
                         @Value("${coingecko.api.url}") String apiBaseUrl,
                         @Value("${coingecko.cache.seconds:60}") long cacheSeconds) {
        this.restTemplate = restTemplate;
        this.apiBaseUrl = apiBaseUrl;
        this.cacheMillis = cacheSeconds * 1000L;
    }

    /**
     * Fetches the top cryptocurrencies sorted by market cap.
     */
    public MarketResponse getTopCoins(String currency, int limit) {
        String safeCurrency = normalizeCurrency(currency);
        int safeLimit = Math.max(1, Math.min(limit, 50));

        // 1. Return cached data if it is still fresh
        CachedData cached = cache.get(safeCurrency);
        long now = System.currentTimeMillis();
        if (cached != null && (now - cached.timestamp) < cacheMillis && cached.coins.size() >= safeLimit) {
            return new MarketResponse(cached.source, safeCurrency, cached.updatedAt,
                    cached.coins.subList(0, safeLimit));
        }

        // 2. Call live CoinGecko API
        try {
            String url = apiBaseUrl + "/coins/markets"
                    + "?vs_currency=" + safeCurrency
                    + "&order=market_cap_desc"
                    + "&per_page=25"
                    + "&page=1"
                    + "&sparkline=true";

            CryptoCoin[] response = restTemplate.getForObject(url, CryptoCoin[].class);

            if (response != null && response.length > 0) {
                List<CryptoCoin> coins = Arrays.asList(response);
                String updatedAt = Instant.now().toString();
                cache.put(safeCurrency, new CachedData(coins, "LIVE", updatedAt, now));

                int end = Math.min(safeLimit, coins.size());
                return new MarketResponse("LIVE", safeCurrency, updatedAt, coins.subList(0, end));
            }
        } catch (Exception ex) {
            System.out.println("[CryptoService] CoinGecko API unavailable: " + ex.getMessage());
        }

        // 3. If API failed, return stale cache if available
        if (cached != null && !cached.coins.isEmpty()) {
            int end = Math.min(safeLimit, cached.coins.size());
            return new MarketResponse(cached.source, safeCurrency, cached.updatedAt,
                    cached.coins.subList(0, end));
        }

        // 4. Final fallback: built-in demo dataset so the app always works
        List<CryptoCoin> demoCoins = buildDemoCoins(safeCurrency);
        String updatedAt = Instant.now().toString();
        int end = Math.min(safeLimit, demoCoins.size());
        return new MarketResponse("DEMO", safeCurrency, updatedAt, demoCoins.subList(0, end));
    }

    /**
     * Finds a single coin by ID, symbol, or name.
     * Throws CoinNotFoundException if it does not exist (flowchart: "Currency Not Present").
     */
    public CryptoCoin getCoinById(String coinIdOrSymbol, String currency) {
        if (coinIdOrSymbol == null || coinIdOrSymbol.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a cryptocurrency name or symbol.");
        }

        String target = coinIdOrSymbol.trim().toLowerCase();
        MarketResponse market = getTopCoins(currency, 25);

        for (CryptoCoin coin : market.getCoins()) {
            if (matches(coin, target)) {
                return coin;
            }
        }

        throw new CoinNotFoundException(
                "Cryptocurrency '" + coinIdOrSymbol + "' was not found. Try bitcoin, ethereum, solana, or bnb."
        );
    }

    /**
     * Searches coins matching the user's query (by name, symbol, or ID).
     */
    public MarketResponse searchCoins(String query, String currency) {
        MarketResponse market = getTopCoins(currency, 25);
        if (query == null || query.trim().isEmpty()) {
            return market;
        }

        String q = query.trim().toLowerCase();
        List<CryptoCoin> filtered = market.getCoins().stream()
                .filter(c -> c.getName().toLowerCase().contains(q)
                        || c.getSymbol().toLowerCase().contains(q)
                        || c.getId().toLowerCase().contains(q))
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            throw new CoinNotFoundException("No cryptocurrency found matching '" + query.trim() + "'.");
        }

        return new MarketResponse(market.getSource(), market.getCurrency(), market.getUpdatedAt(), filtered);
    }

    private boolean matches(CryptoCoin coin, String target) {
        return coin.getId().equalsIgnoreCase(target)
                || coin.getSymbol().equalsIgnoreCase(target)
                || coin.getName().equalsIgnoreCase(target);
    }

    private String normalizeCurrency(String currency) {
        if (currency == null || currency.trim().isEmpty()) {
            return "usd";
        }
        String lower = currency.trim().toLowerCase();
        return lower.equals("inr") ? "inr" : "usd";
    }

    // ---- Internal cache holder ----
    private static class CachedData {
        final List<CryptoCoin> coins;
        final String source;
        final String updatedAt;
        final long timestamp;

        CachedData(List<CryptoCoin> coins, String source, String updatedAt, long timestamp) {
            this.coins = coins;
            this.source = source;
            this.updatedAt = updatedAt;
            this.timestamp = timestamp;
        }
    }

    // ---- Realistic backup dataset (used only if CoinGecko is unreachable) ----
    private List<CryptoCoin> buildDemoCoins(String currency) {
        double rate = currency.equals("inr") ? 84.0 : 1.0;

        List<CryptoCoin> list = new ArrayList<>();
        list.add(demoCoin("bitcoin", "btc", "Bitcoin", 1, 89420.50, 1765000000000.0, 42500000000.0, 90850.0, 87910.0, 2.34, 19780000.0, rate,
                Arrays.asList(86200.0, 86800.0, 87100.0, 86500.0, 87900.0, 88600.0, 89420.5)));
        list.add(demoCoin("ethereum", "eth", "Ethereum", 2, 3185.20, 383000000000.0, 21800000000.0, 3260.0, 3110.0, -1.18, 120400000.0, rate,
                Arrays.asList(3250.0, 3290.0, 3210.0, 3240.0, 3190.0, 3220.0, 3185.2)));
        list.add(demoCoin("tether", "usdt", "Tether", 3, 1.00, 128000000000.0, 64200000000.0, 1.001, 0.999, 0.02, 128000000000.0, rate,
                Arrays.asList(1.0, 1.001, 0.999, 1.0, 1.0, 1.001, 1.0)));
        list.add(demoCoin("binancecoin", "bnb", "BNB", 4, 624.80, 90100000000.0, 1950000000.0, 638.0, 612.0, 1.45, 144000000.0, rate,
                Arrays.asList(605.0, 612.0, 608.0, 618.0, 615.0, 620.0, 624.8)));
        list.add(demoCoin("solana", "sol", "Solana", 5, 184.40, 87200000000.0, 4620000000.0, 189.0, 176.5, 4.12, 472000000.0, rate,
                Arrays.asList(169.0, 172.0, 175.0, 171.0, 178.0, 181.0, 184.4)));
        list.add(demoCoin("ripple", "xrp", "XRP", 6, 0.642, 36500000000.0, 1840000000.0, 0.665, 0.628, -0.84, 56800000000.0, rate,
                Arrays.asList(0.655, 0.649, 0.660, 0.645, 0.650, 0.640, 0.642)));
        list.add(demoCoin("cardano", "ada", "Cardano", 7, 0.485, 17200000000.0, 520000000.0, 0.502, 0.471, 3.05, 35500000000.0, rate,
                Arrays.asList(0.455, 0.462, 0.470, 0.468, 0.475, 0.481, 0.485)));
        list.add(demoCoin("dogecoin", "doge", "Dogecoin", 8, 0.168, 24600000000.0, 1980000000.0, 0.175, 0.161, 2.18, 146800000000.0, rate,
                Arrays.asList(0.158, 0.162, 0.160, 0.164, 0.163, 0.166, 0.168)));
        list.add(demoCoin("avalanche-2", "avax", "Avalanche", 9, 34.90, 14200000000.0, 610000000.0, 36.20, 33.80, -2.06, 407000000.0, rate,
                Arrays.asList(36.8, 36.4, 35.9, 36.1, 35.4, 35.2, 34.9)));
        list.add(demoCoin("polkadot", "dot", "Polkadot", 10, 6.72, 10200000000.0, 340000000.0, 6.95, 6.51, 0.91, 1510000000.0, rate,
                Arrays.asList(6.55, 6.60, 6.58, 6.64, 6.68, 6.70, 6.72)));
        return list;
    }

    private CryptoCoin demoCoin(String id, String symbol, String name, int rank,
                                double price, double marketCap, double volume,
                                double high, double low, double change24h, double supply,
                                double rate, List<Double> sparkline) {
        List<Double> convertedSpark = new ArrayList<>();
        for (Double v : sparkline) {
            convertedSpark.add(v * rate);
        }
        return new CryptoCoin(
                id, symbol, name, "",
                price * rate, marketCap * rate, rank,
                volume * rate, high * rate, low * rate,
                change24h, supply, convertedSpark
        );
    }
}
