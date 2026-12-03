# Scam Shield

Scam Shield is an Android and Python prototype for identifying potential scam calls and suspicious speech. The project combines a Jetpack Compose mobile app with audio-feature experiments, machine-learning models, and a browser-based microphone transcription demo.

This repository was developed as part of the Agile Processes module to practice Agile project planning and delivery.

## Problem

***"Make sure that it is a human behind the phone and not a bot."***

This project aims to create a barrier between potential cybercriminals and the person receiving the call by analysing voice recordings and identifying whether the speaker is likely to be human or AI-generated.

## What is included

- **Account prototype:** landing, registration, login, reset-password, and user-session screens
- **Protection dashboard:** protection status, support options, call simulation, and audio-file selection
- **Scam call log:** locally recorded blocked calls and call-detail views
- **Admin messaging:** local contact and message screens for prototype support workflows
- **Admin website:** Firebase-backed dashboard for users, scam reports, AI detections, and support messages
- **Call screening:** Android `CallScreeningService` integration
- **Model comparison:** a view for comparing the Logistic Regression and SVM experiment results
- **Audio analysis workspace:** preprocessing, feature extraction, model training, and evaluation scripts
- **Speech prototype:** browser recording, Google Cloud transcription, and suspicious-phrase analysis

## User flow

1. The user opens the app and registers or signs in.
2. The dashboard displays the protection state and available actions.
3. The user can review the scam-call log, open call details, or contact the app support view.
4. The app can add simulated or blocked-call records to the local database.
5. Uploaded audio filenames can be passed to the Android demonstration detector.
6. The separate microphone prototype converts browser audio, transcribes it, and checks the text for scam indicators.
7. An administrator signs in to the website to review users, reports, detection records, and incoming messages.

## Architecture

![Scam Shield project overview](docs/project-overview.png)

The overview shows the current component boundaries; the Android app, Python prototypes, and Firebase admin site are not all connected. See the [editable diagram source](docs/project-overview.md).

### Android app

- `MainActivity` controls screen navigation and the bottom navigation bar.
- Jetpack Compose screens provide the user interface.
- `AppDatabase` provides local Room storage for users, blocked calls, and admin messages.
- `ScamCallScreeningService` is the Android call-screening implementation used by `BotCallScreeningService`.
- `HuggingFaceScamDetector` represents the detector integration and currently provides demonstration output.
- `ScamDetection.kt` defines the shared detection result and engine contracts.

### Python and speech prototype

- `run_pipeline.py` runs the audio preprocessing and training scripts in sequence.
- `preprocessing/` normalises audio and prepares labels.
- `features/` extracts MFCC or 58-feature representations and prepares model-ready arrays.
- `models/` contains Logistic Regression and SVM training scripts and trained Joblib files.
- `live_microphone.py` hosts the browser-based microphone and Google Speech demo.
- `scam_detector.py` and `detect_scam_text.py` implement reusable rule-based phrase scoring.

### Admin website

`ScamShieldAdmin/` is a static HTML, CSS, and JavaScript administration website.

- Firebase Authentication handles administrator sign-in and sign-out.
- Cloud Firestore supplies dashboard and management data.
- The dashboard displays user, scam-report, and AI-detection totals plus recent reports.
- The users page displays registered user records.
- The reports page displays submitted scam reports.
- The AI detection page displays stored detection results.
- The inbox page lists user messages and allows an administrator to save a reply.
- The password-reset page provides a Firebase password-reset workflow.

## Repository structure

```text
.
├── app/
│   ├── src/main/              # Android activities, services, screens, and Room data
│   └── build.gradle.kts       # Android module configuration
├── ScamShieldAdmin/
│   ├── *.html                 # Login, dashboard, users, reports, inbox, and detection pages
│   ├── *.js                   # Firebase, authentication, and page data logic
│   └── style.css              # Shared website styling
├── python/
│   ├── dataset/               # Dataset labels
│   ├── features/              # Feature extraction and preparation scripts
│   ├── models/                # Training scripts and trained Joblib models
│   ├── preprocessing/         # Audio normalisation and label encoding
│   ├── results/               # Evaluation output
│   ├── requirements.txt       # ML pipeline dependencies
│   └── run_pipeline.py        # Runs the preprocessing and training pipeline
├── live_microphone.py         # Flask, microphone, and Google Speech demo
├── scam_detector.py           # Suspicious-phrase risk analysis
├── docs/                      # Project documentation
├── build.gradle.kts           # Root Gradle configuration
├── settings.gradle.kts        # Android project modules
└── gradlew / gradlew.bat      # Gradle wrappers
```

## Android permissions

The application manifest requests the following permissions:

- `READ_PHONE_STATE`
- `ANSWER_PHONE_CALLS`
- Android call-screening binding for `BotCallScreeningService`

On a real device, these permissions must be granted, and the app must be enabled as a call-screening application through the Android system settings. No call data is sent to a remote service by the app's current local prototype.

## Technology stack

- Kotlin and Jetpack Compose
- Android SDK 24+
- Room 2.6
- Gradle KSP
- Python 3.9+
- NumPy, Pandas, SciPy, Librosa, SoundFile, and scikit-learn
- Flask and Google Cloud Speech-to-Text for the microphone prototype
- FFmpeg for browser-audio conversion
- HTML, CSS, and JavaScript
- Firebase Authentication and Cloud Firestore

## Model evaluation

The experiment workspace compares a Logistic Regression classifier with an RBF-kernel SVM using the available held-out samples.

| Metric | Logistic Regression | SVM |
| :--- | ---: | ---: |
| Accuracy | 91.67% | 91.67% |
| Precision | 92.50% | 92.50% |
| Recall | 91.67% | 91.67% |
| F1 score | 91.67% | 91.67% |
| Specificity | 100.00% | 85.71% |
| Training samples | 46 | 46 |
| Testing samples | 12 | 12 |

The Logistic Regression result recorded zero false positives in this test set. These figures come from a small prototype dataset and should not be treated as evidence of real-world call-detection reliability.

## Getting started

### Android app

Prerequisites:

- Android Studio
- JDK 11 or newer
- Android SDK 34
- An emulator or physical device

Open the repository root in Android Studio, allow Gradle to sync, and run the `app` configuration.

To build from the command line:

**Windows**

```bat
gradlew.bat assembleDebug
```

**macOS/Linux**

```bash
./gradlew assembleDebug
```

The debug APK is created under `app/build/outputs/apk/debug/`.

### Python audio pipeline

Create a virtual environment and install the ML dependencies:

**Windows**

```bat
py -m venv .venv
.venv\Scripts\activate
pip install -r python\requirements.txt
```

**macOS/Linux**

```bash
python3 -m venv .venv
source .venv/bin/activate
pip install -r python/requirements.txt
```

Run the pipeline from the repository root:

```bash
python python/run_pipeline.py
```

The pipeline normalises audio, creates encoded labels, extracts and prepares features, and trains the Logistic Regression and SVM models.

### Live microphone prototype

The live prototype additionally requires Flask, FFmpeg, Google Cloud authentication, and the Google Cloud Speech dependency:

```bash
pip install flask google-cloud-speech
```

Install FFmpeg and ensure `ffmpeg` is available on `PATH`. Authenticate with Google Cloud using either Application Default Credentials or a service-account credential available to the Google Cloud client.

Start the prototype:

```bash
python live_microphone.py
```

Open `http://localhost:8080`, allow microphone access, and record a short sample.

### Admin website

The admin website is a static Firebase site. Serve it over HTTP rather than opening the HTML files directly; browser module imports require a web server.

For example, use Python's built-in server from the repository root:

```bash
python -m http.server 5500
```

Then open `http://localhost:5500/ScamShieldAdmin/login.html`.

Configure Firebase before use:

1. Create or select a Firebase project.
2. Enable Email/Password authentication.
3. Create the required Firestore collections:
   - `users`
   - `scamReports`
   - `aiDetections`
   - `messages`
4. Replace the placeholder configuration values in `ScamShieldAdmin/firebase.js` with the project's web app configuration.
5. Add secure Firestore rules and restrict Firebase access to authorised administrators.

The website expects Firestore documents with fields such as `name`, `email`, `status`, `phoneNumber`, `scamType`, `dateReported`, `recordingName`, `model`, `result`, `userName`, `message`, `reply`, and `status`.

## Testing

See the [DevOps toolchain design](docs/devops.md) for CI gates, security scanning, deployment setup, and commands for running the Python and Android tests.
For a report-style overview of the project and its DevOps approach, see the [Project and DevOps Write-up](docs/project-and-devops-writeup.md).

## Data and privacy

- Android users, blocked calls, and support messages are stored locally in a Room database named `scam_call_blocker_database`.
- Database migrations in the prototype use destructive fallback migration; schema changes may remove existing prototype data.
- Audio selected from the Android app is identified by its filename in the demonstration detector. The prototype does not currently upload or inspect the selected file's actual audio contents.
- The Flask microphone prototype sends audio to Google Cloud Speech-to-Text for transcription.
- The admin website reads data from Firebase Firestore and uses Firebase Authentication for administrators.
- The admin Firebase configuration must contain a valid API key for the deployed project. The repository file currently contains a placeholder API key and requires project-specific setup.
- Do not place Google Cloud credentials, API keys, recordings, or personal call data in source control.
- Use test or synthetic data during development, especially when demonstrating call records or scam conversations.

## Prototype limitations

- The Android detector includes demonstration and filename/phone-number-based logic; it is not yet connected to a live deployed model.
- The call-screening and blocked-call features depend on Android call permissions and platform support.
- Room is used for local prototype data.
- Voice classification should be presented as an estimate and may produce false positives or false negatives.
- Audio uploads and real-time call screening require additional secure model serving and privacy work before production use.
- Google Cloud credentials must not be committed to this repository.
- Firebase security rules must be configured before real user or administrator data is stored.
- The static admin website requires a local or hosted web server because its JavaScript modules are loaded as ES modules.

## Project status

The repository contains an Android prototype and an experimental Python audio-analysis workspace. The live microphone demo is separate from the Android app and uses text phrase detection for its scam-risk warning.

## Future work

- 

## Team

- Rebecca — Product Owner, Scrum Master (Sprint 3), and Developer
- Cassandra — Scrum Master (Sprint 1) and Developer
- Ibrahim — Scrum Master (Sprint 2) and Developer
