package com.example.scamshield

import com.example.scamshield.callblocking.shouldBlockCall
import com.example.scamshield.detection.ScamDetectionResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CallBlockingPolicyTest {
    @Test
    fun blocksScamResult() {
        assertTrue(shouldBlockCall(result(isScam = true)))
    }

    @Test
    fun blocksAiGeneratedResult() {
        assertTrue(shouldBlockCall(result(isAiGenerated = true)))
    }

    @Test
    fun allowsResultWithNeitherFlag() {
        assertFalse(shouldBlockCall(result()))
    }

    private fun result(
        isScam: Boolean = false,
        isAiGenerated: Boolean = false
    ) = ScamDetectionResult(
        isScam = isScam,
        isAiGenerated = isAiGenerated,
        confidence = 0.2f,
        classification = "TEST"
    )
}
