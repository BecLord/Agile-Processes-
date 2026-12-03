package com.example.scamshield.detection

class MockScamDetectionEngine : ScamDetectionEngine {

    private val huggingFaceDetector = HuggingFaceScamDetector()

    override fun analyseCall(
        phoneNumber: String,
        callAudioPath: String?
    ): ScamDetectionResult {
        return huggingFaceDetector.analyseCall(phoneNumber, callAudioPath)
    }
}
