package com.fox.f0x

import org.junit.Assert.assertEquals
import org.junit.Test

class FoxAvatarTest {
    @Test
    fun mouthRemainsClosedOutsideSpeakingStates() {
        assertEquals(
            0f,
            resolveMouthOpening(FoxExpression.IDLE, FoxMouthPose.WIDE_OPEN, 1f),
            0f
        )
    }

    @Test
    fun closedVisemeUsesAudioAmplitudeWhenSpeaking() {
        assertEquals(
            0.6f,
            resolveMouthOpening(FoxExpression.SPEAKING, FoxMouthPose.CLOSED, 0.6f),
            0f
        )
    }

    @Test
    fun explicitVisemeIsUsedWhenAudioAmplitudeIsSilent() {
        assertEquals(
            0.52f,
            resolveMouthOpening(FoxExpression.SPEAKING, FoxMouthPose.ROUNDED, 0f),
            0f
        )
    }

    @Test
    fun narrowVisemeHasItsOwnOpening() {
        assertEquals(
            0.18f,
            resolveMouthOpening(FoxExpression.SPEAKING, FoxMouthPose.NARROW, 0f),
            0f
        )
    }

    @Test
    fun audioAmplitudeIsClamped() {
        assertEquals(
            1f,
            resolveMouthOpening(FoxExpression.SPEAKING, FoxMouthPose.CLOSED, 2f),
            0f
        )
    }
}
