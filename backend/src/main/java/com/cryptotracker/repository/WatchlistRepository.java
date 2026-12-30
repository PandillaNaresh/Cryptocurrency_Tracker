package com.cryptotracker.repository;

import com.cryptotracker.model.WatchlistItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository Layer for the `watchlist` table in MySQL.
 * Extending JpaRepository automatically provides:
 *   save(), findAll(), findById(), deleteById(), count(), etc.
 */
@Repository
public interface WatchlistRepository extends JpaRepository<WatchlistItem, Long> {

    Optional<WatchlistItem> findByCoinIdIgnoreCase(String coinId);

    boolean existsByCoinIdIgnoreCase(String coinId);
}
