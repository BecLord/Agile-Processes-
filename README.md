# Scam Shield

Scam Shield is an Agile Processes group project (SD3, Group 2) combining an Android application, an admin web prototype, and Python experiments exploring scam-call management and AI-generated voice detection.

> **Prototype notice:** Scam Shield is a demonstration project. Predictions, text analysis, and call-screening features are experimental and must not be treated as definitive evidence that a call is fraudulent or that a voice is AI-generated.

## Project goal

For mobile phone users concerned about scam or AI-generated phone calls, Scam Shield is a mobile call-protection application that helps identify potentially suspicious calls and manage unwanted numbers. Unlike standard call-blocking apps that rely mainly on user-reported numbers, the product combines call logging, scam-risk analysis, user-managed blocking, and experimental AI-voice detection as an additional layer of protection.

## Project description

Scam Shield helps users manage suspicious calls. The project also explores whether machine-learning models can distinguish genuine human speech from AI-generated speech. It uses a dataset of human and AI-generated voice recordings, extracts audio features, trains and compares Logistic Regression and Support Vector Machine (SVM) models, and presents experimental detection results through a mobile application.

## Stakeholders and team roles

The three team members rotated the Scrum Master role each sprint. Rebecca was Product Owner throughout the project, and all three members contributed as developers.

| Role | Team member(s) |
| --- | --- |
| Product Owner | Rebecca |
| Scrum Master — Sprint 1 | Cassandra |
| Scrum Master — Sprint 2 | Ibrahim |
| Scrum Master — Sprint 3 | Rebecca |
| Developers | Cassandra, Ibrahim, and Rebecca |

## Scope and system overview

The project aims to collect and prepare a dataset of genuine human and AI-generated speech, extract audio features, build and compare two machine-learning models, and classify a recording as human or AI-generated. A selected model is available through a locally tested Flask API. End-to-end mobile and admin integration should be validated separately; a calibrated confidence score and complete Android/admin integration are not evidenced as achieved.

### Scope achieved

- 58 audio samples (30 human and 28 AI-generated).
- Logistic Regression and SVM model experiments.
- Saved models and a public model repository.
- Local testing of the Flask API.

### Also in scope

- A mobile interface for registration, login, password reset, scam-call logs, notifications, blocking, and audio analysis.
- An admin interface for detection statistics and user messages.
- A Python pipeline for audio preparation, feature extraction, and model training.
- Automated testing and continuous integration with GitHub Actions.
- A prototype admin website using Firebase Authentication and Cloud Firestore.

### Assumptions and constraints

- Background research draws on *Scam Calls Detection Using Machine Learning Approaches*, which discusses limitations in existing models' analysis of call content.
- Real scam-call data is limited and subject to privacy and consent requirements, so the project uses public datasets.
- The dataset is small, limiting how confidently model results can be generalized.

## Features

- **Android app** — Kotlin/Jetpack Compose interface for account flows, incoming-call information, reports, chat, and audio recording features.
- **Scam report management** — Web pages for viewing reports, users, inbox messages, and detection history.
- **Admin dashboard** — Firebase Authentication and Cloud Firestore-based prototype for the admin interface.
- **Audio classification API** — Flask endpoint that uploads a WAV file and uses a Hugging Face-hosted logistic regression model.
- **Speech and text experiments** — Python tools for transcription, speech analysis, feature extraction, text-risk detection, and model training experiments.
- **Continuous integration** — GitHub Actions jobs for Python tests and Android unit/build checks.

## Repository structure

```text
app/                        Android application
ScamShieldAdmin/            Static admin website and prediction API files
python/                     Training, preprocessing, feature, test, and text-analysis tools
scam_detector.py            Root-level Python launch script
live_microphone.py          Microphone transcription demo
.github/workflows/ci.yml    Python and Android CI configuration
```

## System overview

The repository contains several related but independently runnable prototypes:

1. The Android app provides the mobile experience and can upload selected WAV recordings to the Python prediction API.
2. The admin website provides login, dashboard, reports, users, inbox, and detection pages using browser JavaScript and Firebase.
3. The Flask API accepts WAV uploads and returns a model prediction plus an approximate scam-likelihood percentage.
4. The `python/` workspace contains an experimental machine-learning pipeline for scam-text analysis and related audio/text processing.

## Important limitations

- Uploaded-audio prediction is an audio classification experiment, not reliable real-time call screening.
- The Android call-screening service does not stream live call audio to the prediction model in this prototype.
- The Hugging Face model and Firebase project require network access and appropriate configuration.
- The web API is unauthenticated and is intended only for local development; do not expose it publicly without authentication, validation, rate limiting, HTTPS, and privacy controls.
- Model accuracy, test coverage, and end-to-end behaviour may vary because this is a group project prototype.

## Run the prediction API

### Requirements

- Python 3.9 or newer
- Network access to download the model from Hugging Face
- A virtual environment

From the repository root:

### Windows (PowerShell)

```powershell
py -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r python/requirements.txt
python -m pip install Flask flask-cors huggingface-hub joblib
python ScamShieldAdmin/python/prediction_api.py
```

### macOS/Linux

```bash
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r python/requirements.txt
python -m pip install Flask flask-cors huggingface-hub joblib
python ScamShieldAdmin/python/prediction_api.py
```

The API listens on `http://localhost:8080`.

- `GET /health` — checks whether the model loaded successfully
- `POST /predict` — accepts a WAV file in the `file` form field

Example request:

```bash
curl -F "file=@recording.wav" http://localhost:8080/predict
```

## Run the admin website

Serve the repository locally:

```bash
python -m http.server 5500
```

Open:

```text
http://localhost:5500/ScamShieldAdmin/login.html
```

To enable the full admin experience:

1. Create a Firebase web app project.
2. Enable Email/Password authentication.
3. Create the required Firestore collections.
4. Update `ScamShieldAdmin/firebase.js` with the project configuration.
5. Run the website over HTTP or HTTPS and keep credentials/rules private.

The website currently uses `http://127.0.0.1:8080/predict` for local audio-detection requests, so the prediction API should be running on the same computer.

## Run the Android app

### Android Studio

1. Install Android Studio with JDK 17 and Android SDK 34.
2. Open the repository root.
3. Wait for Gradle to finish syncing.
4. Select an emulator or connected device.
5. Run the `app` configuration.

### Command line

Windows:

```powershell
gradlew.bat assembleDebug
```

macOS/Linux:

```bash
./gradlew assembleDebug
```

The emulator can reach a prediction API on the development computer at:

```text
http://10.0.2.2:8080
```

For a physical device, set `PREDICTION_API_URL` in `app/src/main/java/com/example/scamshield/detection/HuggingFaceScamDetector.kt` to the computer's LAN IP address. Ensure the computer and phone are on the same network and that the firewall allows the connection.

> `google-services.json` is not committed to this public repository. Configure your own Firebase project and add the private file at `app/google-services.json` before building features that require Firebase.

## Python experiments

The text-processing and machine-learning scripts are separate from the running prediction API.

Install dependencies:

```bash
python -m pip install -r python/requirements.txt
```

Run the processing pipeline:

```bash
python python/run_pipeline.py
```

Useful entry points include:

- `python/scam_text_pipeline.py` — text preprocessing and pipeline orchestration
- `python/scam_text_analyzer.py` — scam-text analysis utility
- `python/detect_scam_text.py` — text risk detection
- `python/speech_to_text.py` — transcription utility
- `live_microphone.py` — live microphone transcription demo

## Tests

Install test dependencies:

```bash
python -m pip install -r python/requirements-test.txt
```

Run the Python tests:

```bash
python -m coverage run --branch --source=scam_text_analyzer,scam_text_pipeline,features.feature_extraction,prediction_api -m unittest discover -s python/tests -t .
python -m coverage report
```

Run Android unit tests:

```bash
./gradlew test
```

Build the Android debug APK:

```bash
./gradlew assembleDebug
```

## CI

GitHub Actions runs checks on pushes, pull requests targeting `main`, and manual dispatches:

- Python tests under Python 3.11
- Statement/branch coverage reporting
- Android unit tests with JDK 17
- Android debug APK builds with Android SDK 34

CI generates a temporary `google-services.json` placeholder for builds; the file is not required for the no-Firebase Android build job.

## Privacy and safety

Avoid uploading real call recordings or personal scam reports to public services unless users have given informed consent. When adapting this prototype:

- Store the minimum necessary data.
- Use least-privilege Firebase rules.
- Authenticate and protect API endpoints.
- Add consent and deletion controls.
- Clearly disclose model limitations and expected data handling.
- Obtain appropriate approval before analysing real communications.
