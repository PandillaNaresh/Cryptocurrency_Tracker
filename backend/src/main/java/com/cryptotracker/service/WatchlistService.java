package com.cryptotracker.service;

import com.cryptotracker.exception.CoinNotFoundException;
import com.cryptotracker.model.WatchlistItem;
import com.cryptotracker.repository.WatchlistRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service Layer for Watchlist CRUD operations (Create, Read, Update, Delete).
 */
@Service
public class WatchlistService {

    private final WatchlistRepository watchlistRepository;

    public WatchlistService(WatchlistRepository watchlistRepository) {
        this.watchlistRepository = watchlistRepository;
    }

    // READ: Get all saved watchlist coins
    public List<WatchlistItem> getAllItems() {
        return watchlistRepository.findAll();
    }

    // CREATE: Add a coin to the watchlist
    public WatchlistItem addItem(WatchlistItem item) {
        if (item.getCoinId() == null || item.getCoinId().trim().isEmpty()) {
            throw new IllegalArgumentException("Coin ID is required.");
        }
        if (item.getSymbol() == null || item.getSymbol().trim().isEmpty()) {
            throw new IllegalArgumentException("Coin symbol is required.");
        }
        if (item.getName() == null || item.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Coin name is required.");
        }

        String normalizedId = item.getCoinId().trim().toLowerCase();
        if (watchlistRepository.existsByCoinIdIgnoreCase(normalizedId)) {
            throw new IllegalStateException(item.getName() + " is already in your watchlist.");
        }

        item.setCoinId(normalizedId);
        item.setSymbol(item.getSymbol().trim().toUpperCase());
        item.setName(item.getName().trim());
        item.setNote(item.getNote() == null ? "" : item.getNote().trim());

        return watchlistRepository.save(item);
    }

    // UPDATE: Edit the personal note of a saved coin
    public WatchlistItem updateNote(String coinId, String note) {
        WatchlistItem existing = watchlistRepository.findByCoinIdIgnoreCase(coinId)
                .orElseThrow(() -> new CoinNotFoundException(
                        "Coin '" + coinId + "' is not in your watchlist."));

        existing.setNote(note == null ? "" : note.trim());
        return watchlistRepository.save(existing);
    }

    // DELETE: Remove a coin from the watchlist
    public void removeItem(String coinId) {
        WatchlistItem existing = watchlistRepository.findByCoinIdIgnoreCase(coinId)
                .orElseThrow(() -> new CoinNotFoundException(
                        "Coin '" + coinId + "' is not in your watchlist."));

        watchlistRepository.delete(existing);
    }
}
