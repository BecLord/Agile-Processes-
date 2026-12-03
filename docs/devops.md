# DevOps Toolchain Design

## Purpose and status

This guide describes the implemented CI, security checks, release automation, and gated Firebase Hosting deployment for Scam Shield. GitHub branch protection and required reviewers are repository settings and must be enabled by an administrator.

## Toolchain

| Stage | Tool | Use |
|---|---|---|
| Planning and review | GitHub Issues, Projects, and pull requests | Track work, review changes, and merge feature branches. |
| Development | Android Studio and VS Code | Develop the Android app and Python workspace. |
| Android build | Gradle Wrapper | Build and test using the Gradle configuration committed to the repository. |
| Python environment | `venv`, pip, `python/requirements-test.txt` | Install the Python pipeline and test dependencies consistently. |
| Continuous integration | GitHub Actions | Run Python tests with a coverage gate, Android unit/instrumentation tests, and dependency review. |
| Source security | GitHub CodeQL | Scan Python, Java/Kotlin, and JavaScript for source-code vulnerabilities. |
| Dependency maintenance | Dependabot | Propose Gradle, pip, and GitHub Actions dependency updates. |
| Artifact distribution | GitHub Actions artifacts and Releases | Share CI APKs and publish signed APKs for version tags. |
| Website hosting | Firebase Hosting | Manually deploy or roll back an isolated environment, with production approval. |

## Toolchain flow

```mermaid
flowchart TB
    Dev["Developer"] --> IDE["Android Studio / VS Code"]
    IDE --> Branch["Feature branch"]
    Branch --> PR["Pull request to main"]
    PR --> CI["GitHub Actions"]
    CI --> Py["Python tests and coverage"]
    CI --> Android["Android unit tests and build"]
    Py --> Gate{"Required checks pass?"}
    Android --> Gate
    Gate -->|No| Fix["Fix changes and push"]
    Fix --> Branch
    Gate -->|Yes| Merge["Merge to main"]
    Merge --> APK["Debug APK artifact"]
    Merge -. "Approved manual deployment" .-> Firebase["Firebase Hosting"]
```

[Download the toolchain flow as a PNG](toolchain.png).

Hosting deployments are manual. The production environment must be configured with required reviewers before a deploy or rollback can proceed.

## CI/CD flow

The CI and CD workflows are implemented in GitHub Actions. Production release and Hosting jobs are gated through the `production` GitHub environment.

```mermaid
flowchart TB
    subgraph CI["Continuous Integration (automated)"]
        Change["Pull request or push to main"] --> Actions["GitHub Actions"]
        Actions --> Python["Python tests and branch coverage"]
        Actions --> Android["Android unit tests and debug build"]
        Python --> Checks{"All required jobs pass?"}
        Android --> Checks
        Checks -->|No| Fix["Fix changes and push again"]
        Fix --> Change
        Checks -->|Yes| Artifacts["Debug APK and HTML coverage report"]
    end

    subgraph CD["Continuous Delivery / Deployment (manual and gated)"]
        Approval["Approved version tag or workflow dispatch"] --> Signing["Build and sign release APK"]
        Signing --> Release["Publish GitHub Release"]
        Approval --> WebDeploy["Deploy or roll back selected environment"]
        WebDeploy --> Firebase["Firebase Hosting"]
    end

    Artifacts -. "Manual release approval" .-> Approval
```

[Download the CI/CD flow as a PNG](ci-cd.png).

## CI workflow

CI runs on pull requests and pushes to `main`, and can also be started manually. It uses separate jobs so Python checks run independently from the Android build:

1. **Python:** install `python/requirements-test.txt`, then run the suite with branch coverage from `python/`. The report fails the job below 80% total coverage and is uploaded as HTML.
2. **Android:** use the configured JDK 17 and Android SDK 34, run unit tests/build, and launch an API 34 emulator for instrumentation tests. CI creates a test-only Google Services config; it does not use production Firebase credentials.
3. **Dependency review:** inspect pull-request dependency changes.
4. **Source scanning:** CodeQL scans Python, Java/Kotlin, and JavaScript on pull requests, pushes to `main`, and weekly.
5. **Merge gate:** configure GitHub to require all relevant checks and at least one approved review before merging to `main`.

Model training should initially remain a manual or separately triggered task: it is dataset-dependent and can be slower than the normal pull-request checks.

### GitHub Actions workflow diagram

This diagram follows the jobs and artifact steps in the current workflow:

```mermaid
flowchart TB
    Trigger["Push to main, pull request to main, or manual run"] --> Workflow["GitHub Actions CI"]
    Workflow --> PythonCheckout
    Workflow --> AndroidCheckout

    subgraph PythonJob["Python job (Ubuntu)"]
        PythonCheckout["Check out repository"] --> PythonSetup["Set up Python 3.11"]
        PythonSetup --> PythonInstall["Install Python test requirements"]
        PythonInstall --> PythonTests["Run tests with branch coverage"]
        PythonTests --> PythonReport["Add summary and generate HTML report"]
        PythonReport --> PythonArtifact["Upload coverage report artifact"]
    end

    subgraph AndroidJob["Android job (Ubuntu)"]
        AndroidCheckout["Check out repository"] --> JavaSetup["Set up JDK 17 and Gradle"]
        JavaSetup --> AndroidSetup["Install Android SDK 34"]
        AndroidSetup --> FirebaseConfig["Create test-only Google Services config"]
        FirebaseConfig --> AndroidTests["Unit tests, emulator UI tests, and debug APK"]
        AndroidTests --> ApkArtifact["Upload debug APK artifact"]
    end

    subgraph SecurityChecks["Security checks"]
        DependencyReview["Dependency review on pull requests"]
        CodeQL["CodeQL source scan"]
    end
```

[Download the GitHub workflow diagram as a PNG](github-workflow.png).

## Automated test cases

The current focused automated test suite contains 18 test cases:

- **Python (13):**
  - 6 scam-text analysis cases: benign input, low/medium/high risk, case-insensitive matching, and phrase boundaries.
  - 2 audio-feature cases: expected 26-value output and rejection of empty audio.
  - 3 dataset checks: required CSV columns and rows, supported label-to-encoding mapping, and unique filenames.
- **Python integration (2):** process transcript files through the same analysis and CSV-writing pipeline used by the script; verify classifications, ordering, output columns, and empty-folder behavior.
- **Android unit (3):** block scam results, block AI-generated results, and allow results with neither flag.
- **Android instrumentation (2):** verify the app package context, and register/sign in/simulate a scam call/verify it is blocked and visible in the call log.

Python tests are in `python/tests/`. Android unit tests are in `app/src/test/java/com/example/scamshield/CallBlockingPolicyTest.kt`; `app/src/androidTest/java/com/example/scamshield/CriticalUserFlowTest.kt` exercises registration, sign-in, and simulated scam-call blocking on an emulator. CI also uploads the debug APK as an artifact.

The transcript integration tests use temporary files and need no external service, so they can run in CI. They do not cover Room persistence, Firebase authentication and Firestore access, Android device call-screening integration, or end-to-end model serving.

## Manual acceptance tests

Run these with synthetic/test data. Acceptance passes when the expected user-visible result occurs; record the tester, date, and pass/fail result for each release candidate.

| ID | Scenario and steps | Acceptance criteria |
|---|---|---|
| AT-01 | On the Android dashboard, leave automatic blocking enabled and notification-only disabled. Tap **Test Call Simulation**, then open **Past Scam Calls**. | The dashboard reports the simulated call as blocked, and the call appears in the call log. This is a simulation; it must not place a real call. |
| AT-02 | Enable notification-only mode, tap **Test Call Simulation**, then dismiss the suspicious-call alert. Check **Past Scam Calls**. | The alert displays the simulated number and risk meter. Dismissing it does not add that call to the blocked-call log. |
| AT-03 | With notification-only mode enabled, simulate a call and choose **Block Number** in the alert. Open **Past Scam Calls**. | The alert closes and the simulated number appears in the blocked-call log. |
| AT-04 | With a Firebase test project configured, sign in to the admin website using a valid test administrator, then try an invalid password. | Valid credentials open the admin dashboard; invalid credentials do not grant access. No production credentials or real user data are used. |

AT-04 depends on Firebase test configuration and is not suitable for an unauthenticated CI runner. The Android call simulation and login flow run automatically on an emulator. Real call screening, Room migration behavior, Firebase authorization rules, and end-to-end model serving remain outside automated coverage.

## Running tests locally

Install the Python test dependencies and run the test suite from `python/`:

**Windows**

```bat
py -m pip install -r requirements-test.txt
py -m coverage run --branch --source=scam_text_analyzer,scam_text_pipeline,features.feature_extraction -m unittest discover -s tests -t .
py -m coverage report --format=markdown --fail-under=80
py -m coverage html --directory coverage_html
```

**macOS/Linux**

```bash
python3 -m pip install -r requirements-test.txt
python3 -m coverage run --branch --source=scam_text_analyzer,scam_text_pipeline,features.feature_extraction -m unittest discover -s tests -t .
python3 -m coverage report --format=markdown --fail-under=80
python3 -m coverage html --directory coverage_html
```

Run Android unit tests from the repository root with an Android SDK configured:

**Windows**

```bat
gradlew.bat :app:testDebugUnitTest
```

**macOS/Linux**

```bash
./gradlew :app:testDebugUnitTest
```

With an API 34 emulator running, execute the Android UI flow tests with:

**Windows**

```bat
gradlew.bat :app:connectedDebugAndroidTest
```

**macOS/Linux**

```bash
./gradlew :app:connectedDebugAndroidTest
```

Installing the Python requirements is necessary for the audio-feature tests; without `librosa`, those tests are skipped.

The HTML report visualizes Python line and branch coverage for the analyzer, transcript pipeline, and feature-extraction module. The combined total must remain at or above 80%; CI enforces this threshold. Android instrumentation tests report pass/fail; Android line coverage is not configured.

## Environments, releases, and secrets

- Use local debug builds and local Firebase configuration for development. CI runs in the `testing` environment and must only use synthetic data and non-production credentials.
- Create GitHub environments named `development`, `testing`, and `production`. Use separate Firebase projects and environment-scoped values/credentials. Require designated reviewers for `production`; do not put production secrets in the testing environment.
- Configure Hosting environment variables `FIREBASE_PROJECT_ID` and `FIREBASE_HOSTING_URL`, and secrets `FIREBASE_WEB_CONFIG_JSON`, `FIREBASE_WORKLOAD_IDENTITY_PROVIDER`, and `FIREBASE_DEPLOY_SERVICE_ACCOUNT` in each target environment. The service account should have only the Firebase Hosting permissions needed to deploy or roll back.
- Set the repository variable `FIREBASE_HOSTING_URL` for the scheduled availability check. The monitor runs every 15 minutes; failed checks fail the workflow and should be routed to the team's GitHub Actions notifications.
- For Android releases, configure these secrets in the `production` environment: `ANDROID_SIGNING_KEY_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`, and `ANDROID_GOOGLE_SERVICES_JSON_BASE64`. A `v*` tag on a commit already merged to `main` builds and publishes the signed APK as a GitHub Release; the tag supplies `versionName` and the workflow run number supplies an increasing `versionCode`.
- To roll back Hosting, run **Firebase Hosting deployment** from `main`, select the target environment and `rollback`; production rollback requires the same environment approval as deployment.
- Use synthetic data for tests. Do not commit credentials, call recordings, personal call data, or model artifacts that contain sensitive information.

## Required pull-request protections

An administrator must configure these settings in GitHub **Settings > Rules > Rulesets** (or the branch protection settings for `main`):

1. Target `main` and require pull requests before merging.
2. Require at least one approving review; dismiss stale approvals after new commits and require conversation resolution.
3. Require these checks before merging: `Python tests`, `Android build, unit and instrumentation tests`, `Dependency review`, and `Source code scanning`. Run the workflows once first so GitHub lists the check names.
4. Block force pushes and branch deletion, and do not allow routine administrator bypasses.
5. Enable the dependency graph and Dependabot alerts under **Settings > Code security and analysis**. Review Dependabot update pull requests like any other change.

These settings cannot be enforced by files committed in this repository; they must be saved in GitHub by a repository administrator.

## Production monitoring and rollback

The scheduled Hosting check requests the configured production URL every 15 minutes and fails on a non-success HTTP response. Configure GitHub Actions failure notifications for the maintainers. After a deployment, verify the smoke check and Firebase Hosting release in the Firebase console. If a release is unhealthy, use the approved rollback workflow to restore the previous Hosting release, then record the incident and fix in a pull request before redeploying.

## Suggested rollout

1. Configure the GitHub environments, Firebase projects, and protected secrets/variables.
2. Confirm CI, emulator tests, CodeQL, and dependency review pass on a pull request.
3. Enable required status checks and review rules for `main`.
4. Test Hosting deployment and rollback in `development` and `testing` before enabling production reviewers.
5. Create an approved `v*` tag to publish a signed APK.
