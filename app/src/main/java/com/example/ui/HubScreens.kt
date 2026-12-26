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
import androidx.compose.material.icons.rounded.Palette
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
import com.example.game.PermBuffId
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
    onClaimAchievement: (AchievementId) -> Unit
) {
    BackHandler { onBack() }

    val unclaimedCount = profile.unclaimedAchievementCount()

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
                        val badge = if (tab == HubTab.ACHIEVEMENTS && unclaimedCount > 0) " ($unclaimedCount)" else ""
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
private fun GachaTabContent(profile: PlayerProfileEntity, onPullGacha: (Int) -> Unit) {
    val permBuffs = profile.permBuffLevels()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: Playful Sunny Emerald-Sky Gacha Machine Card
        Surface(
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(2.dp, ImperialGoldBright),
            modifier = Modifier.weight(0.95f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF228B6D), Color(0xFF1A6150), Color(0xFF183629))
                        )
                    )
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text("幸运扭蛋机", color = ImperialGoldBright, style = MaterialTheme.typography.headlineMedium)
                    Text(
                        "抽取高星符灵 · 永久肉鸽祝福 · 限定塔外观",
                        color = Color(0xFFF3FBF4),
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    Spacer(Modifier.height(10.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PoolPill("符灵 52%", Color(0xFF9B5DE5))
                        PoolPill("祝福 32%", Color(0xFF26A65B))
                        PoolPill("外观 16%", Color(0xFFF5B727))
                    }
                    Spacer(Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("保底进度（10抽必出绝/极/外观）", color = Color(0xFFD6EEDD), style = MaterialTheme.typography.labelSmall)
                        Text("${profile.pityCounter} / 10", color = ImperialGoldBright, style = MaterialTheme.typography.labelSmall)
                    }
                    LinearProgressIndicator(
                        progress = { (profile.pityCounter / 10f).coerceIn(0f, 1f) },
                        color = ImperialGoldBright,
                        trackColor = Color(0xFF163F30),
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(7.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onPullGacha(1) },
                            border = BorderStroke(1.5.dp, Color(0xFFFFE066)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFE066)),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier.weight(1f).height(52.dp).testTag("gacha_pull_1_button")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("扭蛋 1 次", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                Text("${GachaPool.SINGLE_COST} 钻石", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                            }
                        }
                        Button(
                            onClick = { onPullGacha(10) },
                            colors = ButtonDefaults.buttonColors(containerColor = Vermilion, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp),
                            modifier = Modifier.weight(1.25f).height(52.dp).testTag("gacha_pull_10_button")
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("十连扭蛋 · 9折", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                Text("${GachaPool.TEN_COST} 钻石", style = MaterialTheme.typography.labelSmall, color = ImperialGoldBright, maxLines = 1)
                            }
                        }
                    }
                    Text(
                        "累计扭蛋 ${profile.totalPulls} 次 · 重复外观/满级祝福自动返还钻石与星尘",
                        color = Color(0xFFC2DFCB),
                        style = MaterialTheme.typography.labelSmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }

        // Right: Scrollable Permanent Roguelike Buff Levels
        Column(modifier = Modifier.weight(1.05f)) {
            Text(
                "永久肉鸽祝福（扭蛋升级 · 全模式生效）",
                color = ImperialGoldBright,
                style = MaterialTheme.typography.titleMedium,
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
                        color = ShrineNightCard,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (lv > 0) Color(buff.accentHex) else Color(0x449AC9A6)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(Color(buff.accentHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("L$lv", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(buff.displayName, color = Color.White, style = MaterialTheme.typography.titleSmall)
                                Text(buff.descPerLevel, color = Color(0xFFD6EEDD), style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                "$lv / ${buff.maxLevel}",
                                color = if (lv > 0) ImperialGoldBright else Color(0xFF8FB39B),
                                style = MaterialTheme.typography.labelLarge
                            )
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
        Surface(
            color = ShrineNightSurface,
            shape = RoundedCornerShape(22.dp),
            border = BorderStroke(2.dp, ImperialGoldBright),
            modifier = Modifier.fillMaxWidth(0.84f)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("扭蛋结果 (${results.size}抽)", color = ImperialGoldBright, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                LazyVerticalGrid(
                    columns = GridCells.Fixed(if (results.size > 1) 2 else 1),
                    modifier = Modifier.fillMaxWidth().height(if (results.size > 4) 210.dp else 110.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(results) { r ->
                        Surface(
                            color = ShrineNightCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, Color(r.rarityColorHex))
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(color = Color(r.kind.colorHex), shape = RoundedCornerShape(6.dp)) {
                                    Text(r.kind.label, color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp))
                                }
                                Spacer(Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(r.title, color = Color.White, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(r.subtitle, color = Color(0xFFD6EEDD), style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text("收下", color = Color.White)
                    }
                    Button(
                        onClick = onPullAgain,
                        colors = ButtonDefaults.buttonColors(containerColor = Vermilion),
                        modifier = Modifier.weight(1.2f).height(48.dp)
                    ) {
                        Text(if (results.size >= 10) "再来十连" else "再抽一次")
                    }
                }
            }
        }
    }
}
