package com.cryptotracker.controller;

import com.cryptotracker.model.WatchlistItem;
import com.cryptotracker.service.WatchlistService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for Watchlist CRUD operations (stored in MySQL).
 * Base URL: http://localhost:8080/api/watchlist
 */
@RestController
@RequestMapping("/api/watchlist")
public class WatchlistController {

    private final WatchlistService watchlistService;

    public WatchlistController(WatchlistService watchlistService) {
        this.watchlistService = watchlistService;
    }

    // GET /api/watchlist  -> List all saved coins
    @GetMapping
    public ResponseEntity<List<WatchlistItem>> getWatchlist() {
        return ResponseEntity.ok(watchlistService.getAllItems());
    }

    // POST /api/watchlist  -> Add a coin to watchlist
    @PostMapping
    public ResponseEntity<WatchlistItem> addToWatchlist(@RequestBody WatchlistItem item) {
        WatchlistItem saved = watchlistService.addItem(item);
        return new ResponseEntity<>(saved, HttpStatus.CREATED);
    }

    // PUT /api/watchlist/{coinId}  -> Update personal note for a coin
    @PutMapping("/{coinId}")
    public ResponseEntity<WatchlistItem> updateNote(
            @PathVariable String coinId,
            @RequestBody Map<String, String> body) {
        String note = body.getOrDefault("note", "");
        return ResponseEntity.ok(watchlistService.updateNote(coinId, note));
    }

    // DELETE /api/watchlist/{coinId}  -> Remove a coin from watchlist
    @DeleteMapping("/{coinId}")
    public ResponseEntity<Map<String, String>> removeFromWatchlist(@PathVariable String coinId) {
        watchlistService.removeItem(coinId);
        return ResponseEntity.ok(Collections.singletonMap("message", "Removed from watchlist."));
    }
}
