# Crumb & Co. — Starter Business Website

A complete, production-quality starter website for **Crumb & Co.**, an artisan
bakery & café. Built with HTML/CSS/JavaScript on the frontend and Java Spring
Boot + MySQL on the backend.

## What is included

- **4 pages:** Home, Menu, About Us, Contact — clean URLs (`/`, `/menu`,
  `/about`, `/contact`), consistent branding, responsive mobile navigation.
- **Menu catalogue:** 15 products in 5 categories (Breads, Cakes, Pastries,
  Cookies, Beverages) served from the database, with working category
  filters, availability badges, prices in BDT, an empty state, and a
  product-specific WhatsApp enquiry button on every card.
- **WhatsApp integration:** floating WhatsApp button on every page, nav and
  section CTAs, and pre-filled product enquiry messages (URL-encoded
  Click-to-Chat links — no WhatsApp Business API needed).
- **Contact form:** full validation (client + server), loading state, field
  errors, and real submission — messages are saved to the database and the
  customer receives a reference number only after the save succeeds.
- **Google Maps:** responsive embedded map of the demo location (Banani,
  Dhaka) with zoom/navigation and an "Open Directions" link.
- **CrumbBot AI chatbot:** floating assistant on every page. Messages go to
  the backend (`POST /api/chat`), which calls an OpenAI-compatible LLM API
  with a controlled knowledge base built from the live menu and business
  config. Includes typing indicator, session history, error handling and a
  WhatsApp handoff.
- **SEO:** unique titles/descriptions, Open Graph + Twitter cards, canonical
  URLs, semantic heading hierarchy, descriptive alt text, `sitemap.xml`,
  `robots.txt`, and LocalBusiness (Bakery) structured data.

## Tech stack

| Layer | Technology |
|---|---|
| Frontend | HTML5, CSS3, JavaScript (no framework) |
| Backend | Java 21, Spring Boot 3.3 (Web, Data JPA, Validation) |
| Database | MySQL 8 (default) · H2 in-memory for the optional demo profile |
| Integrations | WhatsApp Click-to-Chat, Google Maps embed, OpenAI-compatible LLM API |

## Project structure

```
crumb-and-co/
├── pom.xml
├── db/
│   ├── schema.sql            # MySQL schema (also auto-created by JPA)
│   └── seed-products.sql     # Demo menu data (also auto-seeded)
├── src/main/java/com/crumbandco/
│   ├── CrumbCoApplication.java
│   ├── config/               # Business + LLM properties, data seeder
│   ├── controller/           # Pages, products, contact, chat, config APIs
│   ├── dto/                  # Request/response records with validation
│   ├── model/                # Product, ContactMessage, enums
│   ├── repository/           # Spring Data JPA repositories
│   └── service/              # Product, contact, chatbot, knowledge base
├── src/main/resources/
│   ├── application.yml       # MySQL + business + LLM configuration
│   ├── application-demo.yml  # H2 demo profile
│   └── static/               # 4 HTML pages, css/, js/, images/, SEO files
└── src/test/                 # API integration tests
```

## How to run

### Option A — Quick demo (no MySQL needed)

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=demo
```

Then open http://localhost:8080

### Option B — Full setup with MySQL (recommended for delivery)

1. Start MySQL (for example with XAMPP) — the app creates the
   `crumb_and_co` database and tables automatically, and seeds the demo
   menu on first start. (Manual SQL is available in `db/` if preferred.)
2. If your MySQL credentials are not `root` with an empty password, set them:

   ```bash
   export DB_USERNAME=your_user
   export DB_PASSWORD=your_password
   ```

3. Run:

   ```bash
   mvn spring-boot:run
   ```

4. Open http://localhost:8080

### Run the tests

```bash
mvn test
```

Tests cover the product catalogue, category filters (including the empty
state case), contact form validation + database save, the chatbot's honest
"not configured" error, site config, and the clean page URLs.

## Configuration — what to replace before going live

All business details live in **one place**:
`src/main/resources/application.yml` under `crumb:`. The frontend reads them
from `GET /api/config`, so editing that file updates the whole site.

| Setting | Demo value | Replace with |
|---|---|---|
| `crumb.whatsapp-number` | `8801700000000` (demo) | Real WhatsApp business number, digits only, with country code |
| `crumb.phone-display` | `+880 1700-000000` (demo) | Real phone number as shown to visitors |
| `crumb.email` | `hello@crumbandco.example` | Real business email |
| `crumb.address` / `crumb.map-query` | Banani, Dhaka (demo location) | Real address — the map and directions update automatically |
| `crumb.facebook-url` / `crumb.instagram-url` | Placeholder handles | Real social profiles |
| `crumb.base-url` | `https://crumbandco.example` | Real domain (also update canonical/OG URLs and `sitemap.xml`) |
| `crumb.hours`, `delivery-info`, `custom-cake-info` | Demo policies | Real hours and policies (CrumbBot uses these too) |

## Enabling CrumbBot (AI chatbot)

CrumbBot calls an OpenAI-compatible chat completions API from the backend.
The default provider is **Groq** with the `openai/gpt-oss-20b` model
(fast and low-cost, well suited to menu questions). The API key never
reaches the browser.

```bash
export LLM_API_KEY=your_groq_api_key_here
# Optional overrides:
export LLM_BASE_URL=https://api.groq.com/openai/v1   # default
export LLM_MODEL=openai/gpt-oss-20b                  # default
mvn spring-boot:run
```

Get a Groq API key from the Groq console (console.groq.com/keys).
Any other OpenAI-compatible provider also works by changing
`LLM_BASE_URL` and `LLM_MODEL`.

**Without an API key**, the chat endpoint returns a clear
`503 "CrumbBot is not connected yet…"` response and the widget offers a
WhatsApp handoff. It never pretends to answer. This is intentional: add the
key and the same widget becomes fully AI-powered with no code changes.

The chatbot is grounded: its knowledge base is generated from the live
product table plus the `crumb:` config (hours, location, contact, custom
cakes, delivery). The system prompt forbids inventing products, prices or
policies and routes quotes/orders to WhatsApp.

## API reference

| Endpoint | Method | Purpose |
|---|---|---|
| `/api/products?category=CAKES` | GET | Product list; `category` optional, `featured=true` for featured only. Unknown category returns `[]`. |
| `/api/contact` | POST | Saves a contact message. `201` + `{referenceId}` on success; `400` + `fieldErrors` on validation failure. |
| `/api/chat` | POST | `{message, history}` → `{reply}`. `503` when no LLM key is configured; `502` on provider failure. |
| `/api/config` | GET | Public business details used by the frontend. |

## Notes for the client

- Contact form submissions are stored in the `contact_messages` table with
  status `NEW`. To also receive them by email, add Spring Mail with your
  SMTP credentials and send a notification from `ContactService` after the
  database save.
- Menu items, prices and availability are managed in the `products` table;
  the website and CrumbBot pick up changes automatically.
- Testimonials on the home page are clearly labelled demo content — replace
  them with real customer reviews before launch.
