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
>  _**[Sprint 2 & 4]** Provide a very brief statement about the project and the most
> important user group and user goals._

### Glossary and Acronyms
> _**[Sprint 2 & 4]** Provide a table of terms and acronyms._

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

This section describes the features of the application.

> _In this section you do not need to be exhaustive and list every
> story.  Focus on top-level features from the Vision document and
> maybe Epics and critical Stories._

### Definition of MVP
> _**[Sprint 2 & 4]** Provide a simple description of the Minimum Viable Product._
A donor-facing web app where authenticated users can browse Needs, search/filter, add items to a cart, and check out. Admins manage the catalog of Needs (create, update, delete) and see progress against targets. Cart checkout updates inventory totals.

### MVP Features
>  _**[Sprint 4]** Provide a list of top-level Epics and/or Stories of the MVP._

### Enhancements
> _**[Sprint 4]** Describe what enhancements you have implemented for the project._

- Added manager-only Bundles feature in UI:
  - New routes `manage/bundles` (list/create) and `manage/bundles/:id` (edit)
  - Admins can curate bundles by grouping multiple Needs for easier donor support
  - Frontend BundlesService prepared for REST API at `http://localhost:8080/bundles`


## Application Domain

This section describes the application domain.

![Domain Model](domain_model.png)

> _**[Sprint 2 & 4]** Provide a high-level overview of the domain for this application. You
> can discuss the more important domain entities and their relationship
> to each other._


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
>_For the reference below, provide an initial draft image/sketch of possible layout of a mayor page of your User Interface and a brief description of the elements it contains **[Sprint 1]**_

![Replace with your First concept of a layout for a mayor page in the User Interface](draft-layout-ui.png)

### 
> _Provide a summary of the application's user interface.  Describe, from the user's perspective, the flow of the pages/navigation in the web application.
>  (Add low-fidelity mockups prior to initiating your **[Sprint 2]**  work so you have a good idea of the user interactions.) Eventually replace with representative screen shots of your high-fidelity results as these become available and finally include future recommendations improvement recommendations for your **[Sprint 4]** )_


### View Tier
> _**[Sprint 4]** Provide a summary of the View Tier UI of your architecture.
> Describe the types of components in the tier and describe their
> responsibilities.  This should be a narrative description, i.e. it has
> a flow or "story line" that the reader can follow._

> _**[Sprint 4]** You must  provide at least **2 sequence diagrams** as is relevant to a particular aspects 
> of the design that you are describing.  (**For example**, in a shopping experience application you might create a 
> sequence diagram of a customer searching for an item and adding to their cart.)
> As these can span multiple tiers, be sure to include an relevant HTTP requests from the client-side to the server-side 
> to help illustrate the end-to-end flow._

> _**[Sprint 4]** To adequately show your system, you will need to present the **class diagrams** where relevant in your design. Some additional tips:_
 >* _Class diagrams only apply to the **ViewModel** and **Model** Tier_
>* _A single class diagram of the entire system will not be effective. You may start with one, but will be need to break it down into smaller sections to account for requirements of each of the Tier static models below._
 >* _Correct labeling of relationships with proper notation for the relationship type, multiplicities, and navigation information will be important._
 >* _Include other details such as attributes and method signatures that you think are needed to support the level of detail in your discussion._

### ViewModel Tier
**Controllers**
- `NeedController` — CRUD, search (GET `/needs`, GET `/needs/{name}`, GET `/needs?name=q`, POST, PUT, DELETE).
- `UserController` — CRUD + `/users/{id}/cart` endpoints (get, set, add/remove item, checkout).
- `ShoppingCartController` — alternative cart endpoints by username (used during refactors).
- *(Enhancement)* `BundleController` — list bundles, get bundle, add/remove.

> _**[Sprint 4]** Provide a summary of this tier of your architecture. This
> section will follow the same instructions that are given for the View
> Tier above._

> _At appropriate places as part of this narrative provide **one** or more updated and **properly labeled**
> static models (UML class diagrams) with some details such as associations (connections) between classes, and critical attributes and methods. (**Be sure** to revisit the Static **UML Review Sheet** to ensure your class diagrams are using correct format and syntax.)_
> 
![Replace with your ViewModel Tier class diagram 1, etc.](model-placeholder.png)

### Model Tier
**Models**
- `User` (has `ShoppingCart`)
- `ShoppingCart` (list of `Need` items; add/remove/increment/decrement)
- `Need`
- *(Enhancement)* `Bundle`, `BundleLineItem`, `Subscription`

> _**[Sprint 2, 3 & 4]** Provide a summary of this tier of your architecture. This
> section will follow the same instructions that are given for the View
> Tier above._

> _At appropriate places as part of this narrative provide **one** or more updated and **properly labeled**
> static models (UML class diagrams) with some details such as associations (connections) between classes, and critical attributes and methods. (**Be sure** to revisit the Static **UML Review Sheet** to ensure your class diagrams are using correct format and syntax.)_
> 
![Replace with your Model Tier class diagram 1, etc.](model-placeholder.png)

## OO Design Principles
- **Single Responsibility (SRP):** Controllers only orchestrate HTTP; DAOs handle I/O; Angular services handle HTTP; components render UI.  
- **Open/Closed (OCP):** The Bundle enhancement adds controllers/DAOs without changing core cart computation; Need and User remain stable.  
- **Separation of Concerns:** View vs. ViewModel vs. Model; UI state (signals) distinct from transport (services).  
- **Encapsulation:** Domain methods (`addItem`, `incrementItem`) keep cart mutation logic centralized.


> _**[Sprint 2, 3 & 4]** Will eventually address upto **4 key OO Principles** in your final design. Follow guidance in augmenting those completed in previous Sprints as indicated to you by instructor. Be sure to include any diagrams (or clearly refer to ones elsewhere in your Tier sections above) to support your claims._

> _**[Sprint 3 & 4]** OO Design Principles should span across **all tiers.**_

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
> _**[Sprint 2 & 4]** Report on the number of user stories that have passed all their
> acceptance criteria tests, the number that have some acceptance
> criteria tests failing, and the number of user stories that
> have not had any testing yet. Highlight the issues found during
> acceptance testing and if there are any concerns._


### Unit Testing and Code Coverage
> _**[Sprint 4]** Discuss your unit testing strategy. Report on the code coverage
> achieved from unit testing of the code base. Discuss the team's
> coverage targets, why you selected those values, and how well your
> code coverage met your targets._

>_**[Sprint 2, 3 & 4]** **Include images of your code coverage report.** If there are any anomalies, discuss
> those._

## Ongoing Rationale
>_**[Sprint 1, 2, 3 & 4]** Throughout the project, provide a time stamp **(yyyy/mm/dd): Sprint # and description** of any _**mayor**_ team decisions or design milestones/changes and corresponding justification._
