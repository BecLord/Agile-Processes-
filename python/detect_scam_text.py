# Scam Shield - Agile Processes
# Scam detection using Speech-to-Text transcription
# Rule-based scam warning prototype

from pathlib import Path
import csv
import re

# Step 1: Locate existing transcription files

input_folder = Path("dataset/processed")
output_folder = Path("results")

output_folder.mkdir(parents=True, exist_ok=True)


# Step 2: Define suspicious phrases and risk scores

scam_indicators = {
    "verification code": 3,
    "one time password": 3,
    "tell me your password": 4,
    "share your password": 4,
    "bank account details": 3,
    "transfer money": 3,
    "send money": 3,
    "gift card": 3,
    "account has been blocked": 2,
    "account is suspended": 2,
    "urgent action": 2,
    "act immediately": 2,
    "immediately": 1,
    "do not tell anyone": 3,
    "confirm your identity": 2
}


# Step 3: Analyse a transcription

def analyse_transcription(text):

    text = text.lower()

    detected_phrases = []
    risk_score = 0

    for phrase, score in scam_indicators.items():

        if re.search(r"\b" + re.escape(phrase) + r"\b", text):

            detected_phrases.append(phrase)
            risk_score += score

    if risk_score >= 5:
        risk_level = "HIGH"

    elif risk_score >= 2:
        risk_level = "MEDIUM"

    elif risk_score > 0:
        risk_level = "LOW"

    else:
        risk_level = "NO INDICATORS DETECTED"

    return risk_level, risk_score, detected_phrases


# Step 4: Find saved transcriptions

transcription_files = sorted(
    input_folder.glob("*_transcription.txt")
)

print("SCAM SHIELD - TRANSCRIPTION SCAM DETECTION")
print("Total transcription files:", len(transcription_files))

results = []


# Step 5: Analyse every transcription

for file in transcription_files:

    text = file.read_text(encoding="utf-8")

    risk_level, risk_score, phrases = analyse_transcription(text)

    print("\nRecording:", file.name)
    print("Risk Level:", risk_level)
    print("Risk Score:", risk_score)
    print("Detected phrases:", phrases)

    results.append({
        "filename": file.name,
        "risk_level": risk_level,
        "risk_score": risk_score,
        "detected_phrases": "; ".join(phrases)
    })


# Step 6: Save results to CSV

output_file = output_folder / "scam_detection_results.csv"

with output_file.open(
    "w",
    newline="",
    encoding="utf-8"
) as file:

    writer = csv.DictWriter(
        file,
        fieldnames=[
            "filename",
            "risk_level",
            "risk_score",
            "detected_phrases"
        ]
    )

    writer.writeheader()
    writer.writerows(results)


# Step 7: Test with additional simulated conversations

test_conversations = [
    {
        "name": "Scam Test 1 - Bank impersonation",
        "text": (
            "This is your bank. Your account has been blocked. "
            "Please tell me your verification code immediately."
        ),
        "expected": "HIGH"
    },
    {
        "name": "Scam Test 2 - Money transfer",
        "text": (
            "You must transfer money immediately. "
            "Do not tell anyone about this payment."
        ),
        "expected": "HIGH"
    },
    {
        "name": "Scam Test 3 - Password request",
        "text": (
            "Your account is suspended. "
            "Please share your password to confirm your identity."
        ),
        "expected": "HIGH"
    },
    {
        "name": "Legitimate Test 1 - Family conversation",
        "text": (
            "Hello, how are you today? "
            "I am calling to see how your family is doing."
        ),
        "expected": "NO INDICATORS DETECTED"
    },
    {
        "name": "Legitimate Test 2 - Appointment reminder",
        "text": (
            "Hello, this is a reminder about your appointment tomorrow. "
            "Please arrive at ten in the morning."
        ),
        "expected": "NO INDICATORS DETECTED"
    }
]


print("\nSCAM SHIELD - ADDITIONAL TEST RESULTS")

passed = 0

for test in test_conversations:

    risk_level, risk_score, phrases = analyse_transcription(
        test["text"]
    )

    print("\nTest:", test["name"])
    print("Conversation:", test["text"])
    print("Expected Risk Level:", test["expected"])
    print("Actual Risk Level:", risk_level)
    print("Risk Score:", risk_score)
    print("Detected phrases:", phrases)

    if risk_level == test["expected"]:
        print("TEST RESULT: PASS")
        passed += 1
    else:
        print("TEST RESULT: FAIL")


print("\nFINAL TEST SUMMARY")
print("Total tests:", len(test_conversations))
print("Tests passed:", passed)
print("Tests failed:", len(test_conversations) - passed)
# Step 8: Print completion message

print("\nScam detection analysis completed.")
print("Results saved to:", output_file)