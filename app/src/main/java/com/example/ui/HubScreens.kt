package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.window.DialogProperties
import com.example.data.PlayerProfileEntity
import com.example.game.AchievementId
import com.example.game.GachaItemKind
import com.example.game.GachaPool
import com.example.game.GachaPullResult
import com.example.game.HubTab
import com.example.game.MapDefinitions
import com.example.game.MitamaSet
import com.example.game.PermBuffId
import com.example.game.StoryCatalog
import com.example.game.StoryRewardTier
import com.example.game.TowerSkinId
import com.example.game.UiControlState
import com.example.ui.theme.ChocoInk
import com.example.ui.theme.ChocoMuted
import com.example.ui.theme.ChocoOutline
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamCard
import com.example.ui.theme.CreamPanel
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.Jade
import com.example.ui.theme.JellyBlue
import com.example.ui.theme.JellyBlueDark
import com.example.ui.theme.JellyGreen
import com.example.ui.theme.JellyGreenDark
import com.example.ui.theme.JellyOrange
import com.example.ui.theme.JellyOrangeDark
import com.example.ui.theme.JellyPink
import com.example.ui.theme.JellyPinkDark
import com.example.ui.theme.JellyPurple
import com.example.ui.theme.JellyPurpleDark
import com.example.ui.theme.JellyRed
import com.example.ui.theme.JellyRedDark
import com.example.ui.theme.JellyYellow
import com.example.ui.theme.JellyYellowDark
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
    onPullOutfitGacha: (Int) -> Unit = {},
    onClearGachaResults: () -> Unit,
    onSelectSkin: (TowerSkinId) -> Unit,
    onSelectCarrotOutfit: (String) -> Unit = {},
    onSalvageDuplicateOutfit: (String) -> Unit = {},
    onSalvageAllDuplicateOutfits: () -> Unit = {},
    onClaimAchievement: (AchievementId) -> Unit,
    onClaimStoryReward: (StoryRewardTier) -> Unit = {},
    onStartMap: (String) -> Unit = {},
    onSalvageDuplicateSkin: (TowerSkinId) -> Unit = {},
    onSalvageAllDuplicateSkins: () -> Unit = {},
    onExchangeRandomGolden: () -> Unit = {},
    onExchangeMythic: () -> Unit = {},
    onExchangeSetGolden: (MitamaSet, Int?) -> Unit = { _, _ -> },
    onExchangeDiamondsForDust: () -> Unit = {},
    onExchangeDustForEssence: () -> Unit = {}
) {
    BackHandler { onBack() }

    val unclaimedCount = profile.unclaimedAchievementCount()
    val unclaimedStory = profile.unclaimedStoryRewardCount()
    val dupSkinCount = profile.totalDuplicateSkins() + profile.totalDuplicateCarrotOutfits()

    CarrotScreenBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Bright Storybook Cream Header Bar + Glossy Candy Tabs
            Surface(
                color = CreamPanel,
                shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
                border = BorderStroke(2.dp, ChocoOutline),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            onClick = onBack,
                            color = JellyYellow,
                            shape = CircleShape,
                            border = BorderStroke(2.dp, ChocoOutline),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("hub_back_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "返回",
                                    tint = ChocoInk,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Text(
                            text = ui.hubTab.label,
                            color = ChocoInk,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black),
                            modifier = Modifier.weight(1f),
                            maxLines = 1
                        )
                        CarrotResourcePill(
                            icon = Icons.Rounded.Diamond,
                            value = "${profile.magatama}",
                            label = "钻石",
                            iconTint = JellyPink,
                            compact = true
                        )
                        CarrotResourcePill(
                            icon = Icons.Rounded.AutoAwesome,
                            value = "${profile.soulEssence}尘",
                            label = "星尘",
                            iconTint = JellyPurple,
                            compact = true
                        )
                        CarrotResourcePill(
                            icon = Icons.Rounded.Star,
                            value = "${profile.runeDust}金",
                            label = "金晶",
                            iconTint = JellyYellowDark,
                            compact = true
                        )
                    }

                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HubTab.entries.forEach { tab ->
                            val active = ui.hubTab == tab
                            val badge = when {
                                tab == HubTab.STORY && unclaimedStory > 0 -> " ($unclaimedStory)"
                                tab == HubTab.SKINS && dupSkinCount > 0 -> " ($dupSkinCount)"
                                tab == HubTab.ACHIEVEMENTS && unclaimedCount > 0 -> " ($unclaimedCount)"
                                else -> ""
                            }
                            val (topCol, botCol) = when (tab) {
                                HubTab.STORY -> JellyGreen to JellyGreenDark
                                HubTab.GACHA -> JellyPink to JellyPinkDark
                                HubTab.SHOP -> JellyOrange to JellyOrangeDark
                                HubTab.SKINS -> JellyBlue to JellyBlueDark
                                HubTab.ACHIEVEMENTS -> JellyPurple to JellyPurpleDark
                            }
                            if (active) {
                                CarrotJellyButton(
                                    onClick = { onSelectTab(tab) },
                                    topColor = topCol,
                                    bottomColor = botCol,
                                    cornerRadius = 14.dp,
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("hub_tab_${tab.name}")
                                ) {
                                    Text(
                                        "${tab.label}$badge",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                        maxLines = 1
                                    )
                                }
                            } else {
                                Surface(
                                    onClick = { onSelectTab(tab) },
                                    color = CreamCard,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.6.dp, CreamBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("hub_tab_${tab.name}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "${tab.label}$badge",
                                            color = ChocoInk,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Body content
            Box(modifier = Modifier.weight(1f)) {
                when (ui.hubTab) {
                    HubTab.STORY -> StoryTabContent(
                        profile = profile,
                        onClaimReward = onClaimStoryReward,
                        onStartMap = onStartMap
                    )
                    HubTab.GACHA -> {
                        var showOutfitPool by remember { mutableStateOf(false) }
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = { showOutfitPool = false },
                                    color = if (!showOutfitPool) JellyOrange else CreamCard,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(if (!showOutfitPool) 2.dp else 1.4.dp, if (!showOutfitPool) ChocoOutline else CreamBorder),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("pool_tab_equipment")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "🎁 装备祝福池",
                                            color = if (!showOutfitPool) Color.White else ChocoInk,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { showOutfitPool = true },
                                    color = if (showOutfitPool) JellyPink else CreamCard,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(if (showOutfitPool) 2.dp else 1.4.dp, if (showOutfitPool) ChocoOutline else CreamBorder),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("pool_tab_carrot_outfit")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "👗 萝卜换装池 (100件)",
                                            color = if (showOutfitPool) Color.White else ChocoInk,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                        )
                                    }
                                }
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                if (showOutfitPool) {
                                    CarrotOutfitGachaContent(
                                        profile = profile,
                                        onPullOutfitGacha = onPullOutfitGacha
                                    )
                                } else {
                                    GachaTabContent(profile = profile, onPullGacha = onPullGacha)
                                }
                            }
                        }
                    }
                    HubTab.SHOP -> ShopTabContent(
                        profile = profile,
                        onSalvageAllDuplicateSkins = onSalvageAllDuplicateSkins,
                        onExchangeRandomGolden = onExchangeRandomGolden,
                        onExchangeMythic = onExchangeMythic,
                        onExchangeSetGolden = onExchangeSetGolden,
                        onExchangeDiamondsForDust = onExchangeDiamondsForDust,
                        onExchangeDustForEssence = onExchangeDustForEssence
                    )
                    HubTab.SKINS -> {
                        var showWardrobe by remember { mutableStateOf(true) }
                        Column(modifier = Modifier.fillMaxSize()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = { showWardrobe = true },
                                    color = if (showWardrobe) JellyPink else CreamCard,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(if (showWardrobe) 2.dp else 1.4.dp, if (showWardrobe) ChocoOutline else CreamBorder),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("skins_subtab_carrot")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "👗 萝卜衣橱 (${profile.unlockedCarrotOutfitIds().size - 1}/100)",
                                            color = if (showWardrobe) Color.White else ChocoInk,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { showWardrobe = false },
                                    color = if (!showWardrobe) JellyBlue else CreamCard,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(if (!showWardrobe) 2.dp else 1.4.dp, if (!showWardrobe) ChocoOutline else CreamBorder),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("skins_subtab_tower")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "🎨 炮塔皮肤",
                                            color = if (!showWardrobe) Color.White else ChocoInk,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                        )
                                    }
                                }
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                if (showWardrobe) {
                                    CarrotWardrobeContent(
                                        profile = profile,
                                        onSelectCarrotOutfit = onSelectCarrotOutfit,
                                        onSalvageDuplicateOutfit = onSalvageDuplicateOutfit,
                                        onSalvageAllDuplicateOutfits = onSalvageAllDuplicateOutfits
                                    )
                                } else {
                                    SkinsTabContent(
                                        profile = profile,
                                        onSelectSkin = onSelectSkin,
                                        onSalvageDuplicateSkin = onSalvageDuplicateSkin,
                                        onSalvageAllDuplicateSkins = onSalvageAllDuplicateSkins
                                    )
                                }
                            }
                        }
                    }
                    HubTab.ACHIEVEMENTS -> AchievementsTabContent(profile = profile, onClaim = onClaimAchievement)
                }
            }
        }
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
            CarrotCreamCard(
                containerColor = Color(0xFFFFF6DB),
                borderColor = JellyOrangeDark,
                borderWidth = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(JellyGreen)
                                .border(1.8.dp, ChocoOutline, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                "萝卜保卫战 · 主线剧情",
                                color = ChocoInk,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                            Text(
                                "已通关 $clearedChapters / ${StoryCatalog.CHAPTERS.size} 章 · 已领奖励 ${claimed.size} / ${allTiers.size}",
                                color = ChocoMuted,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    Surface(
                        color = JellyYellow,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.5.dp, ChocoOutline)
                    ) {
                        Text(
                            "成装/光明奖励",
                            color = ChocoInk,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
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

            CarrotCreamCard(
                containerColor = CreamCard,
                borderColor = if (hasClaimable) JellyOrangeDark else accent.copy(alpha = 0.8f),
                borderWidth = if (hasClaimable) 2.4.dp else 1.8.dp,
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
                                    .width(6.dp)
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(accent)
                            )
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        chapter.title,
                                        color = ChocoInk,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                    )
                                    Surface(color = accent.copy(alpha = 0.18f), shape = RoundedCornerShape(50)) {
                                        Text(
                                            "${chapter.mapName} · ${mapDef.spawnPoints.size}口",
                                            color = ChocoInk,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                    if (bestWave > 0) {
                                        Surface(color = Color(0xFFDCF8DF), shape = RoundedCornerShape(50)) {
                                            Text(
                                                "最佳 W$bestWave",
                                                color = JellyGreenDark,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    chapter.introLine,
                                    color = ChocoMuted,
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                                Text(
                                    "目标提示：${chapter.climaxLine}",
                                    color = JellyOrangeDark,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(top = 1.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        CarrotJellyButton(
                            onClick = { onStartMap(chapter.mapId) },
                            topColor = JellyOrange,
                            bottomColor = JellyOrangeDark,
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("story_start_${chapter.mapId}")
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(2.dp))
                            Text("出战", color = Color.White, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black))
                        }
                    }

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
                                color = if (canClaim) Color(0xFFFFF3C7) else Color(0xFFFFFBF0),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    if (canClaim) 1.8.dp else 1.2.dp,
                                    if (canClaim) JellyOrangeDark else CreamBorder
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
                                            color = ChocoInk,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                        )
                                        Text(
                                            buildString {
                                                append("钻+${tier.rewardDiamonds} 尘+${tier.rewardEssence}")
                                                tier.rewardChipRarity?.let {
                                                    val label = if (it.stars >= 6) "光明装" else "成装"
                                                    append(" · $label")
                                                }
                                            },
                                            color = JellyOrangeDark,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        LinearProgressIndicator(
                                            progress = { progress },
                                            color = if (bestWave >= tier.targetWave) Jade else accent,
                                            trackColor = Color(0xFFEDE0C8),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 4.dp)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50))
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    when {
                                        isClaimed -> Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = "已领取",
                                            tint = Jade,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        canClaim -> CarrotJellyButton(
                                            onClick = { onClaimReward(tier) },
                                            topColor = JellyYellow,
                                            bottomColor = JellyYellowDark,
                                            cornerRadius = 12.dp,
                                            contentPadding = PaddingValues(horizontal = 10.dp),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("claim_story_${tier.id}")
                                        ) {
                                            Text("领取", color = ChocoInk, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black))
                                        }
                                        else -> Surface(color = Color(0xFFF0E4CE), shape = RoundedCornerShape(8.dp)) {
                                            Text(
                                                "差${remaining}波",
                                                color = ChocoMuted,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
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

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: Bright Joyful Carrot Candy Capsule Machine Banner
        Surface(
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.5.dp, ChocoOutline),
            color = Color.Transparent,
            shadowElevation = 4.dp,
            modifier = Modifier
                .weight(1.22f)
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFE1EC), Color(0xFFFFF4D2), Color(0xFFD6F6FF))
                        )
                    )
            ) {
                // Playful candy sparkles & pastel gashapon emblem
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.78f
                    val cy = size.height * 0.42f
                    val r = size.minDimension * 0.34f
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(Color(0xAAFFFFFF), Color(0x44FFD86B), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = r * 1.45f
                        ),
                        radius = r * 1.45f,
                        center = Offset(cx, cy)
                    )
                    // Glossy two-tone capsule ball
                    drawCircle(color = Color(0xFFFF76AD), radius = r, center = Offset(cx, cy))
                    drawArc(
                        color = Color(0xFFFFFDF5),
                        startAngle = 0f,
                        sweepAngle = 180f,
                        useCenter = true,
                        topLeft = Offset(cx - r, cy - r),
                        size = Size(r * 2f, r * 2f)
                    )
                    drawLine(
                        color = Color(0xFF5E341A),
                        start = Offset(cx - r, cy),
                        end = Offset(cx + r, cy),
                        strokeWidth = 6f
                    )
                    drawCircle(
                        color = Color(0xFF5E341A),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 6f)
                    )
                    drawCircle(color = Color(0xFFFFD83B), radius = r * 0.28f, center = Offset(cx, cy))
                    drawCircle(color = Color(0xFF5E341A), radius = r * 0.28f, center = Offset(cx, cy), style = Stroke(width = 4.5f))
                    // Specular gloss dot
                    drawCircle(color = Color(0x99FFFFFF), radius = r * 0.16f, center = Offset(cx - r * 0.35f, cy - r * 0.38f))
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = JellyPink,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, ChocoOutline)
                        ) {
                            Text(
                                "🍬 糖果扭蛋机",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            color = CreamCard,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.5.dp, ChocoOutline)
                        ) {
                            Text(
                                "保底 ${profile.pityCounter}/10 · 必出成装",
                                color = JellyOrangeDark,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth(0.66f)) {
                        Text(
                            "幸运糖果扭蛋",
                            color = ChocoInk,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Black, fontSize = 26.sp)
                        )
                        Text(
                            "金铲铲散件/成装 · 永久祝福 · 限量炮塔皮肤",
                            color = ChocoMuted,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            PoolPill("装备 52%", JellyPurple)
                            PoolPill("祝福 32%", JellyGreenDark)
                            PoolPill("外观 16%", JellyOrangeDark)
                        }
                    }

                    Column {
                        LinearProgressIndicator(
                            progress = { (profile.pityCounter / 10f).coerceIn(0f, 1f) },
                            color = JellyOrange,
                            trackColor = Color(0xFFFFFFFF),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .border(1.2.dp, ChocoOutline, RoundedCornerShape(50))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CarrotJellyButton(
                                onClick = { onPullGacha(1) },
                                topColor = JellyBlue,
                                bottomColor = JellyBlueDark,
                                cornerRadius = 50.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("gacha_pull_1_button")
                            ) {
                                Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "扭 1 次 · ${GachaPool.SINGLE_COST}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                            }
                            CarrotJellyButton(
                                onClick = { onPullGacha(10) },
                                topColor = JellyYellow,
                                bottomColor = JellyYellowDark,
                                cornerRadius = 50.dp,
                                modifier = Modifier
                                    .weight(1.22f)
                                    .height(48.dp)
                                    .testTag("gacha_pull_10_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ChocoInk, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "十连抽 · ${GachaPool.TEN_COST}",
                                    color = ChocoInk,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Right: Permanent Blessing List on warm cream cards
        Column(modifier = Modifier.weight(0.78f)) {
            Text(
                "永久糖果祝福 (${profile.totalPulls}抽)",
                color = ChocoInk,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                modifier = Modifier.padding(bottom = 6.dp)
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(PermBuffId.entries, key = { it.name }) { buff ->
                    val lv = permBuffs[buff] ?: 0
                    CarrotCreamCard(
                        containerColor = CreamCard,
                        borderColor = if (lv > 0) Color(buff.accentHex) else CreamBorder,
                        borderWidth = if (lv > 0) 1.8.dp else 1.2.dp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 9.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Color(buff.accentHex))
                                    .border(1.2.dp, ChocoOutline.copy(alpha = 0.4f), RoundedCornerShape(9.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("L$lv", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black)
                            }
                            Spacer(Modifier.width(7.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    buff.displayName,
                                    color = ChocoInk,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                                Text(
                                    buff.descPerLevel,
                                    color = ChocoMuted,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                "$lv/${buff.maxLevel}",
                                color = if (lv > 0) JellyOrangeDark else ChocoMuted,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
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
    Surface(
        color = color,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.2.dp, ChocoOutline)
    ) {
        Text(
            text,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ShopTabContent(
    profile: PlayerProfileEntity,
    onSalvageAllDuplicateSkins: () -> Unit,
    onExchangeRandomGolden: () -> Unit,
    onExchangeMythic: () -> Unit,
    onExchangeSetGolden: (MitamaSet, Int?) -> Unit,
    onExchangeDiamondsForDust: () -> Unit,
    onExchangeDustForEssence: () -> Unit
) {
    var selectedItem by remember { mutableStateOf(MitamaSet.INFINITY_EDGE) }
    val dups = profile.skinDuplicates()
    val totalDupCount = dups.values.sum()
    val totalDupDust = dups.entries.sumOf { (s, c) -> s.rarity.salvageDust * c }
    val totalDupDia = dups.entries.sumOf { (s, c) -> s.rarity.salvageDiamonds * c }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (totalDupCount > 0) {
            item {
                CarrotCreamCard(
                    containerColor = Color(0xFFFFF1C7),
                    borderColor = JellyOrangeDark,
                    borderWidth = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "发现 $totalDupCount 件重复外观可分解!",
                                color = ChocoInk,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                            Text(
                                "一键分解可得 +$totalDupDust 金晶 · +$totalDupDia 钻石",
                                color = JellyOrangeDark,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        CarrotJellyButton(
                            onClick = onSalvageAllDuplicateSkins,
                            topColor = JellyOrange,
                            bottomColor = JellyOrangeDark,
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("shop_salvage_dups_button")
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("一键分解", color = Color.White, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }

        // Row 1: Random Completed & Guaranteed Radiant Completed Equipment
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CarrotCreamCard(
                    containerColor = Color(0xFFFFF9DF),
                    borderColor = JellyYellowDark,
                    borderWidth = 2.2.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("🎁", fontSize = 20.sp)
                            Text(
                                "随机成装礼盒",
                                color = ChocoInk,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                        }
                        Text(
                            "必出二合一成装 · 35%概率直接出「光明」",
                            color = ChocoMuted,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            "当前金晶：${profile.runeDust} / 100",
                            color = JellyOrangeDark,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                        )
                        CarrotJellyButton(
                            onClick = onExchangeRandomGolden,
                            enabled = profile.runeDust >= 100,
                            topColor = JellyYellow,
                            bottomColor = JellyYellowDark,
                            cornerRadius = 14.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("exchange_random_golden_button")
                        ) {
                            Text(
                                "100 金晶兑换",
                                color = if (profile.runeDust >= 100) ChocoInk else ChocoMuted,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }

                CarrotCreamCard(
                    containerColor = Color(0xFFFFEFF2),
                    borderColor = JellyRed,
                    borderWidth = 2.2.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("✨", fontSize = 20.sp)
                            Text(
                                "光明至臻成装",
                                color = ChocoInk,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                        }
                        Text(
                            "100% 必出「光明」顶级成装（属性×1.5倍）",
                            color = ChocoMuted,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            "当前金晶：${profile.runeDust} / 240",
                            color = JellyRedDark,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                        )
                        CarrotJellyButton(
                            onClick = onExchangeMythic,
                            enabled = profile.runeDust >= 240,
                            topColor = JellyRed,
                            bottomColor = JellyRedDark,
                            cornerRadius = 14.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("exchange_mythic_button")
                        ) {
                            Text(
                                "240 金晶兑换",
                                color = if (profile.runeDust >= 240) Color.White else ChocoMuted,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }

        // Row 2: Targeted Completed Item Exchange
        item {
            CarrotCreamCard(
                containerColor = CreamCard,
                borderColor = Color(selectedItem.colorHex),
                borderWidth = 2.2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "自选指定成装 · ${selectedItem.emoji}${selectedItem.displayName}",
                                color = ChocoInk,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                            Text(
                                "${selectedItem.twoPieceDesc} · 28%概率升级「光明」",
                                color = ChocoMuted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        CarrotJellyButton(
                            onClick = { onExchangeSetGolden(selectedItem, null) },
                            enabled = profile.runeDust >= 150,
                            topColor = JellyOrange,
                            bottomColor = JellyOrangeDark,
                            cornerRadius = 14.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("exchange_set_golden_button")
                        ) {
                            Text(
                                "150 金晶兑换",
                                color = if (profile.runeDust >= 150) Color.White else ChocoMuted,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MitamaSet.COMPLETED.forEach { item ->
                            val active = item == selectedItem
                            Surface(
                                onClick = { selectedItem = item },
                                color = if (active) Color(item.colorHex) else Color(0xFFFFF7E6),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(
                                    if (active) 2.dp else 1.2.dp,
                                    if (active) ChocoOutline else Color(item.colorHex).copy(alpha = 0.6f)
                                ),
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    "${item.emoji} ${item.displayName}",
                                    color = if (active) Color.White else ChocoInk,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Row 3: Resource Conversions
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CarrotCreamCard(
                    containerColor = CreamCard,
                    borderColor = JellyBlue,
                    borderWidth = 1.8.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("钻石换金晶", color = ChocoInk, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black))
                            Text("120 钻石 → 45 金晶", color = JellyBlueDark, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                        CarrotJellyButton(
                            onClick = onExchangeDiamondsForDust,
                            enabled = profile.magatama >= 120,
                            topColor = JellyBlue,
                            bottomColor = JellyBlueDark,
                            cornerRadius = 12.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("exchange_dia_for_dust_button")
                        ) {
                            Text("兑换", color = if (profile.magatama >= 120) Color.White else ChocoMuted, fontWeight = FontWeight.Black)
                        }
                    }
                }

                CarrotCreamCard(
                    containerColor = CreamCard,
                    borderColor = JellyPurple,
                    borderWidth = 1.8.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("金晶换星尘", color = ChocoInk, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black))
                            Text("40 金晶 → 120 星尘", color = JellyPurpleDark, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                        }
                        CarrotJellyButton(
                            onClick = onExchangeDustForEssence,
                            enabled = profile.runeDust >= 40,
                            topColor = JellyPurple,
                            bottomColor = JellyPurpleDark,
                            cornerRadius = 12.dp,
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("exchange_dust_for_essence_button")
                        ) {
                            Text("兑换", color = if (profile.runeDust >= 40) Color.White else ChocoMuted, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SkinsTabContent(
    profile: PlayerProfileEntity,
    onSelectSkin: (TowerSkinId) -> Unit,
    onSalvageDuplicateSkin: (TowerSkinId) -> Unit,
    onSalvageAllDuplicateSkins: () -> Unit
) {
    val unlocked = profile.unlockedSkins()
    val active = profile.activeSkin()
    val dups = profile.skinDuplicates()
    val totalDup = dups.values.sum()

    Column(modifier = Modifier.fillMaxSize()) {
        if (totalDup > 0) {
            val sumDust = dups.entries.sumOf { (s, c) -> s.rarity.salvageDust * c }
            val sumDia = dups.entries.sumOf { (s, c) -> s.rarity.salvageDiamonds * c }
            CarrotCreamCard(
                containerColor = Color(0xFFFFF1C7),
                borderColor = JellyOrangeDark,
                borderWidth = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "拥有 $totalDup 件重复外观，全部分解可得 +$sumDust 金晶 +$sumDia 钻石",
                        color = ChocoInk,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                        modifier = Modifier.weight(1f)
                    )
                    CarrotJellyButton(
                        onClick = onSalvageAllDuplicateSkins,
                        topColor = JellyOrange,
                        bottomColor = JellyOrangeDark,
                        cornerRadius = 12.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("skins_salvage_all_dups_button")
                    ) {
                        Text("一键分解", color = Color.White, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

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
                val dupCount = dups[skin] ?: 0
                CarrotCreamCard(
                    onClick = { onSelectSkin(skin) },
                    containerColor = if (isEquipped) Color(0xFFE3FCE7) else CreamCard,
                    borderColor = when {
                        isEquipped -> JellyGreenDark
                        dupCount > 0 -> JellyOrangeDark
                        else -> skin.rarity.color.copy(alpha = if (isOwned) 0.9f else 0.45f)
                    },
                    borderWidth = if (isEquipped || dupCount > 0) 2.2.dp else 1.5.dp,
                    modifier = Modifier.testTag("skin_card_${skin.name}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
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
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xAA4A2A16)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = "未解锁", tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            } else if (dupCount > 0) {
                                Surface(
                                    color = JellyRed,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.2.dp, Color.White),
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Text(
                                        "×$dupCount",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(color = skin.rarity.color, shape = RoundedCornerShape(4.dp)) {
                                Text(
                                    skin.rarity.label,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                            Spacer(Modifier.width(5.dp))
                            Text(
                                skin.displayName,
                                color = ChocoInk,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                                maxLines = 1
                            )
                        }
                        Text(
                            skin.desc,
                            color = ChocoMuted,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 2,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = when {
                                    isEquipped -> JellyGreen
                                    isOwned -> JellyYellow
                                    else -> Color(0xFFEDE0C8)
                                },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, ChocoOutline.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    when {
                                        isEquipped -> "使用中"
                                        isOwned -> "装备"
                                        else -> "扭蛋获取"
                                    },
                                    color = when {
                                        isEquipped -> Color.White
                                        isOwned -> ChocoInk
                                        else -> ChocoMuted
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            if (dupCount > 0) {
                                Surface(
                                    onClick = { onSalvageDuplicateSkin(skin) },
                                    color = JellyRed,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, ChocoOutline),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        "拆+${skin.rarity.salvageDust}金",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
            CarrotCreamCard(
                containerColor = Color(0xFFFFF6DB),
                borderColor = JellyYellowDark,
                borderWidth = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(JellyYellow)
                            .border(1.8.dp, ChocoOutline, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = ChocoInk, modifier = Modifier.size(24.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("成就总进度", color = ChocoInk, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black))
                        Text(
                            "已达成 $doneCount / ${AchievementId.entries.size} · 已领取 ${claimed.size}",
                            color = ChocoMuted,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }
        }

        items(AchievementId.entries, key = { it.name }) { ach ->
            val progress = profile.achievementProgress(ach).coerceAtMost(ach.target)
            val isDone = progress >= ach.target
            val isClaimed = ach in claimed

            CarrotCreamCard(
                containerColor = if (isDone && !isClaimed) Color(0xFFFFF7D6) else CreamCard,
                borderColor = if (isDone && !isClaimed) JellyOrangeDark else Color(ach.accentHex).copy(alpha = 0.65f),
                borderWidth = if (isDone && !isClaimed) 2.2.dp else 1.5.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                ach.displayName,
                                color = ChocoInk,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "+${ach.rewardMagatama}钻石 +${ach.rewardEssence}星尘",
                                color = JellyOrangeDark,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black)
                            )
                        }
                        Text(ach.desc, color = ChocoMuted, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 6.dp)
                        ) {
                            LinearProgressIndicator(
                                progress = { progress.toFloat() / ach.target.coerceAtLeast(1) },
                                color = if (isDone) Jade else Color(ach.accentHex),
                                trackColor = Color(0xFFEDE0C8),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "$progress/${ach.target}",
                                color = ChocoInk,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    when {
                        isClaimed -> Icon(Icons.Rounded.CheckCircle, contentDescription = "已领取", tint = Jade, modifier = Modifier.size(30.dp))
                        isDone -> CarrotJellyButton(
                            onClick = { onClaim(ach) },
                            topColor = JellyYellow,
                            bottomColor = JellyYellowDark,
                            cornerRadius = 12.dp,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("claim_ach_${ach.name}")
                        ) {
                            Text("领取", color = ChocoInk, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black))
                        }
                        else -> Surface(color = Color(0xFFF0E4CE), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                "进行中",
                                color = ChocoMuted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun GachaResultsDialog(
    results: List<GachaPullResult>,
    onDismiss: () -> Unit,
    onPullAgain: () -> Unit,
    title: String? = null,
    showPullAgainButton: Boolean = true
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xF64ECBFF), Color(0xF6FFF3D4), Color(0xF6B8F2A6))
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
                    Surface(
                        color = CreamPanel,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(2.dp, ChocoOutline)
                    ) {
                        Text(
                            title ?: "🎉 扭蛋获得 · ${results.size} 连",
                            color = ChocoInk,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        color = CreamCard,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.5.dp, ChocoOutline)
                    ) {
                        Text(
                            "金卡=成装/光明/外观 · 紫卡=祝福",
                            color = ChocoMuted,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                // Bright Candy Capsule Result Cards
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    results.forEach { r ->
                        val outfit = r.carrotOutfitId?.let { com.example.game.CarrotOutfitCatalog.findById(it) }
                        val isGold = r.kind == GachaItemKind.TOWER_SKIN ||
                            (outfit != null && (outfit.rarity == com.example.game.TowerSkinRarity.EPIC || outfit.rarity == com.example.game.TowerSkinRarity.MYTHIC)) ||
                            (r.soul?.rarity?.stars ?: 0) >= 5
                        val isPurple = !isGold && (r.kind == GachaItemKind.PERM_BUFF || outfit?.rarity == com.example.game.TowerSkinRarity.RARE || (r.soul?.rarity?.stars ?: 0) == 4)
                        val borderCol = when {
                            isGold -> JellyYellowDark
                            isPurple -> JellyPurpleDark
                            else -> JellyBlueDark
                        }
                        val cardBg = when {
                            isGold -> listOf(Color(0xFFFFF5B8), Color(0xFFFFD86B))
                            isPurple -> listOf(Color(0xFFF3E5FF), Color(0xFFDAB8FF))
                            else -> listOf(Color(0xFFE5F7FF), Color(0xFFB5EAFF))
                        }
                        val labelText = when (r.kind) {
                            GachaItemKind.MITAMA -> r.soul?.tierLabel ?: "装备"
                            else -> r.kind.label
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(if (isGold) 2.6.dp else 1.8.dp, borderCol),
                            color = Color.Transparent,
                            shadowElevation = 4.dp,
                            modifier = Modifier
                                .then(if (results.size == 1) Modifier.width(172.dp) else Modifier.weight(1f))
                                .height(if (results.size == 1) 220.dp else 196.dp)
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
                                    Surface(
                                        color = borderCol,
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            labelText,
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        val soulEmoji = r.soul?.set?.emoji
                                        if (outfit != null) {
                                            CarrotOutfitPreview(
                                                outfit = outfit,
                                                modifier = Modifier.size(if (results.size == 1) 82.dp else 54.dp),
                                                showPropBadge = results.size <= 3
                                            )
                                        } else if (soulEmoji != null) {
                                            Text(soulEmoji, fontSize = if (results.size == 1) 44.sp else 26.sp)
                                        } else {
                                            Icon(
                                                when (r.kind) {
                                                    GachaItemKind.TOWER_SKIN, GachaItemKind.CARROT_OUTFIT -> Icons.Rounded.Palette
                                                    GachaItemKind.PERM_BUFF -> Icons.Rounded.AutoAwesome
                                                    GachaItemKind.MITAMA -> Icons.Rounded.Diamond
                                                },
                                                contentDescription = null,
                                                tint = borderCol,
                                                modifier = Modifier.size(if (results.size == 1) 44.dp else 26.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            r.soul?.set?.displayName ?: r.title,
                                            color = ChocoInk,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = if (results.size == 1) 15.sp else 10.sp,
                                                fontWeight = FontWeight.Black
                                            ),
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (results.size <= 3) {
                                            Text(
                                                r.soul?.summaryLine() ?: r.subtitle,
                                                color = ChocoMuted,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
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
                                                tint = if (isGold) JellyOrangeDark else borderCol,
                                                modifier = Modifier.size(if (results.size == 1) 16.dp else 10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Glossy Candy Action Buttons
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CarrotJellyButton(
                        onClick = onDismiss,
                        topColor = JellyGreen,
                        bottomColor = JellyGreenDark,
                        cornerRadius = 50.dp,
                        modifier = Modifier
                            .width(if (showPullAgainButton) 156.dp else 210.dp)
                            .height(48.dp)
                    ) {
                        Text(
                            if (showPullAgainButton) "收下!" else "开心收下!",
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                        )
                    }
                    if (showPullAgainButton) {
                        CarrotJellyButton(
                            onClick = onPullAgain,
                            topColor = JellyOrange,
                            bottomColor = JellyOrangeDark,
                            cornerRadius = 50.dp,
                            modifier = Modifier
                                .width(176.dp)
                                .height(48.dp)
                        ) {
                            Text(
                                if (results.size >= 10) "再来十连!" else "再扭一次!",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                            )
                        }
                    }
                }
            }
        }
    }
}
