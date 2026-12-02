# SOLASTA — Full-Stack Streetwear E-Commerce Platform

High-concurrency **Java 21 (Virtual Threads)** full-stack streetwear e-commerce platform paired with a neo-brutalist frontend (`index.html` / `public/index.html`). Built with **zero external Java dependencies** using JDK 21's built-in `HttpServer`, `Executors.newVirtualThreadPerTaskExecutor()`, HMAC-SHA256 JWT authentication, and JSON file persistence.

---

## Features Implemented

### Storefront & Consumer Experience
- **Interactive Catalog & Live Filtering:** Category pills, real-time keyword search, price/stock/name sorting, and low-stock urgency badges (`<= 5 LEFT`).
- **"Vibe-to-Cart" Smart Bundle Builder:** Server-side NLP scoring engine (`/api/smart-bundle`) that builds budget-aware streetwear combos with automatic bundle savings.
- **Shopping Bag & Checkout:** Size switching inside cart (`S / M / L / XL`), promo code (`URBAN15` for 15% off or automatic 15% off on 2+ units), stock verification, and printable/PDF receipts.
- **Verified Product Reviews:** Logged-in consumers can post 1–5 star ratings and fit reviews directly inside the Product Detail Modal.
- **My Orders & Dispatch Timeline:** Authenticated consumers can view their personal order history, 4-stage fulfillment progress (`Pending -> Packed -> Shipped -> Delivered`), and re-open/print past invoices.

### Authentication & Security
- **HMAC-SHA256 JWT Authentication:** Stateless signed tokens (`7-day` expiry) verified on protected consumer and admin endpoints.
- **Salted SHA-256 Password Hashing:** Per-user random 16-char salts for secure credential storage.
- **Email Verification & Password Reset:** 6-digit verification and 15-minute reset code workflows (`/api/auth/verify-email`, `/api/auth/forgot-password`, `/api/auth/reset-password`).
- **Role-Based Access Control:** All `/api/admin/*` and product mutation endpoints enforce admin JWT clearance.

### Executive Admin Console
- **Live Order Stream & Multi-Stage Fulfillment:** Search/filter orders, update statuses across `Pending -> Packed -> Shipped -> Delivered -> Fulfilled`, and toggle 10-second auto-refresh polling.
- **Inventory & Storefront Customizer:** Add/edit/delete products with live preview drawers, persistent hero headline/announcement ticker settings, and factory reset.
- **Analytics & Low-Stock Alerts:** Revenue by payment method, top-selling products, and restock alerts (`<= 5` units).
- **Excel (.XLSX) Export & Bulk Import:** 5-sheet workbook export and spreadsheet product bulk import via SheetJS.

---

## Quick Start (Java 21+)

### Option 1: Using System Java 21+
```bash
javac Server.java
java Server
```
Or launch directly via single-file source execution:
```bash
java Server.java
```

### Option 2: Windows Helper Scripts (with local JDK)
```powershell
.\run.ps1
# or double-click / run:
run.bat
```

Open **http://localhost:3000** in your browser.

---

## Default Demo Credentials

| Role | Email | Password |
|---|---|---|
| **Root Admin** | `admin@solasta.io` | `SOLASTA_ADMIN_2026` |
| **Demo Consumer** | `user@solasta.io` | `password123` |

For production deployments, set `PORT`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`, and `JWT_SECRET` environment variables (see `.env.example`).

---

## Project Structure

- `Server.java` — Java 21 virtual-thread HTTP server, REST API, JWT/crypto, bundle engine, and thread-safe JSON persistence
- `public/index.html` & `index.html` — Neo-brutalist storefront, customer portals, and Executive Admin Console
- `seed-products.json` — Initial streetwear product catalog
- `run.ps1` / `run.bat` — Windows startup launchers
- `package.json` / `server.js` — Node.js compatibility scripts & legacy server
- `Project_Report/` & `screenshots/` — Academic project report (`.docx`, `.pdf`), architecture diagram, and UI captures
