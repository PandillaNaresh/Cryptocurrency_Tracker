/**
 * api.js — All HTTP calls from the Frontend to the Spring Boot Backend.
 * Keeping every fetch() call in ONE file makes the code easy to read and change.
 *
 * Smart URL detection:
 *   - Running locally (localhost / 127.0.0.1 / file://) -> http://localhost:8080/api
 *   - Deployed together on cloud (Render / Railway)    -> /api (same domain)
 *   - Deployed separately (e.g. GitHub Pages)          -> set window.CRYPTO_API_URL
 */

const isLocalRun =
    window.location.hostname === "localhost" ||
    window.location.hostname === "127.0.0.1" ||
    window.location.hostname === "";

const API_BASE_URL =
    window.CRYPTO_API_URL || (isLocalRun ? "http://localhost:8080/api" : "/api");

/**
 * Small helper to call fetch(), parse JSON, and throw clear error messages.
 */
async function requestJson(url, options = {}) {
    const response = await fetch(url, {
        headers: { "Content-Type": "application/json" },
        ...options,
    });

    const data = await response.json().catch(() => ({}));

    if (!response.ok) {
        const message = data.message || data.error || `Request failed (${response.status})`;
        const error = new Error(message);
        error.status = response.status;
        throw error;
    }

    return data;
}

const CryptoAPI = {
    // Market Endpoints
    getCoins(currency = "usd", limit = 15) {
        return requestJson(`${API_BASE_URL}/crypto/coins?currency=${currency}&limit=${limit}`);
    },

    getCoinDetails(coinId, currency = "usd") {
        return requestJson(`${API_BASE_URL}/crypto/coins/${encodeURIComponent(coinId)}?currency=${currency}`);
    },

    searchCoins(query, currency = "usd") {
        return requestJson(
            `${API_BASE_URL}/crypto/search?query=${encodeURIComponent(query)}&currency=${currency}`
        );
    },

    // Watchlist CRUD Endpoints (MySQL)
    getWatchlist() {
        return requestJson(`${API_BASE_URL}/watchlist`);
    },

    addToWatchlist(coin, note = "") {
        return requestJson(`${API_BASE_URL}/watchlist`, {
            method: "POST",
            body: JSON.stringify({
                coinId: coin.id,
                symbol: coin.symbol,
                name: coin.name,
                note: note,
            }),
        });
    },

    updateWatchlistNote(coinId, note) {
        return requestJson(`${API_BASE_URL}/watchlist/${encodeURIComponent(coinId)}`, {
            method: "PUT",
            body: JSON.stringify({ note }),
        });
    },

    removeFromWatchlist(coinId) {
        return requestJson(`${API_BASE_URL}/watchlist/${encodeURIComponent(coinId)}`, {
            method: "DELETE",
        });
    },

    // Price Alerts CRUD Endpoints (MySQL)
    getAlerts() {
        return requestJson(`${API_BASE_URL}/alerts`);
    },

    createAlert(alertPayload) {
        return requestJson(`${API_BASE_URL}/alerts`, {
            method: "POST",
            body: JSON.stringify(alertPayload),
        });
    },

    toggleAlert(id) {
        return requestJson(`${API_BASE_URL}/alerts/${id}/toggle`, {
            method: "PATCH",
        });
    },

    deleteAlert(id) {
        return requestJson(`${API_BASE_URL}/alerts/${id}`, {
            method: "DELETE",
        });
    },
};
