package com.example.scamshield.detection

/**
 * ScamDetectionResult
 *
 * Encapsulates classification results returned from Hugging Face model inference.
 *
 * @param isScam Whether the call is flagged as a scam.
 * @param isAiGenerated Whether the voice is detected as AI-generated.
 * @param confidence Confidence score between 0.0 and 1.0.
 * @param scamPercentage Calculated scam likelihood percentage (e.g., 80 for "80% likely to be a scam call").
 * @param scamLikelihoodMessage Formatted user message, e.g., "80% likely to be a scam call".
 * @param classification Text label ("SCAM", "AI-GENERATED", "SUSPICIOUS", "SAFE").
 * @param huggingFaceRepo The Hugging Face model repository ID.
 */
data class ScamDetectionResult(
    val isScam: Boolean,
    val isAiGenerated: Boolean,
    val confidence: Float,
    val scamPercentage: Int = (confidence * 100).toInt(),
    val scamLikelihoodMessage: String = "${(confidence * 100).toInt()}% likely to be a scam call",
    val classification: String,
    val huggingFaceRepo: String = "Ibrahim2017/scam-shield-logistic-regression"
)

interface ScamDetectionEngine {
    fun analyseCall(
        phoneNumber: String,
        callAudioPath: String?
    ): ScamDetectionResult
}

interface ScamDetection : ScamDetectionEngine
