<<<<<<< HEAD
# ShieldAuth — Simple 2FA Login System

![Java](https://img.shields.io/badge/Java-JDK%2011%2B-000000?style=flat&logo=openjdk&logoColor=white)
![Frontend](https://img.shields.io/badge/Frontend-HTML%20%7C%20CSS%20%7C%20JS-333333?style=flat)
![Auth](https://img.shields.io/badge/Security-SHA--256%20%2B%20TOTP%202FA-111111?style=flat)
![Dependencies](https://img.shields.io/badge/Dependencies-Zero-555555?style=flat)

**ShieldAuth** is a lightweight, beginner-friendly Two-Factor Authentication (2FA) web application built using pure Core Java (`com.sun.net.httpserver.HttpServer`) and a monochrome HTML/CSS/JS frontend. It generates real Base32 secret keys compatible with **Google Authenticator** (RFC 6238 TOTP) without requiring Maven, Spring Boot, or external libraries.

---

## Features

- **Real Google Authenticator 2FA (TOTP):** Generates 16-character Base32 keys and validates 6-digit codes using `HmacSHA1` with a 30-second time step and clock-drift tolerance (±30s).
- **Salted SHA-256 Password Hashing:** Passwords are never stored in plain text; credentials are hashed using `MessageDigest("SHA-256")` combined with the user's email.
- **Zero External Dependencies:** Runs directly on standard JDK using Java's built-in `HttpServer` and flat-file storage (`users.txt`).
- **Minimal Monochrome UI:** Clean black-and-white interface with inline SVG icons, one-click key copy, live 30-second TOTP countdown timer, and an authenticated user dashboard.
- **User Directory:** View registered accounts and their 2FA status from the Users tab.

---

## Screenshots

| Login | Register & 2FA Setup | Registered Users |
| :---: | :---: | :---: |
| ![Login Screen](screenshots/login.png) | ![Register Screen](screenshots/register.png) | ![Users Screen](screenshots/users.png) |

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend Server** | Core Java (`com.sun.net.httpserver.HttpServer`) |
| **Cryptography** | `java.security.MessageDigest` (SHA-256), `javax.crypto.Mac` (HmacSHA1), `SecureRandom` |
| **Frontend** | HTML5, CSS3, Vanilla JavaScript, Inline SVG |
| **Storage** | Local Flat-File (`users.txt`) |

---

## Project Structure

```text
Login2FA/
├── Main.java          # Built-in HTTP server, API routes, SHA-256 hashing & file storage
├── TwoFA.java         # Base32 key generator, Base32 decoder & TOTP code verifier
├── web/
│   ├── index.html     # Monochrome UI layout with SVG icons
│   ├── style.css      # Minimal black-and-white styling
│   └── script.js      # Fetch API calls, tab switching & live 30s countdown
└── screenshots/       # Application UI screenshots
```

---

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/` | Serves the frontend (`index.html`, `style.css`, `script.js`) |
| `GET` | `/api/key` | Generates and returns a new 16-character Base32 2FA secret key |
| `POST` | `/api/register` | Validates email/password, verifies initial 2FA code, and saves user |
| `POST` | `/api/login` | Verifies email, SHA-256 password hash, and current 6-digit TOTP code |
| `GET` | `/api/users` | Returns the list of registered email addresses |

---

## Getting Started

### Prerequisites
- **Java Development Kit (JDK) 11 or higher**
- **Google Authenticator** (or any TOTP app like Authy / Microsoft Authenticator) on your phone

### Run Locally

1. **Clone the repository**
   ```bash
   git clone [https://github.com/Mahadevaprasad-M/ShieldAuth-2FA.git](https://github.com/Mahadevaprasad-M/ShieldAuth-2FA.git)
   cd ShieldAuth-2FA
   ```

2. **Compile the Java files**
   ```bash
   javac Main.java TwoFA.java
   ```

3. **Start the server**
   ```bash
   java Main
   ```

4. **Open in browser**
   ```text
   http://localhost:8080
   ```

---

## How to Test 2FA

1. Open the **Register** tab and enter an email and password (minimum 6 characters).
2. Click the **Copy** icon next to the generated 16-character secret key.
3. Open **Google Authenticator** on your phone → tap **`+`** → **Enter a setup key**.
4. Enter any account name, paste the secret key, keep type as **Time-based**, and tap **Add**.
5. Enter the 6-digit code shown in the app into ShieldAuth and click **Register**.
6. Switch to the **Login** tab and sign in using your email, password, and live 6-digit code.

---

## How It Works Under the Hood

1. **Registration:** `TwoFA.newKey()` builds a 16-character Base32 string using `SecureRandom`. When submitted, `TwoFA.verify()` checks the user's 6-digit code against the previous, current, and next 30-second windows (`System.currentTimeMillis() / 30000`). If valid, `Main.java` hashes `email + pass` with SHA-256 and appends `email|hash|key` to `users.txt`.
2. **Login:** `Main.java` looks up the email in `users.txt`, compares the recomputed SHA-256 hash, and verifies the live 6-digit TOTP code before returning `OK` to unlock the dashboard.

---

## Future Improvements

- Add QR code generation (`otpauth://totp/...`) for instant scanning
- Replace `users.txt` with SQLite or MySQL database storage
- Add session tokens and HTTPS/TLS support
- Add login rate-limiting to prevent brute-force attempts

---

## License

This project is open source and available under the [MIT License](LICENSE).

## Author

**Mahadevaprasad M**  
GitHub: [@Mahadevaprasad-M](https://github.com/Mahadevaprasad-M)
=======
# ShieldAuth-2FA
A lightweight, zero-dependency Java &amp; Vanilla Web login system featuring SHA-256 password hashing and real Google Authenticator (TOTP) 2FA.
>>>>>>> 9faa4d7088278149dfc5d79199cbf5b7bd1c1c71
