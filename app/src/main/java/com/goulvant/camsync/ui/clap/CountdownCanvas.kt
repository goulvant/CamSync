package com.goulvant.camsync.ui.clap

import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.goulvant.camsync.data.AppSettings
import com.goulvant.camsync.data.CountdownStyle
import com.goulvant.camsync.engine.ClapPhase
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private data class ImaxParticle(
    val angleRad: Float,
    val offset: Float,
    val spread: Float
)

private val IMAX_PARTICLES: List<ImaxParticle> = List(48) { i ->
    val angleRad = ((i * 137.508) * (PI / 180.0)).toFloat()
    val offset = ((i * 0.6180339) % 1.0).toFloat()
    val spread = 0.25f + ((i * 29) % 75) / 100f
    ImaxParticle(angleRad, offset, spread)
}

@Composable
fun ClapSequenceOverlay(
    phase: ClapPhase,
    settings: AppSettings,
    onCancel: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onCancel
            )
    ) {
        when (phase) {
            is ClapPhase.Idle -> Unit

            is ClapPhase.PreDelay -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF060911)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "DÉPART DANS",
                            color = Color(0xFF94A3B8),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 3.sp
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "${phase.remainingSeconds} s",
                            color = Color(0xFF38BDF8),
                            fontSize = 84.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(20.dp))
                        Text(
                            text = "Appuyez sur l’écran pour annuler",
                            color = Color(0xFF64748B),
                            fontSize = 14.sp
                        )
                    }
                }
            }

            is ClapPhase.DataSlateBefore, is ClapPhase.DataSlateAfter -> {
                FullScreenDataSlate(settings = settings)
            }

            is ClapPhase.Countdown -> {
                CountdownCanvas(
                    style = settings.countdownStyle,
                    digit = phase.digit,
                    fraction = phase.digitFraction,
                    totalElapsedMs = phase.totalElapsedMs
                )
            }

            is ClapPhase.PreBlack -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                )
            }

            is ClapPhase.WhiteFlash -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                )
            }

            is ClapPhase.PostBlack -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black)
                )
            }
        }
    }
}

@Composable
private fun FullScreenDataSlate(
    settings: AppSettings
) {
    val dateFormatter = remember { DateTimeFormatter.ofPattern("dd/MM/yyyy") }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("HH:mm:ss") }
    val info = settings.flightInfo

    var timestamp by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            timestamp = LocalDateTime.now()
            delay(100L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B14))
            .padding(horizontal = 28.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top cinema slate header: VIDEO #XX + FPS + Date/Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "VIDÉO #${info.flightNumber.toString().padStart(2, '0')}",
                        color = Color(0xFF38BDF8),
                        fontSize = 40.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "CAMSYNC · ${settings.actionCamFps.fps} FPS",
                        color = Color(0xFF94A3B8),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = timestamp.format(timeFormatter),
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = timestamp.format(dateFormatter),
                        color = Color(0xFF94A3B8),
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            HorizontalDivider(color = Color(0xFF38BDF8).copy(alpha = 0.45f), thickness = 2.dp)

            // High-contrast camera-readable metadata rows
            if (info.location.isNotBlank()) {
                FullScreenSlateField("LIEU / SPOT", info.location)
            }
            if (info.drone.isNotBlank() || info.pilot.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    if (info.drone.isNotBlank()) {
                        Box(modifier = Modifier.weight(1f)) {
                            FullScreenSlateField("DRONE / QUAD", info.drone)
                        }
                    }
                    if (info.pilot.isNotBlank()) {
                        Box(modifier = Modifier.weight(1f)) {
                            FullScreenSlateField("PILOTE", info.pilot)
                        }
                    }
                }
            }
            if (info.notes.isNotBlank()) {
                FullScreenSlateField("REMARQUES", info.notes)
            }
        }
    }
}

@Composable
private fun FullScreenSlateField(label: String, value: String) {
    Column {
        Text(
            text = label,
            color = Color(0xFF94A3B8),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CountdownCanvas(
    style: CountdownStyle,
    digit: Int,
    fraction: Float,
    totalElapsedMs: Long
) {
    val textPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
    }
    val strokePaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            this.style = Paint.Style.STROKE
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        when (style) {
            CountdownStyle.IMAX_3D -> drawImax3D(
                digit = digit,
                frac = fraction,
                totalElapsedMs = totalElapsedMs,
                textPaint = textPaint,
                strokePaint = strokePaint
            )

            CountdownStyle.CLASSIC_CINEMA -> drawClassicCinema(
                digit = digit,
                frac = fraction,
                textPaint = textPaint
            )

            CountdownStyle.MODERN_CLEAN -> drawModernClean(
                digit = digit,
                frac = fraction,
                textPaint = textPaint
            )
        }
    }
}

private fun DrawScope.drawClassicCinema(
    digit: Int,
    frac: Float,
    textPaint: Paint
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val rOuter = min(w, h) * 0.40f
    val rInner = rOuter * 0.80f
    val maxDim = max(w, h)

    drawRect(color = Color(0xFF0D0F12))

    // Radar sweep sector
    drawArc(
        color = Color.White.copy(alpha = 0.11f),
        startAngle = -90f,
        sweepAngle = frac * 360f,
        useCenter = true,
        topLeft = Offset(cx - maxDim, cy - maxDim),
        size = Size(maxDim * 2f, maxDim * 2f)
    )

    // Crosshair lines
    val crossColor = Color.White.copy(alpha = 0.28f)
    drawLine(crossColor, Offset(0f, cy), Offset(w, cy), strokeWidth = 3f)
    drawLine(crossColor, Offset(cx, 0f), Offset(cx, h), strokeWidth = 3f)

    // Double concentric circles
    drawCircle(
        color = Color.White.copy(alpha = 0.72f),
        radius = rOuter,
        center = Offset(cx, cy),
        style = Stroke(width = 4f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.45f),
        radius = rInner,
        center = Offset(cx, cy),
        style = Stroke(width = 3f)
    )

    // Sweep arm
    val armAngleRad = ((-90.0 + frac * 360.0) * PI / 180.0).toFloat()
    drawLine(
        color = Color.White.copy(alpha = 0.9f),
        start = Offset(cx, cy),
        end = Offset(
            cx + cos(armAngleRad) * maxDim,
            cy + sin(armAngleRad) * maxDim
        ),
        strokeWidth = 5f
    )

    // Center numeral
    textPaint.reset()
    textPaint.isAntiAlias = true
    textPaint.textAlign = Paint.Align.CENTER
    textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    textPaint.color = android.graphics.Color.WHITE
    textPaint.textSize = rInner * 1.25f
    val baselineY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
    drawContext.canvas.nativeCanvas.drawText(digit.toString(), cx, baselineY, textPaint)
}

private fun DrawScope.drawModernClean(
    digit: Int,
    frac: Float,
    textPaint: Paint
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val radius = min(w, h) * 0.37f
    val ringWidth = min(w, h) * 0.032f

    drawRect(color = Color.Black)

    // Track ring
    drawCircle(
        color = Color.White.copy(alpha = 0.14f),
        radius = radius,
        center = Offset(cx, cy),
        style = Stroke(width = ringWidth)
    )

    // Cyan progress ring draining smoothly
    val remaining = (1f - frac).coerceIn(0f, 1f)
    drawArc(
        color = Color(0xFF38BDF8),
        startAngle = -90f,
        sweepAngle = remaining * 360f,
        useCenter = false,
        topLeft = Offset(cx - radius, cy - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(width = ringWidth, cap = StrokeCap.Round)
    )

    // Center numeral
    textPaint.reset()
    textPaint.isAntiAlias = true
    textPaint.textAlign = Paint.Align.CENTER
    textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    textPaint.color = android.graphics.Color.WHITE
    textPaint.textSize = radius * 1.15f
    val baselineY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
    drawContext.canvas.nativeCanvas.drawText(digit.toString(), cx, baselineY, textPaint)
}

private fun DrawScope.drawImax3D(
    digit: Int,
    frac: Float,
    totalElapsedMs: Long,
    textPaint: Paint,
    strokePaint: Paint
) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f
    val minDim = min(w, h)
    val maxDim = max(w, h)

    // Deep IMAX dark blue-black radial background
    drawRect(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.0f to Color(0xFF0A254D),
                0.45f to Color(0xFF040C1C),
                1.0f to Color.Black
            ),
            center = Offset(cx, cy),
            radius = maxDim * 0.65f
        )
    )

    // Perspective light streaks flying outward from the vanishing point
    val tNorm = (totalElapsedMs / 1000f) * 0.85f
    for (p in IMAX_PARTICLES) {
        val z = 1f - ((p.offset + tNorm) % 1f)
        val r1 = (1f / (z + 0.08f) - 0.9f) * minDim * 0.12f * p.spread
        val r2 = (1f / (z + 0.03f) - 0.9f) * minDim * 0.12f * p.spread
        val cosA = cos(p.angleRad)
        val sinA = sin(p.angleRad)
        val x1 = cx + cosA * r1
        val y1 = cy + sinA * r1
        val x2 = cx + cosA * r2
        val y2 = cy + sinA * r2
        val rawAlpha = min(0.65f, (1f - z) * 0.85f) * if (z < 0.08f) z / 0.08f else 1f
        drawLine(
            color = Color(0xFF7DD3FC).copy(alpha = rawAlpha.coerceIn(0f, 1f)),
            start = Offset(x1, y1),
            end = Offset(x2, y2),
            strokeWidth = 1.5f + (1f - z) * 3.5f
        )
    }

    // 3D perspective zoom curve (1 / z)
    val zFront = 1.65f - frac * 1.42f
    val baseScale = 0.42f / max(0.16f, zFront)

    val alpha = when {
        frac < 0.12f -> (frac / 0.12f).coerceIn(0f, 1f)
        frac > 0.82f -> (1f - (frac - 0.82f) / 0.18f).coerceIn(0f, 1f)
        else -> 1f
    }

    // Subtle anamorphic horizontal lens flare peaking mid-flight
    val flareIntensity = (sin(frac * PI).toFloat() * 0.45f * alpha).coerceIn(0f, 1f)
    if (flareIntensity > 0.01f) {
        drawRect(
            brush = Brush.horizontalGradient(
                colorStops = arrayOf(
                    0.0f to Color.Transparent,
                    0.5f to Color(0xFF7DD3FC).copy(alpha = flareIntensity),
                    1.0f to Color.Transparent
                ),
                startX = cx - w * 0.45f,
                endX = cx + w * 0.45f
            ),
            topLeft = Offset(0f, cy - 3f),
            size = Size(w, 6f)
        )
    }

    val baseFontSize = minDim * 0.48f
    val layers = 16
    val depthSpan = 0.28f
    val alphaInt = (alpha * 255f).toInt().coerceIn(0, 255)
    val digitText = digit.toString()
    val nativeCanvas = drawContext.canvas.nativeCanvas

    // Draw back-to-front 3D extruded depth slices
    textPaint.reset()
    textPaint.isAntiAlias = true
    textPaint.textAlign = Paint.Align.CENTER
    textPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)

    for (i in layers downTo 1) {
        val t = i.toFloat() / layers.toFloat()
        val zLayer = zFront + t * depthSpan
        val scaleLayer = 0.42f / max(0.16f, zLayer)
        val fontSize = max(12f, baseFontSize * scaleLayer)
        val yOffset = t * (minDim * 0.032f) * baseScale

        val r = (12 + ((1f - t) * 44)).toInt().coerceIn(0, 255)
        val g = (45 + ((1f - t) * 144)).toInt().coerceIn(0, 255)
        val b = (115 + ((1f - t) * 133)).toInt().coerceIn(0, 255)

        textPaint.textSize = fontSize
        textPaint.color = android.graphics.Color.argb(alphaInt, r, g, b)
        val baselineY = cy + yOffset - (textPaint.descent() + textPaint.ascent()) / 2f
        nativeCanvas.drawText(digitText, cx, baselineY, textPaint)
    }

    // Bright glowing front face
    val frontFontSize = max(16f, baseFontSize * baseScale)
    textPaint.textSize = frontFontSize
    textPaint.shader = LinearGradient(
        cx,
        cy - frontFontSize * 0.45f,
        cx,
        cy + frontFontSize * 0.45f,
        intArrayOf(
            android.graphics.Color.argb(alphaInt, 255, 255, 255),
            android.graphics.Color.argb(alphaInt, 224, 242, 254),
            android.graphics.Color.argb(alphaInt, 125, 211, 252)
        ),
        floatArrayOf(0f, 0.55f, 1f),
        Shader.TileMode.CLAMP
    )
    textPaint.setShadowLayer(
        24f,
        0f,
        0f,
        android.graphics.Color.argb((alpha * 220f).toInt().coerceIn(0, 255), 56, 189, 248)
    )
    val frontBaselineY = cy - (textPaint.descent() + textPaint.ascent()) / 2f
    nativeCanvas.drawText(digitText, cx, frontBaselineY, textPaint)

    // Crisp specular rim
    textPaint.shader = null
    textPaint.clearShadowLayer()
    strokePaint.reset()
    strokePaint.isAntiAlias = true
    strokePaint.textAlign = Paint.Align.CENTER
    strokePaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    strokePaint.style = Paint.Style.STROKE
    strokePaint.textSize = frontFontSize
    strokePaint.strokeWidth = max(1.5f, frontFontSize * 0.014f)
    strokePaint.color = android.graphics.Color.argb((alpha * 215f).toInt().coerceIn(0, 255), 255, 255, 255)
    nativeCanvas.drawText(digitText, cx, frontBaselineY, strokePaint)
}
