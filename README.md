## GreenDrop

A minimal full‑stack app to scan recyclable items and reward users with points. Backend is Java Spring Boot with SQLite; frontend is vanilla HTML/CSS/JS.

### Features
- **Auth**: Register/login with email+password; returns a session token (Bearer)
- **Scan**: Upload bottle image; mock AI infers size/material from filename/size
- **Points**: Map size+material to points; add to wallet
- **Wallet**: View balance, redeem points
- **Leaderboard**: Top users by points

### Backend (Spring Boot)
- Location: `backend`
- Requirements: **JDK 21+** and **Maven**

Run (dev):
```bash
cd backend
mvn spring-boot:run
```

Or build a JAR:
```bash
cd backend
mvn -q -DskipTests package
java -jar target/greendrop-backend-0.1.0.jar
```

Config:
- Port: `8080` (change with `--server.port=8081`)
- DB: SQLite file `greendrop.db` created in working directory
- Upload limit: 10MB

REST API
- Auth
  - `POST /api/auth/register` JSON `{ email, password, displayName? }`
  - `POST /api/auth/login` JSON `{ email, password }`
  - Response: `{ token, user: { id, email, displayName, points } }`
- Scan
  - `POST /api/scan/upload` multipart `image=<file>`
  - Headers: `Authorization: Bearer <token>`
  - Response: `{ material, size, pointsAwarded, newBalance }`
- Wallet
  - `GET /api/wallet/me` -> `{ balance }`
  - `POST /api/wallet/redeem` JSON `{ points }` -> `{ redeemed, newBalance }`
- Leaderboard
  - `GET /api/leaderboard` -> `[ { id, displayName, email, points }, ... ]`

Mock AI and points mapping
- Material heuristics: filename contains `metal` or `.png` => `metal`, else `plastic`
- Size class: `<200KB` or filename contains `small` => small; `<1MB` or filename contains `medium` => medium; else large
- Points:
  - plastic: small=5, medium=10, large=15
  - metal: small=8, medium=16, large=25

Auth model
- Stateless Bearer token from `/api/auth/*` stored client‑side
- Send header `Authorization: Bearer <token>` for protected APIs

### Frontend (Vanilla JS)
- Location: `frontend`
- Single‑page HTML talking to backend at `http://localhost:8080/api`

Run (local static server):
```bash
cd frontend
python3 -m http.server 5500  # or any static server
# open http://localhost:5500 in browser
```

Tips
- If you host backend on a different host/port, update `API_BASE` in `frontend/app.js`
- To reset data, stop backend and delete `backend/greendrop.db`

### cURL quickstart
```bash
# Register
curl -s http://localhost:8080/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"email":"a@b.com","password":"pw","displayName":"Alex"}'

# Login
TOKEN=$(curl -s http://localhost:8080/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email":"a@b.com","password":"pw"}' | jq -r .token)

# Wallet
curl -s http://localhost:8080/api/wallet/me -H "Authorization: Bearer $TOKEN"

# Scan (upload an image)
curl -s -F image=@/path/to/small-plastic.jpg \
  -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/scan/upload

# Redeem
curl -s -X POST http://localhost:8080/api/wallet/redeem \
  -H 'Content-Type: application/json' \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"points":5}'

# Leaderboard
curl -s http://localhost:8080/api/leaderboard
```

### Notes
- This repository’s root may contain unrelated projects (e.g., Android). Build only the backend with Maven as shown above.
- SQLite DB is file‑based; no external DB setup required.
