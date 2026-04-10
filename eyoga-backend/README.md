# eYoga Payment Backend — Setup Guide

## Prerequisites (already confirmed on your machine)
- Java 21 ✅
- Maven 3.9 ✅
- MySQL 9.6 ✅
- Node.js / npm (for frontend)

---

## Phase 1 — Database Setup

### Step 1 — Find your MySQL root password
Open MySQL Workbench → connect with root → that password is what you need.

### Step 2 — Run schema and seed
Open Command Prompt and run:

```
setup_db.bat YOUR_MYSQL_PASSWORD
```

This will:
- Create `eyoga_db` database
- Create all 6 tables (portals, plans, payment_transactions, mandates, subscriptions, callback_logs)
- Insert portal config and WEEKLY/MONTHLY plans

### Step 3 — Update application.yml
Open `src/main/resources/application.yml` and replace:
```yaml
password: YOUR_DB_PASSWORD
```
with your actual MySQL password.

---

## Phase 2 — Run the Backend

```
run.bat
```

Or manually:
```
mvn clean install -DskipTests
mvn spring-boot:run
```

Server starts at: http://localhost:8080

### Test it works:
Open browser → http://localhost:8080/api/payment/portal/1

Expected response:
```json
{
  "portalId": 1,
  "portalName": "eYoga",
  "pgName": "icici",
  "price": 79.00,
  "multiplePackType": { "WEEKLY": "79", "MONTHLY": "145" },
  "mandate": true
}
```

---

## Phase 3 — Run the Frontend

```
cd ott-app
npm install
npm run dev
```

Frontend starts at: http://localhost:5173

The `.env` file already points to `http://localhost:8080`.

---

## Phase 4 — ICICI Sandbox Credentials

Once you receive credentials from ICICI, update `application.yml`:
```yaml
eyoga:
  icici:
    merchant-id: YOUR_ACTUAL_MERCHANT_ID
    sub-merchant-id: YOUR_ACTUAL_SUB_MERCHANT_ID
    api-key: YOUR_ACTUAL_API_KEY
```

---

## Phase 5 — Expose for ICICI Callback (ngrok)

ICICI needs to POST to your callback URL during testing.

1. Download ngrok: https://ngrok.com/download
2. Run: `ngrok http 8080`
3. Copy the https URL e.g. `https://abc123.ngrok.io`
4. Update `application.yml`:
```yaml
eyoga:
  icici:
    callback-url: https://abc123.ngrok.io/api/payment/callback
```
5. Restart the backend

---

## Phase 6 — Production Deploy

1. Build backend JAR:
   ```
   mvn clean package -DskipTests
   ```
   JAR is at: `target/eyoga-payment-1.0.0.jar`

2. Deploy to server:
   ```
   java -jar eyoga-payment-1.0.0.jar
   ```

3. Build frontend:
   ```
   cd ott-app
   npm run build
   ```
   Deploy `dist/` folder to your web server.

4. Update `.env.production`:
   ```
   VITE_API_BASE_URL=https://ez.eyoga.live
   ```

---

## API Reference

| Method | URL | Purpose |
|--------|-----|---------|
| GET | `/api/payment/portal/{portalId}` | Portal config + plans |
| POST | `/api/payment/initiate` | Create UPI mandate |
| POST | `/api/payment/callback` | ICICI callback receiver |
| GET | `/api/payment/status/{merchantTranId}` | Poll payment status |
| POST | `/api/subscription/access` | Video unlock check |
| GET | `/api/subscription/{mobile}` | Active plan details |
