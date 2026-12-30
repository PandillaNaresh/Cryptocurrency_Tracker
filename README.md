# Cryptocurrency Tracker (Full-Stack Project)

> **Live Demo:** https://cryptocurrency-tracker-6evh.onrender.com  
> *(Free tier sleeps when idle — first load may take ~30 seconds to wake up.)*

A clean, **fresher-friendly** full-stack Cryptocurrency Tracker built with **Java, Spring Boot, H2/MySQL, HTML, CSS, JavaScript, and Playwright**.

- **One-step startup:** Just run the backend — it automatically starts the built-in persistent database **and** serves the separate `frontend/` at `http://localhost:8080`. **No manual MySQL setup or Live Server required!**
- **Clean separation:** `frontend/`, `backend/`, `database/`, and `tests/` stay completely separated so any beginner can read, learn, and explain every layer clearly.

---

## 1. Quick Start (Run in 1 Step!)

### Option A: One-Click Launcher
- **Windows:** Double-click [`run.bat`](./run.bat) (starts the app and opens `http://localhost:8080` automatically!)
- **Mac / Linux:** Run `./run.sh`

### Option B: From Terminal
```bash
cd backend
mvn spring-boot:run
```
Then open **`http://localhost:8080`** in your browser!

### Option C: From Eclipse
1. **File → Import → Existing Maven Projects** → select the `backend/` folder.
2. Right-click `CryptoTrackerApplication.java` → **Run As → Spring Boot App**.
3. Open **`http://localhost:8080`** in your browser!

> **That's it!** Watchlist and Price Alerts are automatically saved in a built-in H2 database (`backend/data/`), so everything persists even after restarts — zero setup required.

---

## 2. Optional Configurations

### Switch to MySQL Database (Optional)
1. Start MySQL and run [`database/schema.sql`](./database/schema.sql) in MySQL Workbench.
2. Update your username/password in [`backend/src/main/resources/application-mysql.properties`](./backend/src/main/resources/application-mysql.properties) (or pass `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).
3. Start the backend with the `mysql` profile:
   ```bash
   cd backend
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   ```
   *(In Eclipse: Run Configurations → Arguments → VM arguments → `-Dspring.profiles.active=mysql`)*

### Run Frontend Separately (Optional)
If you want to run `frontend/` separately with VS Code Live Server (port `5500`), it still works automatically thanks to CORS in `AppConfig.java` and smart API detection in `frontend/js/api.js`.

### Run Playwright Tests (Optional)
With the app running on `http://localhost:8080`:
```bash
cd tests
npm install
npx playwright install chromium
npm test
```

---

## 3. Tech Stack

| Layer | Technology | Purpose |
| :--- | :--- | :--- |
| **Frontend** | HTML5, CSS3, JavaScript (ES6) | Clean dark dashboard, search, watchlist UI, price alerts UI, SVG 7-day charts |
| **Backend** | Java (8+), Spring Boot 2.7.18 | REST APIs using layered **Controller → Service → Repository** architecture |
| **External API** | CoinGecko Public REST API | Live crypto prices, market cap, 24h volume, and 7-day sparkline data |
| **Database** | H2 (zero-setup default) / MySQL | Stores **Watchlist** and **Price Alerts** via Spring Data JPA |
| **Testing** | Playwright | Simple Smoke, API, Negative, and UI End-to-End tests |
| **Cloud Hosting** | Docker + Render Blueprint | One-click live public HTTPS deployment |

---

## 4. Project Structure

```text
Cryptocurrency_Tracker/
├── run.bat / run.sh                  # One-click startup launchers
├── Dockerfile                        # Multi-stage cloud container build
├── render.yaml                       # One-click Render Blueprint config
├── backend/                          # Java + Spring Boot Backend (Maven)
│   ├── pom.xml                       # Dependencies (Web, Data JPA, H2, MySQL)
│   └── src/main/
│       ├── java/com/cryptotracker/
│       │   ├── CryptoTrackerApplication.java   # Main entry point
│       │   ├── config/AppConfig.java           # RestTemplate, CORS & static frontend serving
│       │   ├── controller/                     # REST endpoints (Crypto, Watchlist, Alert)
│       │   ├── service/                        # Business logic & CoinGecko API + cache
│       │   ├── repository/                     # Spring Data JPA repositories
│       │   ├── model/                          # DTOs & JPA Entities
│       │   └── exception/                      # Custom 404 exception + Global handler
│       └── resources/
│           ├── application.properties          # Zero-setup embedded H2 (DEFAULT)
│           ├── application-h2.properties       # In-memory H2 profile (used on Render)
│           └── application-mysql.properties    # Optional MySQL profile
├── frontend/                         # Separate Pure HTML / CSS / JS Frontend
│   ├── index.html
│   ├── css/style.css
│   └── js/ (api.js, ui.js, app.js)
├── database/
│   └── schema.sql                    # Optional MySQL schema script
└── tests/                            # Separate Playwright Test Suite
    ├── package.json
    ├── playwright.config.js
    └── crypto-tracker.spec.js
```

---

## 5. Architecture Flow

```mermaid
flowchart LR
    A["Frontend (HTML/CSS/JS)"] -->|"fetch() REST API"| B["Controller Layer"]
    B --> C["Service Layer"]
    C -->|"RestTemplate"| D["CoinGecko Public API"]
    C --> E["Repository Layer (JPA)"]
    E --> F["H2 (Default) / MySQL"]
```

Matches the college report flowchart:  
**Start → Choose Cryptocurrency → Currency Exists?**
- **Yes** → Returns Price, Market Cap, Volume, 24h High/Low, and 7-day trend chart.
- **No** → Throws `CoinNotFoundException` (HTTP `404`) → Frontend shows **"Currency Not Present"**.

---

## 6. Deploy Online (Public Live URL)

1. Push your repo to GitHub.
2. Go to https://render.com → **New +** → **Blueprint** → select `Cryptocurrency_Tracker`.
3. Render reads [`render.yaml`](./render.yaml) and builds [`Dockerfile`](./Dockerfile), giving you a live public HTTPS URL in ~2 minutes.

To switch Render to a cloud MySQL database (Aiven / TiDB / Railway): change `SPRING_PROFILES_ACTIVE` to `mysql` and set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`.

---

## 7. REST API Reference

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/crypto/health` | Health check (`{"status":"UP"}`) |
| `GET` | `/api/crypto/coins?currency=usd&limit=15` | Top coins (`usd` or `inr`) |
| `GET` | `/api/crypto/coins/{coinId}?currency=usd` | Single coin details (`404` if not found) |
| `GET` | `/api/crypto/search?query=btc&currency=usd` | Search by name, symbol, or ID |
| `GET` | `/api/watchlist` | Read all saved watchlist coins |
| `POST` | `/api/watchlist` | Add coin to watchlist |
| `PUT` | `/api/watchlist/{coinId}` | Update note on watchlist coin |
| `DELETE` | `/api/watchlist/{coinId}` | Remove coin from watchlist |
| `GET` | `/api/alerts` | Read all saved price alerts |
| `POST` | `/api/alerts` | Create a new price alert |
| `PATCH` | `/api/alerts/{id}/toggle` | Pause or resume an alert |
| `DELETE` | `/api/alerts/{id}` | Delete an alert |

---

## 8. Quick Viva / Interview Q&A

1. **Why did you separate `Controller`, `Service`, and `Repository`?**
   - **Controller** handles HTTP requests/responses only. **Service** holds business logic (CoinGecko API, caching, validation). **Repository** handles database CRUD via Spring Data JPA.
2. **How do you fetch live cryptocurrency data in Java?**
   - `CryptoService` uses Spring's `RestTemplate` to call CoinGecko's JSON API. Jackson maps JSON fields into `CryptoCoin` Java objects using `@JsonProperty`.
3. **What happens if CoinGecko API is down or rate-limited?**
   - `CryptoService` caches responses in a `ConcurrentHashMap` for 60 seconds and falls back to built-in demo data (`"source": "DEMO"`) so the app never crashes.
4. **How do you handle an invalid cryptocurrency search?**
   - `CryptoService` throws `CoinNotFoundException`, and `GlobalExceptionHandler` (`@RestControllerAdvice`) returns HTTP `404` with `"error": "Currency Not Present"`.
5. **Why does the app work without manually installing MySQL?**
   - By default it uses an embedded **H2 file database** via Spring Data JPA (zero setup, data persisted on disk), and seamlessly switches to **MySQL** with `--spring.profiles.active=mysql` without changing any Java code!
