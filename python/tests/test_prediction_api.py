import sys
import unittest
from io import BytesIO
from pathlib import Path
from unittest.mock import patch

ADMIN_PYTHON = Path(__file__).resolve().parents[2] / "ScamShieldAdmin" / "python"
sys.path.insert(0, str(ADMIN_PYTHON))

from prediction_api import REPO_ID, create_app, load_model


class FakeModel:
    def predict(self, features):
        return [1]

    def predict_proba(self, features):
        return [[0.2, 0.8]]


class PredictionApiIntegrationTests(unittest.TestCase):
    def setUp(self):
        self.model = FakeModel()
        self.app = create_app(self.model, feature_extractor=lambda _path: [[0] * 26])
        self.client = self.app.test_client()

    def test_health_reports_ready_model(self):
        response = self.client.get("/health")

        self.assertEqual(response.status_code, 200)
        self.assertEqual(response.json["status"], "running")
        self.assertEqual(response.json["repo_id"], REPO_ID)

    def test_missing_and_non_wav_uploads_are_rejected(self):
        missing_file = self.client.post("/predict", data={})
        non_wav_file = self.client.post(
            "/predict",
            data={"file": (BytesIO(b"audio"), "recording.mp3")}
        )

        self.assertEqual(missing_file.status_code, 400)
        self.assertEqual(missing_file.json["error"], "No audio file uploaded")
        self.assertEqual(non_wav_file.status_code, 400)
        self.assertEqual(non_wav_file.json["error"], "Please upload a WAV file")

    def test_valid_wav_returns_model_prediction_contract(self):
        response = self.client.post(
            "/predict",
            data={"file": (BytesIO(b"test wav bytes"), "recording.wav")}
        )

        self.assertEqual(response.status_code, 200)
        self.assertEqual(
            response.json,
            {
                "prediction": "AI-GENERATED",
                "encoded_label": 1,
                "scam_percentage": 80,
                "scam_likelihood_message": "80% likely to be a scam call",
                "model": "Logistic Regression (Hugging Face)",
                "repo_id": REPO_ID,
                "feature_count": 26
            }
        )

    def test_model_unavailable_is_reported_by_health_and_prediction(self):
        client = create_app().test_client()

        health_response = client.get("/health")
        predict_response = client.post(
            "/predict",
            data={"file": (BytesIO(b"audio"), "recording.wav")}
        )

        self.assertEqual(health_response.status_code, 503)
        self.assertEqual(health_response.json["status"], "model_not_loaded")
        self.assertEqual(predict_response.status_code, 503)
        self.assertEqual(
            predict_response.json["error"],
            "Prediction model is not loaded"
        )

    def test_audio_processing_failure_returns_error_response(self):
        def fail_extraction(_path):
            raise ValueError("invalid audio")

        client = create_app(
            self.model,
            feature_extractor=fail_extraction
        ).test_client()

        response = client.post(
            "/predict",
            data={"file": (BytesIO(b"not wav"), "recording.wav")}
        )

        self.assertEqual(response.status_code, 500)
        self.assertEqual(response.json["error"], "Audio processing failed")

    def test_model_loader_downloads_and_loads_model(self):
        with patch(
            "prediction_api.hf_hub_download",
            return_value="model.joblib"
        ) as download:
            with patch(
                "prediction_api.joblib.load",
                return_value=self.model
            ) as load:
                self.assertIs(load_model(), self.model)

        download.assert_called_once_with(
            repo_id=REPO_ID,
            filename="logistic_regression.joblib"
        )
        load.assert_called_once_with("model.joblib")


if __name__ == "__main__":
    unittest.main()
