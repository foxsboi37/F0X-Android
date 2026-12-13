package com.fox.f0x

import android.animation.ValueAnimator
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

private val ElectricBlue = Color(0xFF087DFF)
private val IceBlue = Color(0xFF8CEBFF)

enum class FoxExpression {
    IDLE,
    LISTENING,
    THINKING,
    SPEAKING,
    HAPPY,
    LAUGHING,
    CURIOUS,
    CONFUSED,
    CONCERNED,
    SERIOUS,
    EXCITED,
    RESTING,
    ATTENTION,
    ERROR
}

enum class FoxMouthPose {
    CLOSED,
    SLIGHTLY_OPEN,
    WIDE_OPEN,
    ROUNDED,
    NARROW
}

@Composable
fun FoxAvatar(
    modifier: Modifier = Modifier,
    expression: FoxExpression = FoxExpression.IDLE,
    mouthPose: FoxMouthPose = FoxMouthPose.CLOSED,
    mouthAmplitude: Float = 0f
) {
    val motionEnabled = ValueAnimator.areAnimatorsEnabled()
    val (blink, breathing, animatedEarTwitch) = if (motionEnabled) {
        val transition = rememberInfiniteTransition(label = "fox-idle")
        val blink by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 5_200
                    1f at 0
                    1f at 3_900
                    0.06f at 3_960
                    1f at 4_030
                    1f at 5_200
                }
            ),
            label = "blink"
        )
        val breathing by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.018f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2_500),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breathing"
        )
        val earTwitch by transition.animateFloat(
            initialValue = 0f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 6_000
                    0f at 0
                    0f at 2_700
                    1f at 2_850
                    0f at 3_100
                    0f at 6_000
                }
            ),
            label = "ear-twitch"
        )
        Triple(blink, breathing, earTwitch)
    } else {
        Triple(1f, 1f, 0f)
    }

    val earTwitch = if (
        expression == FoxExpression.IDLE || expression == FoxExpression.RESTING
    ) animatedEarTwitch else 0f
    val listeningLift by animateFloatAsState(
        targetValue = if (
            motionEnabled && expression in setOf(
                FoxExpression.LISTENING,
                FoxExpression.ATTENTION,
                FoxExpression.CURIOUS
            )
        ) -5f else 0f,
        animationSpec = tween(220),
        label = "listening-ears"
    )
    val thinkingGaze by animateFloatAsState(
        targetValue = if (motionEnabled) {
            when (expression) {
                FoxExpression.THINKING -> 0.018f
                FoxExpression.CURIOUS -> -0.018f
                FoxExpression.CONFUSED -> 0.012f
                else -> 0f
            }
        } else {
            0f
        },
        animationSpec = tween(220),
        label = "thinking-gaze"
    )
    val headTilt by animateFloatAsState(
        targetValue = if (motionEnabled) {
            when (expression) {
                FoxExpression.CURIOUS -> -2.5f
                FoxExpression.CONFUSED -> 2f
                FoxExpression.THINKING -> 1f
                else -> 0f
            }
        } else {
            0f
        },
        animationSpec = tween(260),
        label = "head-tilt"
    )
    val faceDescription = when (expression) {
        FoxExpression.IDLE -> "F0X, calm and alert"
        FoxExpression.LISTENING -> "F0X, listening"
        FoxExpression.THINKING -> "F0X, thinking"
        FoxExpression.SPEAKING -> "F0X, speaking"
        FoxExpression.HAPPY -> "F0X, happy"
        FoxExpression.LAUGHING -> "F0X, laughing"
        FoxExpression.CURIOUS -> "F0X, curious"
        FoxExpression.CONFUSED -> "F0X, confused"
        FoxExpression.CONCERNED -> "F0X, concerned"
        FoxExpression.SERIOUS -> "F0X, serious"
        FoxExpression.EXCITED -> "F0X, excited"
        FoxExpression.RESTING -> "F0X, resting"
        FoxExpression.ATTENTION -> "F0X, attentive"
        FoxExpression.ERROR -> "F0X, reporting an error"
    }

    Canvas(
        modifier = modifier
            .graphicsLayer {
                scaleX = breathing
                scaleY = breathing
                rotationZ = headTilt
            }
            .semantics { contentDescription = faceDescription }
    ) {
        val w = size.width
        val h = size.height
        val centerX = w / 2f
        val line = w * 0.012f
        val leftEarPivot = Offset(w * 0.27f, h * 0.34f)
        val rightEarPivot = Offset(w * 0.73f, h * 0.34f)
        val attentiveTilt = listeningLift +
            if (expression == FoxExpression.ATTENTION) -2.5f else 0f

        val leftEar = Path().apply {
            moveTo(w * 0.27f, h * 0.43f)
            lineTo(w * 0.08f, h * 0.035f)
            lineTo(w * 0.44f, h * 0.22f)
            lineTo(w * 0.40f, h * 0.47f)
            close()
        }
        val rightEar = Path().apply {
            moveTo(w * 0.73f, h * 0.43f)
            lineTo(w * 0.92f, h * 0.035f)
            lineTo(w * 0.56f, h * 0.22f)
            lineTo(w * 0.60f, h * 0.47f)
            close()
        }
        val leftEarAngle = attentiveTilt - earTwitch * 1.5f
        val rightEarAngle = -attentiveTilt + earTwitch * 1.5f

        rotate(leftEarAngle, leftEarPivot) {
            drawPath(leftEar, color = Color(0xFF0A1B31))
            drawPath(leftEar, color = ElectricBlue, style = Stroke(width = line * 1.5f))
        }
        rotate(rightEarAngle, rightEarPivot) {
            drawPath(rightEar, color = Color(0xFF0A1B31))
            drawPath(rightEar, color = ElectricBlue, style = Stroke(width = line * 1.5f))
        }

        val face = Path().apply {
            moveTo(centerX, h * 0.17f)
            lineTo(w * 0.77f, h * 0.25f)
            lineTo(w * 0.88f, h * 0.48f)
            lineTo(w * 0.75f, h * 0.77f)
            lineTo(centerX, h * 0.96f)
            lineTo(w * 0.25f, h * 0.77f)
            lineTo(w * 0.12f, h * 0.48f)
            lineTo(w * 0.23f, h * 0.25f)
            close()
        }
        drawPath(face, color = Color(0xFF081426))
        drawPath(face, color = ElectricBlue, style = Stroke(width = line * 1.7f))

        val leftFacet = Path().apply {
            moveTo(centerX, h * 0.19f)
            lineTo(w * 0.25f, h * 0.28f)
            lineTo(w * 0.34f, h * 0.58f)
            lineTo(centerX, h * 0.48f)
            close()
        }
        val rightFacet = Path().apply {
            moveTo(centerX, h * 0.19f)
            lineTo(w * 0.75f, h * 0.28f)
            lineTo(w * 0.66f, h * 0.58f)
            lineTo(centerX, h * 0.48f)
            close()
        }
        drawPath(leftFacet, Color(0xFF102C49))
        drawPath(rightFacet, Color(0xFF102C49))
        drawLine(
            color = Color(0xFF2D9EFF).copy(alpha = 0.7f),
            start = Offset(centerX, h * 0.20f),
            end = Offset(centerX, h * 0.84f),
            strokeWidth = line
        )

        val eyeOpenness = if (expression == FoxExpression.RESTING) 0.55f else 1f
        val eyeTop = h * 0.43f +
            (h * 0.07f - h * 0.07f * blink * eyeOpenness) / 2f
        val eyeHeight = (h * 0.07f * blink * eyeOpenness).coerceAtLeast(h * 0.008f)
        val eyeShift = thinkingGaze * w
        val eyeColor = if (expression in setOf(FoxExpression.CONCERNED, FoxExpression.ERROR)) {
            Color(0xFF62DFFF)
        } else {
            IceBlue
        }

        drawRoundRect(
            color = ElectricBlue.copy(alpha = 0.24f),
            topLeft = Offset(w * 0.22f, h * 0.405f),
            size = Size(w * 0.27f, h * 0.12f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.045f)
        )
        drawRoundRect(
            color = ElectricBlue.copy(alpha = 0.24f),
            topLeft = Offset(w * 0.51f, h * 0.405f),
            size = Size(w * 0.27f, h * 0.12f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.045f)
        )
        drawRoundRect(
            color = eyeColor,
            topLeft = Offset(w * 0.255f + eyeShift, eyeTop),
            size = Size(w * 0.20f, eyeHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.035f)
        )
        drawRoundRect(
            color = eyeColor,
            topLeft = Offset(w * 0.545f + eyeShift, eyeTop),
            size = Size(w * 0.20f, eyeHeight),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.035f)
        )

        val browColor = Color(0xFF62CFFF)
        val leftBrow = Path().apply {
            moveTo(w * 0.25f, h * 0.385f)
            quadraticTo(
                w * 0.36f,
                h * when (expression) {
                    FoxExpression.CONCERNED, FoxExpression.ERROR -> 0.355f
                    FoxExpression.CONFUSED, FoxExpression.CURIOUS -> 0.34f
                    FoxExpression.SERIOUS -> 0.39f
                    else -> 0.37f
                },
                w * 0.48f,
                h * 0.405f
            )
        }
        val rightBrow = Path().apply {
            moveTo(w * 0.52f, h * 0.405f)
            quadraticTo(
                w * 0.64f,
                h * when (expression) {
                    FoxExpression.CONCERNED, FoxExpression.ERROR -> 0.355f
                    FoxExpression.CONFUSED, FoxExpression.CURIOUS -> 0.34f
                    FoxExpression.SERIOUS -> 0.39f
                    else -> 0.37f
                },
                w * 0.75f,
                h * 0.385f
            )
        }
        drawPath(leftBrow, browColor, style = Stroke(width = line * 1.4f, cap = StrokeCap.Round))
        drawPath(rightBrow, browColor, style = Stroke(width = line * 1.4f, cap = StrokeCap.Round))

        drawLine(
            color = IceBlue.copy(alpha = 0.85f),
            start = Offset(centerX, h * 0.49f),
            end = Offset(centerX, h * 0.67f),
            strokeWidth = line
        )
        drawCircle(
            color = IceBlue,
            radius = w * 0.023f,
            center = Offset(centerX, h * 0.66f)
        )
        drawLine(
            color = Color(0xFF338FCC),
            start = Offset(w * 0.18f, h * 0.59f),
            end = Offset(w * 0.34f, h * 0.65f),
            strokeWidth = line
        )
        drawLine(
            color = Color(0xFF338FCC),
            start = Offset(w * 0.82f, h * 0.59f),
            end = Offset(w * 0.66f, h * 0.65f),
            strokeWidth = line
        )

        val mouthOpening = resolveMouthOpening(expression, mouthPose, mouthAmplitude)

        if (mouthOpening > 0f) {
            val mouthWidth = w * when {
                mouthPose == FoxMouthPose.ROUNDED -> 0.13f
                mouthPose == FoxMouthPose.WIDE_OPEN -> 0.23f
                mouthPose == FoxMouthPose.NARROW -> 0.11f
                expression == FoxExpression.LAUGHING -> 0.22f
                else -> 0.18f
            }
            val mouthHeight = h * (0.012f + 0.075f * mouthOpening)
            drawRoundRect(
                color = Color(0xFF04101D),
                topLeft = Offset(centerX - mouthWidth / 2f, h * 0.715f - mouthHeight / 2f),
                size = Size(mouthWidth, mouthHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(mouthWidth * 0.45f)
            )
            drawRoundRect(
                color = IceBlue,
                topLeft = Offset(centerX - mouthWidth / 2f, h * 0.715f - mouthHeight / 2f),
                size = Size(mouthWidth, mouthHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(mouthWidth * 0.45f),
                style = Stroke(width = line)
            )
        } else {
            val mouth = Path().apply {
                moveTo(w * 0.39f, h * 0.72f)
                quadraticTo(
                    centerX,
                    h * if (
                        expression in setOf(FoxExpression.HAPPY, FoxExpression.EXCITED)
                    ) 0.80f else 0.76f,
                    w * 0.61f,
                    h * 0.72f
                )
            }
            drawPath(
                mouth,
                color = IceBlue,
                style = Stroke(width = line * 1.4f, cap = StrokeCap.Round)
            )
        }

        val jaw = Path().apply {
            moveTo(w * 0.34f, h * 0.79f)
            lineTo(centerX, h * 0.92f)
            lineTo(w * 0.66f, h * 0.79f)
        }
        drawPath(jaw, color = ElectricBlue, style = Stroke(width = line, cap = StrokeCap.Round))
    }
}

internal fun resolveMouthOpening(
    expression: FoxExpression,
    pose: FoxMouthPose,
    amplitude: Float
): Float {
    if (expression != FoxExpression.SPEAKING && expression != FoxExpression.LAUGHING) return 0f
    val poseOpening = when (pose) {
        FoxMouthPose.CLOSED -> 0f
        FoxMouthPose.SLIGHTLY_OPEN -> 0.25f
        FoxMouthPose.WIDE_OPEN -> 0.72f
        FoxMouthPose.ROUNDED -> 0.52f
        FoxMouthPose.NARROW -> 0.18f
    }
    return maxOf(poseOpening, amplitude.coerceIn(0f, 1f))
}
