package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Lock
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerProfileEntity
import com.example.game.CarrotOutfitCatalog
import com.example.game.CarrotOutfitGachaPool
import com.example.game.CarrotOutfitTheme
import com.example.ui.theme.ChocoInk
import com.example.ui.theme.ChocoMuted
import com.example.ui.theme.ChocoOutline
import com.example.ui.theme.CreamBorder
import com.example.ui.theme.CreamCard
import com.example.ui.theme.JellyBlue
import com.example.ui.theme.JellyBlueDark
import com.example.ui.theme.JellyGreen
import com.example.ui.theme.JellyGreenDark
import com.example.ui.theme.JellyOrange
import com.example.ui.theme.JellyOrangeDark
import com.example.ui.theme.JellyPink
import com.example.ui.theme.JellyPinkDark
import com.example.ui.theme.JellyRed
import com.example.ui.theme.JellyYellow
import com.example.ui.theme.JellyYellowDark

/**
 * Dedicated 100-outfit Carrot Costume Gacha Pool (separate from Equipment/Blessing pool).
 */
@Composable
fun CarrotOutfitGachaContent(
    profile: PlayerProfileEntity,
    onPullOutfitGacha: (Int) -> Unit
) {
    val ownedIds = profile.unlockedCarrotOutfitIds()
    val ownedPoolCount = remember(ownedIds) {
        CarrotOutfitCatalog.POOL_OUTFITS.count { it.id in ownedIds }
    }
    val featured = remember {
        listOf(
            CarrotOutfitCatalog.findById("maid_1"),
            CarrotOutfitCatalog.findById("swim_3"),
            CarrotOutfitCatalog.findById("det_1"),
            CarrotOutfitCatalog.findById("maid_10")
        )
    }

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left: Featured 100-Outfit Showcase Banner
        Surface(
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(2.5.dp, ChocoOutline),
            color = Color.Transparent,
            shadowElevation = 4.dp,
            modifier = Modifier
                .weight(1.26f)
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFFFFD8EC), Color(0xFFFFF5DE), Color(0xFFD6F4FF))
                        )
                    )
                    .padding(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Header Pills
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
                                    "👗 独立萝卜换装池 · 100件",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                            Surface(
                                color = CreamCard,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.5.dp, ChocoOutline)
                            ) {
                                Text(
                                    "保底 ${profile.outfitPityCounter}/10 · 必出绝/极",
                                    color = JellyPinkDark,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                )
                            }
                        }

                        // Featured Live Dressed-Up Carrots Row
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                featured.forEachIndexed { idx, outfit ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CarrotOutfitPreview(
                                            outfit = outfit,
                                            modifier = Modifier.size(if (idx == 3) 64.dp else 54.dp),
                                            tick = idx * 8L
                                        )
                                        Surface(
                                            color = outfit.rarity.color,
                                            shape = RoundedCornerShape(50),
                                            border = BorderStroke(1.dp, ChocoOutline)
                                        ) {
                                            Text(
                                                outfit.theme.label,
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "女仆装 · 泳装 · 侦探 · 古风 · 魔法 · 星际 10 大系列！",
                                color = ChocoInk,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "已收集 $ownedPoolCount / 100 件 · 重复外观可分解换金晶与钻石",
                                color = ChocoMuted,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    // Bottom Pinned Pity Bar + Single / 10-Pull Buttons (always visible!)
                    Column(modifier = Modifier.fillMaxWidth()) {
                        LinearProgressIndicator(
                            progress = { (profile.outfitPityCounter / 10f).coerceIn(0f, 1f) },
                            color = JellyPink,
                            trackColor = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CarrotJellyButton(
                                onClick = { onPullOutfitGacha(1) },
                                topColor = JellyBlue,
                                bottomColor = JellyBlueDark,
                                cornerRadius = 50.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("outfit_pull_1_button")
                            ) {
                                Icon(Icons.Rounded.Diamond, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "换装单抽 · ${CarrotOutfitGachaPool.SINGLE_COST}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                            }
                            CarrotJellyButton(
                                onClick = { onPullOutfitGacha(10) },
                                topColor = JellyPink,
                                bottomColor = JellyPinkDark,
                                cornerRadius = 50.dp,
                                modifier = Modifier
                                    .weight(1.22f)
                                    .height(48.dp)
                                    .testTag("outfit_pull_10_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "换装十连 · ${CarrotOutfitGachaPool.TEN_COST}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Right: 10 Theme Series Collection Tracker
        Column(modifier = Modifier.weight(0.74f)) {
            Text(
                "10 大主题图鉴 ($ownedPoolCount/100)",
                color = ChocoInk,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black),
                modifier = Modifier.padding(bottom = 6.dp)
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(CarrotOutfitTheme.entries, key = { it.name }) { theme ->
                    val themeOutfits = remember(theme) { CarrotOutfitCatalog.POOL_OUTFITS.filter { it.theme == theme } }
                    val got = themeOutfits.count { it.id in ownedIds }
                    CarrotCreamCard(
                        containerColor = CreamCard,
                        borderColor = if (got > 0) Color(theme.accentHex) else CreamBorder,
                        borderWidth = if (got == themeOutfits.size) 2.dp else 1.3.dp,
                        cornerRadius = 14.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(theme.emoji, fontSize = 20.sp)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${theme.label}系列",
                                    color = ChocoInk,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                                )
                                LinearProgressIndicator(
                                    progress = { got / 10f },
                                    color = Color(theme.accentHex),
                                    trackColor = Color(0xFFEDE0C8),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 3.dp)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "$got/10",
                                color = if (got > 0) JellyPinkDark else ChocoMuted,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full 100-Outfit Carrot Wardrobe with live previews, theme filters, equip & duplicate salvage!
 */
@Composable
fun CarrotWardrobeContent(
    profile: PlayerProfileEntity,
    onSelectCarrotOutfit: (String) -> Unit,
    onSalvageDuplicateOutfit: (String) -> Unit,
    onSalvageAllDuplicateOutfits: () -> Unit
) {
    val ownedIds = profile.unlockedCarrotOutfitIds()
    val activeId = profile.activeCarrotOutfitId
    val dups = profile.carrotOutfitDuplicates()
    val totalDup = dups.values.sum()

    // null = 全部, "OWNED" = 已拥有, otherwise CarrotOutfitTheme.name
    var filterKey by remember { mutableStateOf<String?>(null) }

    val allOutfits = remember { listOf(CarrotOutfitCatalog.DEFAULT) + CarrotOutfitCatalog.POOL_OUTFITS }
    val filtered = remember(allOutfits, filterKey, ownedIds) {
        when (filterKey) {
            null -> allOutfits
            "OWNED" -> allOutfits.filter { it.id in ownedIds }
            else -> allOutfits.filter { it.theme.name == filterKey }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Duplicate salvage banner if player owns any extra outfits
        if (totalDup > 0) {
            val sumDust = dups.entries.sumOf { (id, c) -> CarrotOutfitCatalog.findById(id).rarity.salvageDust * c }
            val sumDia = dups.entries.sumOf { (id, c) -> CarrotOutfitCatalog.findById(id).rarity.salvageDiamonds * c }
            CarrotCreamCard(
                containerColor = Color(0xFFFFF1C7),
                borderColor = JellyOrangeDark,
                borderWidth = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "有 $totalDup 件重复萝卜装扮，一键分解可得 +$sumDust 金晶 +$sumDia 钻石",
                        color = ChocoInk,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                        modifier = Modifier.weight(1f)
                    )
                    CarrotJellyButton(
                        onClick = onSalvageAllDuplicateOutfits,
                        topColor = JellyOrange,
                        bottomColor = JellyOrangeDark,
                        cornerRadius = 12.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("outfits_salvage_all_dups_button")
                    ) {
                        Text("一键分解", color = Color.White, fontWeight = FontWeight.Black)
                    }
                }
            }
        }

        // Theme Filter Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutfitFilterPill("全部(101)", filterKey == null, JellyPink) { filterKey = null }
            OutfitFilterPill("已拥有(${ownedIds.size})", filterKey == "OWNED", JellyGreen) { filterKey = "OWNED" }
            CarrotOutfitTheme.entries.forEach { t ->
                OutfitFilterPill("${t.emoji}${t.label}", filterKey == t.name, Color(t.accentHex)) {
                    filterKey = if (filterKey == t.name) null else t.name
                }
            }
        }

        // Wardrobe Grid
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 136.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(filtered, key = { it.id }) { outfit ->
                val isOwned = outfit.id in ownedIds
                val isEquipped = outfit.id == activeId
                val dupCnt = dups[outfit.id] ?: 0
                CarrotCreamCard(
                    onClick = { onSelectCarrotOutfit(outfit.id) },
                    containerColor = if (isEquipped) Color(0xFFFFEBF4) else CreamCard,
                    borderColor = when {
                        isEquipped -> JellyPinkDark
                        dupCnt > 0 -> JellyOrangeDark
                        isOwned -> outfit.rarity.color
                        else -> CreamBorder
                    },
                    borderWidth = if (isEquipped || dupCnt > 0) 2.2.dp else 1.4.dp,
                    cornerRadius = 16.dp,
                    modifier = Modifier.testTag("outfit_card_${outfit.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(modifier = Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                            CarrotOutfitPreview(
                                outfit = outfit,
                                modifier = Modifier.fillMaxSize(),
                                tick = if (isEquipped) 6L else 0L
                            )
                            if (!isOwned) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0xBB4A2A16)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.Lock, contentDescription = "未解锁", tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            } else if (dupCnt > 0) {
                                Surface(
                                    color = JellyRed,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.2.dp, Color.White),
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Text(
                                        "×$dupCnt",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Surface(color = outfit.rarity.color, shape = RoundedCornerShape(4.dp)) {
                                Text(
                                    outfit.rarity.label,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                )
                            }
                            Text(
                                outfit.name,
                                color = ChocoInk,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(Modifier.height(5.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = when {
                                    isEquipped -> JellyPink
                                    isOwned -> JellyYellow
                                    else -> Color(0xFFEDE0C8)
                                },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, ChocoOutline.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    when {
                                        isEquipped -> "穿戴中"
                                        isOwned -> "换上"
                                        else -> "扭蛋获取"
                                    },
                                    color = when {
                                        isEquipped -> Color.White
                                        isOwned -> ChocoInk
                                        else -> ChocoMuted
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (dupCnt > 0) {
                                Surface(
                                    onClick = { onSalvageDuplicateOutfit(outfit.id) },
                                    color = JellyRed,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(1.dp, ChocoOutline),
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Text(
                                        "拆",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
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
private fun OutfitFilterPill(
    label: String,
    active: Boolean,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        color = if (active) color else CreamCard,
        shape = RoundedCornerShape(50),
        border = BorderStroke(if (active) 2.dp else 1.4.dp, if (active) ChocoOutline else color.copy(alpha = 0.65f)),
        modifier = Modifier.minimumInteractiveComponentSize()
    ) {
        Text(
            label,
            color = if (active) Color.White else ChocoInk,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            maxLines = 1
        )
    }
}
