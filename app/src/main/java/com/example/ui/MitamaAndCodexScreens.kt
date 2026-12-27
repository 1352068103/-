package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PlayerProfileEntity
import com.example.game.BossType
import com.example.game.MitamaGenerator
import com.example.game.MitamaSet
import com.example.game.MitamaSoul
import com.example.game.MonsterAffix
import com.example.game.MonsterKind
import com.example.game.RoguelikeRelic
import com.example.game.TowerInstance
import com.example.game.TowerType
import com.example.game.UiControlState
import com.example.ui.theme.ImperialGold
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.InkDark
import com.example.ui.theme.Jade
import com.example.ui.theme.ShrineNight
import com.example.ui.theme.ShrineNightCard
import com.example.ui.theme.ShrineNightSurface
import com.example.ui.theme.Vermilion

@Composable
fun MitamaShrineScreen(
    souls: List<MitamaSoul>,
    profile: PlayerProfileEntity,
    ui: UiControlState,
    targetTower: TowerInstance?,
    equippedMap: Map<String, Map<Int, String>>,
    onBack: () -> Unit,
    onSelectSoul: (String?) -> Unit,
    onFilterChange: (MitamaSet?, Int?) -> Unit,
    onEquipSoul: (MitamaSoul) -> Unit,
    onUnequipSoul: (String) -> Unit,
    onEnhanceSoul: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onForgeRandom: (MitamaSet?) -> Unit,
    onSalvageCommon: () -> Unit,
    onAutoEquipTarget: (String) -> Unit
) {
    BackHandler { onBack() }

    val targetSlots = targetTower?.let { equippedMap[it.id] } ?: emptyMap()
    val byId = remember(souls) { souls.associateBy { it.id } }
    val targetEquippedSouls = targetSlots.values.mapNotNull { byId[it] }
    val activeBonus = remember(targetEquippedSouls) { MitamaGenerator.computeBonus(targetEquippedSouls) }
    val selectedSoul = souls.firstOrNull { it.id == ui.selectedSoulId } ?: souls.firstOrNull()

    val filteredSouls = remember(souls, ui.soulFilterSet, ui.soulFilterSlot) {
        souls.filter {
            (ui.soulFilterSet == null || it.set == ui.soulFilterSet) &&
                (ui.soulFilterSlot == null || it.slot == ui.soulFilterSlot)
        }.sortedWith(compareByDescending<MitamaSoul> { it.rarity.stars }.thenByDescending { it.level })
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShrineNight)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Sunny Emerald-Gold Header Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF1F6E47), Color(0xFF26A65B), Color(0xFF4CA84E))
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("shrine_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "返回", tint = Color.White)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("芯片工坊", color = ImperialGoldBright, style = MaterialTheme.typography.titleLarge)
                    Text(
                        targetTower?.let { "正在装配：${it.type.displayName} Lv.${it.level}" } ?: "总芯片库 (${souls.size} 件)",
                        color = Color(0xFFF3FBF4),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }
                Surface(
                    color = Color(0xCC183629),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color(0xFFE0B8FF))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFE0B8FF), modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("${profile.soulEssence} 星尘", color = Color.White, style = MaterialTheme.typography.labelMedium)
                    }
                }
                Button(
                    onClick = { onForgeRandom(ui.soulFilterSet) },
                    colors = ButtonDefaults.buttonColors(containerColor = Vermilion),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.height(48.dp).testTag("forge_soul_button")
                ) {
                    Text("锻造芯片 45尘", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSalvageCommon,
                    border = BorderStroke(1.dp, ImperialGoldBright),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color(0x66183629)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier.height(48.dp).testTag("salvage_souls_button")
                ) {
                    Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = ImperialGoldBright, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("分解良/优", color = ImperialGoldBright, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            }
        }

        // 2-Column Landscape Body: Left (6-slot ring + Selected Detail) | Right (Filters + Inventory)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left Column: 6-Slot Ring + Selected Charm Detail Card
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    color = ShrineNightSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color(0x559AC9A6)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("6格芯片槽（2件/4件触发套装）", color = Color(0xFFF3FBF4), style = MaterialTheme.typography.labelLarge)
                            if (targetTower != null) {
                                Text(
                                    "一键智能装配",
                                    color = Color(0xFF7CF0A8),
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.clickable { onAutoEquipTarget(targetTower.id) }.padding(4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            val romans = listOf("1号", "2号", "3号", "4号", "5号", "6号")
                            for (slot in 1..6) {
                                val eq = targetSlots[slot]?.let { byId[it] }
                                val filtered = ui.soulFilterSlot == slot
                                Surface(
                                    onClick = { onFilterChange(ui.soulFilterSet, if (filtered) null else slot) },
                                    color = if (eq != null) Color(eq.set.colorHex).copy(alpha = 0.28f) else ShrineNightCard,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        if (filtered) 2.dp else 1.dp,
                                        when {
                                            filtered -> ImperialGoldBright
                                            eq != null -> eq.rarity.color
                                            else -> Color(0x449AC9A6)
                                        }
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 5.dp, horizontal = 2.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(romans[slot - 1], color = if (eq != null) Color.White else Color(0xFFC2DFCB), style = MaterialTheme.typography.labelMedium)
                                        Text(
                                            eq?.let { "${it.set.displayName.take(2)}+${it.level}" } ?: "空",
                                            color = eq?.rarity?.color ?: Color(0xFF8FB39B),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                        if (activeBonus.activeFourSet != null || activeBonus.activeTwoSets.isNotEmpty()) {
                            Row(
                                modifier = Modifier.padding(top = 6.dp).horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                activeBonus.activeFourSet?.let { s ->
                                    Surface(color = Color(s.colorHex), shape = RoundedCornerShape(6.dp)) {
                                        Text("4件 ${s.displayName}: ${s.fourPieceDesc}", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                                    }
                                }
                                activeBonus.activeTwoSets.forEach { s ->
                                    Surface(color = Color(s.colorHex).copy(alpha = 0.65f), shape = RoundedCornerShape(6.dp)) {
                                        Text("2件 ${s.displayName}: ${s.twoPieceDesc}", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Selected Soul Detail Card (+15 Enhance / Equip)
                if (selectedSoul != null) {
                    val isEquippedOnTarget = targetSlots[selectedSoul.slot] == selectedSoul.id
                    val equippedElsewhere = equippedMap.entries.firstOrNull { (tid, slots) ->
                        tid != targetTower?.id && slots.values.contains(selectedSoul.id)
                    } != null

                    Surface(
                        color = ShrineNightCard,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.5.dp, selectedSoul.rarity.color),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(color = selectedSoul.rarity.color, shape = RoundedCornerShape(5.dp)) {
                                            Text(selectedSoul.rarity.label, color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp))
                                        }
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            "${selectedSoul.set.displayName} · ${selectedSoul.slotRoman()}号位 +${selectedSoul.level}",
                                            color = Color.White,
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        "主属性：${selectedSoul.formatStat(selectedSoul.mainType, selectedSoul.mainValue)}",
                                        color = ImperialGoldBright,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                    Text(
                                        selectedSoul.substats.joinToString("  ·  ") { selectedSoul.formatStat(it.type, it.value) },
                                        color = Color(0xFFD6EEDD),
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                    Text(
                                        "2件: ${selectedSoul.set.twoPieceDesc} | 4件: ${selectedSoul.set.fourPieceDesc}",
                                        color = Color(0xFFA8CEB4),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                IconButton(onClick = { onToggleLock(selectedSoul.id) }) {
                                    Icon(
                                        if (selectedSoul.locked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                                        contentDescription = "锁定芯片",
                                        tint = if (selectedSoul.locked) ImperialGoldBright else Color(0xFFA8CEB4)
                                    )
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onEnhanceSoul(selectedSoul.id) },
                                    enabled = selectedSoul.level < 15,
                                    colors = ButtonDefaults.buttonColors(containerColor = ImperialGold, contentColor = InkDark),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("enhance_soul_button")
                                ) {
                                    Icon(Icons.Rounded.Upgrade, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (selectedSoul.level >= 15) "已满级 +15" else "强化 (${selectedSoul.enhanceCost()}尘)", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                                }
                                if (targetTower != null) {
                                    Button(
                                        onClick = { if (isEquippedOnTarget) onUnequipSoul(selectedSoul.id) else onEquipSoul(selectedSoul) },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (isEquippedOnTarget) Color(0xFF3A5C4B) else Jade),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f).height(48.dp).testTag("equip_soul_button")
                                    ) {
                                        Text(
                                            when {
                                                isEquippedOnTarget -> "卸下"
                                                equippedElsewhere -> "转移装配"
                                                else -> "装配到塔"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Right Column: Set Filter Chips + Scrollable Inventory List
            Column(modifier = Modifier.weight(1.05f).fillMaxHeight()) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    FilterChipPill("全部套装", ui.soulFilterSet == null, Color(0xFF6CC05F)) { onFilterChange(null, ui.soulFilterSlot) }
                    MitamaSet.entries.forEach { set ->
                        FilterChipPill(set.displayName, ui.soulFilterSet == set, Color(set.colorHex)) {
                            onFilterChange(if (ui.soulFilterSet == set) null else set, ui.soulFilterSlot)
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 10.dp)
                ) {
                    items(filteredSouls, key = { it.id }) { soul ->
                        val isSelected = selectedSoul?.id == soul.id
                        val eqTower = equippedMap.entries.firstOrNull { it.value.values.contains(soul.id) } != null
                        Surface(
                            onClick = { onSelectSoul(soul.id) },
                            color = if (isSelected) Color(0xFF346E52) else ShrineNightCard,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                if (isSelected) 2.dp else 1.dp,
                                if (isSelected) ImperialGoldBright else soul.rarity.color.copy(alpha = 0.7f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(modifier = Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(Color(soul.set.colorHex))
                                        .border(2.dp, soul.rarity.color, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(soul.slotRoman(), color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(9.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${soul.set.displayName} · ${soul.rarity.label}", color = soul.rarity.color, style = MaterialTheme.typography.titleSmall)
                                        Spacer(Modifier.width(5.dp))
                                        Text("+${soul.level}", color = ImperialGoldBright, style = MaterialTheme.typography.labelMedium)
                                        if (eqTower) {
                                            Spacer(Modifier.width(5.dp))
                                            Surface(color = Jade, shape = RoundedCornerShape(4.dp)) {
                                                Text("已装", color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp))
                                            }
                                        }
                                    }
                                    Text(
                                        soul.formatStat(soul.mainType, soul.mainValue),
                                        color = Color.White,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                Row {
                                    repeat(soul.rarity.stars.coerceAtMost(6)) {
                                        Icon(Icons.Rounded.Star, contentDescription = null, tint = ImperialGoldBright, modifier = Modifier.size(11.dp))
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
private fun FilterChipPill(label: String, active: Boolean, color: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (active) color else ShrineNightCard,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = if (active) 1f else 0.5f))
    ) {
        Text(
            label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun CodexDialog(onDismiss: () -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = ShrineNightSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, ImperialGoldBright),
            modifier = Modifier
                .fillMaxWidth(0.84f)
                .fillMaxHeight(0.86f)
                .widthIn(max = 720.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("果园图鉴", color = ImperialGoldBright, style = MaterialTheme.typography.titleLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
                        listOf("${TowerType.entries.size}种炮塔", "芯片套装", "${MonsterAffix.entries.size}种词条", "怪兽与首领").forEachIndexed { i, title ->
                            Surface(
                                onClick = { tab = i },
                                color = if (tab == i) Vermilion else ShrineNightCard,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (tab == i) ImperialGoldBright else Color(0x449AC9A6)),
                                modifier = Modifier.weight(1f).height(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        title,
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "关闭", tint = Color.White)
                    }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    when (tab) {
                        0 -> items(TowerType.entries, key = { it.id }) { t ->
                            Surface(color = ShrineNightCard, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Color(t.accentHex).copy(alpha = 0.5f))) {
                                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    TowerArtBadge(type = t, size = 38.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text("${t.displayName} [${t.category.label}] · ${t.cost}金", color = Color.White, style = MaterialTheme.typography.titleMedium)
                                        Text(t.desc, color = Color(0xFFE5D4B8), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        1 -> items(MitamaSet.entries, key = { it.id }) { s ->
                            Surface(color = ShrineNightCard, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Color(s.colorHex).copy(alpha = 0.7f))) {
                                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(s.colorHex)), contentAlignment = Alignment.Center) {
                                        Text(s.displayName.take(2), color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(s.displayName, color = Color.White, style = MaterialTheme.typography.titleMedium)
                                        Text("2件：${s.twoPieceDesc}  ·  4件：${s.fourPieceDesc}", color = Color(0xFFE5D4B8), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        2 -> items(MonsterAffix.entries, key = { it.id }) { af ->
                            Surface(color = ShrineNightCard, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Color(af.colorHex).copy(alpha = 0.6f))) {
                                Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(af.colorHex)), contentAlignment = Alignment.Center) {
                                        Text(af.shortTag, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text("${af.label} · 第${af.minWave}波起解锁", color = Color.White, style = MaterialTheme.typography.titleMedium)
                                        Text(af.desc, color = Color(0xFFE5D4B8), style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                        else -> {
                            items(MonsterKind.entries.filter { it != MonsterKind.BOSS }, key = { it.name }) { k ->
                                Surface(color = ShrineNightCard, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Color(k.accentHex).copy(alpha = 0.6f))) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        CodexMonsterArtBadge(kind = k, boss = null, accentHex = k.accentHex)
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text("${k.label} · 掉金×${k.goldMult}", color = Color.White, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                "血量×${k.hpMult} · 护甲×${k.armorMult} · 移速×${k.speedMult}",
                                                color = Color(0xFFE5D4B8),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                            items(BossType.entries, key = { it.order }) { b ->
                                Surface(color = ShrineNightCard, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.5.dp, Color(b.accentHex))) {
                                    Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                        CodexMonsterArtBadge(kind = MonsterKind.BOSS, boss = b, accentHex = b.accentHex)
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text("第${b.order * 10}波轮换 · ${b.displayName} (${b.title})", color = Color(b.accentHex), style = MaterialTheme.typography.titleMedium)
                                            Text("专属技能【${b.skillName}】CD ${b.skillCooldown}s", color = ImperialGoldBright, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(top = 2.dp))
                                            Text(b.skillDesc, color = Color(0xFFE5D4B8), style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 2.dp))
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
private fun CodexMonsterArtBadge(kind: MonsterKind, boss: BossType?, accentHex: Long) {
    val accent = Color(accentHex)
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFFF5DE), accent.copy(alpha = 0.25f)))
            )
            .border(1.2.dp, accent.copy(alpha = 0.72f), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(3.dp)) {
            drawCodexMonsterBadgeArt(size.width * 0.5f, size.height * 0.5f, size.minDimension, kind, boss)
        }
    }
}

@Composable
fun RelicsListDialog(relics: List<RoguelikeRelic>, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            color = ShrineNightSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.5.dp, Color(0xFFD5A6FF)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("已获肉鸽祝福", color = Color(0xFFD5A6FF), style = MaterialTheme.typography.titleLarge)
                    IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "关闭", tint = Color.White) }
                }
                LazyColumn(modifier = Modifier.fillMaxWidth().height(320.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(relics, key = { it.id.name }) { r ->
                        Surface(color = ShrineNightCard, shape = RoundedCornerShape(10.dp), border = BorderStroke(1.dp, Color(r.accentHex))) {
                            Row(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("×${r.stacks}", color = ImperialGoldBright, style = MaterialTheme.typography.titleMedium, modifier = Modifier.width(34.dp))
                                Column {
                                    Text(r.name, color = Color.White, style = MaterialTheme.typography.titleMedium)
                                    Text(r.desc, color = Color(0xFFE5D4B8), style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
