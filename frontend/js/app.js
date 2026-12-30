/**
 * app.js — Main application logic connecting API calls (api.js) with UI rendering (ui.js).
 */

const state = {
    currency: "usd",
    allCoins: [],
    displayedCoins: [],
    watchlist: [],
    alerts: [],
    coinsById: new Map(),
};

document.addEventListener("DOMContentLoaded", () => {
    bindEvents();
    loadAllData();
});

// ---------------- DATA LOADING ----------------

async function loadAllData() {
    setBadge("Loading...", "");

    try {
        const [market, watchlist, alerts] = await Promise.all([
            CryptoAPI.getCoins(state.currency, 15),
            CryptoAPI.getWatchlist(),
            CryptoAPI.getAlerts(),
        ]);

        state.allCoins = market.coins || [];
        state.displayedCoins = [...state.allCoins];
        state.watchlist = watchlist || [];
        state.alerts = alerts || [];
        state.coinsById = new Map(state.allCoins.map((c) => [c.id.toLowerCase(), c]));

        document.getElementById("backendBanner").classList.add("hidden");
        hideSearchMessage();

        const isLive = market.source === "LIVE";
        setBadge(isLive ? "Live API" : "Demo Data", isLive ? "live" : "demo");

        const timeLabel = market.updatedAt ? new Date(market.updatedAt).toLocaleTimeString() : "just now";
        document.getElementById("lastUpdated").textContent = `Updated ${timeLabel}`;

        renderEverything();
    } catch (err) {
        console.error("Failed to load data:", err);
        setBadge("Offline", "offline");
        document.getElementById("backendBanner").classList.remove("hidden");
        document.getElementById("lastUpdated").textContent = "Backend unreachable";
        UI.showToast("Could not connect to Spring Boot backend on port 8080.", "error");
    }
}

function renderEverything() {
    const watchlistIds = new Set(state.watchlist.map((w) => w.coinId.toLowerCase()));

    document.getElementById("statCoinCount").textContent = state.allCoins.length;
    document.getElementById("statWatchlistCount").textContent = state.watchlist.length;
    document.getElementById("statAlertCount").textContent = state.alerts.filter((a) => a.active).length;
    document.getElementById("alertCurrencyLabel").textContent = state.currency.toUpperCase();

    UI.renderTrending(state.allCoins, state.currency);
    UI.renderMarketTable(state.displayedCoins, watchlistIds, state.currency);
    UI.renderWatchlist(state.watchlist, state.coinsById, state.currency);
    UI.renderAlerts(state.alerts, state.coinsById, state.currency);
    UI.populateAlertCoinDropdown(state.allCoins);
}

// ---------------- EVENT BINDINGS ----------------

function bindEvents() {
    // Currency switch (USD / INR)
    document.getElementById("currencySelect").addEventListener("change", (e) => {
        state.currency = e.target.value;
        loadAllData();
    });

    // Manual refresh button
    document.getElementById("refreshBtn").addEventListener("click", () => {
        loadAllData();
        UI.showToast("Refreshing prices...", "info");
    });

    // Hero quick search (checks single coin -> opens detail modal or shows "Currency Not Present")
    document.getElementById("heroSearchForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const query = document.getElementById("heroSearchInput").value.trim();
        if (!query) return;

        try {
            const coin = await CryptoAPI.getCoinDetails(query, state.currency);
            openCoinModal(coin);
        } catch (err) {
            UI.showToast(err.message || "Currency Not Present", "error");
        }
    });

    // Market table search
    document.getElementById("marketSearchForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const query = document.getElementById("marketSearchInput").value.trim();

        if (!query) {
            state.displayedCoins = [...state.allCoins];
            hideSearchMessage();
            renderEverything();
            return;
        }

        try {
            const result = await CryptoAPI.searchCoins(query, state.currency);
            state.displayedCoins = result.coins || [];
            hideSearchMessage();
            const watchlistIds = new Set(state.watchlist.map((w) => w.coinId.toLowerCase()));
            UI.renderMarketTable(state.displayedCoins, watchlistIds, state.currency);
        } catch (err) {
            state.displayedCoins = [];
            showSearchMessage(`Currency Not Present: ${err.message}`);
            UI.renderMarketTable([], new Set(), state.currency);
        }
    });

    // Clear search button
    document.getElementById("clearSearchBtn").addEventListener("click", () => {
        document.getElementById("marketSearchInput").value = "";
        state.displayedCoins = [...state.allCoins];
        hideSearchMessage();
        const watchlistIds = new Set(state.watchlist.map((w) => w.coinId.toLowerCase()));
        UI.renderMarketTable(state.displayedCoins, watchlistIds, state.currency);
    });

    // Click on Trending card -> open modal
    document.getElementById("trendingGrid").addEventListener("click", (e) => {
        const card = e.target.closest("[data-coin-id]");
        if (!card) return;
        const coin = state.coinsById.get(card.dataset.coinId.toLowerCase());
        if (coin) openCoinModal(coin);
    });

    // Click on Market Table row or Star button
    document.getElementById("marketTableBody").addEventListener("click", async (e) => {
        const starBtn = e.target.closest("[data-star-id]");
        if (starBtn) {
            e.stopPropagation();
            const coinId = starBtn.dataset.starId;
            await toggleWatchlist(coinId);
            return;
        }

        const row = e.target.closest("[data-coin-id]");
        if (!row) return;
        const coin = state.coinsById.get(row.dataset.coinId.toLowerCase());
        if (coin) openCoinModal(coin);
    });

    // Watchlist Edit Note / Remove buttons
    document.getElementById("watchlistContainer").addEventListener("click", async (e) => {
        const editBtn = e.target.closest("[data-edit-note]");
        if (editBtn) {
            const coinId = editBtn.dataset.editNote;
            const current = state.watchlist.find((w) => w.coinId.toLowerCase() === coinId.toLowerCase());
            const updatedNote = prompt(`Enter personal note for ${current ? current.name : coinId}:`, current ? current.note : "");
            if (updatedNote === null) return;

            try {
                await CryptoAPI.updateWatchlistNote(coinId, updatedNote);
                state.watchlist = await CryptoAPI.getWatchlist();
                renderEverything();
                UI.showToast("Watchlist note updated.", "success");
            } catch (err) {
                UI.showToast(err.message, "error");
            }
            return;
        }

        const removeBtn = e.target.closest("[data-remove-watch]");
        if (removeBtn) {
            await toggleWatchlist(removeBtn.dataset.removeWatch);
        }
    });

    // Create Price Alert form
    document.getElementById("alertForm").addEventListener("submit", async (e) => {
        e.preventDefault();
        const coinId = document.getElementById("alertCoinSelect").value;
        const alertType = document.getElementById("alertTypeSelect").value;
        const targetPrice = parseFloat(document.getElementById("alertTargetInput").value);
        const coin = state.coinsById.get(coinId.toLowerCase());

        if (!coin || isNaN(targetPrice) || targetPrice <= 0) {
            UI.showToast("Please select a coin and enter a valid target price.", "error");
            return;
        }

        try {
            await CryptoAPI.createAlert({
                coinId: coin.id,
                coinName: coin.name,
                symbol: coin.symbol,
                targetPrice: targetPrice,
                currency: state.currency,
                alertType: alertType,
            });
            document.getElementById("alertTargetInput").value = "";
            state.alerts = await CryptoAPI.getAlerts();
            renderEverything();
            UI.showToast(`Price alert saved for ${coin.name}!`, "success");
        } catch (err) {
            UI.showToast(err.message, "error");
        }
    });

    // Toggle / Delete Price Alert buttons
    document.getElementById("alertsList").addEventListener("click", async (e) => {
        const toggleBtn = e.target.closest("[data-toggle-alert]");
        if (toggleBtn) {
            try {
                await CryptoAPI.toggleAlert(toggleBtn.dataset.toggleAlert);
                state.alerts = await CryptoAPI.getAlerts();
                renderEverything();
                UI.showToast("Alert status updated.", "success");
            } catch (err) {
                UI.showToast(err.message, "error");
            }
            return;
        }

        const deleteBtn = e.target.closest("[data-delete-alert]");
        if (deleteBtn) {
            try {
                await CryptoAPI.deleteAlert(deleteBtn.dataset.deleteAlert);
                state.alerts = await CryptoAPI.getAlerts();
                renderEverything();
                UI.showToast("Alert deleted.", "success");
            } catch (err) {
                UI.showToast(err.message, "error");
            }
        }
    });

    // Modal close events
    document.getElementById("closeModalBtn").addEventListener("click", () => UI.closeModal());
    document.getElementById("modalBackdrop").addEventListener("click", () => UI.closeModal());
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape") UI.closeModal();
    });
}

// ---------------- ACTIONS ----------------

async function toggleWatchlist(coinId) {
    const exists = state.watchlist.some((w) => w.coinId.toLowerCase() === coinId.toLowerCase());

    try {
        if (exists) {
            await CryptoAPI.removeFromWatchlist(coinId);
            UI.showToast("Removed from watchlist.", "info");
        } else {
            const coin = state.coinsById.get(coinId.toLowerCase());
            if (!coin) return;
            await CryptoAPI.addToWatchlist(coin, "");
            UI.showToast(`${coin.name} added to watchlist!`, "success");
        }
        state.watchlist = await CryptoAPI.getWatchlist();
        renderEverything();
    } catch (err) {
        UI.showToast(err.message, "error");
    }
}

function openCoinModal(coin) {
    const isSaved = state.watchlist.some((w) => w.coinId.toLowerCase() === coin.id.toLowerCase());
    UI.showCoinModal(coin, isSaved, state.currency);

    document.getElementById("modalWatchBtn").onclick = async () => {
        await toggleWatchlist(coin.id);
        UI.closeModal();
    };

    document.getElementById("modalAlertBtn").onclick = () => {
        UI.closeModal();
        document.getElementById("alertCoinSelect").value = coin.id;
        document.getElementById("alertTargetInput").value = Math.round(coin.current_price * 1.05);
        document.getElementById("alerts").scrollIntoView({ behavior: "smooth" });
    };
}

function setBadge(text, cls) {
    const badge = document.getElementById("dataSourceBadge");
    badge.textContent = text;
    badge.className = `status-badge ${cls}`;
}

function showSearchMessage(text) {
    const box = document.getElementById("searchMessage");
    box.textContent = text;
    box.classList.remove("hidden");
}

function hideSearchMessage() {
    document.getElementById("searchMessage").classList.add("hidden");
}
