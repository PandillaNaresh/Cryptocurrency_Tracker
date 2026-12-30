package com.cryptotracker.exception;

/**
 * Custom exception thrown when a requested cryptocurrency does not exist.
 * Directly implements the "Currency Not Present" branch from the project flowchart.
 */
public class CoinNotFoundException extends RuntimeException {

    public CoinNotFoundException(String message) {
        super(message);
    }
}
