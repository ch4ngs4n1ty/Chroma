# U-Fund:  Charitable Crowdfunding Platform

An online U-Fund system built in Java **24** and Angular
  
## Team

- Ethan Chang
- Kai Fan
- Quang Huynh
- Olivier Couthaud


## Prerequisites

- Java **24** (Make sure to have correct JAVA_HOME setup in your environment)
- Maven
-  NodeJS
-  Angular


## How to run it

1. Clone the repository and go to the root directory.
2. Execute `mvn compile exec:java`  in root/ufund-api
3. Execute `ng serve --open` in root/ufund-ui
4. Open in your browser `http://localhost:4200/`

## Known bugs and disclaimers
- Angular services point to `http://localhost:8080` (see `ufund-ui/src/app/services/*`), so the browser must run on the same machine as the API unless you update the URLs and rebuild.
- API CORS currently allows only `http://localhost:4200` and `http://localhost:4000` (see `ufund-api/src/main/java/com/ufund/api/ufundapi/WebConfig.java`); other origins will be blocked.
- Persistence is JSON-file based under `ufund-api/data`; concurrent writes are not guarded and data can be reset by replacing those files, so treat this as demo storage only.
- No authentication/authorization is enforced; keep deployments on trusted networks only.

Document any known bug or nuisance.
If any shortcomings, make clear what these are and where they are located.

## How to test it

The Maven build script provides hooks for run unit tests and generate code coverage
reports in HTML.

To run tests on all tiers together do this:

1. Execute `mvn clean test jacoco:report`
2. Open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/index.html`

To run tests on a single tier do this:

1. Execute `mvn clean test-compile surefire:test@tier jacoco:report@tier` where `tier` is one of `controller`, `model`, `persistence`
2. Open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/{controller, model, persistence}/index.html`

To run tests on all the tiers in isolation do this:

1. Execute `mvn exec:exec@tests-and-coverage`
2. To view the Controller tier tests open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/model/index.html`
3. To view the Model tier tests open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/model/index.html`
4. To view the Persistence tier tests open in your browser the file at `PROJECT_API_HOME/target/site/jacoco/model/index.html`

*(Consider using `mvn clean verify` to attest you have reached the target threshold for coverage)
  
  
## How to generate the Design documentation PDF

1. Access the `PROJECT_DOCS_HOME/` directory
2. Execute `mvn exec:exec@docs`
3. The generated PDF will be in `PROJECT_DOCS_HOME/` directory


## How to setup/run/test program
1. Get the latest Acceptance Test Plan from `etc/2251-swen-261-03-chroma.xlsx`.
2. Identify the IP/hostname of the machine that will host the app (API on port 8080, UI on port 4200 must be reachable).
3. Start the API on that machine: `cd ufund-api && mvn clean compile exec:java`.
4. Start the Angular UI in another shell: `cd ufund-ui && npm install && ng serve --host 0.0.0.0 --port 4200`.
5. Verify connectivity from the tester machine:
   - `curl http://<host>:8080/needs` should return JSON.
   - Open `http://<host>:4200/` in a browser; the UI home page should load.
6. Execute every scenario in the Acceptance Test Plan using `<host>` instead of `localhost`, recording pass/fail notes in the plan.


## License

MIT License

See LICENSE for details.
