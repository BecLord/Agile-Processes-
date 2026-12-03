# Scam Shield - Agile Processes
# Scam detection using Speech-to-Text transcription
# Rule-based scam warning prototype

from pathlib import Path
from scam_text_analyzer import analyse_transcription
from scam_text_pipeline import process_transcriptions

input_folder = Path("dataset/processed")
output_folder = Path("results")
output_file = output_folder / "scam_detection_results.csv"

print("SCAM SHIELD - TRANSCRIPTION SCAM DETECTION")
results = process_transcriptions(input_folder, output_file)
print("Total transcription files:", len(results))


for result in results:
    print("\nRecording:", result["filename"])
    print("Risk Level:", result["risk_level"])
    print("Risk Score:", result["risk_score"])
    print("Detected phrases:", result["detected_phrases"])


# Test with additional simulated conversations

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
# Print completion message

print("\nScam detection analysis completed.")
print("Results saved to:", output_file)