package com.cryptotracker.repository;

import com.cryptotracker.model.PriceAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository Layer for the `price_alerts` table in MySQL.
 * Provides built-in CRUD operations plus simple custom finder queries.
 */
@Repository
public interface PriceAlertRepository extends JpaRepository<PriceAlert, Long> {

    List<PriceAlert> findAllByOrderByCreatedAtDesc();

    List<PriceAlert> findByCoinIdIgnoreCase(String coinId);
}
