<div align="center">

# `[SOLASTA]` — Full-Stack Streetwear E-Commerce Platform

**High-concurrency Java 21 Virtual Thread backend + neo-brutalist full-stack storefront — built with zero external Java dependencies.**

[![Java 21 CI](https://github.com/prithivibalaji97-hue/E-COMMERCE-SOLASTA/actions/workflows/ci.yml/badge.svg)](https://github.com/prithivibalaji97-hue/E-COMMERCE-SOLASTA/actions/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-21%20Virtual%20Threads-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](Server.java)
[![Zero Dependencies](https://img.shields.io/badge/Java%20Deps-Zero%20External%20JARs-111111?style=for-the-badge)](#architecture)
[![Security](https://img.shields.io/badge/Auth-HMAC--SHA256%20JWT-D3401B?style=for-the-badge)](#security--authentication)
[![Frontend](https://img.shields.io/badge/Frontend-Tailwind%20CSS%20%2B%20SheetJS-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white)](public/index.html)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg?style=for-the-badge)](LICENSE)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Prithivi%20Balaji-0A66C2?style=for-the-badge&logo=linkedin&logoColor=white)](https://www.linkedin.com/in/prithivibalaji)

[Quick Start](#-quick-start-under-60-seconds) • [UI Showcase](#-ui--feature-showcase) • [Architecture](#-architecture) • [REST API Reference](#-rest-api-reference) • [Project Report](Project_Report/Complete_Project_Report.pdf)

</div>

---

## Why SOLASTA?

Most student and portfolio e-commerce projects rely on heavy frameworks to wire basic CRUD. **SOLASTA** implements a complete production-style commerce engine directly on **JDK 21** using `com.sun.net.httpserver.HttpServer`, `Executors.newVirtualThreadPerTaskExecutor()`, custom cryptographic utilities, a zero-dependency JSON parser/serializer (`SimpleJson`), and an AI-inspired **Vibe-to-Cart** bundle recommender — paired with a responsive, print-ready neo-brutalist storefront and Executive Admin Console.

---

## UI & Feature Showcase

<table>
  <tr>
    <td width="50%" align="center">
      <img src="screenshots/fig4_1_storefront_hero.png" alt="SOLASTA Hero Storefront" />
      <br/><strong>Neo-Brutalist Storefront & Live Drop Ticker</strong>
    </td>
    <td width="50%" align="center">
      <img src="screenshots/fig4_4_smart_bundle_result.png" alt="Vibe-to-Cart Smart Bundle Builder" />
      <br/><strong>"Vibe-to-Cart" Smart Bundle Recommendation Engine</strong>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="screenshots/fig4_5_product_catalog.png" alt="Product Catalog" />
      <br/><strong>Live Search, Category Filters, Wishlist & Stock Badges</strong>
    </td>
    <td width="50%" align="center">
      <img src="screenshots/fig4_13_admin_console.png" alt="Executive Admin Console" />
      <br/><strong>Executive Admin Console (KPIs, Orders, Analytics & Excel)</strong>
    </td>
  </tr>
</table>

<details>
<summary><strong>View More Screenshots (Cart, Product Detail, Auth Modals, Drawers & Printable Invoice)</strong></summary>
<br/>
<table>
  <tr>
    <td width="50%" align="center">
      <img src="screenshots/fig4_6_product_detail.png" alt="Product Detail Modal" />
      <br/><em>Product Inspection, Size Selector & Verified Reviews</em>
    </td>
    <td width="50%" align="center">
      <img src="screenshots/fig4_7_cart_drawer.png" alt="Shopping Cart Drawer" />
      <br/><em>Slide-Over Bag with Inline Sizing & URBAN15 Promo</em>
    </td>
  </tr>
  <tr>
    <td width="50%" align="center">
      <img src="screenshots/fig4_11_admin_add_drawer.png" alt="Admin Add Product Drawer" />
      <br/><em>Live Preview Admin Drop Publisher</em>
    </td>
    <td width="50%" align="center">
      <img src="screenshots/fig4_14_order_invoice.png" alt="Order Dispatch Receipt" />
      <br/><em>Printable Order Dispatch Manifest & PDF Receipt</em>
    </td>
  </tr>
</table>
</details>

---

## Key Features

### Consumer Storefront
- **Dynamic Product Catalog:** Real-time keyword search, category pills, multi-criteria sorting, wishlist persistence, and low-stock urgency badges (`<= 5 LEFT`).
- **"Vibe-to-Cart" Smart Bundle Engine:** Server-side NLP keyword + intent scoring (`POST /api/smart-bundle`) that finds the best 2-to-3 item outfit combo within a natural-language budget constraint (e.g., *"winter hoodie vibe under 2500"*).
- **Cart & Promo Engine:** Inline size switcher (`S / M / L / XL`), automatic 15% multi-item discount (`2+` items) or `URBAN15` promo code validation enforced server-side.
- **Verified Product Reviews:** Authenticated consumers can submit 1–5 star ratings and fit reviews per product (`/api/products/:id/reviews`).
- **My Orders & 4-Stage Tracking:** Logged-in consumers can view personal order history (`/api/my-orders`), track multi-stage dispatch timelines (`Pending -> Packed -> Shipped -> Delivered`), and print clean PDF invoices (`@media print`).

### Security & Authentication
- **HMAC-SHA256 JWT Tokens:** Stateless 7-day signed tokens verified with constant-time signature checks (`MessageDigest.isEqual`) via `JWT_SECRET`.
- **Salted SHA-256 Passwords:** Random 16-character per-user salt (`UUID`) combined with SHA-256 hashing.
- **Email Verification & Password Reset:** 6-digit verification codes and 15-minute expiring reset codes with full UI modal flows.
- **Role-Based Access Control (RBAC):** All `/api/admin/*` and catalog mutation routes enforce `role === "admin"` JWT verification (`401` / `403`).
- **Thread-Safe Persistence & Atomic Stock Checks:** `DB_LOCK` synchronization prevents race conditions across virtual threads and rejects insufficient-stock orders (`409 Conflict`).

### Executive Admin Console
- **Real-Time Orders Stream:** Search/filter orders, transition status across `Pending -> Packed -> Shipped -> Delivered -> Fulfilled`, and toggle **10s Live Sync** auto-polling.
- **Analytics & Low-Stock Alerts:** Payment-method revenue split, top-selling product rankings, and one-click restock alerts for items with `<= 5` units.
- **Inventory & Live Copy Customizer:** Add/edit/delete drops with real-time preview drawers and persist storefront announcement tickers and headlines (`settings.json`).
- **Multi-Sheet Excel (`.XLSX`) Sync:** Export all 5 collections (Products, Orders, Users, Subscribers, Contact Messages) into an Excel workbook and bulk-import products from spreadsheets via SheetJS.

---

## Architecture

```mermaid
flowchart LR
    U["Browser Storefront & Admin UI\n(index.html / Tailwind / SheetJS)"] -->|HTTPS/HTTP REST + JWT Bearer| S["Java 21 HttpServer\nVirtual Thread Executor"]
    S --> A["Auth & RBAC Layer\n(HMAC-SHA256 JWT + Salted SHA-256)"]
    S --> B["Smart Bundle NLP Engine\n& Order/Promo Validator"]
    A --> D[("Synchronized JSON Storage\n(seed-products, orders, users, reviews, settings)")]
    B --> D
```

> Detailed system diagrams and module breakdowns are also available in [Project_Report/Architecture_Diagram.png](Project_Report/Architecture_Diagram.png) and [Project_Report/Complete_Project_Report.pdf](Project_Report/Complete_Project_Report.pdf).

---

## Quick Start (Under 60 Seconds)

### Prerequisites
- **Java Development Kit (JDK) 21+** *(no Maven, Gradle, or external libraries required)*

### Run with System JDK 21+
```bash
git clone https://github.com/prithivibalaji97-hue/E-COMMERCE-SOLASTA.git
cd E-COMMERCE-SOLASTA
javac Server.java
java Server
```
*(Or execute directly as a single-file Java source program: `java Server.java`)*

### Run on Windows (Helper Scripts)
```powershell
.\run.ps1
# or:
run.bat
```

Then open **http://localhost:3000** in your browser.

---

## Demo Credentials & Configuration

| Role | Email | Password | Capabilities |
|---|---|---|---|
| **Root Admin** | `admin@solasta.io` | `SOLASTA_ADMIN_2026` | Full Admin Console, Catalog CRUD, Orders, Analytics, Excel Sync |
| **Demo Consumer** | `user@solasta.io` | `password123` | Shopping, Smart Bundles, Reviews, My Orders & Receipts |

> You can also register unlimited new consumer accounts directly in the UI, verify email codes, and test password resets.

For custom deployments, configure environment variables (see [`.env.example`](.env.example)):
```bash
PORT=3000
ADMIN_EMAIL=admin@solasta.io
ADMIN_PASSWORD=your-strong-admin-password
JWT_SECRET=your-long-random-hmac-secret
```

---

## REST API Reference

<details>
<summary><strong>Expand Complete Endpoint List (Public, Auth, Consumer & Admin)</strong></summary>

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `GET` | `/api/products`, `/api/products/:id` | Public | Fetch product catalog or single item |
| `POST` | `/api/smart-bundle` | Public | NLP vibe + budget streetwear bundle recommendation |
| `GET` | `/api/settings` | Public | Fetch live storefront ticker and hero headline |
| `GET` | `/api/reviews`, `/api/products/:id/reviews` | Public | Fetch product reviews |
| `POST` | `/api/products/:id/reviews` | User JWT | Post a 1–5 star product review |
| `POST` | `/api/orders` | Public / JWT | Create order with stock validation & discount check |
| `GET` | `/api/orders/track?q=<id\|email>` | Public | Track shipment by exact Order ID or email |
| `GET` | `/api/my-orders` | User JWT | Fetch authenticated consumer's order history |
| `POST` | `/api/auth/register`, `/api/auth/login`, `/api/auth/admin` | Public | Consumer registration/login and admin login |
| `POST` | `/api/auth/verify-email`, `/api/auth/resend-code` | Public | 6-digit email verification workflow |
| `POST` | `/api/auth/forgot-password`, `/api/auth/reset-password` | Public | Expiring 6-digit password reset workflow |
| `GET` | `/api/me` | Any JWT | Inspect current authenticated session |
| `POST` | `/api/contact`, `/api/subscribe` | Public | Submit contact inquiries & drop newsletter signups |
| `GET` | `/api/admin/data` | Admin JWT | Aggregated dashboard dataset |
| `POST/PUT/DELETE` | `/api/admin/products`, `/api/admin/products/:id` | Admin JWT | Catalog item CRUD |
| `POST` | `/api/admin/products/bulk` | Admin JWT | Bulk spreadsheet product import |
| `PATCH` | `/api/admin/orders/:id/status` | Admin JWT | Multi-stage fulfillment status update |
| `PATCH` | `/api/admin/messages/:id/status` | Admin JWT | Toggle contact inquiry resolution |
| `PUT` | `/api/admin/settings` | Admin JWT | Persist storefront ticker & headline |
| `POST` | `/api/admin/reset` | Admin JWT | Restore factory catalog and clear runtime data |

</details>

---

## Project Structure

```text
E-COMMERCE-SOLASTA/
├── .github/workflows/ci.yml   # GitHub Actions JDK 21 compile & smoke test CI
├── Server.java                # Java 21 virtual-thread HTTP server, REST API & crypto
├── public/index.html          # Served neo-brutalist storefront & Executive Admin Console
├── index.html                 # Root synced copy of storefront UI
├── seed-products.json         # Initial streetwear catalog
├── Project_Report/            # Complete project report (.docx, .pdf) & architecture diagram
├── screenshots/               # Application UI captures
├── run.ps1 / run.bat          # Windows startup scripts
├── server.js / package.json   # Legacy Node.js compatibility files
├── .env.example               # Environment configuration template
└── LICENSE                    # MIT License
```

---

## Author & Connect

**Prithivi Balaji** — Java & Full-Stack Developer  
- LinkedIn: [linkedin.com/in/prithivibalaji](https://www.linkedin.com/in/prithivibalaji)
- GitHub: [github.com/prithivibalaji97-hue](https://github.com/prithivibalaji97-hue)

---

## License

Licensed under the [MIT License](LICENSE).
