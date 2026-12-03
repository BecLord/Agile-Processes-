# DevOps Toolchain Design

## Purpose and status

This design describes how Scam Shield can build, test, and release changes using its existing GitHub, Android, Python, and Firebase tools. The CI workflow is [`.github/workflows/ci.yml`](../.github/workflows/ci.yml); deployment automation is not included.

## Toolchain

| Stage | Tool | Use |
|---|---|---|
| Planning and review | GitHub Issues, Projects, and pull requests | Track work, review changes, and merge feature branches. |
| Development | Android Studio and VS Code | Develop the Android app and Python workspace. |
| Android build | Gradle Wrapper | Build and test using the Gradle configuration committed to the repository. |
| Python environment | `venv`, pip, `python/requirements-test.txt` | Install the Python pipeline and test dependencies consistently. |
| Continuous integration | GitHub Actions | Run Python tests and Android build/tests on pushes and pull requests. |
| Artifact distribution | GitHub Actions artifacts and Releases | Share CI APKs for review; publish approved release APKs. |
| Website hosting | Firebase Hosting (optional) | Deploy the static admin website after a reviewed merge and approval. |
| Dependency maintenance | GitHub Dependabot | Report dependency updates for review. |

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
    Merge -. "Optional future deployment" .-> Firebase["Firebase Hosting"]
```

[Download the toolchain flow as a PNG](toolchain.png).

The Firebase deployment is a future option; it is not part of the current CI workflow.

## CI/CD flow

The CI portion below is implemented in GitHub Actions. Release signing, GitHub Releases, and Firebase Hosting are planned CD steps and are not automated yet.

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

    subgraph CD["Continuous Delivery / Deployment (planned)"]
        Approval["Approved release or tag"] --> Signing["Build and sign release APK"]
        Signing --> Release["Publish GitHub Release"]
        Approval --> WebDeploy["Optional admin-site deployment"]
        WebDeploy --> Firebase["Firebase Hosting"]
    end

    Artifacts -. "Manual release approval" .-> Approval
```

[Download the CI/CD flow as a PNG](ci-cd.png).

## CI workflow

CI runs on pull requests and pushes to `main`, and can also be started manually. It uses separate jobs so Python checks run independently from the Android build:

1. **Python:** install `python/requirements-test.txt`, then run the test suite with branch coverage from the `python/` directory. CI adds a Markdown coverage table to the run summary and uploads a detailed HTML report.
2. **Android:** use the repository's configured JDK 25, install Android SDK 34, then run `:app:testDebugUnitTest` and `:app:assembleDebug`. CI creates a test-only Google Services config because the real, ignored Firebase configuration is not needed to compile or run unit tests.
3. **Merge gate:** require the CI jobs to pass and a pull-request review before merging to `main`.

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
        AndroidCheckout["Check out repository"] --> JavaSetup["Set up JDK 25 and Gradle"]
        JavaSetup --> AndroidSetup["Install Android SDK 34"]
        AndroidSetup --> FirebaseConfig["Create test-only Google Services config"]
        FirebaseConfig --> AndroidTests["Run unit tests and assemble debug APK"]
        AndroidTests --> ApkArtifact["Upload debug APK artifact"]
    end
```

[Download the GitHub workflow diagram as a PNG](github-workflow.png).

## Automated test cases

The current focused automated test suite contains 16 test cases:

- **Python (11):**
  - 6 scam-text analysis cases: benign input, low/medium/high risk, case-insensitive matching, and phrase boundaries.
  - 2 audio-feature cases: expected 26-value output and rejection of empty audio.
  - 3 dataset checks: required CSV columns and rows, supported label-to-encoding mapping, and unique filenames.
- **Python integration (2):** process transcript files through the same analysis and CSV-writing pipeline used by the script; verify classifications, ordering, output columns, and empty-folder behavior.
- **Android (3):** block scam results, block AI-generated results, and allow results with neither flag.

Python tests are in `python/tests/`. Android tests are in `app/src/test/java/com/example/scamshield/CallBlockingPolicyTest.kt`. CI also uploads the debug APK as an artifact. Existing template Android tests are smoke checks, not coverage of product flows.

The transcript integration tests use temporary files and need no external service, so they can run in CI. They do not cover Room persistence, Firebase authentication and Firestore access, Android device call-screening integration, or end-to-end model serving.

## Manual acceptance tests

Run these with synthetic/test data. Acceptance passes when the expected user-visible result occurs; record the tester, date, and pass/fail result for each release candidate.

| ID | Scenario and steps | Acceptance criteria |
|---|---|---|
| AT-01 | On the Android dashboard, leave automatic blocking enabled and notification-only disabled. Tap **Test Call Simulation**, then open **Past Scam Calls**. | The dashboard reports the simulated call as blocked, and the call appears in the call log. This is a simulation; it must not place a real call. |
| AT-02 | Enable notification-only mode, tap **Test Call Simulation**, then dismiss the suspicious-call alert. Check **Past Scam Calls**. | The alert displays the simulated number and risk meter. Dismissing it does not add that call to the blocked-call log. |
| AT-03 | With notification-only mode enabled, simulate a call and choose **Block Number** in the alert. Open **Past Scam Calls**. | The alert closes and the simulated number appears in the blocked-call log. |
| AT-04 | With a Firebase test project configured, sign in to the admin website using a valid test administrator, then try an invalid password. | Valid credentials open the admin dashboard; invalid credentials do not grant access. No production credentials or real user data are used. |

AT-04 depends on Firebase test configuration and is not suitable for an unauthenticated CI runner. The Android scenarios require a running app on an emulator or device and are currently manual acceptance tests, not automated UI tests.

## Running tests locally

Install the Python test dependencies and run the test suite from `python/`:

**Windows**

```bat
py -m pip install -r requirements-test.txt
py -m coverage run --branch --source=scam_text_analyzer,scam_text_pipeline,features.feature_extraction -m unittest discover -s tests -t .
py -m coverage report --format=markdown
py -m coverage html --directory coverage_html
```

**macOS/Linux**

```bash
python3 -m pip install -r requirements-test.txt
python3 -m coverage run --branch --source=scam_text_analyzer,scam_text_pipeline,features.feature_extraction -m unittest discover -s tests -t .
python3 -m coverage report --format=markdown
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

Installing the Python requirements is necessary for the audio-feature tests; without `librosa`, those tests are skipped.

The HTML report visualizes Python line and branch coverage for the analyzer, transcript pipeline, and feature-extraction module. No Python coverage percentage is enforced as a merge threshold yet. Android tests currently report pass/fail only; Android line coverage is not configured.

## Releases and secrets

- Publish an APK as a GitHub Release only after CI passes. Keep signing keys and passwords in protected GitHub Secrets; never commit them.
- Firebase Hosting deployment is optional and should be a separate approved workflow. Store deployment credentials in GitHub Secrets and restrict who can approve production deployments.
- Use synthetic data for tests. Do not commit credentials, call recordings, personal call data, or model artifacts that contain sensitive information.

## Suggested rollout

1. Enable the CI workflow and confirm both jobs pass on a pull request.
2. Make passing CI checks required for pull requests to `main`.
3. Add signed APK release automation after the team is satisfied with CI reliability.
4. Add Firebase deployment automation only if the admin website is being hosted and maintained.
