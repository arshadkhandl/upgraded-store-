# GadgetGully (Android)

Native Android application for **GadgetGully**, rewritten from the original Node.js/SQLite storefront into **Kotlin + Jetpack Compose + Material Design 3 + Room**.

## Features Ported

- **Storefront Home**: Announcement bar, sticky search header, hero section with featured price-tag cards, dark GadgetGully Picks promo banner, 9-category shelf, "Popular right now" and "New in the store" product grids, trust strip, and policy footer.
- **Shop & Discovery**: Category filter chips, search, sorting (Featured, Newest, Price low-to-high, Price high-to-low), discount/featured badges, low-stock and out-of-stock states.
- **Product Details**: Image gallery switcher with emoji tile fallback, signature price-tag pricing with MRP and savings, bullet highlights, quantity stepper, Add to Cart & Buy Now, delivery/COD/return assurances, full description, related products, and sticky buy bar.
- **Cart & Checkout**: Persistent cart with free-shipping progress note, Indian mobile number & 6-digit pincode validation, all 36 Indian states/UTs selector, Cash on Delivery (with configurable fee), UPI payment (with optional prepaid discount), and atomic stock check/decrement on order placement.
- **Order Tracking & UPI Flow**: Order number (`GG-XXXXXX`) + mobile lookup, 4-step progress bar, UPI deep-link intent launcher (`upi://pay?...`), UTR/transaction reference submission with duplicate-UTR prevention, shipment tracking info, copy buttons, and WhatsApp help link.
- **Customer Accounts**: Registration, login/logout with PBKDF2-salted password hashing, profile view, and My Orders history.
- **Store Admin Panel**: First-run owner account setup (no hardcoded default password), Dashboard with 5 stat cards + 7-day order bar chart + best sellers + low stock, Orders management (filters, search, WhatsApp customer, copy supplier details, status/payment updates with cancelled-lock & stock restock, CSV share export), Products & Categories CRUD with live margin calculator, Store Settings, and Admin Password Change.
- **Policy Pages**: Shipping policy, Returns & refunds, Privacy policy, Terms of service, and Contact us with clickable email/phone/WhatsApp links.

## Catalog Seed

The app pre-populates its local **Room** database on first launch from `app/src/main/assets/catalog_seed.json`, containing the 9 categories, 60 products (with sanitized image URLs), and store settings from the original repository. Customer records, orders, and credentials are not bundled.

## Online Payments (TODO)

Razorpay online card/net-banking checkout requires a backend server configured with `RAZORPAY_KEY_ID` and `RAZORPAY_KEY_SECRET`. In standalone Android mode, **Cash on Delivery** and **UPI** (manual UTR verification) are enabled; integrate a backend endpoint to enable Razorpay Checkout.

## Build & Tech Stack

- **Kotlin** + **Jetpack Compose** (Material Design 3)
- **Navigation Compose** (type-safe `@Serializable` routes)
- **Room** (local SQLite persistence) + **KSP**
- **DataStore Preferences** (session & last delivery details)
- **Coil** (async image loading with emoji tile fallback)
- **Plus Jakarta Sans** bundled locally in `res/font/`
- **AGP 9.1.1**, **Gradle 9.3.1**, **JDK 21**, **minSdk 24**, **targetSdk/compileSdk 36**