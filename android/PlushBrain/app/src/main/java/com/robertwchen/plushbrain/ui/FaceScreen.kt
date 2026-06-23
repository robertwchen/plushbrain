package com.robertwchen.plushbrain.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.robertwchen.plushbrain.core.PlushState
import com.robertwchen.plushbrain.state.PlushUiState
import com.robertwchen.plushbrain.ui.theme.PlushAmber
import com.robertwchen.plushbrain.ui.theme.PlushCream
import com.robertwchen.plushbrain.ui.theme.PlushDeep
import com.robertwchen.plushbrain.ui.theme.PlushInk
import com.robertwchen.plushbrain.ui.theme.PlushMint
import com.robertwchen.plushbrain.ui.theme.PlushNight
import com.robertwchen.plushbrain.ui.theme.PlushPink
import com.robertwchen.plushbrain.ui.theme.PlushRose
import com.robertwchen.plushbrain.ui.theme.PlushSky

/**
 * The plush's "face": a full-screen, state-driven animated character plus the
 * caption and (in debug mode) a text box to talk to it. Long-press anywhere to
 * open the hidden Admin screen.
 */
@Composable
fun FaceScreen(
    state: PlushUiState,
    onSubmit: (String) -> Unit,
    onOpenAdmin: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PlushDeep, PlushNight)))
            .pointerInput(Unit) {
                detectTapGestures(onLongPress = { onOpenAdmin() })
            },
    ) {
        // Subtle admin hint / entry point.
        TextButton(
            onClick = onOpenAdmin,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(8.dp),
        ) {
            Text("⚙", color = PlushCream.copy(alpha = 0.35f), fontSize = 20.sp)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = state.sealName,
                color = PlushCream,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
            )

            AnimatedFace(
                state = state.state,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .aspectRatio(1f),
            )

            Text(
                text = statusLabel(state.state),
                color = accentFor(state.state),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )

            Box(modifier = Modifier.padding(top = 16.dp)) {
                val caption = when {
                    state.errorMessage != null -> state.errorMessage
                    state.replyText.isNotBlank() -> state.replyText
                    state.userText.isNotBlank() -> "You: ${state.userText}"
                    else -> "Say hi to ${state.sealName}!"
                }
                Text(
                    text = caption,
                    color = if (state.errorMessage != null) PlushRose else PlushCream,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 26.sp,
                )
            }
        }

        if (state.micMode == "text_debug") {
            DebugInput(
                onSubmit = onSubmit,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(16.dp),
            )
        }
    }
}

@Composable
private fun DebugInput(onSubmit: (String) -> Unit, modifier: Modifier = Modifier) {
    var text by remember { mutableStateOf("") }
    val send = {
        if (text.isNotBlank()) {
            onSubmit(text.trim())
            text = ""
        }
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text("Type to talk…") },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
            keyboardActions = KeyboardActions(onSend = { send() }),
        )
        Button(onClick = send, shape = RoundedCornerShape(24.dp)) {
            Text("Send")
        }
    }
}

@Composable
private fun AnimatedFace(state: PlushState, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "face")
    val breath by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Reverse),
        label = "breath",
    )
    val talk by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(170, easing = LinearEasing), RepeatMode.Reverse),
        label = "talk",
    )
    val think by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart),
        label = "think",
    )
    val blinkPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing), RepeatMode.Restart),
        label = "blink",
    )

    val accent = accentFor(state)

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val baseR = size.minDimension * 0.34f

        // Soft glow halo.
        drawCircle(
            color = accent.copy(alpha = 0.10f + 0.06f * breath),
            radius = baseR * 1.7f,
            center = Offset(cx, cy),
        )

        // Gentle breathing only while idle/sleeping.
        val r = if (state == PlushState.IDLE) baseR * (1f + 0.02f * breath) else baseR

        // Head.
        drawCircle(color = PlushCream, radius = r, center = Offset(cx, cy))

        // Cheeks.
        val cheekAlpha = if (state == PlushState.TALKING) 0.7f else 0.45f
        drawCircle(PlushPink.copy(alpha = cheekAlpha), r * 0.17f, Offset(cx - r * 0.52f, cy + r * 0.24f))
        drawCircle(PlushPink.copy(alpha = cheekAlpha), r * 0.17f, Offset(cx + r * 0.52f, cy + r * 0.24f))

        // Eyes.
        val eyeY = cy - r * 0.12f
        val eyeDx = r * 0.42f
        val eyeR = r * 0.13f
        val blinking = state != PlushState.IDLE && blinkPhase > 0.95f
        drawEye(Offset(cx - eyeDx, eyeY), eyeR, state, blinking)
        drawEye(Offset(cx + eyeDx, eyeY), eyeR, state, blinking)

        // Nose.
        drawCircle(PlushPink, r * 0.07f, Offset(cx, cy + r * 0.16f))

        // Mouth.
        drawMouth(Offset(cx, cy + r * 0.34f), r, state, talk)

        // Thinking dots above the head.
        if (state == PlushState.THINKING) {
            val dotY = cy - r * 1.25f
            for (i in 0..2) {
                val phase = (think + i * 0.18f) % 1f
                val bob = -r * 0.08f * kotlin.math.sin(phase * Math.PI).toFloat()
                drawCircle(
                    color = PlushAmber.copy(alpha = 0.5f + 0.5f * (1f - phase)),
                    radius = r * 0.06f,
                    center = Offset(cx + (i - 1) * r * 0.22f, dotY + bob),
                )
            }
        }
    }
}

private fun DrawScope.drawEye(center: Offset, eyeR: Float, state: PlushState, blinking: Boolean) {
    val stroke = Stroke(width = eyeR * 0.5f, cap = StrokeCap.Round)
    when {
        // Closed / sleepy / mid-blink: a calm downward curve.
        blinking || state == PlushState.IDLE -> {
            drawArc(
                color = PlushInk,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(center.x - eyeR, center.y - eyeR),
                size = Size(eyeR * 2, eyeR * 2),
                style = stroke,
            )
        }
        // Happy upward arcs while talking.
        state == PlushState.TALKING -> {
            drawArc(
                color = PlushInk,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(center.x - eyeR, center.y - eyeR * 0.4f),
                size = Size(eyeR * 2, eyeR * 2),
                style = stroke,
            )
        }
        // Open, bright eyes (listening / thinking / error).
        else -> {
            drawCircle(PlushInk, eyeR, center)
            drawCircle(Color.White, eyeR * 0.34f, Offset(center.x - eyeR * 0.3f, center.y - eyeR * 0.3f))
        }
    }
}

private fun DrawScope.drawMouth(center: Offset, r: Float, state: PlushState, talk: Float) {
    val w = r * 0.5f
    when (state) {
        PlushState.TALKING -> {
            val h = r * (0.10f + 0.26f * talk)
            drawOval(
                color = PlushInk,
                topLeft = Offset(center.x - w * 0.5f, center.y - h * 0.5f),
                size = Size(w, h),
            )
        }
        PlushState.ERROR -> {
            // Small frown.
            drawArc(
                color = PlushInk,
                startAngle = 200f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(center.x - w * 0.5f, center.y),
                size = Size(w, w * 0.6f),
                style = Stroke(width = r * 0.06f, cap = StrokeCap.Round),
            )
        }
        else -> {
            // Gentle smile.
            drawArc(
                color = PlushInk,
                startAngle = 20f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(center.x - w * 0.5f, center.y - w * 0.3f),
                size = Size(w, w * 0.6f),
                style = Stroke(width = r * 0.06f, cap = StrokeCap.Round),
            )
        }
    }
}

private fun statusLabel(state: PlushState): String = when (state) {
    PlushState.IDLE -> "Sleeping  •  zzz"
    PlushState.LISTENING -> "Listening…"
    PlushState.THINKING -> "Thinking…"
    PlushState.TALKING -> "Talking"
    PlushState.ERROR -> "Oops"
}

private fun accentFor(state: PlushState): Color = when (state) {
    PlushState.IDLE -> PlushSky
    PlushState.LISTENING -> PlushSky
    PlushState.THINKING -> PlushAmber
    PlushState.TALKING -> PlushMint
    PlushState.ERROR -> PlushRose
}
