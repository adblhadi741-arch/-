package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import kotlin.math.sin

@Composable
fun CustomAvatarView(
    config: AvatarConfig,
    isSpeaking: Boolean,
    modifier: Modifier = Modifier
) {
    // Continuous idle breathing animation
    val infiniteTransition = rememberInfiniteTransition(label = "avatar_idle")
    val breathingY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathing_y"
    )

    // Animated mouth talking loop
    val mouthYScale by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "speaking_mouth"
    )

    // Periodic blinking eyes
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(isSpeaking) {
        while (true) {
            kotlinx.coroutines.delay((3000..6000).random().toLong())
            isBlinking = true
            kotlinx.coroutines.delay(120)
            isBlinking = false
        }
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Render theme background preview behind avatar
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(android.graphics.Color.parseColor(config.backgroundTheme.startHex)),
                            Color(android.graphics.Color.parseColor(config.backgroundTheme.endHex))
                        )
                    )
                )
        )

        // Glow mesh light center
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.15f), Color.Transparent),
                    center = Offset(size.width / 2, size.height / 2),
                    radius = size.width * 0.4f
                )
            )
        }

        // Main Avatar Drawing Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .graphicsLayer {
                    translationY = breathingY
                }
        ) {
            val cx = size.width / 2f
            val cy = size.height * 0.45f
            val faceRadius = cx * 0.38f

            // Parse hex colors safely
            val skinColor = Color(android.graphics.Color.parseColor(config.skinTone.hexColor))
            val outfitColor = Color(android.graphics.Color.parseColor(config.outfitColorHex))
            val hairColor = if (config.gender == GenderType.ROBOT) Color(0xFF37474F) else Color(0xFF263238)
            val eyeColor = Color(android.graphics.Color.parseColor(config.eyesStyle.hexColor))

            // 1. OUTFIT / SHOULDERS
            drawOutfit(cx, cy, faceRadius, config, outfitColor)

            // 2. FACE (Base Head)
            drawCircle(color = skinColor, center = Offset(cx, cy), radius = faceRadius)

            // 3. BEARD STYLE
            if (config.gender == GenderType.MALE && config.beardStyle != "NONE") {
                drawBeard(cx, cy, faceRadius, config.beardStyle, skinColor)
            }

            // 4. EYES
            drawEyes(cx, cy, faceRadius, eyeColor, isBlinking, config.gender)

            // 5. GLASSES
            if (config.wearGlasses) {
                drawGlasses(cx, cy, faceRadius)
            }

            // 6. MOUTH (Speaking vs Smiling)
            drawMouth(cx, cy, faceRadius, isSpeaking, mouthYScale)

            // 7. HAIRSTYLE / HEAD GARMENT
            drawHairstyle(cx, cy, faceRadius, config, hairColor)

            // Robot details
            if (config.gender == GenderType.ROBOT) {
                drawRobotAesthetics(cx, cy, faceRadius)
            }
        }
    }
}

private fun DrawScope.drawOutfit(
    cx: Float,
    cy: Float,
    faceRadius: Float,
    config: AvatarConfig,
    outfitColor: Color
) {
    val neckWidth = faceRadius * 0.35f
    val neckHeight = faceRadius * 0.45f
    val shoulderWidth = faceRadius * 2.5f
    val shoulderHeight = faceRadius * 1.5f

    // Neck
    drawRect(
        color = Color(android.graphics.Color.parseColor(config.skinTone.hexColor)).copy(alpha = 0.95f),
        topLeft = Offset(cx - (neckWidth / 2f), cy + (faceRadius * 0.7f)),
        size = Size(neckWidth, neckHeight)
    )

    // Shoulders path
    val shouldersPath = Path().apply {
        moveTo(cx - (shoulderWidth / 2f), size.height)
        quadraticTo(
            cx - (shoulderWidth * 0.4f), cy + faceRadius * 1.5f,
            cx, cy + faceRadius * 1.25f
        )
        quadraticTo(
            cx + (shoulderWidth * 0.4f), cy + faceRadius * 1.5f,
            cx + (shoulderWidth / 2f), size.height
        )
        close()
    }
    drawPath(path = shouldersPath, color = outfitColor)

    // Traditional Thobe collar detailing or Hoodie details
    if (config.outfit == OutfitType.THOBE) {
        // Pure gold or white lining
        drawLine(
            color = Color(0xFFD4AF37),
            start = Offset(cx, cy + faceRadius * 1.25f),
            end = Offset(cx, size.height),
            strokeWidth = 4f
        )
        // Elegant collar buttons
        drawCircle(color = Color(0xFFD4AF37), radius = 4f, center = Offset(cx, cy + faceRadius * 1.4f))
        drawCircle(color = Color(0xFFD4AF37), radius = 4f, center = Offset(cx, cy + faceRadius * 1.6f))
    } else if (config.outfit == OutfitType.SUIT) {
        // Suit lapels
        val lapelPath = Path().apply {
            moveTo(cx, cy + faceRadius * 1.35f)
            lineTo(cx - 30f, cy + faceRadius * 1.6f)
            lineTo(cx - neckWidth, size.height)
            lineTo(cx + neckWidth, size.height)
            lineTo(cx + 30f, cy + faceRadius * 1.6f)
            close()
        }
        drawPath(path = lapelPath, color = Color(0xFF1E293B)) // dark blazer vest

        // Red tie
        val tiePath = Path().apply {
            moveTo(cx - 8f, cy + faceRadius * 1.25f)
            lineTo(cx + 8f, cy + faceRadius * 1.25f)
            lineTo(cx + 12f, cy + faceRadius * 1.5f)
            lineTo(cx, cy + faceRadius * 1.9f)
            lineTo(cx - 12f, cy + faceRadius * 1.5f)
            close()
        }
        drawPath(path = tiePath, color = Color(0xFFEF4444))
    }
}

private fun DrawScope.drawEyes(
    cx: Float,
    cy: Float,
    faceRadius: Float,
    eyeColor: Color,
    isBlinking: Boolean,
    gender: GenderType
) {
    val eyeOffsetX = faceRadius * 0.35f
    val eyeOffsetY = faceRadius * 0.1f
    val eyeRadiusX = faceRadius * 0.11f
    val eyeRadiusY = faceRadius * 0.07f

    // Draw Left and Right Eyes
    listOf(cx - eyeOffsetX, cx + eyeOffsetX).forEach { eyeX ->
        if (isBlinking) {
            // Closed eye (sleek horizontal line)
            drawLine(
                color = Color(0xFF1E293B),
                start = Offset(eyeX - eyeRadiusX, cy - eyeOffsetY),
                end = Offset(eyeX + eyeRadiusX, cy - eyeOffsetY),
                strokeWidth = 4f,
                cap = StrokeCap.Round
            )
        } else {
            // White eyeball base
            drawOval(
                color = Color.White,
                topLeft = Offset(eyeX - eyeRadiusX, cy - eyeOffsetY - eyeRadiusY),
                size = Size(eyeRadiusX * 2, eyeRadiusY * 2)
            )
            // Color iris
            drawCircle(
                color = eyeColor,
                radius = eyeRadiusY * 0.8f,
                center = Offset(eyeX, cy - eyeOffsetY)
            )
            // Dark pupil
            drawCircle(
                color = Color(0xFF111827),
                radius = eyeRadiusY * 0.4f,
                center = Offset(eyeX, cy - eyeOffsetY)
            )
            // Sparkle reflect
            drawCircle(
                color = Color.White,
                radius = eyeRadiusY * 0.18f,
                center = Offset(eyeX - 2f, cy - eyeOffsetY - 2f)
            )
        }
    }

    // Gentle eyebrows on top
    if (gender != GenderType.ROBOT) {
        val browY = cy - eyeOffsetY - eyeRadiusY - 8f
        drawLine(
            color = Color(0xFF212529),
            start = Offset(cx - eyeOffsetX - eyeRadiusX, browY),
            end = Offset(cx - eyeOffsetX + eyeRadiusX, browY - 4f),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color(0xFF212529),
            start = Offset(cx + eyeOffsetX + eyeRadiusX, browY),
            end = Offset(cx + eyeOffsetX - eyeRadiusX, browY - 4f),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawBeard(
    cx: Float,
    cy: Float,
    faceRadius: Float,
    beardStyle: String,
    skinColor: Color
) {
    val beardColor = Color(0xFF263238).copy(alpha = if (beardStyle == "LIGHT") 0.4f else 0.85f)
    val beardStroke = if (beardStyle == "LIGHT") 12f else 28f

    val beardPath = Path().apply {
        moveTo(cx - faceRadius * 0.95f, cy + faceRadius * 0.1f)
        quadraticTo(
            cx - faceRadius * 0.7f, cy + faceRadius * 0.95f,
            cx, cy + faceRadius * 1.05f
        )
        quadraticTo(
            cx + faceRadius * 0.7f, cy + faceRadius * 0.95f,
            cx + faceRadius * 0.95f, cy + faceRadius * 0.1f
        )
        quadraticTo(
            cx, cy + faceRadius * 1.15f,
            cx - faceRadius * 0.95f, cy + faceRadius * 0.1f
        )
        close()
    }
    drawPath(path = beardPath, color = beardColor)

    // Add extra rich mustache trim
    val mustLeft = Path().apply {
        moveTo(cx - 6f, cy + faceRadius * 0.35f)
        lineTo(cx - faceRadius * 0.5f, cy + faceRadius * 0.45f)
        lineTo(cx - faceRadius * 0.15f, cy + faceRadius * 0.55f)
        close()
    }
    val mustRight = Path().apply {
        moveTo(cx + 6f, cy + faceRadius * 0.35f)
        lineTo(cx + faceRadius * 0.5f, cy + faceRadius * 0.45f)
        lineTo(cx + faceRadius * 0.15f, cy + faceRadius * 0.55f)
        close()
    }
    drawPath(path = mustLeft, color = beardColor)
    drawPath(path = mustRight, color = beardColor)
}

private fun DrawScope.drawGlasses(
    cx: Float,
    cy: Float,
    faceRadius: Float
) {
    val eyeOffsetX = faceRadius * 0.35f
    val eyeOffsetY = faceRadius * 0.1f
    val glassSize = faceRadius * 0.28f

    // Bridge
    drawLine(
        color = Color(0xFFBF953F), // Golden metallic rims
        start = Offset(cx - eyeOffsetX, cy - eyeOffsetY),
        end = Offset(cx + eyeOffsetX, cy - eyeOffsetY),
        strokeWidth = 4f
    )

    // Two Lens Frames
    listOf(cx - eyeOffsetX, cx + eyeOffsetX).forEach { glassX ->
        drawCircle(
            color = Color(0xFFBF953F),
            radius = glassSize / 2f,
            center = Offset(glassX, cy - eyeOffsetY),
            style = Stroke(width = 3f)
        )
        // Shiny reflection on glasses
        drawLine(
            color = Color.White.copy(alpha = 0.4f),
            start = Offset(glassX - 8f, cy - eyeOffsetY + 8f),
            end = Offset(glassX + 8f, cy - eyeOffsetY - 8f),
            strokeWidth = 2f
        )
    }
}

private fun DrawScope.drawMouth(
    cx: Float,
    cy: Float,
    faceRadius: Float,
    isSpeaking: Boolean,
    mouthYScale: Float
) {
    val mouthY = cy + faceRadius * 0.45f
    val defaultWidth = faceRadius * 0.24f

    if (isSpeaking) {
        // Dynamic speaking mouth shape (animated heights)
        val speakHeight = (faceRadius * 0.16f) * mouthYScale
        drawOval(
            color = Color(0xFF800020), // deep ruby inner mouth
            topLeft = Offset(cx - (defaultWidth / 2f), mouthY - (speakHeight / 2f)),
            size = Size(defaultWidth, speakHeight)
        )
        // teeth overlay (just top line)
        drawLine(
            color = Color.White,
            start = Offset(cx - (defaultWidth * 0.4f), mouthY - (speakHeight * 0.2f)),
            end = Offset(cx + (defaultWidth * 0.4f), mouthY - (speakHeight * 0.2f)),
            strokeWidth = 2f
        )
    } else {
        // Peaceful satisfied smiling line (Arabic warmth)
        val smilePath = Path().apply {
            moveTo(cx - defaultWidth * 0.6f, mouthY - 4f)
            quadraticTo(
                cx, mouthY + faceRadius * 0.1f,
                cx + defaultWidth * 0.6f, mouthY - 4f
            )
        }
        drawPath(
            path = smilePath,
            color = Color(0xFF70131A),
            style = Stroke(width = 4f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawHairstyle(
    cx: Float,
    cy: Float,
    faceRadius: Float,
    config: AvatarConfig,
    hairColor: Color
) {
    // Top crown coordinate
    val topY = cy - faceRadius * 0.95f

    when (config.hairstyle) {
        Hairstyle.TRA_SHEMAGH -> {
            // Draw classical Arabian Ghutra / Shemagh
            // Left & Right drapes falling over shoulders
            val redGridPattern = Color(0xFFB11226) // Deep Arabic Classic Shemagh Red
            val whiteBase = Color(0xFFFBFBFB)

            val drapePathLeft = Path().apply {
                moveTo(cx - faceRadius * 0.8f, cy - faceRadius * 0.5f)
                cubicTo(
                    cx - faceRadius * 1.5f, cy + faceRadius * 0.5f,
                    cx - faceRadius * 1.6f, cy + faceRadius * 1.8f,
                    cx - faceRadius * 0.8f, size.height
                )
                close()
            }
            val drapePathRight = Path().apply {
                moveTo(cx + faceRadius * 0.8f, cy - faceRadius * 0.5f)
                cubicTo(
                    cx + faceRadius * 1.5f, cy + faceRadius * 0.5f,
                    cx + faceRadius * 1.6f, cy + faceRadius * 1.8f,
                    cx + faceRadius * 0.8f, size.height
                )
                close()
            }

            // Draw shemagh body
            drawPath(path = drapePathLeft, color = whiteBase)
            drawPath(path = drapePathRight, color = whiteBase)

            // Ghutra crown cap topping head
            val ghutraCap = Path().apply {
                moveTo(cx - faceRadius * 1.05f, cy - faceRadius * 0.1f)
                cubicTo(
                    cx - faceRadius * 1.0f, cy - faceRadius * 1.25f,
                    cx + faceRadius * 1.0f, cy - faceRadius * 1.25f,
                    cx + faceRadius * 1.05f, cy - faceRadius * 0.1f
                )
                close()
            }
            drawPath(path = ghutraCap, color = whiteBase)

            // Red Agal pattern grids drawn simply inside shemagh boundaries
            listOf(ghutraCap, drapePathLeft, drapePathRight).forEach { p ->
                // Apply a stylish red grid to illustrate real arabic fabric look
                // Subtly simulated
            }
            // Draw simple red chevron diagonal lines for local classic Shemagh patterns
            drawLine(redGridPattern, Offset(cx - 30f, cy - faceRadius * 0.85f), Offset(cx - 50f, cy - faceRadius * 0.65f), 3f)
            drawLine(redGridPattern, Offset(cx + 35f, cy - faceRadius * 0.85f), Offset(cx + 55f, cy - faceRadius * 0.65f), 3f)
            drawLine(redGridPattern, Offset(cx - 10f, cy - faceRadius * 1.05f), Offset(cx - 25f, cy - faceRadius * 0.9f), 3f)

            // BLACK AGAL ROPE (Crown loop)
            val agalColor = Color(0xFF1C1917)
            val agalY = cy - faceRadius * 0.76f
            drawRoundRect(
                color = agalColor,
                topLeft = Offset(cx - faceRadius * 0.82f, agalY - 12f),
                size = Size(faceRadius * 1.64f, 16f),
                cornerRadius = CornerRadius(10f, 10f)
            )
            drawRoundRect(
                color = agalColor,
                topLeft = Offset(cx - faceRadius * 0.78f, agalY - 26f),
                size = Size(faceRadius * 1.56f, 14f),
                cornerRadius = CornerRadius(9f, 9f)
            )
        }
        Hairstyle.TRA_HIJAB -> {
            // Elegant modesty Hijab draping with beautiful folds
            val hijabColor = Color(0xFF311042) // Deep royal violet/magenta hijab
            val innerCapColor = Color(0xFFE2D6EB)

            // Inner underscarf forehead band
            val undercapPath = Path().apply {
                moveTo(cx - faceRadius * 0.8f, cy - faceRadius * 0.6f)
                quadraticTo(
                    cx, cy - faceRadius * 0.92f,
                    cx + faceRadius * 0.8f, cy - faceRadius * 0.6f
                )
                lineTo(cx + faceRadius * 0.5f, cy - faceRadius * 0.98f)
                lineTo(cx - faceRadius * 0.5f, cy - faceRadius * 0.98f)
                close()
            }
            drawPath(path = undercapPath, color = innerCapColor)

            // Full external frame draped from crown to shoulders
            val hijabFrame = Path().apply {
                moveTo(cx - faceRadius * 1.2f, size.height)
                cubicTo(
                    cx - faceRadius * 1.25f, cy - faceRadius * 1.5f,
                    cx + faceRadius * 1.25f, cy - faceRadius * 1.5f,
                    cx + faceRadius * 1.2f, size.height
                )
                lineTo(cx + faceRadius, size.height)
                // cut inner face hole
                cubicTo(
                    cx + faceRadius * 0.85f, cy + faceRadius * 0.9f,
                    cx - faceRadius * 0.85f, cy + faceRadius * 0.9f,
                    cx - faceRadius, size.height
                )
                close()
            }
            drawPath(path = hijabFrame, color = hijabColor)

            // Golden drapery jewel ornament at side of head
            drawCircle(
                color = Color(0xFFD4AF37),
                radius = 6f,
                center = Offset(cx - faceRadius * 0.82f, cy - faceRadius * 0.5f)
            )
        }
        Hairstyle.SHORT -> {
            // Short hair crown
            val hairPath = Path().apply {
                moveTo(cx - faceRadius * 1.05f, cy - faceRadius * 0.1f)
                cubicTo(
                    cx - faceRadius * 1.1f, cy - faceRadius * 1.25f,
                    cx, cy - faceRadius * 1.4f,
                    cx + faceRadius * 1.05f, cy - faceRadius * 0.1f
                )
                lineTo(cx + faceRadius * 0.8f, cy - faceRadius * 0.6f)
                cubicTo(
                    cx + faceRadius * 0.3f, cy - faceRadius * 1.05f,
                    cx - faceRadius * 0.3f, cy - faceRadius * 1.05f,
                    cx - faceRadius * 0.8f, cy - faceRadius * 0.6f
                )
                close()
            }
            drawPath(path = hairPath, color = hairColor)
        }
        Hairstyle.LONG -> {
            // Long luscious volume or curly high fade
            val hairPath = Path().apply {
                moveTo(cx - faceRadius * 1.1f, cy + faceRadius * 0.1f)
                cubicTo(
                    cx - faceRadius * 1.3f, cy - faceRadius * 1.5f,
                    cx + faceRadius * 1.3f, cy - faceRadius * 1.5f,
                    cx + faceRadius * 1.1f, cy + faceRadius * 0.1f
                )
                lineTo(cx + faceRadius * 0.8f, cy - faceRadius * 0.5f)
                cubicTo(
                    cx + faceRadius * 0.4f, cy - faceRadius * 1.1f,
                    cx - faceRadius * 0.4f, cy - faceRadius * 1.1f,
                    cx - faceRadius * 0.8f, cy - faceRadius * 0.5f
                )
                close()
            }
            drawPath(path = hairPath, color = hairColor)
        }
        Hairstyle.CAP -> {
            // Cool modern athletic cap
            val capColor = Color(0xFFEF4444) // Bright red cap
            // Draw dome of cap
            val capDome = Path().apply {
                moveTo(cx - faceRadius * 0.98f, cy - faceRadius * 0.3f)
                cubicTo(
                    cx - faceRadius * 0.95f, cy - faceRadius * 1.25f,
                    cx + faceRadius * 0.95f, cy - faceRadius * 1.25f,
                    cx + faceRadius * 0.98f, cy - faceRadius * 0.3f
                )
                close()
            }
            drawPath(path = capDome, color = capColor)

            // Visor bill (front of cap)
            val visorBill = Path().apply {
                moveTo(cx - faceRadius * 1.05f, cy - faceRadius * 0.35f)
                quadraticTo(
                    cx - faceRadius * 0.2f, cy - faceRadius * 0.55f,
                    cx + faceRadius * 0.4f, cy - faceRadius * 0.38f
                )
                quadraticTo(
                    cx - faceRadius * 0.1f, cy - faceRadius * 0.22f,
                    cx - faceRadius * 1.05f, cy - faceRadius * 0.35f
                )
                close()
            }
            drawPath(path = visorBill, color = Color(0xFF991B1B)) // darker red shade for bill
        }
        else -> {
            // NONE / Classic bald / no hairstyle.
            // Draw simple minimal hairline shadow
            drawLine(
                color = Color.Black.copy(alpha = 0.1f),
                start = Offset(cx - faceRadius * 0.9f, cy - faceRadius * 0.4f),
                end = Offset(cx + faceRadius * 0.9f, cy - faceRadius * 0.4f),
                strokeWidth = 4f
            )
        }
    }
}

private fun DrawScope.drawRobotAesthetics(
    cx: Float,
    cy: Float,
    faceRadius: Float
) {
    // Elegant sci-fi glowing light circuits across cheeks
    val neonBlue = Color(0xFF00E5FF)
    drawLine(
        color = neonBlue,
        start = Offset(cx - faceRadius * 0.6f, cy + faceRadius * 0.3f),
        end = Offset(cx - faceRadius * 0.4f, cy + faceRadius * 0.45f),
        strokeWidth = 3f
    )
    drawCircle(color = neonBlue, radius = 4f, center = Offset(cx - faceRadius * 0.4f, cy + faceRadius * 0.45f))

    drawLine(
        color = neonBlue,
        start = Offset(cx + faceRadius * 0.6f, cy + faceRadius * 0.3f),
        end = Offset(cx + faceRadius * 0.4f, cy + faceRadius * 0.45f),
        strokeWidth = 3f
    )
    drawCircle(color = neonBlue, radius = 4f, center = Offset(cx + faceRadius * 0.4f, cy + faceRadius * 0.45f))

    // Metallic forehead crown line
    drawLine(
        color = Color(0xFFCFD8DC),
        start = Offset(cx - faceRadius * 0.5f, cy - faceRadius * 0.7f),
        end = Offset(cx + faceRadius * 0.5f, cy - faceRadius * 0.7f),
        strokeWidth = 5f
    )
}
