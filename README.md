# BIKERENT — Smart Motorcycle Rental & Tracking Platform

Self-drive smart motorcycle rental, geofenced live tracking, and driver pickup platform built with **Java 17+ / Spring Boot 3.4**, **Spring Data JPA**, **H2 / MySQL**, **HTML5/CSS3/ES6+**, and **Leaflet.js + OpenStreetMap**.

---

## 1. Foolproof Local Startup (No Global Maven Required)

### Option A: One-Click Script
- **Windows:** Double-click `start.bat` (or run `start.bat` in terminal; pass `start.bat --rebuild` to force a fresh build).
- **macOS / Linux:**
  ```bash
  chmod +x start.sh && ./start.sh
  ```

### Option B: Maven Wrapper or Packaged JAR
```powershell
# Build & test with included Maven Wrapper
.\mvnw.cmd clean package

# Run the standalone fat JAR
java -jar target\bikerent-1.0.0.jar
```

Open **http://localhost:8080** in your browser.
- Health probe: **http://localhost:8080/api/health**
- H2 Console: **http://localhost:8080/h2-console** (`jdbc:h2:file:./data/bikerentdb`, user `sa`, empty password)

---

## 2. Docker & Cloud Deployment

### Docker (Embedded H2 with persistent volume)
```bash
docker compose up --build -d
```

### Docker Compose with MySQL 8
Uncomment the `DB_*` variables in `docker-compose.yml` and run:
```bash
docker compose --profile mysql up --build -d
```

### Cloud PaaS (Render / Railway / Fly.io / Cloud Run)
The bundled `Dockerfile` and `application.properties` automatically bind to `${PORT:8080}` and expose `/api/health` for health checks. Set optional environment variables:
- `PORT` (auto-injected by PaaS)
- `BIKERENT_AUTH_SECRET` (recommended custom HMAC secret in production)
- `DB_URL`, `DB_DRIVER`, `DB_USER`, `DB_PASSWORD` (optional MySQL/external DB override)

---

## 3. Demo Credentials

| Role | Email | Password |
| :--- | :--- | :--- |
| **Customer** | `customer@bikerent.com` | `cust123` |
| **Customer 2** | `ananya@bikerent.com` | `cust123` |
| **Driver 1** | `driver1@bikerent.com` | `driver123` |
| **Driver 2** | `driver2@bikerent.com` | `driver123` |
| **Admin** | `admin@bikerent.com` | `admin123` |
