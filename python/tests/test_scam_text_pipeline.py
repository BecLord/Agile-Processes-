import csv
import tempfile
import unittest
from pathlib import Path

from scam_text_pipeline import RESULT_FIELDS, process_transcriptions


class ScamTextPipelineIntegrationTests(unittest.TestCase):
    def test_transcripts_are_classified_and_written_to_csv(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            input_folder = root / "transcripts"
            input_folder.mkdir()
            (input_folder / "02_benign_transcription.txt").write_text(
                "Your appointment is tomorrow.",
                encoding="utf-8"
            )
            (input_folder / "01_scam_transcription.txt").write_text(
                "Tell me your password and send money.",
                encoding="utf-8"
            )
            output_file = root / "output" / "results.csv"

            results = process_transcriptions(input_folder, output_file)

            self.assertEqual(
                [result["filename"] for result in results],
                [
                    "01_scam_transcription.txt",
                    "02_benign_transcription.txt"
                ]
            )
            with output_file.open(newline="", encoding="utf-8") as file:
                reader = csv.DictReader(file)
                rows = list(reader)

            self.assertEqual(reader.fieldnames, RESULT_FIELDS)
            self.assertEqual(rows[0]["risk_level"], "HIGH")
            self.assertEqual(rows[0]["risk_score"], "7")
            self.assertEqual(
                rows[0]["detected_phrases"],
                "tell me your password; send money"
            )
            self.assertEqual(
                rows[1]["risk_level"],
                "NO INDICATORS DETECTED"
            )

    def test_empty_transcript_folder_writes_csv_header(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            input_folder = root / "transcripts"
            input_folder.mkdir()
            output_file = root / "output" / "results.csv"

            results = process_transcriptions(input_folder, output_file)

            self.assertEqual(results, [])
            with output_file.open(newline="", encoding="utf-8") as file:
                reader = csv.DictReader(file)
                self.assertEqual(reader.fieldnames, RESULT_FIELDS)
                self.assertEqual(list(reader), [])


if __name__ == "__main__":
    unittest.main()
