# GreenDrop

GreenDrop is a simple full-stack web app that lets users upload an image of a recyclable bottle, simulates AI analysis to estimate size/material, awards reward points, and tracks wallets and a leaderboard.

- Backend: Java 17, Spring Boot 3, SQLite, JdbcTemplate
- Frontend: Static HTML/CSS/JS (served by Spring Boot)

## Features
- User registration/login using a lightweight session cookie
- Upload image for scan; mock AI logic estimates size/material based on filename and file size
- Points are awarded and added to the user's wallet
- View wallet balance and redeem points
- Leaderboard showing top users by points

## Run locally

### Prereqs
- Java 17+
- Maven 3.9+

### Start the server
```bash
./mvnw spring-boot:run
# or if wrapper is missing
mvn spring-boot:run
```
The server runs on http://localhost:8080 . Static frontend is served at `/`.

A SQLite database file `greendrop.db` is created in the working directory automatically.

### API Endpoints (JSON)
- POST `/api/auth/register` body: `{ "email": "a@b.com", "password": "secret" }`
- POST `/api/auth/login` body: `{ "email": "a@b.com", "password": "secret" }`
- POST `/api/auth/logout`
- GET `/api/wallet/balance`
- POST `/api/wallet/redeem` body: `{ "amount": 10 }`
- POST `/api/scan` multipart form field `file`
- GET `/api/leaderboard`

All authenticated endpoints require the session cookie set by login/register; the browser handles this automatically.

### Frontend
Go to `http://localhost:8080/`.
- Register or login
- Upload an image (e.g., name it `large_metal.png` to get large/metal classification)
- See points added; redeem points; view leaderboard

### Mock AI Rules
- Size: large if filename contains `large` or file size > 2MB; medium if contains `medium` or size > 512KB; otherwise small
- Material: `metal` if filename contains `metal` or file extension is `.png`; otherwise `plastic`
- Points: small=5, medium=10, large=20; +5 bonus for metal

### Notes
- This demo uses a simple cookie containing the user id. For production, use secure, signed session cookies or a proper session store, and HTTPS.
- Passwords are stored as BCrypt hashes (spring-security-crypto).
- No external AI service is used; logic is mocked.

### Build a jar
```bash
mvn -DskipTests package
java -jar target/greendrop-0.0.1-SNAPSHOT.jar
```
