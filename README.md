# Scam Shield

Scam Shield is a prototype Android app and admin website with a Python audio-classification API and separate speech-analysis experiments.

## What works

- The Android app can upload a selected WAV recording to the Python `/predict` API and display its model result.
- The admin website uses Firebase Authentication and Cloud Firestore for users, reports, messages, and detection history. Its detection page can also submit WAV files to the Python API.
- Python scripts include audio feature extraction/model training and a separate transcription text-risk prototype.

Audio upload analysis is not the same as live call screening. The Android call-screening service does not send call audio to the Python model, and this prototype should not be relied on to identify or block real scam calls.

## Run the audio prediction API

Requirements: Python 3.9 or newer and network access to download the model from Hugging Face when the API starts.

From the repository root, create and activate a virtual environment and install dependencies:

**Windows**

```powershell
py -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r python\requirements.txt
python -m pip install Flask flask-cors huggingface-hub joblib
```

**macOS/Linux**

```bash
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r python/requirements.txt
python -m pip install Flask flask-cors huggingface-hub joblib
```

Start the API:

```bash
python ScamShieldAdmin/python/prediction_api.py
```

The API listens on port `8080`. `GET /health` checks availability; `POST /predict` accepts a WAV upload as multipart form field `file`.

The Android app's default API address, `http://10.0.2.2:8080`, is for the standard Android emulator to reach an API running on the development computer. For a physical device, change `PREDICTION_API_URL` in `app/src/main/java/com/example/scamshield/detection/HuggingFaceScamDetector.kt` to the computer's LAN IP and ensure the phone and computer can reach each other on port 8080.

The admin website uses `http://127.0.0.1:8080/predict`, so run it on the same computer as the API for local testing. These HTTP settings are for development only; do not expose this unauthenticated API to the public internet.

## Run the admin website

Serve the repository over HTTP:

```bash
python -m http.server 5500
```

Open `http://localhost:5500/ScamShieldAdmin/login.html`. Configure the Firebase web app settings in `ScamShieldAdmin/firebase.js`, enable Email/Password Authentication, and configure Firestore rules and collections for the app's data.

For Android builds, provide your private `google-services.json` at `app/google-services.json` locally; it is intentionally not committed to this public repository.

## Android app

Open the repository in Android Studio and run the `app` configuration. The project uses Kotlin, Jetpack Compose, Room, and Firebase. To build from a command prompt with the Android SDK configured:

```text
gradlew.bat assembleDebug
```

## Python experiments

The training/preprocessing pipeline is separate from the running prediction API. Run it from the repository root with:

```bash
python python/run_pipeline.py
```

Run the Python tests from the `python` directory. Install the test dependencies first:

```text
python -m pip install -r requirements-test.txt
python -m coverage run --branch --source=scam_text_analyzer,scam_text_pipeline,features.feature_extraction,prediction_api -m unittest discover -s tests -t .
python -m coverage report
```

`live_microphone.py` is a separate transcription demo and is not part of the Android audio upload flow.

## Continuous integration

GitHub Actions is configured in `.github/workflows/ci.yml`. It runs on every branch push, pull requests targeting `main`, and manual dispatches. Its Python and Android jobs run independently:

- **Python:** Uses Python 3.11 to run 19 unit and integration tests with statement and branch coverage. It publishes a coverage summary and HTML report and fails if measured coverage is below 80%.
- **Android:** Uses JDK 17 and Android SDK 34 to run 4 JVM unit tests and build the debug APK. It generates a temporary test-only Google Services config; the private Firebase config is not needed for CI.
- **Artifacts:** The workflow uploads the Python HTML coverage report and debug APK.

The latest local Python test run measured 96% combined statement/branch coverage across the selected Python modules. This is not whole-application coverage; Android coverage and emulator/browser end-to-end tests are not currently collected. CI does not measure model accuracy, response time, memory use, or memory leaks.

The workflow runs checks but does not automatically require them for merging. Configure `main` branch protection to require the “Python tests” and “Android build and unit tests” checks.
