package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.StoryChapter
import com.example.ui.theme.ChocoInk
import com.example.ui.theme.ChocoMuted
import com.example.ui.theme.ChocoOutline
import com.example.ui.theme.CreamCard
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.JellyGreen
import com.example.ui.theme.JellyGreenDark
import com.example.ui.theme.JellyOrange
import com.example.ui.theme.JellyOrangeDark
import com.example.ui.theme.JellyYellow
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class StoryAmbientTheme {
    ORCHARD_SUN,
    DESERT_SAND,
    SNOW_FLAKE,
    SAKURA_PETAL,
    VOLCANO_EMBER
}

private data class StoryCutsceneVisuals(
    @DrawableRes val bgRes: Int,
    @DrawableRes val leadMonsterRes: Int,
    @DrawableRes val supportMonsterRes: Int,
    @DrawableRes val extraMonsterRes: Int,
    val leadMonsterName: String,
    val alertCallout: String,
    val calmLeadLine: String,
    val assembleCallout: String,
    val ambient: StoryAmbientTheme,
    val tintTop: Color,
    val tintBottom: Color
)

private fun visualsForChapter(chapter: StoryChapter): StoryCutsceneVisuals = when (chapter.mapId) {
    "golden_desert" -> StoryCutsceneVisuals(
        bgRes = R.drawable.img_bg_desert,
        leadMonsterRes = R.drawable.img_monster_turtle,
        supportMonsterRes = R.drawable.img_monster_slime,
        extraMonsterRes = R.drawable.img_monster_rabbit,
        leadMonsterName = "铁甲龟军团",
        alertCallout = "东西沙门失守！",
        calmLeadLine = "第二幕 · 炽热绿洲微风轻拂，清泉旁金萝卜正警惕四周……",
        assembleCallout = "中央光环就绪，迎战！",
        ambient = StoryAmbientTheme.DESERT_SAND,
        tintTop = Color(0x44FFF0B8),
        tintBottom = Color(0xAA4D2A0E)
    )
    "frost_valley" -> StoryCutsceneVisuals(
        bgRes = R.drawable.img_bg_snow,
        leadMonsterRes = R.drawable.img_monster_bubble,
        supportMonsterRes = R.drawable.img_monster_rabbit,
        extraMonsterRes = R.drawable.img_monster_elite,
        leadMonsterName = "霜晶泡泡群",
        alertCallout = "三重冰门开启！",
        calmLeadLine = "第三幕 · 漫天雪花飘落，霜晶封印正在悄然松动……",
        assembleCallout = "冰火交织，守住星芒！",
        ambient = StoryAmbientTheme.SNOW_FLAKE,
        tintTop = Color(0x44CBEFFF),
        tintBottom = Color(0xAA102A43)
    )
    "sakura_sanctuary" -> StoryCutsceneVisuals(
        bgRes = R.drawable.img_bg_sakura,
        leadMonsterRes = R.drawable.img_monster_elite,
        supportMonsterRes = R.drawable.img_monster_bat,
        extraMonsterRes = R.drawable.img_monster_bubble,
        leadMonsterName = "尖角王与飞鼠",
        alertCallout = "花瓣环道告警！",
        calmLeadLine = "第四幕 · 落英缤纷的双环秘境，古老石灯笼泛起暖光……",
        assembleCallout = "火力全开，守护落英！",
        ambient = StoryAmbientTheme.SAKURA_PETAL,
        tintTop = Color(0x44FFD6E7),
        tintBottom = Color(0xAA3B192B)
    )
    "volcano_fortress" -> StoryCutsceneVisuals(
        bgRes = R.drawable.img_bg_volcano,
        leadMonsterRes = R.drawable.img_monster_boss,
        supportMonsterRes = R.drawable.img_monster_elite,
        extraMonsterRes = R.drawable.img_monster_turtle,
        leadMonsterName = "紫晶魔王亲征",
        alertCallout = "终局警报！魔王降临！",
        calmLeadLine = "最终幕 · 四方火山闸门轰鸣，决战的时刻终于到来……",
        assembleCallout = "全力决战，守护阳光！",
        ambient = StoryAmbientTheme.VOLCANO_EMBER,
        tintTop = Color(0x44FF884D),
        tintBottom = Color(0xBB3B0D0C)
    )
    else -> StoryCutsceneVisuals(
        bgRes = R.drawable.img_bg_orchard,
        leadMonsterRes = R.drawable.img_monster_slime,
        supportMonsterRes = R.drawable.img_monster_rabbit,
        extraMonsterRes = R.drawable.img_monster_turtle,
        leadMonsterName = "粉泥怪与闪电兔",
        alertCallout = "木门响动！有偷菜贼！",
        calmLeadLine = "云海之上的玩具王国迎来清晨，晨曦种子的光芒却在果园喷泉中悄然熄灭……",
        assembleCallout = "架起炮塔，保护果园！",
        ambient = StoryAmbientTheme.ORCHARD_SUN,
        tintTop = Color(0x38FFF5BA),
        tintBottom = Color(0x99183B22)
    )
}

private data class AmbientSeed(
    val x: Float,
    val y: Float,
    val size: Float,
    val speed: Float,
    val phase: Float
)

private val STORY_AMBIENT_SEEDS: List<AmbientSeed> = List(26) { i ->
    val fx = ((i * 37 + 13) % 100) / 100f
    val fy = ((i * 53 + 7) % 100) / 100f
    val fs = 0.55f + ((i * 19) % 10) / 10f
    val sp = 0.55f + ((i * 29) % 11) / 10f
    val ph = ((i * 41) % 628) / 100f
    AmbientSeed(fx, fy, fs, sp, ph)
}

/**
 * Full-screen landscape comic-storybook animated cutscene for each Main Story chapter.
 * Plays automatically when entering a battle chapter and can be replayed from the Story Hub tab.
 */
@Composable
fun StoryCutsceneOverlay(
    chapter: StoryChapter,
    spawnCount: Int,
    isReplay: Boolean = false,
    onStartBattle: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val visuals = remember(chapter.mapId) { visualsForChapter(chapter) }
    val accent = Color(chapter.accentHex)
    val tier10 = chapter.rewardTiers.firstOrNull()

    // 3 lively storyboard scenes:
    // 0 -> Calm opening & Ken Burns pan + carrot arrival
    // 1 -> Villains rush in with comic speed lines & alert burst
    // 2 -> Hero powers up with radial golden aura & mission briefing
    var sceneIndex by remember(chapter.mapId) { mutableIntStateOf(0) }
    var textRevealCompleted by remember(chapter.mapId, sceneIndex) { mutableStateOf(false) }

    val targetLine = remember(chapter.mapId, sceneIndex) {
        when (sceneIndex) {
            0 -> visuals.calmLeadLine
            1 -> chapter.introLine
            else -> chapter.climaxLine
        }
    }

    var typedCount by remember(chapter.mapId, sceneIndex) { mutableIntStateOf(0) }
    LaunchedEffect(chapter.mapId, sceneIndex, targetLine) {
        typedCount = 0
        textRevealCompleted = false
        for (i in 1..targetLine.length) {
            typedCount = i
            delay(28L)
        }
        textRevealCompleted = true
        if (sceneIndex < 2) {
            delay(2100L)
            sceneIndex++
        }
    }

    // Scene-specific entrance animations
    val carrotEntry = remember(chapter.mapId) { Animatable(0f) }
    val villainEntry = remember(chapter.mapId) { Animatable(0f) }
    val powerBurst = remember(chapter.mapId) { Animatable(0f) }
    val shakeAnim = remember(chapter.mapId) { Animatable(0f) }
    // Short visual punctuation for invasion and rally beats.
    val impactPulse = remember(chapter.mapId) { Animatable(0f) }

    LaunchedEffect(chapter.mapId, sceneIndex) {
        when (sceneIndex) {
            0 -> {
                impactPulse.snapTo(0f)
                carrotEntry.snapTo(0f)
                villainEntry.snapTo(0f)
                powerBurst.snapTo(0f)
                carrotEntry.animateTo(
                    1f,
                    animationSpec = spring(dampingRatio = 0.56f, stiffness = Spring.StiffnessLow)
                )
            }
            1 -> {
                carrotEntry.snapTo(1f)
                powerBurst.snapTo(0f)
                villainEntry.snapTo(0f)
                villainEntry.animateTo(
                    1f,
                    animationSpec = spring(dampingRatio = 0.52f, stiffness = 220f)
                )
                // Quick comic impact shake
                impactPulse.snapTo(1f)
                shakeAnim.snapTo(1f)
                impactPulse.animateTo(0f, tween(520, easing = FastOutSlowInEasing))
                shakeAnim.animateTo(0f, tween(340, easing = FastOutSlowInEasing))
            }
            else -> {
                impactPulse.snapTo(0.72f)
                impactPulse.animateTo(0f, tween(760, easing = FastOutSlowInEasing))
                carrotEntry.snapTo(1f)
                villainEntry.snapTo(1f)
                powerBurst.snapTo(0f)
                powerBurst.animateTo(
                    1f,
                    animationSpec = spring(dampingRatio = 0.58f, stiffness = 190f)
                )
            }
        }
    }

    // Continuous living motion
    val infinite = rememberInfiniteTransition(label = "story_cutscene_motion")
    val ambientClock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(7200, easing = LinearEasing), RepeatMode.Restart),
        label = "ambient_clock"
    )
    val kenBurns by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(11000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "ken_burns"
    )
    val bobPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1900, easing = LinearEasing), RepeatMode.Restart),
        label = "bob_phase"
    )
    val raySpin by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(16000, easing = LinearEasing), RepeatMode.Restart),
        label = "ray_spin"
    )
    val villainProgress = villainEntry.value
    val carrotBobY = sin(bobPhase) * 6f
    val scenePanOffset by animateFloatAsState(
        targetValue = when (sceneIndex) {
            0 -> -14f
            1 -> 14f
            else -> 0f
        },
        animationSpec = tween(1200, easing = FastOutSlowInEasing),
        label = "scene_pan"
    )

    val stageTap = remember { MutableInteractionSource() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF101915))
            .clickable(interactionSource = stageTap, indication = null) {
                if (!textRevealCompleted) {
                    typedCount = targetLine.length
                    textRevealCompleted = true
                } else if (sceneIndex < 2) {
                    sceneIndex++
                }
            }
    ) {
        val compactHeight = maxHeight < 420.dp
        val carrotSize = if (compactHeight) 118.dp else 148.dp
        val leadMonsterSize = if (compactHeight) 96.dp else 120.dp
        val sideMonsterSize = if (compactHeight) 70.dp else 88.dp

        // 1. Living Ken Burns painted chapter backdrop
        Image(
            painter = painterResource(visuals.bgRes),
            contentDescription = chapter.mapName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val zoom = 1.08f + kenBurns * 0.08f + (if (sceneIndex == 1) 0.03f else 0f)
                    scaleX = zoom
                    scaleY = zoom
                    translationX = scenePanOffset + (kenBurns - 0.5f) * 24f +
                        sin(shakeAnim.value * 28f) * shakeAnim.value * 12f
                    translationY = cos(shakeAnim.value * 34f) * shakeAnim.value * 6f
                }
        )

        // 2. Atmospheric vignette + tint matching chapter mood
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to visuals.tintTop,
                        0.45f to Color(0x18000000),
                        1f to visuals.tintBottom
                    )
                )
        )

        // 3. Canvas layer: speed lines (Scene 1), radial hero sunburst (Scene 2), ambient particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Sunburst aura behind hero Carrot during Scene 2 & 3
            if (sceneIndex == 2 && powerBurst.value > 0.01f) {
                val center = Offset(w * 0.25f, h * 0.44f)
                val rayCount = 12
                val maxR = maxOf(w, h) * 0.72f * powerBurst.value
                for (r in 0 until rayCount) {
                    val angle = ((raySpin + r * (360f / rayCount)) * PI / 180.0).toFloat()
                    val halfSpread = 0.095f
                    val path = Path().apply {
                        moveTo(center.x, center.y)
                        lineTo(center.x + cos(angle - halfSpread) * maxR, center.y + sin(angle - halfSpread) * maxR)
                        lineTo(center.x + cos(angle + halfSpread) * maxR, center.y + sin(angle + halfSpread) * maxR)
                        close()
                    }
                    drawPath(path, color = ImperialGoldBright.copy(alpha = 0.16f * powerBurst.value))
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(ImperialGoldBright.copy(alpha = 0.45f * powerBurst.value), Color.Transparent),
                        center = center,
                        radius = h * 0.36f
                    ),
                    radius = h * 0.36f,
                    center = center
                )
            }

            // Diagonal comic speed lines during villain invasion (Scene 1)
            if (sceneIndex == 1) {
                val lineAlpha = (0.28f + 0.12f * sin(bobPhase * 2f)).coerceIn(0.1f, 0.45f)
                for (i in 0..9) {
                    val frac = i / 9f
                    val yStart = h * (0.06f + frac * 0.88f)
                    val offset = ((ambientClock * 2.5f + i * 0.17f) % 1f) * w * 0.25f
                    drawLine(
                        color = accent.copy(alpha = lineAlpha),
                        start = Offset(w - offset, yStart),
                        end = Offset(w * 0.62f - offset * 0.6f, yStart - h * 0.06f),
                        strokeWidth = if (i % 3 == 0) 6f else 3f,
                        cap = StrokeCap.Round
                    )
                }
            }

            // Chapter-specific ambient particles
            for (seed in STORY_AMBIENT_SEEDS) {
                val t = (ambientClock * seed.speed + seed.phase / (2f * PI.toFloat())) % 1f
                when (visuals.ambient) {
                    StoryAmbientTheme.ORCHARD_SUN -> {
                        val px = ((seed.x + t * 0.25f) % 1f) * w
                        val py = ((seed.y + sin(t * 2f * PI.toFloat() + seed.phase) * 0.05f + 1f) % 1f) * h
                        val r = 4f + seed.size * 5f
                        drawCircle(
                            color = if (seed.phase > 3f) Color(0xAAFFF59D) else Color(0x8899F0A2),
                            radius = r,
                            center = Offset(px, py)
                        )
                    }
                    StoryAmbientTheme.DESERT_SAND -> {
                        val px = ((seed.x - t * 0.9f + 1f) % 1f) * w
                        val py = (seed.y + sin(t * 4f + seed.phase) * 0.04f) * h
                        drawLine(
                            color = Color(0x88FFD98A),
                            start = Offset(px, py),
                            end = Offset(px + 22f * seed.size, py + 3f),
                            strokeWidth = 2.5f + seed.size,
                            cap = StrokeCap.Round
                        )
                    }
                    StoryAmbientTheme.SNOW_FLAKE -> {
                        val px = (seed.x * w + sin(t * 2f * PI.toFloat() + seed.phase) * 34f + w) % w
                        val py = t * h
                        drawCircle(
                            color = Color(0xCCFFFFFF),
                            radius = 3f + seed.size * 3.8f,
                            center = Offset(px, py)
                        )
                    }
                    StoryAmbientTheme.SAKURA_PETAL -> {
                        val px = ((seed.x - t * 0.38f + 1f) % 1f) * w + sin(t * 6f + seed.phase) * 20f
                        val py = t * h
                        drawCircle(
                            color = if (seed.size > 1f) Color(0xCCFFB3C6) else Color(0xBBFFE5EC),
                            radius = 4f + seed.size * 3.2f,
                            center = Offset(px, py)
                        )
                    }
                    StoryAmbientTheme.VOLCANO_EMBER -> {
                        val px = (seed.x * w + sin(t * 5f + seed.phase) * 24f + w) % w
                        val py = (1f - t) * h
                        val glow = (1f - t).coerceIn(0.2f, 1f)
                        drawCircle(
                            color = if (seed.phase > 3.1f) Color(0xFFFFB703).copy(alpha = glow * 0.9f)
                            else Color(0xFFFF595E).copy(alpha = glow * 0.85f),
                            radius = 3.2f + seed.size * 3.6f,
                            center = Offset(px, py)
                        )
                    }
                }
            }

            // Expanding shockwave punctuates the invasion and rally scenes.
            if (impactPulse.value > 0.01f) {
                val center = if (sceneIndex == 1) Offset(w * 0.76f, h * 0.43f)
                    else Offset(w * 0.25f, h * 0.44f)
                val progress = 1f - impactPulse.value
                drawCircle(
                    color = Color.White.copy(alpha = impactPulse.value * 0.48f),
                    radius = 28f + progress * maxOf(w, h) * 0.34f,
                    center = center,
                    style = Stroke(width = 3f + impactPulse.value * 5f)
                )
                drawCircle(
                    color = accent.copy(alpha = impactPulse.value * 0.18f),
                    radius = 18f + progress * maxOf(w, h) * 0.24f,
                    center = center,
                    style = Stroke(width = 8f * impactPulse.value)
                )
            }

            // Soft stage ground shadow ellipses under characters
            drawOval(
                color = Color(0x55000000),
                topLeft = Offset(w * 0.16f, h * 0.56f),
                size = androidx.compose.ui.geometry.Size(w * 0.17f, h * 0.055f)
            )
            if (sceneIndex >= 1 && villainProgress > 0.05f) {
                drawOval(
                    color = Color(0x55000000),
                    topLeft = Offset(w * (0.64f + (1f - villainProgress) * 0.3f), h * 0.56f),
                    size = androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.058f)
                )
            }
        }

        // 4. Hero & Villain Character Stage
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Top bar: Chapter ribbon + scene progress dots + Skip button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = accent,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(2.dp, ChocoOutline),
                        shadowElevation = 3.dp
                    ) {
                        Text(
                            text = "第${chapter.chapterNumber}章 · ${chapter.mapName}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    // Scene stepper dots (tappable to jump between scenes)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        repeat(3) { idx ->
                            val isActive = idx == sceneIndex
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clickable { sceneIndex = idx }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .height(8.dp)
                                        .width(if (isActive) 22.dp else 8.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(if (isActive) ImperialGoldBright else Color(0x88FFFFFF))
                                        .border(1.dp, ChocoOutline, RoundedCornerShape(50))
                                )
                            }
                        }
                    }
                }

                // Skip / Close pill button
                Surface(
                    color = Color(0xBB1F1713),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.5.dp, Color(0xAAFFFFFF)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .clickable(onClick = onDismiss)
                        .testTag("story_cutscene_skip_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    ) {
                        Text(
                            text = if (isReplay) "关闭剧场" else "跳过动画",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }
            }

            // Hero Carrot on the left stage
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = if (compactHeight) 36.dp else 56.dp, bottom = if (compactHeight) 56.dp else 72.dp)
                    .graphicsLayer {
                        val enter = carrotEntry.value
                        val surpriseHop = if (sceneIndex == 1) -14f * shakeAnim.value else 0f
                        val powerScale = if (sceneIndex == 2) 1f + 0.08f * powerBurst.value + sin(bobPhase * 2f) * 0.025f else 1f
                        translationY = (1f - enter) * 140f + carrotBobY + surpriseHop
                        scaleX = (0.4f + 0.6f * enter) * powerScale
                        scaleY = (0.4f + 0.6f * enter) * powerScale * (1f + sin(bobPhase) * 0.03f)
                        rotationZ = when (sceneIndex) {
                            1 -> -6f + sin(bobPhase * 3f) * 3f
                            2 -> sin(bobPhase) * 3f
                            else -> sin(bobPhase) * 4f
                        }
                    },
                contentAlignment = Alignment.TopCenter
            ) {
                Image(
                    painter = painterResource(R.drawable.img_core_carrot),
                    contentDescription = "萝卜主角",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(carrotSize)
                )

                // Comic reaction bubble overhead in Scene 1 & Scene 2
                AnimatedContent(
                    targetState = sceneIndex,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "carrot_callout",
                    modifier = Modifier.offset(x = 34.dp, y = (-26).dp)
                ) { sc ->
                    if (sc == 1) {
                        Surface(
                            color = Color(0xFFFFF3CD),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, Color(0xFFE63946)),
                            shadowElevation = 4.dp
                        ) {
                            Text(
                                text = "❗ ${visuals.alertCallout}",
                                color = Color(0xFFB51717),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    } else if (sc == 2) {
                        Surface(
                            color = JellyYellow,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(2.dp, ChocoOutline),
                            shadowElevation = 4.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = JellyOrangeDark,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = visuals.assembleCallout,
                                    color = ChocoInk,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Villain Monsters rushing in from the right stage in Scene 1 & Scene 2
            if (sceneIndex >= 1) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = if (compactHeight) 28.dp else 48.dp, bottom = if (compactHeight) 50.dp else 66.dp)
                        .graphicsLayer {
                            translationX = (1f - villainProgress) * 320f
                            alpha = villainProgress.coerceIn(0f, 1f)
                        },
                    contentAlignment = Alignment.BottomCenter
                ) {
                    // Back-left support monster
                    Image(
                        painter = painterResource(visuals.supportMonsterRes),
                        contentDescription = "增援怪兽",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .offset(x = (-68).dp, y = (-8).dp)
                            .size(sideMonsterSize)
                            .graphicsLayer {
                                translationY = sin(bobPhase * 1.4f + 1.2f) * 8f
                                rotationZ = -6f + sin(bobPhase * 2f) * 4f
                            }
                    )
                    // Back-right extra monster
                    Image(
                        painter = painterResource(visuals.extraMonsterRes),
                        contentDescription = "随行怪兽",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .offset(x = 58.dp, y = (-18).dp)
                            .size(sideMonsterSize)
                            .graphicsLayer {
                                translationY = cos(bobPhase * 1.5f + 0.6f) * 7f
                                rotationZ = 7f
                            }
                    )
                    // Lead villain monster
                    Image(
                        painter = painterResource(visuals.leadMonsterRes),
                        contentDescription = visuals.leadMonsterName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(leadMonsterSize)
                            .graphicsLayer {
                                val stomp = sin(bobPhase * 1.8f) * 9f
                                translationY = stomp
                                scaleX = 1f + cos(bobPhase * 1.8f) * 0.04f
                                scaleY = 1f - cos(bobPhase * 1.8f) * 0.04f
                            }
                    )
                    // Menacing name pill
                    Surface(
                        color = Color(0xDD2B1418),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.5.dp, accent),
                        modifier = Modifier.offset(y = 14.dp)
                    ) {
                        Text(
                            text = "${visuals.leadMonsterName} · ${spawnCount}口来袭",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // 5. Storybook Cream Dialogue & Controls Card pinned cleanly at the bottom
            androidx.compose.animation.AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = if (compactHeight) 8.dp else 12.dp)
            ) {
                Surface(
                    color = CreamCard.copy(alpha = 0.96f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(2.5.dp, ChocoOutline),
                    shadowElevation = 8.dp,
                    modifier = Modifier.widthIn(max = 680.dp).fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = if (compactHeight) 8.dp else 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Chapter accent stripe
                        Box(
                            modifier = Modifier
                                .width(6.dp)
                                .height(if (compactHeight) 56.dp else 64.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(accent)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = chapter.title,
                                    color = ChocoInk,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                                Surface(color = accent.copy(alpha = 0.22f), shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = when (sceneIndex) {
                                            0 -> "序幕"
                                            1 -> "遇袭"
                                            else -> "集结"
                                        },
                                        color = ChocoInk,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                                    )
                                }
                            }

                            Text(
                                text = targetLine.take(typedCount.coerceIn(0, targetLine.length)),
                                color = ChocoMuted,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 16.sp
                                ),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (tier10 != null) {
                                Text(
                                    text = "🎯 目标：守住${tier10.targetWave}波领 ${tier10.rewardDiamonds}钻 + ${tier10.rewardEssence}星尘${tier10.rewardChipRarity?.let { " + ${it.label}芯片" }.orEmpty()}",
                                    color = JellyOrangeDark,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 10.sp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Action Buttons (48.dp touch targets!)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (sceneIndex < 2) {
                                CarrotJellyButton(
                                    onClick = { sceneIndex++ },
                                    topColor = Color(0xFFFFFFFF),
                                    bottomColor = Color(0xFFE7DAC1),
                                    cornerRadius = 14.dp,
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("story_intro_next_button")
                                ) {
                                    Text(
                                        text = "下一幕",
                                        color = ChocoInk,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                        maxLines = 1
                                    )
                                }
                            } else {
                                CarrotJellyButton(
                                    onClick = onDismiss,
                                    topColor = Color(0xFFFFFFFF),
                                    bottomColor = Color(0xFFE7DAC1),
                                    cornerRadius = 14.dp,
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("story_intro_dismiss_button")
                                ) {
                                    Text(
                                        text = if (isReplay) "关闭" else "知道了",
                                        color = ChocoInk,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                        maxLines = 1
                                    )
                                }
                            }

                            CarrotJellyButton(
                                onClick = onStartBattle,
                                topColor = if (sceneIndex == 2) JellyOrange else JellyGreen,
                                bottomColor = if (sceneIndex == 2) JellyOrangeDark else JellyGreenDark,
                                cornerRadius = 14.dp,
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("story_intro_start_button")
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(2.dp))
                                Text(
                                    text = if (isReplay) "出战" else "直接出战",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
