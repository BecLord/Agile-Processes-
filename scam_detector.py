# Scam Shield - Agile Processes
# Reusable scam detection module

import re

# Suspicious phrases and their risk scores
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