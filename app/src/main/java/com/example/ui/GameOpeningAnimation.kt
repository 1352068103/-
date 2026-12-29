package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.CarrotMeadowTint
import com.example.ui.theme.CarrotSkyBottom
import com.example.ui.theme.CarrotSkyTop
import com.example.ui.theme.ChocoInk
import com.example.ui.theme.ChocoOutline
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.JellyGreen
import com.example.ui.theme.JellyGreenDark
import com.example.ui.theme.JellyOrange
import com.example.ui.theme.JellyOrangeDark
import com.example.ui.theme.JellyYellow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class SparkSeed(val angleRad: Float, val radiusFrac: Float, val size: Float, val phase: Float)

private val OPENING_SPARK_SEEDS: List<SparkSeed> = List(22) { i ->
    val ang = (i * 2.39996f) // golden angle distribution
    val rad = 0.24f + ((i * 17) % 62) / 100f
    val sz = 0.65f + ((i * 13) % 9) / 10f
    val ph = ((i * 31) % 628) / 100f
    SparkSeed(ang, rad, sz, ph)
}

/**
 * Playful landscape startup opening sequence for 萝卜保卫战.
 * Runs right over the TitleScreen and smoothly zooms/fades out into the lobby.
 */
@Composable
fun GameOpeningAnimation(
    onFinished: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var exiting by remember { mutableStateOf(false) }

    val carrotAnim = remember { Animatable(0f) }
    val ringBurstAnim = remember { Animatable(0f) }
    val monstersAnim = remember { Animatable(0f) }
    val titleSlamAnim = remember { Animatable(0f) }
    val subtitleAnim = remember { Animatable(0f) }
    val progressAnim = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    fun finishNow() {
        if (exiting) return
        exiting = true
        scope.launch {
            launch { exitScale.animateTo(1.12f, tween(340, easing = FastOutSlowInEasing)) }
            exitAlpha.animateTo(0f, tween(320, easing = FastOutSlowInEasing))
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        // Choreographed 3.4-second opening animation
        launch {
            progressAnim.animateTo(1f, tween(2950, easing = FastOutSlowInEasing))
        }
        launch {
            carrotAnim.animateTo(
                1f,
                animationSpec = spring(dampingRatio = 0.48f, stiffness = 210f)
            )
        }
        launch {
            delay(160L)
            ringBurstAnim.animateTo(1f, tween(680, easing = FastOutSlowInEasing))
        }
        launch {
            delay(540L)
            monstersAnim.animateTo(
                1f,
                animationSpec = spring(dampingRatio = 0.56f, stiffness = 175f)
            )
        }
        launch {
            delay(760L)
            titleSlamAnim.animateTo(
                1f,
                animationSpec = spring(dampingRatio = 0.50f, stiffness = 260f)
            )
        }
        launch {
            delay(1220L)
            subtitleAnim.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
        delay(3050L)
        finishNow()
    }

    val infinite = rememberInfiniteTransition(label = "opening_loop")
    val rayRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(15000, easing = LinearEasing), RepeatMode.Restart),
        label = "opening_rays"
    )
    val bob by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
        label = "opening_bob"
    )
    val twinkle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "opening_twinkle"
    )

    val tapSource = remember { MutableInteractionSource() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            }
            .background(
                Brush.verticalGradient(
                    0f to CarrotSkyTop,
                    0.56f to CarrotSkyBottom,
                    1f to CarrotMeadowTint
                )
            )
            .clickable(interactionSource = tapSource, indication = null) { finishNow() }
    ) {
        val compact = maxHeight < 400.dp
        val carrotSize = if (compact) 114.dp else 140.dp
        val sideMonsterSize = if (compact) 68.dp else 84.dp
        val bossSize = if (compact) 84.dp else 104.dp

        // 1. Soft painted lobby glow underneath for rich storybook atmosphere
        Image(
            painter = painterResource(R.drawable.img_carrot_lobby_1798361200780),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = 0.24f
                    val z = 1.05f + progressAnim.value * 0.08f
                    scaleX = z
                    scaleY = z
                }
        )

        // 2. Rotating sunburst rays, fluffy hills, shockwave burst ring & candy sparkles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w * 0.5f, h * 0.42f)

            // Rotating warm sun rays
            val rayCount = 14
            val maxR = maxOf(w, h) * 0.85f
            for (i in 0 until rayCount) {
                val a = ((rayRotation + i * (360f / rayCount)) * PI / 180.0).toFloat()
                val spread = 0.085f
                val path = Path().apply {
                    moveTo(center.x, center.y)
                    lineTo(center.x + cos(a - spread) * maxR, center.y + sin(a - spread) * maxR)
                    lineTo(center.x + cos(a + spread) * maxR, center.y + sin(a + spread) * maxR)
                    close()
                }
                drawPath(path, color = Color(0x28FFF9C4))
            }

            // Central soft sun glow
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x99FFFDE7), Color(0x33FFD54F), Color.Transparent),
                    center = center,
                    radius = h * 0.54f
                ),
                radius = h * 0.54f,
                center = center
            )

            // Rolling meadow hills at bottom edge
            drawCircle(
                color = Color(0x667AD65E),
                radius = w * 0.46f,
                center = Offset(w * 0.16f, h * 1.46f)
            )
            drawCircle(
                color = Color(0x705BC94F),
                radius = w * 0.50f,
                center = Offset(w * 0.84f, h * 1.50f)
            )

            // Shockwave burst ring when Hero Carrot pops in
            if (ringBurstAnim.value > 0.01f && ringBurstAnim.value < 0.99f) {
                val r = h * (0.12f + ringBurstAnim.value * 0.62f)
                val ringAlpha = (1f - ringBurstAnim.value) * 0.72f
                drawCircle(
                    color = Color.White.copy(alpha = ringAlpha),
                    radius = r,
                    center = center,
                    style = Stroke(width = 12f * (1f - ringBurstAnim.value) + 3f)
                )
            }

            // Twinkling golden sparkles around the stage
            for (s in OPENING_SPARK_SEEDS) {
                val dist = minOf(w, h) * s.radiusFrac * (0.85f + carrotAnim.value * 0.35f)
                val px = center.x + cos(s.angleRad + twinkle * 0.35f) * dist * 1.45f
                val py = center.y + sin(s.angleRad + twinkle * 0.35f) * dist * 0.88f
                val pulse = 0.45f + 0.55f * sin(twinkle * 2f * PI.toFloat() + s.phase)
                val sr = (4f + s.size * 5f) * pulse
                val col = if (s.phase > 3.1f) ImperialGoldBright else Color.White
                drawCircle(color = col.copy(alpha = 0.85f * pulse), radius = sr, center = Offset(px, py))
            }
        }

        // 3. Playful side monster cameos peeking in toward the Carrot
        val mProg = monstersAnim.value
        Image(
            painter = painterResource(R.drawable.img_monster_slime),
            contentDescription = "粉泥怪",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = if (compact) 26.dp else 54.dp, top = 46.dp)
                .size(sideMonsterSize)
                .graphicsLayer {
                    translationX = (1f - mProg) * -220f
                    translationY = sin(bob + 0.6f) * 8f
                    rotationZ = -10f + sin(bob * 1.4f) * 5f
                    alpha = mProg.coerceIn(0f, 1f)
                }
        )
        Image(
            painter = painterResource(R.drawable.img_monster_rabbit),
            contentDescription = "闪电兔",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = if (compact) 96.dp else 138.dp, bottom = 58.dp)
                .size(sideMonsterSize * 0.88f)
                .graphicsLayer {
                    translationX = (1f - mProg) * -260f
                    translationY = cos(bob * 1.5f) * 9f
                    rotationZ = 8f
                    alpha = mProg.coerceIn(0f, 1f)
                }
        )
        Image(
            painter = painterResource(R.drawable.img_monster_bat),
            contentDescription = "小飞鼠",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = if (compact) 114.dp else 156.dp, bottom = 68.dp)
                .size(sideMonsterSize * 0.84f)
                .graphicsLayer {
                    translationX = (1f - mProg) * 240f
                    translationY = sin(bob * 2f + 1.2f) * 10f
                    rotationZ = -9f
                    alpha = mProg.coerceIn(0f, 1f)
                }
        )
        Image(
            painter = painterResource(R.drawable.img_monster_boss),
            contentDescription = "紫晶魔王",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = if (compact) 22.dp else 46.dp, top = 34.dp)
                .size(bossSize)
                .graphicsLayer {
                    translationX = (1f - mProg) * 260f
                    translationY = cos(bob * 1.2f) * 7f
                    rotationZ = 8f + sin(bob) * 4f
                    alpha = mProg.coerceIn(0f, 1f)
                }
        )

        // 4. Center Hero Stage: Carrot Emblem + Title Slam + Tagline + Glossy Progress Bar
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp)
        ) {
            // Bouncy Hero Carrot
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .graphicsLayer {
                        val c = carrotAnim.value
                        translationY = (1f - c) * 180f + sin(bob) * 6f
                        val scale = 0.25f + 0.75f * c
                        scaleX = scale * (1f + cos(bob) * 0.025f)
                        scaleY = scale * (1f - cos(bob) * 0.025f)
                        rotationZ = sin(bob * 0.8f) * 4f
                    }
            ) {
                // Soft white halo badge behind carrot
                Box(
                    modifier = Modifier
                        .size(carrotSize * 0.88f)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x66FFFFFF))
                        .border(3.dp, ImperialGoldBright, RoundedCornerShape(50))
                )
                Image(
                    painter = painterResource(R.drawable.img_core_carrot),
                    contentDescription = "萝卜保卫战",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(carrotSize)
                )
            }

            // Bold Game Title Emblem slamming down
            val t = titleSlamAnim.value
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(y = (-8).dp)
                    .graphicsLayer {
                        translationY = (1f - t) * -90f
                        val sc = 0.45f + 0.55f * t
                        scaleX = sc
                        scaleY = sc
                        alpha = t.coerceIn(0f, 1f)
                    }
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    border = BorderStroke(3.dp, ChocoOutline),
                    shadowElevation = 8.dp
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                Brush.verticalGradient(
                                    listOf(JellyOrange, JellyOrangeDark)
                                )
                            )
                            .padding(horizontal = 28.dp, vertical = if (compact) 6.dp else 9.dp)
                    ) {
                        Text(
                            text = "萝卜保卫战",
                            color = Color.White,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = if (compact) 28.sp else 34.sp,
                                letterSpacing = 3.sp
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(Modifier.height(if (compact) 6.dp else 10.dp))

            // Tagline candy pill
            Surface(
                color = JellyYellow,
                shape = RoundedCornerShape(50),
                border = BorderStroke(2.dp, ChocoOutline),
                modifier = Modifier.graphicsLayer {
                    alpha = subtitleAnim.value
                    translationY = (1f - subtitleAnim.value) * 18f
                }
            ) {
                Text(
                    text = "塔防 · 进化分支 · 御魂肉鸽",
                    color = ChocoInk,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    ),
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            Spacer(Modifier.height(if (compact) 12.dp else 18.dp))

            // Glossy candy loading bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.graphicsLayer {
                    alpha = (progressAnim.value * 3f).coerceIn(0f, 1f)
                }
            ) {
                Box(
                    modifier = Modifier
                        .width(if (compact) 200.dp else 240.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xCCFFFFFF))
                        .border(2.dp, ChocoOutline, RoundedCornerShape(50))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressAnim.value.coerceIn(0.04f, 1f))
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(JellyGreen, ImperialGoldBright, JellyOrange)
                                )
                            )
                    )
                    // Glossy highlight strip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressAnim.value.coerceIn(0.04f, 1f))
                            .height(4.dp)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0x77FFFFFF))
                    )
                }
                Text(
                    text = "${(progressAnim.value * 100).toInt()}%",
                    color = ChocoInk,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                    modifier = Modifier.width(38.dp)
                )
            }
        }

        // 5. Top-right Skip button with 48.dp touch target
        Surface(
            color = Color(0xBBFFFFFF),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.8.dp, ChocoOutline),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .minimumInteractiveComponentSize()
                .height(48.dp)
                .clickable(onClick = { finishNow() })
                .testTag("opening_skip_button")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "跳过开场",
                    color = ChocoInk,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                    maxLines = 1
                )
            }
        }

        // Bottom hint
        Text(
            text = "轻触任意位置直接进入",
            color = ChocoInk.copy(alpha = 0.72f),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(bottom = 10.dp)
                .graphicsLayer { alpha = subtitleAnim.value * (0.65f + 0.35f * sin(bob * 1.5f)) }
        )
    }
}
