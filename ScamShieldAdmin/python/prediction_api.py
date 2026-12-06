# Scam Shield - Hugging Face Prediction API

from flask import Flask, request, jsonify
from huggingface_hub import hf_hub_download
from feature_extraction import extract_features
from pathlib import Path
from tempfile import TemporaryDirectory
import joblib
from flask_cors import CORS #enabled to communicate with python

REPO_ID = "Ibrahim2017/scam-shield-logistic-regression"

def load_model():
    print("Downloading model from Hugging Face repo: " + REPO_ID + "...")
    model_path = hf_hub_download(
        repo_id=REPO_ID,
        filename="logistic_regression.joblib"
    )
    model = joblib.load(model_path)
    print("Scam Shield Hugging Face model loaded successfully!")
    return model


def create_app(model=None, feature_extractor=extract_features):
    app = Flask(__name__)
    app.config["MAX_CONTENT_LENGTH"] = 15 * 1024 * 1024
    app.config["MODEL"] = model
    app.config["FEATURE_EXTRACTOR"] = feature_extractor
    CORS(app)

    @app.route("/health", methods=["GET"])
    def health():
        is_ready = app.config["MODEL"] is not None
        response = jsonify({
            "status": "running" if is_ready else "model_not_loaded",
            "model": "Logistic Regression",
            "source": "Hugging Face",
            "repo_id": REPO_ID
        })
        return response, 200 if is_ready else 503

    @app.route("/predict", methods=["POST"])
    def predict():
        if "file" not in request.files:
            return jsonify({"error": "No audio file uploaded"}), 400

        audio_file = request.files["file"]

        if not audio_file.filename or not audio_file.filename.lower().endswith(".wav"):
            return jsonify({"error": "Please upload a WAV file"}), 400

        model = app.config["MODEL"]
        if model is None:
            return jsonify({"error": "Prediction model is not loaded"}), 503

        try:
            with TemporaryDirectory() as folder:
                audio_path = Path(folder) / "recording.wav"
                audio_file.save(audio_path)

                features = app.config["FEATURE_EXTRACTOR"](audio_path)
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

    return app


app = create_app()


if __name__ == "__main__":
    app.config["MODEL"] = load_model()
    app.run(host="0.0.0.0", port=8080, debug=False)