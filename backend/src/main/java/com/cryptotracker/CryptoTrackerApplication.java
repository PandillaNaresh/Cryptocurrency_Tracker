package com.cryptotracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Cryptocurrency Tracker Spring Boot backend.
 *
 * Layered Architecture:
 *   Controller -> Service -> Repository -> MySQL Database
 *                    |
 *                    v
 *           External CoinGecko REST API
 */
@SpringBootApplication
public class CryptoTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(CryptoTrackerApplication.class, args);
        System.out.println("===================================================");
        System.out.println(" Cryptocurrency Tracker Backend is running!");
        System.out.println(" API Base URL: http://localhost:8080/api");
        System.out.println("===================================================");
    }
}
