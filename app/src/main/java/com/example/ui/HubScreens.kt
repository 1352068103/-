package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.PlayerProfileEntity
import com.example.game.AchievementId
import com.example.game.GachaItemKind
import com.example.game.GachaPool
import com.example.game.GachaPullResult
import com.example.game.HubTab
import com.example.game.MapDefinitions
import com.example.game.PermBuffId
import com.example.game.StoryCatalog
import com.example.game.StoryRewardTier
import com.example.game.TowerSkinId
import com.example.game.UiControlState
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.InkDark
import com.example.ui.theme.Jade
import com.example.ui.theme.ShrineNight
import com.example.ui.theme.ShrineNightCard
import com.example.ui.theme.ShrineNightSurface
import com.example.ui.theme.Vermilion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun HubScreen(
    profile: PlayerProfileEntity,
    ui: UiControlState,
    onSelectTab: (HubTab) -> Unit,
    onBack: () -> Unit,
    onPullGacha: (Int) -> Unit,
    onClearGachaResults: () -> Unit,
    onSelectSkin: (TowerSkinId) -> Unit,
    onClaimAchievement: (AchievementId) -> Unit,
    onClaimStoryReward: (StoryRewardTier) -> Unit = {},
    onStartMap: (String) -> Unit = {}
) {
    BackHandler { onBack() }

    val unclaimedCount = profile.unclaimedAchievementCount()
    val unclaimedStory = profile.unclaimedStoryRewardCount()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShrineNight)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Header bar with currencies
        Surface(color = ShrineNightSurface, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("hub_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回", tint = Color.White)
                    }
                    Text(
                        text = ui.hubTab.label,
                        color = ImperialGoldBright,
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = Color(0xFF284F3C),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ImperialGoldBright)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFFFF8FAB), modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("${profile.magatama}", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    Spacer(Modifier.width(6.dp))
                    Surface(
                        color = Color(0xFF343554),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(0xFFE0B8FF))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFE0B8FF), modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("${profile.soulEssence}", color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HubTab.entries.forEach { tab ->
                        val active = ui.hubTab == tab
                        val badge = when {
                            tab == HubTab.STORY && unclaimedStory > 0 -> " ($unclaimedStory)"
                            tab == HubTab.ACHIEVEMENTS && unclaimedCount > 0 -> " ($unclaimedCount)"
                            else -> ""
                        }
                        Surface(
                            onClick = { onSelectTab(tab) },
                            color = if (active) Vermilion else ShrineNightCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) ImperialGoldBright else Color(0x44CBB28A)),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("hub_tab_${tab.name}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    "${tab.label}$badge",
                                    color = if (active) Color.White else Color(0xFFE5D4B8),
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Body content
        when (ui.hubTab) {
            HubTab.STORY -> StoryTabContent(
                profile = profile,
                onClaimReward = onClaimStoryReward,
                onStartMap = onStartMap
            )
            HubTab.GACHA -> GachaTabContent(profile = profile, onPullGacha = onPullGacha)
            HubTab.SKINS -> SkinsTabContent(profile = profile, onSelectSkin = onSelectSkin)
            HubTab.ACHIEVEMENTS -> AchievementsTabContent(profile = profile, onClaim = onClaimAchievement)
        }
    }

    if (ui.gachaResults.isNotEmpty()) {
        GachaResultsDialog(
            results = ui.gachaResults,
            onDismiss = onClearGachaResults,
            onPullAgain = {
                onClearGachaResults()
                onPullGacha(if (ui.gachaResults.size >= 10) 10 else 1)
            }
        )
    }
}

@Composable
private fun StoryTabContent(
    profile: PlayerProfileEntity,
    onClaimReward: (StoryRewardTier) -> Unit,
    onStartMap: (String) -> Unit
) {
    val claimed = profile.claimedStoryRewards()
    val allTiers = StoryCatalog.allTiers()
    val clearedChapters = StoryCatalog.CHAPTERS.count { profile.bestWaveForMap(it.mapId) >= 10 }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                color = Color(0xFF235941),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ImperialGoldBright),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = ImperialGoldBright,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("萝卜保卫战 · 主线剧情", color = Color.White, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                            Text(
                                "已通关 $clearedChapters / ${StoryCatalog.CHAPTERS.size} 章 · 已领奖励 ${claimed.size} / ${allTiers.size}",
                                color = Color(0xFFE5D4B8),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    Surface(
                        color = Color(0x44FFD86B),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, ImperialGoldBright)
                    ) {
                        Text(
                            "绝/极芯片奖励",
                            color = ImperialGoldBright,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        items(StoryCatalog.CHAPTERS, key = { it.mapId }) { chapter ->
            val mapDef = MapDefinitions.ALL_MAPS.firstOrNull { it.id == chapter.mapId } ?: MapDefinitions.SUNNY_ORCHARD
            val bestWave = profile.bestWaveForMap(chapter.mapId)
            val accent = Color(chapter.accentHex)
            val hasClaimable = chapter.rewardTiers.any { bestWave >= it.targetWave && it.id !in claimed }

            Surface(
                color = ShrineNightCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    if (hasClaimable) 1.8.dp else 1.dp,
                    if (hasClaimable) ImperialGoldBright else accent.copy(alpha = 0.55f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(5.dp)
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(accent)
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        chapter.title,
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                    )
                                    Surface(color = accent.copy(alpha = 0.25f), shape = RoundedCornerShape(4.dp)) {
                                        Text(
                                            "${chapter.mapName} · ${mapDef.spawnPoints.size}口",
                                            color = accent,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (bestWave > 0) {
                                        Surface(color = Color(0xFF1F543D), shape = RoundedCornerShape(4.dp)) {
                                            Text(
                                                "最佳 W$bestWave",
                                                color = Color(0xFF7CF0A8),
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    chapter.introLine,
                                    color = Color(0xFFEBDCC4),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                Text(
                                    "目标提示：${chapter.climaxLine}",
                                    color = accent.copy(alpha = 0.92f),
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(top = 1.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Button(
                            onClick = { onStartMap(chapter.mapId) },
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = InkDark),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(48.dp).testTag("story_start_${chapter.mapId}")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("出战", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black))
                        }
                    }

                    // Claimable Reward Tiers Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chapter.rewardTiers.forEach { tier ->
                            val isClaimed = tier.id in claimed
                            val canClaim = bestWave >= tier.targetWave && !isClaimed
                            val progress = (bestWave.toFloat() / tier.targetWave).coerceIn(0f, 1f)
                            val remaining = (tier.targetWave - bestWave).coerceAtLeast(0)

                            Surface(
                                color = if (canClaim) Color(0xFF3E351A) else Color(0xFF172C24),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    if (canClaim) 1.5.dp else 1.dp,
                                    if (canClaim) ImperialGoldBright else Color(0x44FFFFFF)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            tier.label,
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                        )
                                        Text(
                                            buildString {
                                                append("钻石+${tier.rewardDiamonds} 星尘+${tier.rewardEssence}")
                                                tier.rewardChipRarity?.let { append(" · ${it.label}芯片") }
                                            },
                                            color = ImperialGoldBright,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            color = if (bestWave >= tier.targetWave) Jade else accent,
                                            trackColor = Color(0xFF12231C),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 4.dp)
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(3.dp))
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    when {
                                        isClaimed -> Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "已领取",
                                            tint = Jade,
                                            modifier = Modifier.size(26.dp)
                                        )
                                        canClaim -> Button(
                                            onClick = { onClaimReward(tier) },
                                            colors = ButtonDefaults.buttonColors(containerColor = ImperialGold, contentColor = InkDark),
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                            modifier = Modifier.height(48.dp).testTag("claim_story_${tier.id}")
                                        ) {
                                            Text("领取", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black))
                                        }
                                        else -> Surface(color = Color(0xFF2B4D3E), shape = RoundedCornerShape(6.dp)) {
                                            Text(
                                                "差${remaining}波",
                                                color = Color(0xFFC2DFCB),
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GachaTabContent(profile: PlayerProfileEntity, onPullGacha: (Int) -> Unit) {
    val permBuffs = profile.permBuffLevels()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF131936), Color(0xFF1E2952), Color(0xFF28214F))
                )
            )
    ) {
        // Subtle starry sky & golden astrolabe rings behind the banner (Genshin Wish vibe!)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // Constellation rings
            drawCircle(
                color = Color(0xFFEBD29B).copy(alpha = 0.09f),
                radius = h * 0.62f,
                center = Offset(w * 0.36f, h * 0.48f),
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = Color(0xFF8ECAE6).copy(alpha = 0.08f),
                radius = h * 0.46f,
                center = Offset(w * 0.36f, h * 0.48f),
                style = Stroke(width = 1.4f)
            )
            // Twinkling stars
            for (i in 0 until 28) {
                val sx = ((i * 197 + 43) % 1000) / 1000f * w
                val sy = ((i * 313 + 71) % 1000) / 1000f * h
                val sr = if (i % 5 == 0) 3.4f else 1.9f
                drawCircle(
                    color = (if (i % 3 == 0) Color(0xFFFFE599) else Color(0xFFCDE9FF)).copy(alpha = 0.55f),
                    radius = sr,
                    center = Offset(sx, sy)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left: Iconic Genshin-Style Event Wish Banner Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.8.dp, Color(0xFFE5C98E)),
                color = Color.Transparent,
                modifier = Modifier.weight(1.22f).fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF283A6B), Color(0xFF3E3572), Color(0xFF1F2B4D))
                            )
                        )
                ) {
                    // Sweeping golden starlight emblem on banner
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width * 0.72f
                        val cy = size.height * 0.42f
                        drawCircle(
                            brush = Brush.radialGradient(
                                listOf(Color(0x88FFE699), Color(0x3366D9FF), Color.Transparent),
                                center = Offset(cx, cy),
                                radius = size.minDimension * 0.62f
                            ),
                            radius = size.minDimension * 0.62f,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = Color(0xFFFFE49E).copy(alpha = 0.35f),
                            radius = size.minDimension * 0.36f,
                            center = Offset(cx, cy),
                            style = Stroke(width = 2.4f)
                        )
                        // Iconic 4-point wish star
                        val sr = size.minDimension * 0.25f
                        val star = androidx.compose.ui.graphics.Path().apply {
                            moveTo(cx, cy - sr)
                            quadraticTo(cx + sr * 0.14f, cy - sr * 0.14f, cx + sr, cy)
                            quadraticTo(cx + sr * 0.14f, cy + sr * 0.14f, cx, cy + sr)
                            quadraticTo(cx - sr * 0.14f, cy + sr * 0.14f, cx - sr, cy)
                            quadraticTo(cx - sr * 0.14f, cy - sr * 0.14f, cx, cy - sr)
                            close()
                        }
                        drawPath(star, color = Color(0xFFFFF1B8))
                        drawPath(star, color = Color(0xFFE5A93C), style = Stroke(width = 2.5f))
                    }

                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top banner tag + pity pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = Color(0xFFE5A93C),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    "常驻活动祈愿",
                                    color = Color(0xFF1F160A),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                color = Color(0xAA10172D),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, Color(0xFFE5C98E).copy(alpha = 0.7f))
                            ) {
                                Text(
                                    "保底 ${profile.pityCounter}/10 · 必出5★",
                                    color = Color(0xFFFFE49E),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Center Title Block
                        Column(modifier = Modifier.fillMaxWidth(0.70f)) {
                            Text(
                                "星光果园祈愿",
                                color = Color(0xFFFFF8E6),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, fontSize = 26.sp, letterSpacing = 1.sp)
                            )
                            Text(
                                "高星芯片 · 永久肉鸽祝福 · 限量炮塔外观",
                                color = Color(0xFFD6E4FF),
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                PoolPill("芯片 52%", Color(0xFF9B5DE5))
                                PoolPill("祝福 32%", Color(0xFF2EC4B6))
                                PoolPill("外观 16%", Color(0xFFF5B727))
                            }
                        }

                        // Bottom Genshin Cream-White / Gold Twin Wish Pills
                        Column {
                            LinearProgressIndicator(
                                progress = { (profile.pityCounter / 10f).coerceIn(0f, 1f) },
                                color = Color(0xFFFFD86B),
                                trackColor = Color(0x6610172D),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).height(5.dp).clip(RoundedCornerShape(50))
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    onClick = { onPullGacha(1) },
                                    color = Color(0xFFF7F2E7),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.5.dp, Color(0xFFD9BE8A)),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("gacha_pull_1_button")
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color(0xFF3A86FF), modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "祈愿 1 次 · ${GachaPool.SINGLE_COST}",
                                            color = Color(0xFF3B352C),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                            maxLines = 1
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { onPullGacha(10) },
                                    color = Color(0xFFF4CE7A),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.5.dp, Color(0xFFFFF4CC)),
                                    modifier = Modifier.weight(1.22f).height(48.dp).testTag("gacha_pull_10_button")
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF5C3A05), modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "祈愿 10 次 · ${GachaPool.TEN_COST}",
                                            color = Color(0xFF3A2404),
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Right: Compact Starry Permanent Blessing List
            Column(modifier = Modifier.weight(0.78f)) {
                Text(
                    "永久祈愿祝福 (${profile.totalPulls}抽)",
                    color = Color(0xFFFFE49E),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    contentPadding = PaddingValues(bottom = 8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(PermBuffId.entries, key = { it.name }) { buff ->
                        val lv = permBuffs[buff] ?: 0
                        Surface(
                            color = Color(0xCC18203F),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (lv > 0) Color(buff.accentHex) else Color(0x44C8D8FF)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier.size(28.dp).clip(RoundedCornerShape(7.dp)).background(Color(buff.accentHex)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("L$lv", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(7.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(buff.displayName, color = Color.White, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                    Text(buff.descPerLevel, color = Color(0xFFBBD0F5), style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(
                                    "$lv/${buff.maxLevel}",
                                    color = if (lv > 0) Color(0xFFFFE49E) else Color(0xFF7D91B8),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PoolPill(text: String, color: Color) {
    Surface(color = color.copy(alpha = 0.85f), shape = RoundedCornerShape(50)) {
        Text(text, color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
    }
}

@Composable
private fun SkinsTabContent(profile: PlayerProfileEntity, onSelectSkin: (TowerSkinId) -> Unit) {
    val unlocked = profile.unlockedSkins()
    val active = profile.activeSkin()

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 152.dp),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(TowerSkinId.entries, key = { it.name }) { skin ->
            val isOwned = skin in unlocked
            val isEquipped = skin == active
            Surface(
                onClick = { onSelectSkin(skin) },
                color = if (isEquipped) Color(0xFF236647) else ShrineNightCard,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    if (isEquipped) 2.dp else 1.dp,
                    if (isEquipped) ImperialGoldBright else skin.rarity.color.copy(alpha = if (isOwned) 0.9f else 0.4f)
                ),
                modifier = Modifier.testTag("skin_card_${skin.name}")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Live mini Canvas tower skin preview!
                    Box(modifier = Modifier.size(68.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val s = size.minDimension * 0.68f
                            if (skin.glowHex != 0L) {
                                drawCircle(
                                    color = Color(skin.glowHex).copy(alpha = 0.35f),
                                    radius = s * 0.68f,
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 3.5f)
                                )
                            }
                            drawRoundRect(
                                color = Color(skin.baseHex),
                                topLeft = Offset(cx - s / 2f, cy - s / 2f),
                                size = Size(s, s),
                                cornerRadius = CornerRadius(if (skin.hasCrownRim) 18f else 12f, if (skin.hasCrownRim) 18f else 12f)
                            )
                            val plate = if (skin == TowerSkinId.DEFAULT) Color(0xFF3F5164) else Color(skin.plateHex)
                            val acc = if (skin == TowerSkinId.DEFAULT) Color(0xFFE6C27A) else Color(skin.accentHex)
                            if (skin.hasCrownRim) {
                                drawRoundRect(
                                    color = acc,
                                    topLeft = Offset(cx - s / 2f, cy - s / 2f),
                                    size = Size(s, s),
                                    cornerRadius = CornerRadius(18f, 18f),
                                    style = Stroke(width = 2.5f)
                                )
                            }
                            drawRoundRect(
                                color = plate,
                                topLeft = Offset(cx - s * 0.36f, cy - s * 0.36f),
                                size = Size(s * 0.72f, s * 0.72f),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                            drawCircle(color = acc, radius = s * 0.19f, center = Offset(cx, cy))
                            if (skin.hasOrbitSparks) {
                                for (i in 0 until 3) {
                                    val ang = i * (2f * PI.toFloat() / 3f)
                                    drawCircle(
                                        color = acc,
                                        radius = 4.5f,
                                        center = Offset(cx + cos(ang) * s * 0.56f, cy + sin(ang) * s * 0.56f)
                                    )
                                }
                            }
                        }
                        if (!isOwned) {
                            Icon(Icons.Rounded.Lock, contentDescription = "未解锁", tint = Color(0xDDFFFFFF), modifier = Modifier.size(22.dp))
                        }
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(color = skin.rarity.color, shape = RoundedCornerShape(4.dp)) {
                            Text(skin.rarity.label, color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                        }
                        Spacer(Modifier.width(5.dp))
                        Text(skin.displayName, color = Color.White, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    }
                    Text(
                        skin.desc,
                        color = Color(0xFFD9C5A3),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 2,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = when {
                            isEquipped -> Jade
                            isOwned -> ImperialGold
                            else -> Color(0xFF335C47)
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            when {
                                isEquipped -> "当前使用"
                                isOwned -> "点击装备"
                                else -> "扭蛋机获取"
                            },
                            color = if (isOwned && !isEquipped) InkDark else Color.White,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementsTabContent(
    profile: PlayerProfileEntity,
    onClaim: (AchievementId) -> Unit
) {
    val claimed = profile.claimedAchievements()
    val doneCount = AchievementId.entries.count { profile.achievementProgress(it) >= it.target }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Surface(
                color = Color(0xFF235941),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ImperialGoldBright),
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ImperialGoldBright, modifier = Modifier.size(28.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("成就总进度", color = Color.White, style = MaterialTheme.typography.titleMedium)
                            Text("已达成 $doneCount / ${AchievementId.entries.size} · 已领取 ${claimed.size}", color = Color(0xFFE5D4B8), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }

        items(AchievementId.entries, key = { it.name }) { ach ->
            val progress = profile.achievementProgress(ach).coerceAtMost(ach.target)
            val isDone = progress >= ach.target
            val isClaimed = ach in claimed

            Surface(
                color = ShrineNightCard,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    if (isDone && !isClaimed) 1.5.dp else 1.dp,
                    if (isDone && !isClaimed) ImperialGoldBright else Color(ach.accentHex).copy(alpha = 0.45f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(ach.displayName, color = Color.White, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "+${ach.rewardMagatama}钻石 +${ach.rewardEssence}星尘",
                                color = ImperialGoldBright,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Text(ach.desc, color = Color(0xFFD9C5A3), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { progress.toFloat() / ach.target.coerceAtLeast(1) },
                                color = if (isDone) Jade else Color(ach.accentHex),
                                trackColor = Color(0xFF173D2D),
                                modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("$progress/${ach.target}", color = Color(0xFFD6EEDD), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    when {
                        isClaimed -> Icon(Icons.Rounded.CheckCircle, contentDescription = "已领取", tint = Jade, modifier = Modifier.size(28.dp))
                        isDone -> Button(
                            onClick = { onClaim(ach) },
                            colors = ButtonDefaults.buttonColors(containerColor = ImperialGold, contentColor = InkDark),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.height(48.dp).testTag("claim_ach_${ach.name}")
                        ) {
                            Text("领取", style = MaterialTheme.typography.labelMedium)
                        }
                        else -> Surface(color = Color(0xFF335C47), shape = RoundedCornerShape(8.dp)) {
                            Text("进行中", color = Color(0xFFC2DFCB), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GachaResultsDialog(
    results: List<GachaPullResult>,
    onDismiss: () -> Unit,
    onPullAgain: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        listOf(Color(0xF51D2B57), Color(0xFA0D1329)),
                        radius = 1200f
                    )
                )
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "✦ 祈愿获得 · ${results.size} 连",
                        color = Color(0xFFFFE599),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                    )
                    Text(
                        "金光=绝/极/外观 · 紫光=珍/祝福",
                        color = Color(0xFFBBD0F5),
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                // Iconic Genshin vertical wish cards laid out side-by-side!
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    results.forEach { r ->
                        val isGold = r.kind == GachaItemKind.TOWER_SKIN ||
                            (r.soul?.rarity?.stars ?: 0) >= 5
                        val isPurple = !isGold && (r.kind == GachaItemKind.PERM_BUFF || (r.soul?.rarity?.stars ?: 0) == 4)
                        val glowCol = when {
                            isGold -> Color(0xFFFFD86B)
                            isPurple -> Color(0xFFC77DFF)
                            else -> Color(0xFF72D5FF)
                        }
                        val cardBg = when {
                            isGold -> listOf(Color(0xFF5A4016), Color(0xFF281B0A))
                            isPurple -> listOf(Color(0xFF3E2260), Color(0xFF1A102D))
                            else -> listOf(Color(0xFF1B3A5C), Color(0xFF0E1D33))
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(if (isGold) 2.2.dp else 1.4.dp, glowCol),
                            color = Color.Transparent,
                            modifier = Modifier
                                .then(if (results.size == 1) Modifier.width(160.dp) else Modifier.weight(1f))
                                .height(if (results.size == 1) 216.dp else 196.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Brush.verticalGradient(cardBg))
                                    .padding(horizontal = 4.dp, vertical = 10.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(color = glowCol.copy(alpha = 0.22f), shape = RoundedCornerShape(4.dp)) {
                                        Text(
                                            r.kind.label,
                                            color = glowCol,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            when (r.kind) {
                                                GachaItemKind.TOWER_SKIN -> Icons.Rounded.Palette
                                                GachaItemKind.PERM_BUFF -> Icons.Rounded.AutoAwesome
                                                GachaItemKind.MITAMA -> Icons.Rounded.Diamond
                                            },
                                            contentDescription = null,
                                            tint = glowCol,
                                            modifier = Modifier.size(if (results.size == 1) 42.dp else 26.dp)
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            r.title,
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = if (results.size == 1) 14.sp else 10.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (results.size <= 3) {
                                            Text(
                                                r.subtitle,
                                                color = Color(0xFFD6E4FF),
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                textAlign = TextAlign.Center,
                                                maxLines = 2,
                                                modifier = Modifier.padding(top = 3.dp)
                                            )
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.Center) {
                                        val starCnt = when {
                                            isGold -> 5
                                            isPurple -> 4
                                            else -> 3
                                        }
                                        repeat(starCnt) {
                                            Icon(
                                                Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = glowCol,
                                                modifier = Modifier.size(if (results.size == 1) 16.dp else 10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom classic cream/gold buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        onClick = onDismiss,
                        color = Color(0xFFF7F2E7),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.5.dp, Color(0xFFD9BE8A)),
                        modifier = Modifier.width(150.dp).height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("收下", color = Color(0xFF3B352C), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black))
                        }
                    }
                    Surface(
                        onClick = onPullAgain,
                        color = Color(0xFFF4CE7A),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.5.dp, Color(0xFFFFF4CC)),
                        modifier = Modifier.width(170.dp).height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                if (results.size >= 10) "再次十连" else "再抽一次",
                                color = Color(0xFF3A2404),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                            )
                        }
                    }
                }
            }
        }
    }
}
