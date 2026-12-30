# Cryptocurrency Tracker (Full-Stack Project)

A clean, **fresher-friendly** full-stack Cryptocurrency Tracker built with **Java, Spring Boot, MySQL, HTML, CSS, JavaScript, and Playwright**.

Frontend and Backend are **completely separated** with simple layered code and **zero unnecessary complexity** so anyone can read, run, and explain it confidently in a college viva or job interview.

---

## 1. Tech Stack

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **Frontend** | HTML5, CSS3, JavaScript (ES6) | Clean dark dashboard, search, watchlist UI, price alerts UI, SVG 7-day charts |
| **Backend** | Java (8+), Spring Boot 2.7.18 | REST APIs using layered **Controller → Service → Repository** architecture |
| **External API** | CoinGecko Public REST API | Live crypto prices, market cap, 24h volume, and 7-day sparkline data |
| **Database** | MySQL (+ Spring Data JPA) | Stores **Watchlist** and **Price Alerts** (`schema.sql` included) |
| **Testing** | Playwright | Simple Smoke, API, Negative, and UI End-to-End tests |

---

## 2. Project Structure

```text
Raktrix/
├── backend/                          # Java + Spring Boot Backend (Maven)
│   ├── pom.xml                       # Dependencies (Web, Data JPA, MySQL, H2 optional)
│   └── src/main/
│       ├── java/com/cryptotracker/
│       │   ├── CryptoTrackerApplication.java   # Main entry point
│       │   ├── config/
│       │   │   └── AppConfig.java              # RestTemplate bean + CORS config
│       │   ├── controller/
│       │   │   ├── CryptoController.java       # Live price & search REST endpoints
│       │   │   ├── WatchlistController.java    # CRUD endpoints for Watchlist
│       │   │   └── AlertController.java        # CRUD endpoints for Price Alerts
│       │   ├── service/
│       │   │   ├── CryptoService.java          # Calls CoinGecko API + cache + fallback
│       │   │   ├── WatchlistService.java       # Watchlist business logic
│       │   │   └── AlertService.java           # Price alert validation & logic
│       │   ├── repository/
│       │   │   ├── WatchlistRepository.java    # JPA CRUD for `watchlist` table
│       │   │   └── PriceAlertRepository.java   # JPA CRUD for `price_alerts` table
│       │   ├── model/
│       │   │   ├── CryptoCoin.java             # DTO mapped from CoinGecko JSON
│       │   │   ├── MarketResponse.java         # Wrapper with source (LIVE/DEMO)
│       │   │   ├── WatchlistItem.java          # JPA Entity -> MySQL `watchlist`
│       │   │   └── PriceAlert.java             # JPA Entity -> MySQL `price_alerts`
│       │   └── exception/
│       │       ├── CoinNotFoundException.java      # Custom 404 exception
│       │       └── GlobalExceptionHandler.java     # Clean JSON error responses
│       └── resources/
│           ├── application.properties          # MySQL database config (default)
│           └── application-h2.properties       # Optional H2 in-memory DB profile
│
├── frontend/                         # Separate Pure HTML / CSS / JS Frontend
│   ├── index.html                    # Main responsive page
│   ├── css/style.css                 # Clean dark-theme styles
│   └── js/
│       ├── api.js                    # All fetch() calls to backend in ONE place
│       ├── ui.js                     # Formatting, sparklines & HTML rendering
│       └── app.js                    # Event listeners & app state
│
├── database/
│   └── schema.sql                    # MySQL CREATE DATABASE & TABLES script
│
└── tests/                            # Separate Playwright Test Suite
    ├── package.json
    ├── playwright.config.js
    └── crypto-tracker.spec.js
```

---

## 3. Architecture Flow

```mermaid
flowchart LR
    A["Frontend (HTML/CSS/JS)"] -->|"fetch() REST API"| B["Controller Layer"]
    B --> C["Service Layer"]
    C -->|"RestTemplate"| D["CoinGecko Public API"]
    C --> E["Repository Layer (JPA)"]
    E --> F["MySQL Database"]
```

Matches your college report flowchart:
**Start → Choose Cryptocurrency → Currency Exists?**
- **Yes** → Returns Price, Market Cap, Volume, 24h High/Low, and 7-day trend chart.
- **No** → Throws `CoinNotFoundException` (HTTP `404`) → Frontend shows **"Currency Not Present"**.

---

## 4. How to Run (Step-by-Step)

### Step 1: Set Up MySQL Database
1. Start MySQL Server and open **MySQL Workbench** (or MySQL CLI).
2. Run the script [`database/schema.sql`](./database/schema.sql).
3. Update `spring.datasource.username` and `spring.datasource.password` inside [`backend/src/main/resources/application.properties`](./backend/src/main/resources/application.properties) to match your MySQL password.

> **Tip:** Want to test quickly *without* starting MySQL? Run Spring Boot with the built-in `h2` profile:
> ```bash
> mvn spring-boot:run -Dspring-boot.run.profiles=h2
> ```

### Step 2: Run the Spring Boot Backend
Open `backend/` in **Eclipse** (Import → Existing Maven Project) or **VS Code**, OR run from terminal:
```bash
cd backend
mvn spring-boot:run
```
Backend starts on: `http://localhost:8080/api`

Quick check in browser: `http://localhost:8080/api/crypto/health` → `{"status":"UP"}`

### Step 3: Open the Frontend
No build tool needed!
- Option A (Recommended): Open `frontend/index.html` with **VS Code Live Server** (runs on `http://127.0.0.1:5500/frontend/index.html`).
- Option B: Simply double-click `frontend/index.html` to open it in Chrome/Edge.

### Step 4: Run Playwright Tests (Optional)
With Backend running (`8080`) and Frontend served on `5500`:
```bash
cd tests
npm install
npx playwright install chromium
npm test
```

---

## 5. Deploy Online (Non-Local / Public Live URL)

This project is ready to deploy online for **FREE** with a single live HTTPS link using the included [`Dockerfile`](./Dockerfile) and [`render.yaml`](./render.yaml) — while keeping `frontend/` and `backend/` completely separated in GitHub!

### Deploy Full App on Render (Recommended — 2 Minutes)
1. Go to https://render.com and sign in with **GitHub**.
2. Click **New +** → **Blueprint**.
3. Select your repository: `PandillaNaresh/Cryptocurrency_Tracker`.
4. Render automatically reads `render.yaml`, builds the `Dockerfile` (bundling `frontend/` + `backend/`), and starts the app with the built-in H2 database.
5. In ~2–3 minutes you get a public live URL like:
   `https://cryptocurrency-tracker-xxxx.onrender.com`
   *(You can share that exact link on your resume!)*

### Optional: Connect a Cloud MySQL Database
In your Render service → **Environment**:
1. Create a free MySQL database on **Aiven**, **TiDB Cloud**, or **Railway**.
2. Change `SPRING_PROFILES_ACTIVE` from `h2` to `default`.
3. Add environment variables:
   - `DB_URL` = `jdbc:mysql://<host>:<port>/<db>?useSSL=true&serverTimezone=UTC`
   - `DB_USERNAME` = `<your-db-user>`
   - `DB_PASSWORD` = `<your-db-password>`

### Optional: Host Frontend Separately on GitHub Pages / Netlify
If you host `frontend/` on a separate domain, add this line before `<script src="./js/api.js">` in `frontend/index.html`:
```html
<script>window.CRYPTO_API_URL = "https://your-render-app.onrender.com/api";</script>
```

---

## 6. REST API Reference

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/crypto/health` | Health check (`{"status":"UP"}`) |
| `GET` | `/api/crypto/coins?currency=usd&limit=15` | Top coins (`usd` or `inr`) |
| `GET` | `/api/crypto/coins/{coinId}?currency=usd` | Single coin details (`404` if not found) |
| `GET` | `/api/crypto/search?query=btc&currency=usd` | Search by name, symbol, or ID |
| `GET` | `/api/watchlist` | Read all saved watchlist coins (MySQL) |
| `POST` | `/api/watchlist` | Add coin to watchlist (MySQL) |
| `PUT` | `/api/watchlist/{coinId}` | Update note on watchlist coin (MySQL) |
| `DELETE` | `/api/watchlist/{coinId}` | Remove coin from watchlist (MySQL) |
| `GET` | `/api/alerts` | Read all saved price alerts (MySQL) |
| `POST` | `/api/alerts` | Create a new price alert (MySQL) |
| `PATCH` | `/api/alerts/{id}/toggle` | Pause or resume an alert (MySQL) |
| `DELETE` | `/api/alerts/{id}` | Delete an alert (MySQL) |

---

## 7. Quick Viva / Interview Q&A

1. **Why did you separate `Controller`, `Service`, and `Repository`?**
   - **Controller** handles HTTP requests/responses only.
   - **Service** holds business logic (calling CoinGecko, caching, validation).
   - **Repository** handles database queries via Spring Data JPA.
   - This makes code easy to read, test, and maintain.

2. **How do you fetch live cryptocurrency data in Java?**
   - `CryptoService` uses Spring's `RestTemplate` to call CoinGecko's public JSON API. Jackson automatically parses JSON fields into `CryptoCoin` Java objects using `@JsonProperty`.

3. **What happens if CoinGecko API is slow, down, or rate-limited?**
   - `CryptoService` caches responses in a `ConcurrentHashMap` for 60 seconds. If the live API fails, it falls back to cached data or built-in sample data and marks `"source": "DEMO"` so the UI always stays usable.

4. **How do you handle an invalid cryptocurrency search?**
   - `CryptoService` throws a custom `CoinNotFoundException`. `GlobalExceptionHandler` (`@RestControllerAdvice`) catches it and returns a clean HTTP `404` JSON response with `"error": "Currency Not Present"`.

5. **Why is `@CrossOrigin` / CORS configured in `AppConfig`?**
   - Because the frontend (`localhost:5500`) and backend (`localhost:8080`) run on different ports/origins, the browser requires CORS headers to allow JavaScript `fetch()` requests.
