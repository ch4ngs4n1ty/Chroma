<p><img src="docs/portfolio-banner.svg" width="100%" alt="Chroma — project notes in Ethan Chang's portfolio visual style"></p>

# Chroma
**Charitable crowdfunding · Angular + Spring Boot · Team project**

Chroma is a U-Fund application where donors browse funding needs, organize donations in a cart, and support bundles and subscriptions. The Angular client talks to a Spring Boot REST API with separate controller, model, and persistence layers.

[Design document](docs/DesignDoc.md) · [API source](ufund-api/src/main/java/com/ufund/api/ufundapi/) · [Frontend](ufund-ui/src/app/)

## Architecture

```mermaid
flowchart LR
    UI["Angular client :4200"] --> API["Spring REST controllers :8080"]
    API --> DAO["DAO interfaces"]
    DAO --> Files["JSON files in ufund-api/data"]
```

The API exposes needs, bundles, shopping carts, subscriptions, and users. DAO interfaces separate HTTP handling from file storage. This is a coursework/demo application: UI roles do not provide server-side authorization, and checkout is not a production payment integration.

## Run locally

Use **JDK 21**, matching `java.version` in [pom.xml](ufund-api/pom.xml), Maven, and a Node.js version compatible with the pinned Angular 17 toolchain. Run both processes on the same machine.

```bash
git clone https://github.com/ch4ngs4n1ty/Chroma.git
cd Chroma/ufund-api
mvn compile exec:java
```

In another terminal, from the repository root:

```bash
cd ufund-ui
npm ci
npm start
```

Open **http://localhost:4200/**. Check the API with:

```bash
curl http://localhost:8080/needs
```

Angular services use `http://localhost:8080`. CORS allows `http://localhost:4200` and `http://localhost:4000`; simply binding the UI to another host does not reconfigure its API URLs.

## Tests and build

From `ufund-api/`:

```bash
mvn clean test jacoco:report
```

Inspect `target/site/jacoco/index.html`. The Maven configuration includes a 90% instruction-coverage check; the configured target is not a claim that the current build passes it. Controller, model, and persistence test sources are in [src/test/java](ufund-api/src/test/java/).

From `ufund-ui/`:

```bash
npm test
npm run build
```

The frontend tests use Karma/Jasmine and require a browser. The existing acceptance plan is in `etc/2251-swen-261-03-chroma.xlsx`.

## Repository guide

| Path | Purpose |
| --- | --- |
| [ufund-api](ufund-api/) | REST API, domain models, DAOs, JSON data, JUnit tests |
| [ufund-ui](ufund-ui/) | Angular components, routes, and HTTP services |
| [docs/DesignDoc.md](docs/DesignDoc.md) | Domain model, architecture, and development narrative |
| [docs/pom.xml](docs/pom.xml) | Documentation build configuration |
| [etc](etc/) | Existing acceptance-test materials |

To generate the design PDF, run `mvn exec:exec@docs` from `docs/`.

## Demo boundaries

JSON files are the persistence layer; writes are not protected for concurrent production use. Keep this demo on a trusted local environment. A production version would need authenticated API access, transactional persistence, and a separately designed payment flow.

## Team

Ethan Chang · Kai Fan · Quang Huynh · Olivier Couthaud

Developed as a collaborative software engineering course project. Original assignment materials and implementation remain intact.
