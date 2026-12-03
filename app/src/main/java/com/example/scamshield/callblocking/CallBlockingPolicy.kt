package com.example.scamshield.callblocking

import com.example.scamshield.detection.ScamDetectionResult

internal fun shouldBlockCall(result: ScamDetectionResult): Boolean =
    result.isScam || result.isAiGenerated
