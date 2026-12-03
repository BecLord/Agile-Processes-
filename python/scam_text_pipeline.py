import csv
from pathlib import Path

from scam_text_analyzer import analyse_transcription


RESULT_FIELDS = [
    "filename",
    "risk_level",
    "risk_score",
    "detected_phrases"
]


def process_transcriptions(input_folder, output_file):
    input_folder = Path(input_folder)
    output_file = Path(output_file)
    transcription_files = sorted(input_folder.glob("*_transcription.txt"))

    results = []
    for transcription_file in transcription_files:
        text = transcription_file.read_text(encoding="utf-8")
        risk_level, risk_score, phrases = analyse_transcription(text)
        results.append({
            "filename": transcription_file.name,
            "risk_level": risk_level,
            "risk_score": risk_score,
            "detected_phrases": phrases
        })

    output_file.parent.mkdir(parents=True, exist_ok=True)
    with output_file.open("w", newline="", encoding="utf-8") as file:
        writer = csv.DictWriter(file, fieldnames=RESULT_FIELDS)
        writer.writeheader()
        writer.writerows(
            {
                **result,
                "detected_phrases": "; ".join(result["detected_phrases"])
            }
            for result in results
        )

    return results
