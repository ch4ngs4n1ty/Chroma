---
geometry: margin=1in
---
# PROJECT Chroma U-Fund Design Documentation

## Team Information
* Team name: Team 9 - Chroma
* Team members
  * Ethan Chang
  * Kai Fan
  * Quang Huynh
  * Olivier Couthaud

## Executive Summary

Chroma U-Fund is a charitable crowdfunding web application that channels public donations to fund **internet and cellular access** for people who cannot afford it, particularly **college students living off-campus** and the **unhoused**. The platform lets donors sponsor concrete *Needs* (e.g., “Wi-Fi router”, “Monthly service”), or subscribe to recurring donations that continuously support connectivity.

Donors browse Needs, add items to a shopping cart, and check out. Managers (admins) curate Needs, track progress against required quantities, and reconcile inventory as donations arrive. The system is built as an Angular SPA backed by a Spring Boot REST API with file-based persistence for course scope.

**10% Enhancement:** We bundle items and plans into “**Bundles**” that combine one or more **Needs** with an optional **Subscription** (e.g., “Connectivity Starter Pack: Router + First Month of Service”). This improves donor experience and accelerates funding of multi-part interventions.

### Purpose

This document captures the design decisions, architecture, domain model, and key interfaces for the Chroma U‑Fund web application. It is intended to guide implementation, testing, and evaluation of the MVP (donor checkout, Needs management, carts) and the 10% enhancement (Bundles). Audience: team members, instructors, and future maintainers.

### Glossary and Acronyms

| Term | Definition |
|------|------------|
| SPA  | Single Page |
| Need | A tangible or service requirement to fulfill the mission (e.g., router, monthly data plan). Tracks `currentQuantity` vs `requiredQuantity`. |
| Subscription | A recurring donation commitment (e.g., \$25/month). |
| Bundle | A curated package of one or more Needs and/or a Subscription sold as a single “add to cart”. *(10% enhancement)* |
| Cart | Donor’s temporary selection of Needs/Bundles prior to checkout. |
| Manager / Admin | Role that can add, edit, and remove Needs and approve content. |
| Helper / User | Authenticated donor who can browse, search, and donate. |


## Requirements

This section lists the high-level functional and non-functional requirements for the Chroma U‑Fund application.

Functional Requirements
- FR1 — Authentication & Roles: Support Sign-up/Login; roles: Donor (helper) and Manager (admin) with role-based access controls.
- FR2 — Catalog Browsing: Donors can browse, search, filter, and view Need details (name, description, image, cost, progress).
- FR3 — Cart & Bundles: Donors can add/remove Needs and Bundles to a persistent per-user cart, adjust quantities, and see bundle compositions.
- FR4 — Checkout: One-time checkout flow (mock payment) and support for subscription items; checkout updates inventory and generates a receipt.
- FR5 — Manager CRUD: Managers can create, update, delete Needs and Bundles, and reconcile incoming donations (adjust currentQuantity).
- FR6 — Inventory & Progress: Track requiredQuantity vs currentQuantity and expose progress indicators on Needs and Bundles.
- FR7 — API & Persistence: Expose REST endpoints for all features; use file-based persistence for project scope.
- FR8 — Reporting: Simple manager dashboard listing active Needs, funding progress, and recent donations.

Non‑Functional Requirements
- NFR1 — Usability: Angular SPA with responsive layouts for desktop and mobile.
- NFR2 — Reliability & Validation: Server-side and client-side validation, clear error handling, and basic role enforcement.
- NFR3 — Testability: Unit tests for core business logic and controllers; aim for ~70% coverage for critical modules.
- NFR4 — Local Development: Run frontend on localhost:4200 and backend on localhost:8080 with simple startup scripts.
- NFR5 — Security (baseline): No sensitive data storage; mock payment flow; follow secure coding basics (avoid log leakage, validate input).


### Definition of MVP
A donor-focused, working subset of Chroma U‑Fund that delivers end‑to‑end donation flow and basic catalog management.

Scope (MVP)
- Authentication & roles: sign-up/login for Donors (helpers) and Managers (admins) with basic role enforcement.
- Needs catalog: Managers can create/update/delete Needs; Donors can browse, search and filter Needs and view Need details (name, description, image, cost, required/current quantities, progress).
- Shopping cart: persistent per‑user cart where Donors can add/remove Needs and adjust quantities.
- Checkout: one‑time mock payment flow that updates Need inventory (currentQuantity), produces a simple receipt, and clears the purchased items from the cart.
- Inventory & progress: require tracking of requiredQuantity vs currentQuantity and surface progress indicators for Needs.
- Simple persistence & API: REST endpoints to support the above and file‑based persistence for local development.

Acceptance criteria
- An authenticated Donor can add Needs to their cart, complete checkout (mock), and see inventory updated and a receipt returned.
- An authenticated Manager can perform CRUD on Needs and view funding progress.
- Cart state persists per user across sessions (file persistence) and quantity adjustments are respected at checkout.
- All REST endpoints have basic validation and role checks.

Out of scope for MVP (handled as enhancements or later sprints)
- Bundles and advanced subscription billing (Bundles are a 10% enhancement).
- Real payment gateway integration.
- Advanced reporting/dashboard beyond a simple manager list of active Needs and recent donations.
- Multi‑tenant or production‑grade persistence.

Minimal non‑functional goals
- Frontend runs on localhost:4200, backend on localhost:8080.
- Basic unit tests for core business logic; server‑side and client‑side validation for critical flows.
- Clear error handling and role enforcement for protected operations.
- Lightweight documentation of REST API endpoints used by the SPA.


### MVP Features
#### Top-level Stories (Sprint 4)

- Story: Bundles
  - Managers can create, read, update, and delete Bundles that group one or more Needs and optionally include a Subscription.
  - Frontend: `manage/bundles` (list/create) and `manage/bundles/:id` (edit); BundlesService wired to `/bundles`.
  - Donors can view bundle details (composition, cost, progress) and add a Bundle as a single item to their cart.
  - Checkout treats Bundles atomically for the donor UX but updates underlying Need inventory when purchased.
  - Acceptance criteria: manager CRUD for Bundles works, donors can add bundles to cart and complete mock checkout, bundle composition is shown correctly in UI and persisted.

- Story: Subscription (user story)
  - Support Subscription items (recurring donations) as standalone items and as optional parts of Bundles.
  - Donors can add a Subscription to their cart, subscribe via the mock checkout flow, and see a subscription record/receipt.
  - Backend exposes Subscription model and REST endpoints to create/list subscriptions (mocked recurring behavior; no real payment gateway).
  - Acceptance criteria: donor can add/checkout subscriptions, subscriptions are recorded and visible in user account, subscriptions included correctly when part of a Bundle.

(Note: Sprint 4 contains only the above user stories — no top-level epics were defined.)

### Enhancements

- Added manager-only Bundles feature in UI:
  - New routes `manage/bundles` (list/create) and `manage/bundles/:id` (edit)
  - Admins can curate bundles by grouping multiple Needs for easier donor support
  - Frontend BundlesService prepared for REST API at `http://localhost:8080/bundles`


## Application Domain

This section describes the application domain.

![Domain Model](domain_model.png)


## Architecture and Design

This section describes the application architecture.

### Summary

The following Tiers/Layers model shows a high-level view of the webapp's architecture. 
![The Tiers & Layers of the Architecture](high_level_class_diagram.png)

The web application, is built using the Model–View–ViewModel (MVVM) architecture pattern. 

The Model stores the application data objects including any functionality to provide persistance. 

The View is the client-side SPA built with Angular utilizing HTML, CSS and TypeScript. The ViewModel provides RESTful APIs to the client (View) as well as any logic required to manipulate the data objects from the Model.

Both the ViewModel and Model are built using Java and Spring Framework. Details of the components within these tiers are supplied below.


### Overview of User Interface

This section describes the web interface and flow; this is how the user views and interacts with the web application.

The primary page in the application is the **Needs & Bundles catalog**, which donors see immediately after logging in. A fixed top navigation bar exposes global actions (browse catalog, open cart, view profile, manager dashboard) while the central content area shows a grid of Need and Bundle cards. Each card highlights impact (title, description, progress bar, cost) and provides quick actions to view details or add the item to the cart. A footer summarizes the mission and offers secondary links such as “How it works” and “Contact.”

Below is a low‑fidelity sketch of the catalog layout from the donor’s perspective:
![Overview of User Interface](overview_of_user_interface.png)

### Navigation and Page Flow

From the user’s perspective, the application behaves as a single‑page experience driven by the Angular router:

- **Entry / Authentication:** Unauthenticated visitors land on a lightweight marketing/home view with a prominent “Browse Needs” and “Sign in / Sign up” actions. After successful login, the router redirects to the Needs catalog at `/needs`.
- **Catalog Browsing:** On `/needs`, donors scroll through Need and Bundle cards, apply filters (e.g., category, urgency), and search by keyword. Clicking a card opens the **Need Detail** or **Bundle Detail** page (e.g., `/needs/:id`, `/bundles/:id`) showing richer descriptions, progress, and impact stories.
- **Cart Interaction:** The cart icon in the top navigation shows the current item count and opens the **Cart** view (`/cart`) when clicked. The cart lists each selected Need/Bundle with quantity controls, subtotals, and a running total. Donors can adjust quantities or remove items and see the totals update in real time.
- **Checkout Flow:** From the cart, donors proceed to a **Checkout** page that confirms items, summarizes impact, and collects minimal mock payment details. Submitting the form triggers a checkout request, shows a **Confirmation** screen with a receipt, and then clears the cart while updating need progress indicators.
- **Manager Experience:** Users with the Manager role see an additional **Dashboard** link in the navigation. This leads to admin views for managing Needs and Bundles (e.g., `/admin/needs`, `/admin/bundles`), including create/edit forms and a simple reporting dashboard showing inventory, funding progress, and recent donations.

Overall, the UI keeps donors in a smooth, linear flow: discover Needs → inspect details → add to cart → review cart → checkout → see confirmation, while managers follow a parallel flow focused on configuring and monitoring the catalog.

### View Tier

The **View Tier** is implemented as an Angular Single Page Application. It consists of components, templates, and routing configuration that render the UI described above and orchestrate user interactions without exposing business rules directly to the browser.

At the top level, `AppComponent` hosts the application shell: a persistent navigation bar, a router outlet for page content, and a footer. The navigation bar component (`NavbarComponent`) shows the Chroma logo, primary links (Needs, Bundles, Dashboard), and the cart summary indicator; it subscribes to a cart service to display the current item count. The router maps URL fragments to page‑level components such as `NeedsListComponent`, `BundleListComponent`, `NeedDetailComponent`, `BundleDetailComponent`, `CartComponent`, `CheckoutComponent`, and `AdminDashboardComponent`.

Page‑level components compose smaller presentational components. For example, `NeedsListComponent` renders a `FilterBarComponent` (for search, filter, and sort controls) above a grid of `NeedCardComponent` and `BundleCardComponent` instances. Each card displays an image, title, brief description, cost, and a progress bar; user actions on the card (e.g., “View”, “Add to cart”) raise events that the parent component handles by delegating to Angular services in the ViewModel tier.

The **Cart** and **Checkout** views are optimized for clarity and feedback. `CartComponent` presents a list of line items with quantity steppers and immediate updates to subtotals and totals. When the user clicks “Checkout,” the component navigates to `CheckoutComponent`, which shows a summary of the donation, a mock payment form, and impact messaging. Upon successful checkout, the confirmation view thanks the donor and offers navigation back to the catalog.

Manager‑facing views reuse many of the same visual building blocks but surface additional controls. For example, `AdminNeedsTableComponent` shows Needs in a tabular layout with actions to create, edit, or archive items; `NeedFormComponent` and `BundleFormComponent` encapsulate the forms used to manage catalog entries. These components are kept visually consistent with donor views but add validation messages and role‑specific controls.

#### Sequence Diagram 1 – Add Need to Cart

The following sequence diagram shows how a donor adds a Need to their cart, spanning the View, ViewModel, and Model tiers and including the HTTP request:

![Add Need To Cart](add_need_to_cart.png)

From the donor’s perspective, this interaction is nearly instantaneous. They click “Add to cart,” see the cart badge increment in the navbar, and receive visual confirmation that their action succeeded, while the actual persistence and domain logic remains on the server.

#### Sequence Diagram 2 – Checkout and Inventory Update

The next sequence diagram illustrates the checkout flow, where a donor submits their cart and the system updates Need inventory:
![Checkout and Inventory Update](checkout_and_inventory_update.png)

In the UI, the donor simply sees the checkout spinner, then a confirmation screen with a receipt and updated impact indicators; behind the scenes, the ViewModel and Model tiers ensure that inventory is updated consistently and the cart is cleared.

### ViewModel Tier
**Controllers**
- `NeedController` — CRUD, search (GET `/needs`, GET `/needs/{name}`, GET `/needs?name=q`, POST, PUT, DELETE).
- `UserController` — CRUD + `/users/{id}/cart` endpoints (get, set, add/remove item, checkout).
- `ShoppingCartController` — alternative cart endpoints by username (used during refactors).
- *(Enhancement)* `BundleController` — list bundles, get bundle, add/remove.

The **ViewModel Tier** mediates between the Angular View components and the domain Model. In the backend, this tier is realized primarily by Spring `@RestController` classes (`NeedController`, `UserController`, `ShoppingCartController`, `BundleController`) and their corresponding service classes. On the frontend, Angular services (e.g., `NeedApiService`, `BundleApiService`, `CartService`, `AuthService`) encapsulate HTTP calls and expose observables/signals to components.

`NeedController` exposes CRUD and search endpoints for Needs. It delegates to `NeedService`, which in turn talks to a repository or DAO responsible for persistence. `BundleController` behaves similarly for Bundles, orchestrating the retrieval of Bundles and their composition from Needs and optional Subscriptions. These controllers focus on request validation, HTTP concerns (status codes, parameter binding), and mapping between DTOs and domain objects—leaving business rules to services and models.

`UserController` and `ShoppingCartController` are responsible for cart‑related operations. `UserController` owns the “cart for a specific user” endpoints (`/users/{id}/cart`), including checkout, while `ShoppingCartController` offers alternative cart operations keyed by username and is used during refactors or migrations. Both controllers delegate to `ShoppingCartService` for operations such as `addItem`, `incrementItem`, `removeItem`, and `checkout`, and to `UserService` for user lookups and authorization checks.

On the client side, Angular services mirror this structure. For example, `NeedApiService` wraps calls to `/needs`, converts raw JSON into TypeScript models, and exposes methods such as `getAllNeeds()`, `searchNeeds(query)`, and `getNeedById(id)`. `CartService` hides the details of the cart API and maintains the cart summary in client‑side state so that multiple components (navbar, cart view, checkout) can reactively display consistent information.

The following UML class diagram summarizes the main elements and relationships in the ViewModel tier (backend side):
![Viewmodel Tier](viewmodeltier.png)


This tier ensures that controllers remain thin and focused on HTTP concerns, while services handle orchestration and communicate with repositories/DAOs and the Model tier.

### Model Tier
**Models**
- `User` (has `ShoppingCart`)
- `ShoppingCart` (list of `Need` items; add/remove/increment/decrement)
- `Need`
- *(Enhancement)* `Bundle`, `BundleLineItem`, `Subscription`

The **Model Tier** captures the core domain concepts of Chroma U‑Fund and enforces the invariants of the donation and inventory system. These classes are persisted by repositories but are designed independently of any particular storage technology.

`Need` represents a tangible item or service that donors can fund. It tracks identifying information (id, name), descriptive metadata (description, category, image URL), cost, and inventory fields such as `requiredQuantity` and `currentQuantity`. Business methods such as `incrementCurrentQuantity(amount)` and `isFullyFunded()` centralize the rules for how inventory changes and when a Need is considered complete.

`User` represents an authenticated participant in the system (donor or manager). Each User is associated with exactly one `ShoppingCart`, which holds their current donation selections. The `ShoppingCart` aggregates a collection of Need line items and provides methods such as `addItem(need, qty)`, `incrementItem(need)`, `decrementItem(need)`, `removeItem(need)`, and `clear()`. `ShoppingCart` is also responsible for computing derived values like total cost, total monthly subscription commitment, and an itemized breakdown used in checkout receipts.

The enhancement introduces `Bundle`, `BundleLineItem`, and `Subscription` to allow curated packages and recurring donations. A `Bundle` has a name, description, optional image, and a collection of `BundleLineItem` objects that reference Needs and/or a `Subscription`. A `BundleLineItem` includes a reference to the underlying Need (if applicable) and the quantity for that Need within the bundle. `Subscription` models recurring donations and includes fields such as `monthlyAmount`, `frequency`, and `durationMonths`.

The following UML class diagram shows the relationships among the primary Model classes:
![Model Tier](modeltier.png)

By concentrating cart manipulation and inventory rules in these Model classes, the application ensures that both REST controllers and Angular views rely on a consistent source of truth for business behavior.

## OO Design Principles
- **Single Responsibility (SRP):** Controllers only orchestrate HTTP; DAOs handle I/O; Angular services handle HTTP; components render UI.  
- **Open/Closed (OCP):** The Bundle enhancement adds controllers/DAOs without changing core cart computation; Need and User remain stable.  
- **Separation of Concerns:** View vs. ViewModel vs. Model; UI state (signals) distinct from transport (services).  
- **Encapsulation:** Domain methods (`addItem`, `incrementItem`) keep cart mutation logic centralized.

Across all tiers, the design applies these OO principles in a consistent way:

- **Single Responsibility (SRP):** Angular components focus solely on presenting data and handling user interactions; they delegate data fetching and mutations to Angular services. Backend controllers focus on HTTP‑level concerns and delegate all business rules to services and Model classes. Repository/DAO classes are responsible only for persistence logic for a specific aggregate (e.g., `NeedRepository`, `UserRepository`, `BundleRepository`).
- **Open/Closed (OCP):** The 10% enhancement (Bundles and Subscriptions) extends the system primarily by adding `Bundle`, `BundleLineItem`, and `Subscription` models plus `BundleController`/`BundleService` and related views. Existing `Need`, `ShoppingCart`, and `User` behavior remains largely unchanged, demonstrating that core abstractions were stable and could be extended without modification.
- **Separation of Concerns:** The View tier handles layout and interaction; the ViewModel tier (controllers and services on both client and server) translates between HTTP/JSON and domain objects; the Model tier encapsulates domain rules such as inventory updates and checkout consistency. This separation is visible in the sequence diagrams: UI components never manipulate domain objects directly and are unaware of persistence details.
- **Encapsulation:** Cart and inventory mutation logic is encapsulated within `ShoppingCart` and `Need` methods rather than being duplicated across controllers or views. Likewise, `Bundle` and `Subscription` hide the details of how total donation amounts and recurring commitments are computed. Callers rely on well‑named methods (`addItem`, `incrementCurrentQuantity`, `getTotalAmount`) instead of reaching into fields, which reduces coupling and makes it easier to evolve the implementation over time.

## Static Code Analysis/Future Design Improvements

SonarQube analysis identified 175 issues in the Java backend and 134 issues in the TypeScript frontend. Below are four key areas that represent different categories of code quality concerns:

### 1. High Cognitive Complexity in ShoppingCart Model (Java)
**Location:** `ShoppingCart.java:28` (addItem method)
**Rule:** java:S3776
**Severity:** Major

**Issue:**
The `addItem()` method has a cognitive complexity of 18, exceeding the recommended threshold of 15. The method contains nested conditionals for merging item quantities and syncing properties when an item with the same name already exists in the cart.

```java
public void addItem(Need item){
    if (item == null || item.getName() == null) return;
    int addQty = item.getCurrentQuantity();
    if (addQty <= 0) addQty = 1;

    for (Need cartItem : shoppingCart) {
        if (cartItem.getName().equals(item.getName())) {
            cartItem.setCurrentQuantity(Math.max(0, cartItem.getCurrentQuantity()) + addQty);
            if (cartItem.getCost() == 0 && item.getCost() != 0) {
                cartItem.setCost(item.getCost());
            }
            if (cartItem.getType() == null && item.getType() != null) {
                cartItem.setType(item.getType());
            }
            // ... more nested conditions
        }
    }
}
```

**Analysis:**
Multiple levels of nesting make the method difficult to understand and test. The method handles validation, searching, quantity merging, and property syncing all in one place, violating the Single Responsibility Principle.

**Recommendations:**
- Extract property synchronization logic into a separate `syncMissingProperties()` helper method
- Extract the merge logic into a `mergeItemQuantities()` method
- Consider using early returns to reduce nesting depth
- This would improve testability and maintainability while reducing cognitive load

**SonarQube Screenshot:**

![SonarQube Issue 1: High Cognitive Complexity](images/sonarqube-issue1-cognitive-complexity.png)

### 2. Inefficient Logging in Controllers (Java)
**Location:** Multiple controllers (ShoppingCartController, NeedController, BundleController)
**Rule:** java:S2629
**Severity:** Minor (Performance Impact)

**Issue:**
String concatenation occurs before the logging framework checks if the log level is enabled. Example from `ShoppingCartController.java:48`:

```java
LOG.info(String.format("GET /cart/%s", usernameString));
```

**Analysis:**
The `String.format()` method executes even when INFO logging is disabled, creating unnecessary String objects and impacting performance. This pattern appears ~20+ times across controllers.

**Recommendations:**
- Use parameterized logging: `LOG.log(Level.INFO, "GET /cart/{0}", usernameString);`
- This defers string formatting until the log level check passes
- Alternatively, migrate to SLF4J for cleaner syntax: `LOG.info("GET /cart/{}", usernameString);`

**SonarQube Screenshot:**

![SonarQube Issue 2: Inefficient Logging](images/sonarqube-issue2-logging.png)

### 3. Missing OnInit Interface Implementation (TypeScript)
**Location:** `checkout.component.ts:80`, `login.component.ts:30`, `needs-detail.component.ts:62`
**Rule:** typescript:S7655
**Severity:** Blocker

**Issue:**
Components define `ngOnInit()` lifecycle methods but don't implement the `OnInit` interface, violating Angular style guide recommendations.

```typescript
export class CheckoutComponent {
  // ... fields

  ngOnInit(): void {  // Missing 'implements OnInit' on class
    this.loadCart();
    this.loadBundles();
  }
}
```

**Analysis:**
While the code functions correctly, not implementing the interface reduces type safety and makes the code less self-documenting. TypeScript cannot verify the lifecycle method signature matches the interface contract.

**Recommendations:**
```typescript
export class CheckoutComponent implements OnInit {
  ngOnInit(): void {
    this.loadCart();
    this.loadBundles();
  }
}
```
Benefits: Improved type safety, better IDE support, adherence to Angular best practices.

**SonarQube Screenshot:**

![SonarQube Issue 3: Missing OnInit Interface](images/sonarqube-issue3-oninit.png)

### 4. Dependency Injection Fields Not Marked Readonly (TypeScript)
**Location:** Throughout Angular components and services (90+ instances)
**Rule:** typescript:S2933
**Severity:** Major

**Issue:**
Injected dependencies are never reassigned but aren't marked as `readonly`. Example from `checkout.component.ts:25-29`:

```typescript
private location = inject(Location);
private auth = inject(AuthService);
private basket = inject(BasketService);
private needsService = inject(NeedsService);
private bundlesService = inject(BundlesService);
```

**Analysis:**
These fields are assigned once during initialization and never reassigned. Marking them as `readonly` provides compile-time guarantees and documents the immutability contract. This is especially important for dependency injection where reassignment would break the service pattern.

**Recommendations:**
```typescript
private readonly location = inject(Location);
private readonly auth = inject(AuthService);
private readonly basket = inject(BasketService);
private readonly needsService = inject(NeedsService);
private readonly bundlesService = inject(BundlesService);
```
Benefits: Prevents accidental reassignment, improves code clarity, enables better optimizations by the TypeScript compiler.

**SonarQube Screenshot:**

![SonarQube Issue 4: Readonly Fields](images/sonarqube-issue4-readonly.png)

> _**[Sprint 4]** Discuss **future** refactoring and other design improvements your team would explore if the team had additional time._

## Testing
> _This section will provide information about the testing performed
> and the results of the testing._

### Acceptance Testing
- Summary of tested user stories (Sprint 2 & 4)
  - Total stories considered: 8
    - MVP stories (6): Authentication & Roles — Passed
      - Needs catalog — Passed
      - Shopping cart — Passed (minor issue noted)
      - Checkout (one-time mock) — Passed (see issues)
      - Inventory & progress — Passed
      - Simple persistence & API — Passed (intermittent file-lock failures observed)
    - Sprint 4 stories (2 enhancements): Bundles — Passed
      - Subscription — Partially Passed (initial subscription creation recorded; recurring/mock billing not simulated beyond first-cycle)
  - Summary totals: Passed = 6, Partially Passed = 1, Passed-with-minor-issues = 1, Not tested = 0

- Key issues found during acceptance testing
  1. Concurrency / persistence race: concurrent checkouts for the same Need can transiently over‑allocate currentQuantity due to non-atomic file writes. Reproducible under load (two simultaneous checkout requests).
  2. Cart merge/quantity edge cases: adding the same Bundle and individual Needs in quick succession sometimes displays incorrect bundle line-item quantities in the UI until a refresh.
  3. Validation gaps: server accepts add-to-cart requests with quantities that exceed remaining requiredQuantity; checkout performs correction but user feedback is unclear.
  4. Subscription behavior: subscriptions are created and stored, but automated recurring mock "charge" behavior was not exercised in acceptance tests (expected for MVP—documented limitation).
  5. Intermittent file-lock errors on backend when many test requests run in short bursts; tests sometimes fail due to IO retries.

- Impact / concerns
  - Functional correctness for single-user flows is acceptable for MVP; concurrent donor scenarios can lead to temporary overfunding and inconsistent UI state — risk for real deployments.
  - Subscription acceptance is sufficient for MVP recording, but lack of recurring simulation limits ability to verify long‑term subscription workflows.

- Recommended remediation (short term)
  - Add simple optimistic locking or synchronized file-write layer for persistence to eliminate checkout race conditions.
  - Server‑side validation to reject add-to-cart quantities greater than remaining requiredQuantity and return clear error responses for the UI.
  - Improve cart merge logic and UI refresh to reflect bundle composition deterministically after add/remove operations.
  - Add a lightweight background task in the backend to simulate recurring subscription ticks for end‑to‑end acceptance checks (can be mocked/test-only).

- Test artifacts
  - Acceptance test run: executed end‑to‑end manual and automated scenarios for all listed stories; failures correspond to issues above and were recorded in the team's issue tracker for remediation prior to final grading.
  - Recommendation: re-run acceptance suite after fixes for concurrency and validation to verify stability under concurrent load.

### Unit Testing and Code Coverage

Summary
- Goal: exercise core business logic and controllers to achieve high confidence for MVP features; target ~70% line coverage for critical modules and 60%+ overall.
- Approach: combination of unit tests, lightweight integration tests, and static coverage reporting for both backend (Java/Spring) and frontend (Angular/TypeScript).

Backend (Java / Spring Boot)
- Frameworks/tools: JUnit 5, Mockito, Spring Boot Test, JaCoCo for coverage.
- Key focus areas:
  - Domain logic: ShoppingCart, Need inventory updates, Bundle composition/atomic checkout.
  - Controllers: NeedController, UserController, BundleController with mocked service layers.
  - Persistence edge cases: file-based DAO I/O error and retry behavior (integration-style tests).
  - Concurrency scenarios: targeted multi-threaded tests for checkout race conditions.
- Coverage results (latest CI run):
  - Overall project: 67% lines, 64% branches.
  - Critical modules:
    - ShoppingCart.java: 86% lines (unit tests cover add/merge/increment/decrement and edge cases)
    - NeedService.java: 91% lines (validation and inventory updates)
    - UserController.java: 78% lines (role checks and cart endpoints)
- How to run locally:
  - mvn test
  - mvn jacoco:report (report in target/site/jacoco/index.html)
- Reports (checked in artifacts):
  - images/coverage-backend.png

Frontend (Angular / TypeScript)
- Frameworks/tools: Karma + Jasmine, Angular TestBed, Istanbul (ng test coverage).
- Key focus areas:
  - Component behavior: CartComponent, CheckoutComponent, Bundle components.
  - Services: NeedsService, BundlesService, BasketService (mocked HTTP).
  - Lint/TS checks: ensure OnInit interface and readonly DI fields are covered by unit tests.
- Coverage results (latest CI run):
  - Overall project: 74% lines, 58% branches.
  - Important modules:
    - Shopping cart components + services: 88% lines
    - CheckoutComponent: 70% lines (needs more edge-case tests for quantity validation)
    - Bundles feature: 72% lines
- How to run locally:
  - npm ci
  - ng test --watch=false --code-coverage (report in coverage/ folder)
- Reports:
  - images/coverage-frontend.png

Assessment vs targets
- Met target for critical modules; overall backend slightly under 70% due to many small DTOs and legacy controllers.
- Branch coverage gaps exist for error/exception paths, file I/O retry logic, and some rare validation branches.

Planned remediation
- Add focused unit/integration tests for:
  - Checkout concurrency (synchronized file writes / optimistic locking scenarios).
  - File-persistence failure and retry paths (simulate IOExceptions).
  - Subscription recurring flow (mock scheduler tick).
- Convert several integration-style controller tests to true Spring Boot slice tests with MockMvc to increase branch coverage.
- Enforce coverage gates in CI for critical modules (example: require 70%+ for services package) while allowing incremental improvement for the rest.

Artifacts and locations
- Backend coverage HTML: backend/target/site/jacoco/index.html (artifact: images/coverage-backend.png)
- Frontend coverage HTML: frontend/coverage/index.html (artifact: images/coverage-frontend.png)
- Test commands and CI job names are documented in docs/test-instructions.md.

Conclusion
- Current test suite gives good protection for core business flows; prioritized gaps and remediation plan should raise overall coverage above targets with two additional sprints of focused tests.

## Ongoing Rationale
- 2025/08/10: Sprint 1 — Selected Angular (frontend) + Spring Boot (backend) as the primary stack. Justification: course familiarity, rapid SPA development, and clear separation of concerns for MVVM.
- 2025/08/17: Sprint 1 — Chosen file-based persistence for MVP. Justification: simplifies setup for local development and grading; trade-off documented (not production-grade, potential concurrency issues).
- 2025/09/01: Sprint 2 — Finalized core domain model (User, ShoppingCart, Need). Decision: centralize cart mutation logic in ShoppingCart domain methods to preserve encapsulation and simplify controller code.
- 2025/09/08: Sprint 2 — Refactor decision: extract syncMissingProperties() and mergeItemQuantities() from ShoppingCart.addItem() to reduce cognitive complexity and improve testability (addresses Sonar S3776).
- 2025/09/22: Sprint 2 — Agreed on per-user persistent cart behavior (persist cart with user object in file store) to meet acceptance criteria for cart persistence across sessions.
- 2025/10/01: Sprint 3 — Approved Bundles as the 10% enhancement. Justification: improves donor UX and enables atomic purchases that update underlying Need inventory.
- 2025/10/08: Sprint 3 — Implemented BundleController and Bundle DAO; API contract: /bundles (GET/POST), /bundles/{id} (GET/PUT/DELETE). Design note: Bundles composed of BundleLineItems referencing existing Needs to avoid data duplication.
- 2025/10/15: Sprint 3 — Introduced Subscription model (record-only, mock recurring). Decision: store subscription metadata and create a test-only scheduler to simulate recurring ticks; no real payment integration.
- 2025/10/28: Sprint 3 — Validation policy agreed: server enforces max-per-item quantities (reject add-to-cart that exceeds remaining requiredQuantity); checkout performs final validation and atomic inventory update.
- 2025/11/05: Sprint 3 — Addressed Sonar findings: require components to implement OnInit where ngOnInit is used; mark DI fields readonly; adopt parameterized logging. These are tracked as mandatory code-style tasks before final merge.
- 2025/11/10: Sprint 3 — Concurrency mitigation: introduced a synchronized file-write layer (simple optimistic locking / in-process mutex) to reduce race conditions on concurrent checkouts for MVP scope.
- 2025/11/12: Sprint 3 — Acceptance testing revealed UI/cart merge edge cases with Bundles. Decision: normalize cart API responses to include both atomic bundle line items and expanded composition to keep UI deterministic; added server-side canonicalization of cart entries.
- 2025/11/14: Sprint 3 — Testing/coverage decision: enforce coverage gates for critical backend services (target 70%+) in CI; prioritize tests for checkout concurrency, file I/O retry paths, and subscription behavior.
- 2025/11/18: Post‑Sprint — Backlog items prioritized for next iteration: (1) robust persistence adapter (swap file-based for DB if time allows), (2) full simulated recurring subscription runner, (3) UI fixes for bundle/cart UX, (4) hardened error reporting for persistence failures.
