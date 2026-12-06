package com.fox.f0x

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Background = Color(0xFF050A13)
private val Panel = Color(0xFF0C1626)
private val ElectricBlue = Color(0xFF087DFF)
private val IceBlue = Color(0xFF8CEBFF)
private val White = Color(0xFFF1F7FF)
private val Muted = Color(0xFF8295AD)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                ConversationScreen()
            }
        }
    }
}

@Composable
fun F0XApp() {
    var listening by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "F0X",
                color = IceBlue,
                fontSize = 34.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 8.sp
            )

            Text(
                text = "YOUR PERSONAL INTELLIGENCE",
                color = Muted,
                fontSize = 10.sp,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            FoxAvatar(
                modifier = Modifier.size(270.dp)
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = if (listening) "I'M LISTENING" else "SYSTEM READY",
                color = IceBlue,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (listening)
                    "Go ahead. I'm paying attention."
                else
                    "Your phone. Your intelligence. Your rules.",
                color = Muted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { listening = !listening },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricBlue,
                    contentColor = White
                )
            ) {
                Text(
                    text = if (listening) "STOP LISTENING" else "TALK TO F0X",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Panel)
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatusItem("AI ENGINE", "NOT CONNECTED")
                StatusItem("VOICE", "NOT CONNECTED")
                StatusItem("MEMORY", "READY")
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "F0X  •  VERSION 0.1.0",
                color = Muted,
                fontSize = 10.sp,
                letterSpacing = 2.sp
            )
        }
    }
}

@Composable
fun StatusItem(title: String, status: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = title,
            color = Muted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = status,
            color = IceBlue,
            fontSize = 8.sp
        )
    }
}

@Composable
fun FoxAvatar(modifier: Modifier = Modifier) {

    val transition = rememberInfiniteTransition(label = "fox")

    val blink by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 4200
                1f at 0
                1f at 3500
                0.08f at 3570
                1f at 3640
            }
        ),
        label = "blink"
    )

    val breathing by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.025f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing"
    )

    Canvas(
        modifier = modifier.graphicsLayer {
            scaleX = breathing
            scaleY = breathing
        }
    ) {
        val w = size.width
        val h = size.height
        val cx = w / 2f

        // Main geometric fox silhouette
        val face = Path().apply {
            moveTo(cx, h * 0.10f)
            lineTo(w * 0.12f, h * 0.02f)
            lineTo(w * 0.19f, h * 0.43f)
            lineTo(w * 0.25f, h * 0.73f)
            lineTo(cx, h * 0.96f)
            lineTo(w * 0.75f, h * 0.73f)
            lineTo(w * 0.81f, h * 0.43f)
            lineTo(w * 0.88f, h * 0.02f)
            close()
        }

        drawPath(
            path = face,
            color = Color(0xFF09172B)
        )

        drawPath(
            path = face,
            color = ElectricBlue,
            style = Stroke(width = w * 0.018f)
        )

        // Ice-blue inner facial geometry
        val leftInner = Path().apply {
            moveTo(cx, h * 0.16f)
            lineTo(w * 0.23f, h * 0.13f)
            lineTo(w * 0.32f, h * 0.46f)
            lineTo(cx, h * 0.35f)
            close()
        }

        val rightInner = Path().apply {
            moveTo(cx, h * 0.16f)
            lineTo(w * 0.77f, h * 0.13f)
            lineTo(w * 0.68f, h * 0.46f)
            lineTo(cx, h * 0.35f)
            close()
        }

        drawPath(leftInner, Color(0xFF102E4C))
        drawPath(rightInner, Color(0xFF102E4C))

        // Animated glowing eyes
        val eyeHeight = h * 0.075f * blink

        drawRoundRect(
            color = ElectricBlue.copy(alpha = 0.3f),
            topLeft = androidx.compose.ui.geometry.Offset(
                w * 0.27f, h * 0.44f
            ),
            size = androidx.compose.ui.geometry.Size(
                w * 0.25f, h * 0.11f
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.05f)
        )

        drawRoundRect(
            color = IceBlue,
            topLeft = androidx.compose.ui.geometry.Offset(
                w * 0.29f, h * 0.46f + (h * 0.075f - eyeHeight) / 2f
            ),
            size = androidx.compose.ui.geometry.Size(
                w * 0.20f, eyeHeight
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.04f)
        )

        drawRoundRect(
            color = ElectricBlue.copy(alpha = 0.3f),
            topLeft = androidx.compose.ui.geometry.Offset(
                w * 0.48f, h * 0.44f
            ),
            size = androidx.compose.ui.geometry.Size(
                w * 0.25f, h * 0.11f
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.05f)
        )

        drawRoundRect(
            color = IceBlue,
            topLeft = androidx.compose.ui.geometry.Offset(
                w * 0.51f, h * 0.46f + (h * 0.075f - eyeHeight) / 2f
            ),
            size = androidx.compose.ui.geometry.Size(
                w * 0.20f, eyeHeight
            ),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.04f)
        )

        // Central muzzle and nose
        drawLine(
            color = ElectricBlue,
            start = androidx.compose.ui.geometry.Offset(cx, h * 0.36f),
            end = androidx.compose.ui.geometry.Offset(cx, h * 0.69f),
            strokeWidth = w * 0.012f
        )

        drawCircle(
            color = IceBlue,
            radius = w * 0.022f,
            center = androidx.compose.ui.geometry.Offset(cx, h * 0.67f)
        )

        // Mouth foundation
        val mouth = Path().apply {
            moveTo(cx, h * 0.69f)
            lineTo(w * 0.42f, h * 0.75f)
            lineTo(cx, h * 0.78f)
            lineTo(w * 0.58f, h * 0.75f)
        }

        drawPath(
            path = mouth,
            color = IceBlue,
            style = Stroke(
                width = w * 0.013f,
                cap = StrokeCap.Round
            )
        )

        // Lower jaw outline
        drawLine(
            color = ElectricBlue,
            start = androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.78f),
            end = androidx.compose.ui.geometry.Offset(cx, h * 0.92f),
            strokeWidth = w * 0.012f
        )

        drawLine(
            color = ElectricBlue,
            start = androidx.compose.ui.geometry.Offset(cx, h * 0.92f),
            end = androidx.compose.ui.geometry.Offset(w * 0.66f, h * 0.78f),
            strokeWidth = w * 0.012f
        )
    }
}
