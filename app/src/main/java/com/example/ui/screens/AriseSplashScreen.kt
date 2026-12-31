package com.example.ui.screens

import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ArchitecturalEasing
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Architectural Luxury "ARISE" Splash Screen.
 * - Full-bleed artwork seamlessly masked by a tall matte #090A0D obsidian scrim
 *   concealing the bottom watermark area completely.
 * - Film-title-card typography (light/normal weight, wide tracking, no neon outer glow).
 * - Razor-thin 2dp champagne/alabaster loading bar & frosted "TAP TO ARISE" pill.
 * - Preserves full "Arise" sound effect, mute/skip controls, and zoom/blur dissolve.
 */
@Composable
fun AriseSplashScreen(
    soundEnabled: Boolean,
    reducedMotion: Boolean,
    onToggleSound: (Boolean) -> Unit,
    onTriggerAriseAudio: () -> Unit,
    onFinished: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var statusLabel by remember { mutableStateOf("INITIALIZING") }
    var isReady by remember { mutableStateOf(false) }
    var isArising by remember { mutableStateOf(false) }

    val loadProgress = remember { Animatable(0f) }
    val flashAlpha = remember { Animatable(0f) }
    val ariseWordAlpha = remember { Animatable(0f) }
    val ariseLetterSpacing = remember { Animatable(6f) }
    val exitZoom = remember { Animatable(1f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitBlurDp = remember { Animatable(0f) }
    var shakeX by remember { mutableFloatStateOf(0f) }
    var shakeY by remember { mutableFloatStateOf(0f) }

    val infinite = rememberInfiniteTransition(label = "splash_subtle_pulse")
    val pillBreath by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pillBreath"
    )

    // Smooth weighted loading bar (~1.7s)
    LaunchedEffect(Unit) {
        statusLabel = "INITIALIZING"
        loadProgress.animateTo(0.42f, tween(520, easing = ArchitecturalEasing))
        statusLabel = "SYNCING STATUS"
        loadProgress.animateTo(0.78f, tween(560, easing = ArchitecturalEasing))
        statusLabel = "READY"
        loadProgress.animateTo(1f, tween(480, easing = ArchitecturalEasing))
        isReady = true
    }

    fun triggerAriseTransition() {
        if (isArising) return
        isArising = true
        onTriggerAriseAudio()

        scope.launch {
            if (reducedMotion) {
                ariseWordAlpha.animateTo(1f, tween(280, easing = ArchitecturalEasing))
                delay(850L)
                exitAlpha.animateTo(0f, tween(480, easing = ArchitecturalEasing))
                onFinished()
                return@launch
            }

            // 1. Subtle restrained flash pulse + delicate weighted tremor
            launch {
                flashAlpha.animateTo(0.42f, tween(80))
                flashAlpha.animateTo(0f, tween(260, easing = ArchitecturalEasing))
            }
            launch {
                val shakes = listOf(6f to -3f, -7f to 4f, 4f to -2f, 0f to 0f)
                for ((sx, sy) in shakes) {
                    shakeX = sx
                    shakeY = sy
                    delay(45L)
                }
            }

            // 2. Reveal refined oversized "ARISE" with outward letter spacing
            launch {
                ariseWordAlpha.animateTo(1f, tween(340, easing = ArchitecturalEasing))
            }
            launch {
                ariseLetterSpacing.animateTo(22f, tween(1150, easing = ArchitecturalEasing))
            }

            // 3. Hold ~1.1s for audio decay
            delay(1150L)

            // 4. Smooth zoom (1.0 -> 1.12) + blur & dissolve into dashboard
            launch {
                exitZoom.animateTo(1.12f, tween(640, easing = ArchitecturalEasing))
            }
            launch {
                exitBlurDp.animateTo(12f, tween(600, easing = ArchitecturalEasing))
            }
            exitAlpha.animateTo(0f, tween(640, easing = ArchitecturalEasing))
            onFinished()
        }
    }

    val blurMod = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && exitBlurDp.value > 0.2f) {
        Modifier.blur(exitBlurDp.value.dp)
    } else Modifier

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_arise_splash)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(exitAlpha.value)
            .background(ObsidianDeep)
            .offset { IntOffset(shakeX.roundToInt(), shakeY.roundToInt()) }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = isReady && !isArising,
                onClick = { triggerAriseTransition() }
            )
            .testTag("arise_splash_root")
    ) {
        // Full-bleed artwork pushed slightly upward so the subject centers cleanly above the scrim
        AsyncImage(
            model = R.drawable.img_arise_splash,
            contentDescription = "Awaken splash artwork",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = exitZoom.value
                    scaleY = exitZoom.value
                }
                .then(blurMod)
        )

        // Tall, seamless #090A0D obsidian scrim completely concealing the bottom watermark area
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle side & top vignette to integrate image harmoniously into matte #090A0D
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Transparent,
                        ObsidianDeep.copy(alpha = 0.42f),
                        ObsidianDeep.copy(alpha = 0.88f)
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.36f),
                    radius = size.maxDimension * 0.60f
                )
            )
            // Soft top veil for minimal corner controls
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        ObsidianDeep.copy(alpha = 0.62f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.22f
                )
            )
            // Tall bottom scrim: fades smoothly from 42% down to pure opaque #090A0D by 72%,
            // completely concealing any bottom text/watermark on the image.
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.44f to Color.Transparent,
                    0.58f to ObsidianDeep.copy(alpha = 0.68f),
                    0.68f to ObsidianDeep.copy(alpha = 0.96f),
                    0.74f to ObsidianDeep,
                    1.0f to ObsidianDeep
                )
            )
        }

        // Minimal corner controls (Mute left, Skip right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onToggleSound(!soundEnabled) },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(ObsidianDeep.copy(alpha = 0.50f))
                    .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                    .testTag("splash_mute_button")
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = if (soundEnabled) "Mute sound" else "Unmute sound",
                    tint = TextPrimary.copy(alpha = 0.88f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Surface(
                onClick = { onFinished() },
                shape = RoundedCornerShape(100.dp),
                color = ObsidianDeep.copy(alpha = 0.50f),
                modifier = Modifier
                    .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(100.dp))
                    .testTag("splash_skip_button")
            ) {
                Text(
                    text = "SKIP",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.5.sp,
                    letterSpacing = 1.6.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                )
            }
        }

        // Luxury center "ARISE" transition word (clean alabaster + understated champagne sheen)
        if (ariseWordAlpha.value > 0.01f) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "ARISE",
                    style = TextStyle(
                        fontFamily = PlusJakartaSansFontFamily,
                        fontWeight = FontWeight.Light,
                        fontSize = 48.sp,
                        letterSpacing = ariseLetterSpacing.value.sp,
                        color = TextPrimary
                    ),
                    modifier = Modifier.alpha(ariseWordAlpha.value)
                )
            }
        }

        // Bottom Film Title Card, Razor-Thin 2px Progress Bar, and Frosted "TAP TO ARISE" Pill
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp, vertical = 38.dp)
                .alpha(if (isArising) (1f - ariseWordAlpha.value).coerceIn(0f, 1f) else 1f),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "SYSTEM: AWAKEN",
                style = TextStyle(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.Light,
                    fontSize = 24.sp,
                    letterSpacing = 5.5.sp,
                    color = TextPrimary
                ),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            // Razor-thin 2dp champagne/alabaster loading bar
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .clip(RoundedCornerShape(2.dp))
            ) {
                val r = CornerRadius(1.dp.toPx(), 1.dp.toPx())
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.12f),
                    cornerRadius = r
                )
                val fillW = size.width * loadProgress.value
                if (fillW > 1f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(ChampagneGold, TextPrimary)
                        ),
                        size = Size(fillW, size.height),
                        cornerRadius = r
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Text(
                text = "$statusLabel · ${(loadProgress.value * 100).roundToInt()}%",
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Normal,
                fontSize = 10.5.sp,
                letterSpacing = 1.6.sp,
                color = TextSecondary
            )

            Spacer(Modifier.height(28.dp))

            // Sleek frosted pill CTA sitting on pure matte obsidian
            if (isReady) {
                Surface(
                    onClick = { triggerAriseTransition() },
                    shape = RoundedCornerShape(100.dp),
                    color = Color.White.copy(alpha = 0.08f),
                    modifier = Modifier
                        .alpha(if (reducedMotion) 1f else pillBreath)
                        .border(1.dp, ChampagneGold.copy(alpha = 0.45f), RoundedCornerShape(100.dp))
                        .testTag("tap_to_arise_button")
                ) {
                    Text(
                        text = "TAP TO ARISE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 11.5.sp,
                        letterSpacing = 2.4.sp,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp)
                    )
                }
            } else {
                Spacer(Modifier.height(48.dp))
            }
        }

        // Restrained soft alabaster-champagne flash pulse on trigger
        if (flashAlpha.value > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                TextPrimary.copy(alpha = flashAlpha.value * 0.55f),
                                ChampagneGold.copy(alpha = flashAlpha.value * 0.20f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
    }
}
