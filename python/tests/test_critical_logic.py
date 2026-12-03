import csv
import unittest
from pathlib import Path
from unittest.mock import patch

import numpy as np

from scam_text_analyzer import analyse_transcription

try:
    from features.feature_extraction import extract_features
except ModuleNotFoundError as error:
    if error.name != "librosa":
        raise
    extract_features = None


class ScamTextAnalysisTests(unittest.TestCase):
    def test_benign_text_has_no_indicators(self):
        self.assertEqual(
            analyse_transcription("The appointment is at ten tomorrow."),
            ("NO INDICATORS DETECTED", 0, [])
        )

    def test_one_low_risk_indicator(self):
        self.assertEqual(
            analyse_transcription("Please call immediately."),
            ("LOW", 1, ["immediately"])
        )

    def test_medium_risk_indicator(self):
        self.assertEqual(
            analyse_transcription("Your account is suspended."),
            ("MEDIUM", 2, ["account is suspended"])
        )

    def test_multiple_indicators_raise_risk_to_high(self):
        level, score, phrases = analyse_transcription(
            "Tell me your password and send money."
        )

        self.assertEqual(level, "HIGH")
        self.assertEqual(score, 7)
        self.assertEqual(
            phrases,
            ["tell me your password", "send money"]
        )

    def test_matching_is_case_insensitive(self):
        self.assertEqual(
            analyse_transcription("VERIFY your Verification Code now."),
            ("MEDIUM", 3, ["verification code"])
        )

    def test_indicator_must_match_phrase_boundary(self):
        self.assertEqual(
            analyse_transcription("The gift carded item arrived."),
            ("NO INDICATORS DETECTED", 0, [])
        )


@unittest.skipIf(extract_features is None, "librosa is required for feature tests")
class FeatureExtractionTests(unittest.TestCase):
    @patch("features.feature_extraction.librosa.feature.mfcc")
    @patch("features.feature_extraction.librosa.load")
    def test_returns_mean_and_standard_deviation_for_13_mfccs(
        self,
        load_audio,
        extract_mfcc
    ):
        audio = np.array([0.1, 0.2, 0.3])
        mfcc = np.arange(39, dtype=float).reshape(13, 3)
        load_audio.return_value = (audio, 16000)
        extract_mfcc.return_value = mfcc

        features = extract_features("sample.wav")

        self.assertEqual(features.shape, (1, 26))
        np.testing.assert_allclose(
            features[0],
            np.concatenate((mfcc.mean(axis=1), mfcc.std(axis=1)))
        )
        load_audio.assert_called_once_with("sample.wav", sr=16000, mono=True)

    @patch("features.feature_extraction.librosa.load", return_value=([], 16000))
    def test_empty_audio_is_rejected(self, _load_audio):
        with self.assertRaisesRegex(ValueError, "audio recording is empty"):
            extract_features("empty.wav")


class DatasetLabelTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        labels_file = Path(__file__).resolve().parents[1] / "dataset" / "labels.csv"
        with labels_file.open(newline="", encoding="utf-8") as file:
            cls.reader = csv.DictReader(file)
            cls.rows = list(cls.reader)
            cls.fieldnames = cls.reader.fieldnames

    def test_labels_csv_has_required_columns_and_rows(self):
        self.assertEqual(
            self.fieldnames,
            ["filename", "label", "encodedLabel"]
        )
        self.assertTrue(self.rows)

    def test_labels_use_supported_values_and_encoding(self):
        encoding = {"human": "0", "ai_generated": "1"}
        self.assertTrue(
            all(
                row["label"] in encoding
                and row["encodedLabel"] == encoding[row["label"]]
                for row in self.rows
            )
        )

    def test_label_filenames_are_unique(self):
        filenames = [row["filename"] for row in self.rows]
        self.assertEqual(len(filenames), len(set(filenames)))


if __name__ == "__main__":
    unittest.main()
