# Scam Shield: Project and DevOps Write-up

## 1. Introduction

Scam Shield is a prototype project developed for the Agile Processes module. It explores how software could help people identify suspicious calls and AI-generated speech. The repository contains an Android application, several Python audio and text-analysis experiments, and a Firebase-backed administration website.

The project is a collection of related prototypes rather than one fully integrated product. This distinction is important: the Android application currently uses demonstration detection logic and local storage, while the Python models and website operate separately.

## 2. Project aims and scope

The project aims to:

- provide an Android interface for call-protection settings, call simulations, and reviewing recorded call events;
- explore audio preprocessing and machine-learning classification of human and AI-generated speech;
- demonstrate transcript-based scam-risk analysis;
- provide an administrator website for reviewing reports and detection records; and
- use an automated build and test workflow to reduce regressions as the project changes.

The current scope is experimental. The application does not yet provide a production-ready, end-to-end service that analyses real incoming calls with the trained Python models.

## 3. System architecture

![Scam Shield project architecture](project-overview.png)

The repository contains five main areas:

1. **Android application:** Kotlin and Jetpack Compose screens provide the user interface. Room stores prototype user, call, and message data locally. Android's call-screening service and blocking policy support call-screening demonstrations.
2. **Offline audio and model workspace:** Python scripts prepare audio data, extract features, and train Logistic Regression and RBF-kernel SVM classifiers. The trained models are saved as Joblib artifacts.
3. **Standalone model API prototype:** A Flask API accepts WAV audio, extracts a feature vector, and requests a prediction from a hosted Hugging Face model.
4. **Speech and transcript prototypes:** The browser microphone prototype sends audio to Google Cloud Speech-to-Text and analyses the resulting transcript for suspicious phrases. A separate batch script processes saved transcripts and writes risk results to CSV.
5. **Administration website:** A static HTML, CSS, and JavaScript website uses Firebase Authentication for administrator sign-in and Cloud Firestore for dashboard and management data.

These components are not currently connected into a single runtime flow. In particular, Android does not send call audio to the Python models or use the website's Firebase project; its current data store is local Room.

## 4. DevOps toolchain

The toolchain supports collaborative development, automated checks, and reviewable build artifacts:

| Activity | Tool or approach | Purpose |
|---|---|---|
| Planning and collaboration | GitHub Issues, Projects, branches, and pull requests | Track work, review changes, and coordinate delivery. |
| Android development | Android Studio, Kotlin, Jetpack Compose, and Gradle Wrapper | Build and test the Android application using repository configuration. |
| Python development | VS Code, Python, virtual environments, pip, and scikit-learn | Develop the analysis, feature extraction, and model-training code. |
| Source control | Git and GitHub | Keep a shared history of changes and review proposed updates. |
| Continuous integration | GitHub Actions | Run threshold-gated Python tests, Android unit/instrumentation tests, and dependency review. |
| Security scanning | CodeQL and Dependabot | Scan source code and automate dependency update proposals. |
| Build artifacts | GitHub Actions artifacts | Make the debug APK and Python HTML coverage report available for review. |
| Hosting and backend | Firebase Authentication, Cloud Firestore, and Firebase Hosting | Support the separate administration website with environment-specific, approved deployments. |

The editable [toolchain diagram](toolchain.png) shows the development and review path.

## 5. Continuous integration and delivery

The workflow in [`.github/workflows/ci.yml`](../.github/workflows/ci.yml) runs when changes are pushed to `main`, when a pull request targets `main`, or when started manually. It has two independent jobs:

- **Python job:** sets up Python 3.11, installs `python/requirements-test.txt`, runs the unit and integration suite with branch coverage, enforces an 80% minimum, and uploads an HTML report.
- **Android job:** sets up JDK 17 and Android SDK 34, creates test-only Google Services configuration, runs unit tests and the debug build, launches an API 34 emulator for registration/sign-in/call-simulation instrumentation tests, and uploads the debug APK.
- **Security jobs:** Dependabot proposes Gradle, pip, and GitHub Actions updates. CodeQL scans Python, Java/Kotlin, and JavaScript for source-code vulnerabilities.

The temporary Google Services configuration allows the Android build to run without production Firebase credentials. It does not connect CI to the live Firebase project.

GitHub Releases are created from signed APKs for version tags after the tag is confirmed to point to `main`; the tag sets the APK version name and the workflow run number sets its increasing version code. Firebase Hosting deploy and rollback are manually dispatched through isolated development, testing, or production environments; production requires environment approval. The production URL is checked every 15 minutes. Repository branch protection and required reviewers must still be enabled by an administrator. The [CI/CD diagram](ci-cd.png) and [GitHub Actions workflow diagram](github-workflow.png) illustrate the process.

## 6. Testing strategy

The project uses three levels of testing:

### Unit tests

Python unit tests cover scam-text scoring, audio-feature behavior, and dataset-label checks. Android unit tests exercise the call-blocking decision policy for scam, AI-generated, and allowed results.

### Integration tests

Python integration tests process transcript files through the same analysis and CSV-writing pipeline used by the batch script. They check output classifications, ordering, columns, and empty-folder behavior without requiring an external service.

### Acceptance tests

Manual acceptance scenarios cover Firebase website sign-in and device-specific call-screening behavior. The core Android registration, sign-in, and simulated-call flow runs as an emulator instrumentation test. Firebase acceptance testing requires a configured test project and should not use production credentials or real user data.

The automated checks cover registration, sign-in, and simulated scam-call blocking on an emulator. They do not cover Room migration behavior, live call-screening on a device, Firebase authorization rules, or end-to-end model serving. Python coverage is enforced for selected modules; Android line coverage is not configured.

## 7. Data, privacy, and security considerations

- Use synthetic or test data in automated checks and demonstrations.
- Do not commit credentials, service-account files, signing keys, call recordings, or personal call data.
- Store release-signing and Firebase deployment credentials only in protected GitHub environment secrets; never commit them.
- Configure and review Firestore security rules before using real administrator or user data.
- The browser speech prototype sends audio to Google Cloud Speech-to-Text for transcription; users should be informed before submitting recordings.
- The Android prototype stores its data locally. Its current audio demonstration does not upload or analyse the selected file's actual audio contents.

## 8. Current limitations and model-evaluation status

Scam Shield should be presented as a prototype, not as a dependable call-security product. Detection logic, model serving, privacy controls, and device-level call behavior need further validation before real-world use.

The displayed Logistic Regression/SVM comparison is not generated by running the models: the Android screen contains fixed metric values and a refresh action that simulates recalculation. The saved Logistic Regression confusion-matrix image also conflicts with the displayed metrics. The feature and label arrays required by the training scripts are not currently present in the repository, so the scores cannot be reproduced from the checked-in inputs. Consequently, this report does not treat the displayed model metrics as verified results.

Other important limitations are:

- Android, Python model training, the standalone API, browser speech analysis, and the Firebase website are separate components.
- The Android detector uses demonstration behavior rather than the trained Python models.
- The training dataset is small and cannot establish reliable performance on real-world calls.
- The website requires project-specific Firebase configuration and secure Firestore rules.
- Production deployment depends on administrator-configured GitHub environments, protected variables/secrets, and Firebase project permissions.

## 9. Recommended next steps

1. Keep the existing component boundaries explicit in documentation and demonstrations.
2. Restore or regenerate the model feature and label arrays, then evaluate both classifiers on the same reproducible split with clearly stated metric definitions.
3. Generate one machine-readable evaluation result and use it as the source for any app or README comparison; remove simulated recalculation.
4. Expand automated tests around Android persistence and real device call-screening.
5. Configure and verify the protected release-signing and Firebase environment credentials.
6. Enable main-branch review and required-status-check rules in GitHub repository settings.

## 10. Conclusion

Scam Shield demonstrates several useful software-engineering practices: modular prototypes, version control, automated testing, continuous integration, security scanning, gated releases, and explicit acceptance scenarios. Its DevOps workflow detects regressions and produces review artifacts, while production deployment remains manual and approval-gated. The main work needed to move beyond a prototype is to integrate the components safely, validate model performance with reproducible data, and strengthen privacy, security, and end-to-end testing.
