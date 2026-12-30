package com.cryptotracker.controller;

import com.cryptotracker.model.CryptoCoin;
import com.cryptotracker.model.MarketResponse;
import com.cryptotracker.service.CryptoService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;

/**
 * REST Controller for live cryptocurrency market data.
 * Base URL: http://localhost:8080/api/crypto
 */
@RestController
@RequestMapping("/api/crypto")
public class CryptoController {

    private final CryptoService cryptoService;

    public CryptoController(CryptoService cryptoService) {
        this.cryptoService = cryptoService;
    }

    // GET /api/crypto/health  (quick smoke test endpoint)
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Collections.singletonMap("status", "UP"));
    }

    // GET /api/crypto/coins?currency=usd&limit=15
    @GetMapping("/coins")
    public ResponseEntity<MarketResponse> getTopCoins(
            @RequestParam(defaultValue = "usd") String currency,
            @RequestParam(defaultValue = "15") int limit) {
        return ResponseEntity.ok(cryptoService.getTopCoins(currency, limit));
    }

    // GET /api/crypto/coins/bitcoin?currency=usd
    @GetMapping("/coins/{coinId}")
    public ResponseEntity<CryptoCoin> getCoinDetails(
            @PathVariable String coinId,
            @RequestParam(defaultValue = "usd") String currency) {
        return ResponseEntity.ok(cryptoService.getCoinById(coinId, currency));
    }

    // GET /api/crypto/search?query=btc&currency=usd
    @GetMapping("/search")
    public ResponseEntity<MarketResponse> searchCoins(
            @RequestParam String query,
            @RequestParam(defaultValue = "usd") String currency) {
        return ResponseEntity.ok(cryptoService.searchCoins(query, currency));
    }
}
