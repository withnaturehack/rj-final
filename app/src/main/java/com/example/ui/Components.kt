package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Caveat
import com.example.ui.theme.CormorantGaramond
import com.example.ui.theme.EbGaramond
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalDensitySpecs
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

// --- 1. WaxSeal Component ---
@Composable
fun WaxSeal(
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    isDarkTheme: Boolean = false,
    text: String = "R&J",
    pulsing: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "WaxSealGlow")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = if (pulsing) 1.04f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "WaxSealScale"
    )
    val glowOpacity by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = if (pulsing) 0.7f else 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "WaxSealGlowOpacity"
    )

    // Colors mapping to tokens
    val baseColor = if (isDarkTheme) Color(0xFFA03838) else Color(0xFF2E4A12)
    val deepColor = if (isDarkTheme) Color(0xFF722525) else Color(0xFF1C3008)
    val glowColor = if (isDarkTheme) Color(0xFFC84848) else Color(0xFF537A22)

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .scale(scale)
    ) {
        // Glowing Aura Behind the seal
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = glowColor,
                radius = size.toPx() / 1.8f,
                alpha = glowOpacity * 0.25f
            )
        }

        // Procedural Wax Shape (irregular organic circle)
        Canvas(modifier = Modifier.size(size * 0.9f)) {
            val center = Offset(size.toPx() * 0.45f, size.toPx() * 0.45f)
            val radius = size.toPx() * 0.38f
            val path = Path()

            // Draw irregular circle using sine waves
            val pointsCount = 36
            for (i in 0 until pointsCount) {
                val angle = (i * 2 * PI / pointsCount).toFloat()
                // Seed a wave to make it look melted and organic
                val offsetMult = 1f + 0.08f * sin(angle * 5) + 0.03f * cos(angle * 12)
                val currentRadius = radius * offsetMult
                val x = center.x + currentRadius * cos(angle)
                val y = center.y + currentRadius * sin(angle)
                if (i == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }
            path.close()

            // Drawing the melted wax outer boundary
            drawPath(
                path = path,
                brush = Brush.radialGradient(
                    colors = listOf(baseColor, deepColor),
                    center = center,
                    radius = radius * 1.2f
                )
            )

            // Inner stamp rim
            drawCircle(
                color = deepColor,
                radius = radius * 0.75f,
                center = center,
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                color = baseColor,
                radius = radius * 0.72f,
                center = center,
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // Embossed Inner Monogram or Emblem
        Text(
            text = text,
            fontFamily = CormorantGaramond,
            fontSize = (size.value * 0.28).sp,
            fontWeight = FontWeight.Bold,
            fontStyle = FontStyle.Italic,
            color = if (isDarkTheme) Color(0xFFF0E6CC).copy(alpha = 0.85f) else Color(0xFFEDE2C6).copy(alpha = 0.85f),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .shadow(elevation = 1.dp, shape = CircleShape)
        )
    }
}

// --- 2. PaperNoise Modifier / Overlay ---
fun Modifier.paperNoise(opacity: Float = 0.04f): Modifier = this.drawBehind {
    val sizeX = size.width
    val sizeY = size.height
    val random = Random(42) // Consistent seeding for beautiful visual rhythm

    // Draw dynamic parchment/speckle textures
    for (i in 0..180) {
        val px = random.nextFloat() * sizeX
        val py = random.nextFloat() * sizeY
        val radius = random.nextFloat() * 2f + 0.5f
        val color = if (random.nextBoolean()) Color(0xFF2A2518) else Color(0xFFFAF5EB)
        drawCircle(
            color = color,
            radius = radius,
            center = Offset(px, py),
            alpha = random.nextFloat() * opacity
        )
    }
}

// --- 3. OrnamentDivider Component ---
@Composable
fun OrnamentDivider(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.15f)
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(18.dp)
    ) {
        val width = size.width
        val height = size.height
        val centerY = height / 2

        // Thin elegant line
        drawLine(
            color = color,
            start = Offset(0f, centerY),
            end = Offset(width, centerY),
            strokeWidth = 1.dp.toPx()
        )

        // Center visual motif (embossed diamond and circles)
        val center = Offset(width / 2, centerY)
        drawCircle(
            color = color,
            radius = 4.dp.toPx(),
            center = center
        )
        drawCircle(
            color = color,
            radius = 2.dp.toPx(),
            center = Offset(center.x - 12.dp.toPx(), centerY)
        )
        drawCircle(
            color = color,
            radius = 2.dp.toPx(),
            center = Offset(center.x + 12.dp.toPx(), centerY)
        )
    }
}

// --- 4. MonoLabel Component ---
@Composable
fun MonoLabel(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
) {
    val specs = LocalDensitySpecs.current
    Text(
        text = text.uppercase(),
        fontFamily = JetBrainsMono,
        fontSize = specs.monoTextSize,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp,
        color = color,
        modifier = modifier
    )
}

// --- 5. PostmarkStamp / ArchetypeStamp ---
@Composable
fun PostmarkStamp(
    archetype: String,
    modifier: Modifier = Modifier,
    stampColor: Color = Color(0xFFAE8A4A).copy(alpha = 0.5f),
    rotation: Float = -12f
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .rotate(rotation)
            .border(2.dp, stampColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .background(stampColor.copy(alpha = 0.05f))
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "APPROVED R&J MATCHMAKING",
                fontFamily = JetBrainsMono,
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = stampColor,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = archetype.uppercase(),
                fontFamily = CormorantGaramond,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                color = stampColor,
                letterSpacing = 0.5.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "VERIFIED POSTMARK",
                fontFamily = JetBrainsMono,
                fontSize = 7.sp,
                color = stampColor
            )
        }
    }
}

// --- 6. Animated Envelope Opening Animation ---
@Composable
fun EnvelopeOpeningAnimation(
    modifier: Modifier = Modifier,
    onAnimationComplete: () -> Unit,
    letterText: String = "Hello Dear Friend",
    nickname: String = "Dearest"
) {
    var animationPhase by remember { mutableStateOf(0) } // 0: Sealed, 1: Seal crack, 2: Flap opening, 3: Letter rising, 4: Complete
    var triggerKey by remember { mutableStateOf(0) }
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

    LaunchedEffect(triggerKey) {
        animationPhase = 0
        // Automatically advance the opening phases
        kotlinx.coroutines.delay(800)
        animationPhase = 1 // Cracking seal
        kotlinx.coroutines.delay(800)
        animationPhase = 2 // Flap unfolding
        kotlinx.coroutines.delay(700)
        animationPhase = 3 // Letter rising
        kotlinx.coroutines.delay(1000)
        animationPhase = 4 // Completed
        onAnimationComplete()
    }

    val letterAlpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (animationPhase >= 3) 1f else 0f,
        animationSpec = tween(400, easing = androidx.compose.animation.core.EaseOut),
        label = "LetterAlpha"
    )
    val letterOffsetY by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (animationPhase >= 3) 0f else 30f,
        animationSpec = tween(400, easing = androidx.compose.animation.core.EaseOut),
        label = "LetterOffsetY"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(300.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .paperNoise(0.05f)
            .clickable {
                // Manual tap to reset and replay with haptic feedback
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                triggerKey++
            },
        contentAlignment = Alignment.Center
    ) {
        // Behind - Letter Rising Out
        Box(
            modifier = Modifier
                .width(240.dp)
                .height(180.dp)
                .graphicsLayer {
                    alpha = letterAlpha
                    translationY = letterOffsetY * density
                }
                .background(Color(0xFFFAF5EB))
                .shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(2.dp),
                    clip = false,
                    ambientColor = Color.Black.copy(alpha = 0.2f),
                    spotColor = Color.Black.copy(alpha = 0.4f)
                )
                .padding(12.dp)
                .align(Alignment.Center)
        ) {
            Column {
                Text(
                    text = "Dear $nickname,",
                    fontFamily = Caveat,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2A2518)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = letterText,
                    fontFamily = EbGaramond,
                    fontSize = 10.sp,
                    maxLines = 6,
                    color = Color(0xFF52493A)
                )
            }
        }

        // Foreground - Envelope Base & Flap
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Envelope body base
            val envPath = Path().apply {
                moveTo(20.dp.toPx(), h - 20.dp.toPx())
                lineTo(w - 20.dp.toPx(), h - 20.dp.toPx())
                lineTo(w - 20.dp.toPx(), h / 2)
                lineTo(20.dp.toPx(), h / 2)
                close()
            }
            drawPath(
                path = envPath,
                color = Color(0xFFEDE2C6)
            )

            // Envelope Flap
            if (animationPhase < 2) {
                // Sealed flap (pointing down)
                val flapPath = Path().apply {
                    moveTo(20.dp.toPx(), h / 2)
                    lineTo(w / 2, h * 0.82f)
                    lineTo(w - 20.dp.toPx(), h / 2)
                    close()
                }
                drawPath(
                    path = flapPath,
                    color = Color(0xFFE4D8BE)
                )
            } else {
                // Open flap (pointing up)
                val flapPath = Path().apply {
                    moveTo(20.dp.toPx(), h / 2)
                    lineTo(w / 2, h * 0.18f)
                    lineTo(w - 20.dp.toPx(), h / 2)
                    close()
                }
                drawPath(
                    path = flapPath,
                    color = Color(0xFFE4D8BE)
                )
            }
        }

        // Overlaying Wax Seal on top if not cracked
        if (animationPhase < 1) {
            WaxSeal(
                size = 64.dp,
                pulsing = true,
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (animationPhase == 1) {
            // Cracked seal representation
            Row(
                modifier = Modifier.align(Alignment.Center)
            ) {
                WaxSeal(size = 48.dp, pulsing = false, text = "R")
                Spacer(modifier = Modifier.width(4.dp))
                WaxSeal(size = 48.dp, pulsing = false, text = "J")
            }
        }
    }
}

// --- 7. Primary Button ---
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showSeal: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1.0f,
        label = "PrimaryButtonScale"
    )
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val specs = LocalDensitySpecs.current

    Button(
        onClick = {
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
            onClick()
        },
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(4.dp, RoundedCornerShape(8.dp)),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ),
        shape = RoundedCornerShape(8.dp),
        interactionSource = interactionSource
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showSeal) {
                WaxSeal(size = 24.dp, pulsing = false, modifier = Modifier.padding(end = 8.dp))
            }
            Text(
                text = text,
                fontFamily = CormorantGaramond,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// --- 8. Secondary Button ---
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1.0f,
        label = "SecondaryButtonScale"
    )
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current

    OutlinedButton(
        onClick = {
            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
            onClick()
        },
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.secondary
        ),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(8.dp),
        interactionSource = interactionSource
    ) {
        Text(
            text = text,
            fontFamily = CormorantGaramond,
            fontSize = 17.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// --- 9. Text Link Button ---
@Composable
fun TextLink(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        fontFamily = CormorantGaramond,
        fontSize = 16.sp,
        fontWeight = FontWeight.Medium,
        color = MaterialTheme.colorScheme.secondary,
        textDecoration = TextDecoration.Underline,
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(4.dp)
    )
}

// --- 10. Typing Indicator ---
@Composable
fun TypingIndicator(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFFAE8A4A) // Gold accent color
) {
    val transition = rememberInfiniteTransition(label = "Typing")
    
    val offset1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, delayMillis = 0, easing = androidx.compose.animation.core.EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "DotOffset1"
    )
    val offset2 by transition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, delayMillis = 150, easing = androidx.compose.animation.core.EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "DotOffset2"
    )
    val offset3 by transition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, delayMillis = 300, easing = androidx.compose.animation.core.EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "DotOffset3"
    )

    Row(
        modifier = modifier.padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Box(
            Modifier
                .offset(y = offset1.dp)
                .size(6.dp)
                .background(color, CircleShape)
        )
        Box(
            Modifier
                .offset(y = offset2.dp)
                .size(6.dp)
                .background(color, CircleShape)
        )
        Box(
            Modifier
                .offset(y = offset3.dp)
                .size(6.dp)
                .background(color, CircleShape)
        )
    }
}

// --- 11. Parchment Skeleton Modifier ---
@Composable
fun Modifier.parchmentSkeleton(
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(4.dp)
): Modifier {
    val transition = rememberInfiniteTransition(label = "Skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = androidx.compose.animation.core.EaseInOut),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Alpha"
    )
    return this
        .clip(shape)
        .background(Color(0xFFEFE6D0).copy(alpha = alpha)) // Soft pulsing parchment color
}
