# ₿ Cryptocurrency Tracker

**Live App (Click to Open — No Setup Required):**  
### 👉 [https://cryptocurrency-tracker-6evh.onrender.com](https://cryptocurrency-tracker-6evh.onrender.com)

> **No installation, no MySQL setup, no separate frontend server needed.**  
> Just click the link above to explore live cryptocurrency prices, market caps, 7-day charts, Watchlist, and Price Alerts immediately!  
> *(Note: Hosted on Render's free tier — if idle, the first load takes ~30 seconds to wake up.)*

---

## Features
- **Live Market Dashboard** — Top trending cards, 24h % change, Market Cap, 24h Volume, and 7-day SVG sparkline charts.
- **USD / INR Switch** — Instant currency toggle across all prices and charts.
- **Coin Search & Details Modal** — Search by name/symbol with clean `"Currency Not Present"` handling (`HTTP 404`).
- **Watchlist (Full CRUD)** — Star coins, add/edit personal notes, and remove anytime.
- **Price Alerts (Full CRUD)** — Set `ABOVE` / `BELOW` target alerts with live `TRIGGERED!`, `Watching`, and `Paused` badges.

---

## Tech Stack
- **Frontend:** HTML5, CSS3, JavaScript (ES6) — clean and separate in `frontend/`
- **Backend:** Java, Spring Boot (`Controller → Service → Repository`), CoinGecko REST API (`RestTemplate` + caching + demo fallback)
- **Database:** Embedded H2 (default, zero setup) & optional MySQL (`schema.sql` included)
- **Testing & Hosting:** Playwright, Docker, Render

---

## Project Structure
```text
Cryptocurrency_Tracker/
├── frontend/     # HTML, CSS, JavaScript UI
├── backend/      # Java + Spring Boot REST API (also serves frontend/)
├── database/     # Optional MySQL schema.sql
├── tests/        # Playwright Smoke, API & UI E2E tests
├── run.bat       # One-click Windows launcher
└── run.sh        # One-click Mac/Linux launcher
```

---

<details>
<summary><strong>Want to run locally? (Optional — 1 Step)</strong></summary>

- **Windows:** Double-click `run.bat` (opens `http://localhost:8080` automatically).
- **Mac / Linux:** Run `./run.sh`
- **Terminal:**
  ```bash
  cd backend
  mvn spring-boot:run
  ```
  Then open **`http://localhost:8080`**.

Uses an embedded persistent H2 database automatically — **no MySQL or Live Server needed**.

</details>

<details>
<summary><strong>Optional: Switch to MySQL or Run Playwright Tests</strong></summary>

**MySQL (optional):**
1. Run `database/schema.sql` in MySQL Workbench.
2. Update credentials in `backend/src/main/resources/application-mysql.properties`.
3. Run:
   ```bash
   cd backend
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   ```

**Playwright Tests (optional, with app running on `localhost:8080`):**
```bash
cd tests
npm install
npx playwright install chromium
npm test
```

</details>

<details>
<summary><strong>REST API Reference</strong></summary>

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/crypto/health` | Health check (`{"status":"UP"}`) |
| `GET` | `/api/crypto/coins?currency=usd&limit=15` | Top coins (`usd` or `inr`) |
| `GET` | `/api/crypto/coins/{coinId}?currency=usd` | Coin details (`404` if not found) |
| `GET` | `/api/crypto/search?query=btc&currency=usd` | Search by name, symbol, or ID |
| `GET / POST / PUT / DELETE` | `/api/watchlist` | Watchlist CRUD |
| `GET / POST / PATCH / DELETE` | `/api/alerts` | Price Alerts CRUD |

</details>

---

**Author:** Pandilla Naresh (B.Tech CSE) • [GitHub](https://github.com/PandillaNaresh)
