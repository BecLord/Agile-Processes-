# Scam Shield - Hugging Face Prediction API

from flask import Flask, request, jsonify
from huggingface_hub import hf_hub_download
from feature_extraction import extract_features
from pathlib import Path
from tempfile import TemporaryDirectory
import joblib
from flask_cors import CORS #enabled to communicate with python

app = Flask(__name__)
app.config["MAX_CONTENT_LENGTH"] = 15 * 1024 * 1024
CORS(app)

# Download the trained model from Hugging Face Repository
REPO_ID = "Ibrahim2017/scam-shield-logistic-regression"

print("Downloading model from Hugging Face repo: " + REPO_ID + "...")

model_path = hf_hub_download(
    repo_id=REPO_ID,
    filename="logistic_regression.joblib"
)

# Load the trained model downloaded from Hugging Face
model = joblib.load(model_path)

print("Scam Shield Hugging Face model loaded successfully!")


@app.route("/health", methods=["GET"])
def health():
    return jsonify({
        "status": "running",
        "model": "Logistic Regression",
        "source": "Hugging Face",
        "repo_id": REPO_ID
    })


@app.route("/predict", methods=["POST"])
def predict():

    if "file" not in request.files:
        return jsonify({"error": "No audio file uploaded"}), 400

    audio_file = request.files["file"]

    if not audio_file.filename.lower().endswith(".wav"):
        return jsonify({"error": "Please upload a WAV file"}), 400

    try:
        # Save audio temporarily
        with TemporaryDirectory() as folder:
            audio_path = Path(folder) / "recording.wav"
            audio_file.save(audio_path)

            # Extract 26 audio features used in training
            features = extract_features(audio_path)

            # Predict category and confidence probabilities
            prediction = int(model.predict(features)[0])

            if hasattr(model, "predict_proba"):
                probabilities = model.predict_proba(features)[0]
                scam_percentage = int(probabilities[1] * 100)
            else:
                scam_percentage = 80 if prediction == 1 else 15

        result = "AI-GENERATED" if prediction == 1 else "HUMAN"
        scam_message = f"{scam_percentage}% likely to be a scam call"

        return jsonify({
            "prediction": result,
            "encoded_label": prediction,
            "scam_percentage": scam_percentage,
            "scam_likelihood_message": scam_message,
            "model": "Logistic Regression (Hugging Face)",
            "repo_id": REPO_ID,
            "feature_count": 26
        })

    except Exception as error:
        print("Prediction failed:", error)
        return jsonify({"error": "Audio processing failed"}), 500


if __name__ == "__main__":
    app.run(host="127.0.0.1", port=8080, debug=False)
