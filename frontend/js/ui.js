/**
 * ui.js — Simple helper functions that format numbers and render HTML.
 */

const UI = {
    escapeHtml(value) {
        return String(value ?? "")
            .replace(/&/g, "&amp;")
            .replace(/</g, "&lt;")
            .replace(/>/g, "&gt;")
            .replace(/"/g, "&quot;")
            .replace(/'/g, "&#39;");
    },

    formatPrice(value, currency = "usd") {
        if (value === null || value === undefined || isNaN(value)) return "—";
        const code = currency.toUpperCase();
        const decimals = value < 1 ? 4 : 2;
        return new Intl.NumberFormat(currency === "inr" ? "en-IN" : "en-US", {
            style: "currency",
            currency: code,
            minimumFractionDigits: decimals,
            maximumFractionDigits: decimals,
        }).format(value);
    },

    formatCompact(value, currency = "usd") {
        if (value === null || value === undefined || isNaN(value)) return "—";
        const code = currency.toUpperCase();
        return new Intl.NumberFormat(currency === "inr" ? "en-IN" : "en-US", {
            style: "currency",
            currency: code,
            notation: "compact",
            maximumFractionDigits: 2,
        }).format(value);
    },

    formatPercent(value) {
        if (value === null || value === undefined || isNaN(value)) return "0.00%";
        const prefix = value >= 0 ? "+" : "";
        return `${prefix}${value.toFixed(2)}%`;
    },

    coinIconHtml(coin) {
        if (coin.image) {
            return `<img class="coin-logo" src="${this.escapeHtml(coin.image)}" alt="${this.escapeHtml(coin.name)}">`;
        }
        const short = this.escapeHtml((coin.symbol || "?").slice(0, 3).toUpperCase());
        return `<span class="coin-avatar">${short}</span>`;
    },

    // Draws a clean 7-day SVG sparkline chart from an array of numbers
    sparklineSvg(prices, isPositive, width = 116, height = 34) {
        if (!Array.isArray(prices) || prices.length < 2) {
            return `<span style="color:#64748b;font-size:0.78rem;">N/A</span>`;
        }

        // Downsample very long arrays so the SVG stays light and fast
        const step = Math.max(1, Math.floor(prices.length / 28));
        const sampled = prices.filter((_, i) => i % step === 0 || i === prices.length - 1);

        const min = Math.min(...sampled);
        const max = Math.max(...sampled);
        const range = max - min || 1;
        const pad = 3;

        const points = sampled.map((price, idx) => {
            const x = (idx / (sampled.length - 1)) * (width - pad * 2) + pad;
            const y = height - pad - ((price - min) / range) * (height - pad * 2);
            return `${x.toFixed(1)},${y.toFixed(1)}`;
        });

        const stroke = isPositive ? "#10b981" : "#ef4444";
        return `
            <svg class="sparkline" width="${width}" height="${height}" viewBox="0 0 ${width} ${height}">
                <polyline fill="none" stroke="${stroke}" stroke-width="2" stroke-linecap="round"
                    stroke-linejoin="round" points="${points.join(" ")}" />
            </svg>
        `;
    },

    renderTrending(coins, currency) {
        const container = document.getElementById("trendingGrid");
        const topFour = coins.slice(0, 4);

        if (topFour.length === 0) {
            container.innerHTML = `<div class="skeleton-card">No trending coins available.</div>`;
            return;
        }

        container.innerHTML = topFour
            .map((coin) => {
                const change = coin.price_change_percentage_24h ?? 0;
                const badgeClass = change >= 0 ? "badge-up" : "badge-down";
                return `
                    <div class="trend-card" data-coin-id="${this.escapeHtml(coin.id)}">
                        <div class="coin-heading">
                            ${this.coinIconHtml(coin)}
                            <div>
                                <span class="coin-name">${this.escapeHtml(coin.name)}</span>
                                <span class="coin-symbol">${this.escapeHtml(coin.symbol)}</span>
                            </div>
                        </div>
                        <div class="trend-price">${this.formatPrice(coin.current_price, currency)}</div>
                        <div class="trend-meta">
                            <span>Rank #${coin.market_cap_rank ?? "-"}</span>
                            <span class="badge ${badgeClass}">${this.formatPercent(change)}</span>
                        </div>
                    </div>
                `;
            })
            .join("");
    },

    renderMarketTable(coins, watchlistIds, currency) {
        const tbody = document.getElementById("marketTableBody");

        if (!coins || coins.length === 0) {
            tbody.innerHTML = `<tr><td colspan="8" class="empty-cell">No cryptocurrencies to display.</td></tr>`;
            return;
        }

        tbody.innerHTML = coins
            .map((coin) => {
                const change = coin.price_change_percentage_24h ?? 0;
                const badgeClass = change >= 0 ? "badge-up" : "badge-down";
                const saved = watchlistIds.has(coin.id.toLowerCase());
                const prices = coin.sparkline_in_7d ? coin.sparkline_in_7d.price : [];

                return `
                    <tr data-coin-id="${this.escapeHtml(coin.id)}">
                        <td class="col-star">
                            <button class="star-btn ${saved ? "active" : ""}"
                                data-star-id="${this.escapeHtml(coin.id)}"
                                title="${saved ? "Remove from Watchlist" : "Add to Watchlist"}">
                                ${saved ? "★" : "☆"}
                            </button>
                        </td>
                        <td>${coin.market_cap_rank ?? "-"}</td>
                        <td>
                            <div class="coin-cell">
                                ${this.coinIconHtml(coin)}
                                <div>
                                    <span class="coin-name">${this.escapeHtml(coin.name)}</span>
                                    <span class="coin-symbol">${this.escapeHtml(coin.symbol)}</span>
                                </div>
                            </div>
                        </td>
                        <td class="text-right"><strong>${this.formatPrice(coin.current_price, currency)}</strong></td>
                        <td class="text-right"><span class="badge ${badgeClass}">${this.formatPercent(change)}</span></td>
                        <td class="text-right">${this.formatCompact(coin.market_cap, currency)}</td>
                        <td class="text-right">${this.formatCompact(coin.total_volume, currency)}</td>
                        <td class="text-center">${this.sparklineSvg(prices, change >= 0)}</td>
                    </tr>
                `;
            })
            .join("");
    },

    renderWatchlist(items, coinsById, currency) {
        const container = document.getElementById("watchlistContainer");

        if (!items || items.length === 0) {
            container.innerHTML = `
                <div class="empty-state">
                    No coins in your watchlist yet. Click the ★ star icon on any coin above!
                </div>`;
            return;
        }

        container.innerHTML = items
            .map((item) => {
                const live = coinsById.get(item.coinId.toLowerCase());
                const priceText = live ? this.formatPrice(live.current_price, currency) : "N/A";
                const change = live ? (live.price_change_percentage_24h ?? 0) : 0;
                const badgeClass = change >= 0 ? "badge-up" : "badge-down";
                const noteText = item.note ? this.escapeHtml(item.note) : "No note added yet.";

                return `
                    <div class="watch-card">
                        <div class="watch-card-top">
                            <div>
                                <div class="coin-name">
                                    ${this.escapeHtml(item.name)}
                                    <span class="coin-symbol">${this.escapeHtml(item.symbol)}</span>
                                </div>
                                <div style="font-size:1.22rem;font-weight:800;margin-top:4px;">${priceText}</div>
                            </div>
                            ${live ? `<span class="badge ${badgeClass}">${this.formatPercent(change)}</span>` : ""}
                        </div>
                        <div class="watch-note">Note: ${noteText}</div>
                        <div class="watch-actions">
                            <button class="btn btn-outline btn-sm" data-edit-note="${this.escapeHtml(item.coinId)}">
                                Edit Note
                            </button>
                            <button class="btn btn-danger btn-sm" data-remove-watch="${this.escapeHtml(item.coinId)}">
                                Remove
                            </button>
                        </div>
                    </div>
                `;
            })
            .join("");
    },

    renderAlerts(alerts, coinsById, currentCurrency) {
        const container = document.getElementById("alertsList");

        if (!alerts || alerts.length === 0) {
            container.innerHTML = `<div class="empty-state">No price alerts created yet.</div>`;
            return;
        }

        container.innerHTML = alerts
            .map((alert) => {
                const live = coinsById.get(alert.coinId.toLowerCase());
                const sameCurrency = (alert.currency || "usd").toLowerCase() === currentCurrency.toLowerCase();
                let triggered = false;

                if (alert.active && live && sameCurrency) {
                    if (alert.alertType === "ABOVE" && live.current_price >= alert.targetPrice) {
                        triggered = true;
                    } else if (alert.alertType === "BELOW" && live.current_price <= alert.targetPrice) {
                        triggered = true;
                    }
                }

                let badgeHtml = `<span class="badge badge-up">Watching</span>`;
                if (!alert.active) {
                    badgeHtml = `<span class="badge badge-paused">Paused</span>`;
                } else if (triggered) {
                    badgeHtml = `<span class="badge badge-triggered">TRIGGERED!</span>`;
                }

                const targetFormatted = this.formatPrice(alert.targetPrice, alert.currency || "usd");
                const currentInfo =
                    live && sameCurrency
                        ? ` • Now: ${this.formatPrice(live.current_price, currentCurrency)}`
                        : "";

                return `
                    <div class="alert-item ${triggered ? "triggered" : ""}">
                        <div>
                            <div class="alert-title">
                                ${this.escapeHtml(alert.coinName)}
                                <span class="coin-symbol">${this.escapeHtml(alert.symbol)}</span>
                            </div>
                            <div class="alert-desc">
                                Alert when <strong>${this.escapeHtml(alert.alertType)}</strong> ${targetFormatted}${currentInfo}
                            </div>
                        </div>
                        <div class="alert-actions">
                            ${badgeHtml}
                            <button class="btn btn-outline btn-sm" data-toggle-alert="${alert.id}">
                                ${alert.active ? "Pause" : "Resume"}
                            </button>
                            <button class="btn btn-danger btn-sm" data-delete-alert="${alert.id}">
                                Delete
                            </button>
                        </div>
                    </div>
                `;
            })
            .join("");
    },

    populateAlertCoinDropdown(coins) {
        const select = document.getElementById("alertCoinSelect");
        const previous = select.value;

        select.innerHTML = `<option value="">Select a coin...</option>` +
            coins
                .map(
                    (c) => `<option value="${this.escapeHtml(c.id)}">${this.escapeHtml(c.name)} (${this.escapeHtml(c.symbol.toUpperCase())})</option>`
                )
                .join("");

        if (previous) select.value = previous;
    },

    showCoinModal(coin, isSaved, currency) {
        const change = coin.price_change_percentage_24h ?? 0;
        const badgeClass = change >= 0 ? "badge-up" : "badge-down";
        const prices = coin.sparkline_in_7d ? coin.sparkline_in_7d.price : [];

        const modalBody = document.getElementById("modalBody");
        modalBody.innerHTML = `
            <div class="coin-heading" style="margin-bottom:8px;">
                ${this.coinIconHtml(coin)}
                <div>
                    <h2 id="modalCoinName" style="font-size:1.45rem;">${this.escapeHtml(coin.name)}
                        <span class="coin-symbol">${this.escapeHtml(coin.symbol)}</span>
                    </h2>
                    <small style="color:#94a3b8;">Market Cap Rank #${coin.market_cap_rank ?? "-"}</small>
                </div>
            </div>

            <div style="display:flex;align-items:center;gap:12px;margin:14px 0;">
                <span style="font-size:1.95rem;font-weight:800;">${this.formatPrice(coin.current_price, currency)}</span>
                <span class="badge ${badgeClass}">${this.formatPercent(change)} (24h)</span>
            </div>

            <div class="modal-stats">
                <div class="modal-stat">
                    <span>Market Cap</span>
                    <strong>${this.formatCompact(coin.market_cap, currency)}</strong>
                </div>
                <div class="modal-stat">
                    <span>24h Volume</span>
                    <strong>${this.formatCompact(coin.total_volume, currency)}</strong>
                </div>
                <div class="modal-stat">
                    <span>24h High</span>
                    <strong>${this.formatPrice(coin.high_24h, currency)}</strong>
                </div>
                <div class="modal-stat">
                    <span>24h Low</span>
                    <strong>${this.formatPrice(coin.low_24h, currency)}</strong>
                </div>
                <div class="modal-stat" style="grid-column:1 / -1;">
                    <span>Circulating Supply</span>
                    <strong>${coin.circulating_supply ? Number(coin.circulating_supply).toLocaleString() + " " + this.escapeHtml(coin.symbol.toUpperCase()) : "—"}</strong>
                </div>
            </div>

            <div class="modal-chart">
                <small>7-Day Price Trend</small>
                ${this.sparklineSvg(prices, change >= 0, 440, 74)}
            </div>

            <div class="modal-actions">
                <button class="btn ${isSaved ? "btn-danger" : "btn-primary"} btn-full" id="modalWatchBtn">
                    ${isSaved ? "Remove from Watchlist" : "★ Add to Watchlist"}
                </button>
                <button class="btn btn-outline btn-full" id="modalAlertBtn">
                    Set Price Alert
                </button>
            </div>
        `;

        document.getElementById("coinModal").classList.remove("hidden");
    },

    closeModal() {
        document.getElementById("coinModal").classList.add("hidden");
    },

    showToast(message, type = "info") {
        const toast = document.getElementById("toast");
        toast.textContent = message;
        toast.className = `toast ${type}`;
        clearTimeout(this._toastTimer);
        this._toastTimer = setTimeout(() => toast.classList.add("hidden"), 3200);
    },
};
