package com.example.ui.survival

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.game.MitamaSet
import com.example.game.MitamaSoul
import com.example.game.TowerType
import com.example.game.survival.SurvivalArsenalCatalog
import com.example.game.survival.SurvivalSnapshot

private enum class ArsenalTab(val label: String, val icon: String) {
    HANDHELD("手持武器", "⚔️"),
    TOWERS("营地防御塔", "🗼"),
    EQUIPMENT("御魂装备", "🛡️")
}

@Composable
fun SurvivalArsenalDialog(
    snapshot: SurvivalSnapshot,
    ownedSouls: List<MitamaSoul>,
    onEquipTowerWeapon: (TowerType?) -> Unit,
    onDeployTower: (TowerType) -> Unit,
    onEquipMitama: (MitamaSoul) -> Unit,
    onUnequipMitama: (String) -> Unit,
    onForgeMitama: (MitamaSet) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(ArsenalTab.HANDHELD) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.96f).fillMaxHeight(0.88f),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF1A241E),
            border = BorderStroke(2.5.dp, Color(0xFFFFD166))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "⚔️ 主模式军械与御魂装备库",
                            color = Color(0xFFFFD166),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                        )
                        Text(
                            text = "14 种经典防御塔武器（可手持/可部署）+ 主模式御魂装备已全部互通",
                            color = Color(0xFFB7E4C7),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "关闭军械库", tint = Color.White)
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ArsenalTab.entries.forEach { tab ->
                        val active = tab == selectedTab
                        Surface(
                            onClick = { selectedTab = tab },
                            color = if (active) Color(0xFFFB8500) else Color(0xFF28372C),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, if (active) Color.White else Color(0xFF52B788)),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("arsenal_tab_${tab.name}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(tab.icon, fontSize = 15.sp)
                                Spacer(Modifier.size(4.dp))
                                Text(
                                    tab.label,
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 12.sp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                when (selectedTab) {
                    ArsenalTab.HANDHELD -> HandheldWeaponsList(
                        snapshot = snapshot,
                        onEquip = onEquipTowerWeapon
                    )
                    ArsenalTab.TOWERS -> DeployTowersList(
                        snapshot = snapshot,
                        onDeploy = onDeployTower
                    )
                    ArsenalTab.EQUIPMENT -> EquipmentGearList(
                        snapshot = snapshot,
                        ownedSouls = ownedSouls,
                        onEquip = onEquipMitama,
                        onUnequip = onUnequipMitama,
                        onForge = onForgeMitama
                    )
                }
            }
        }
    }
}

@Composable
private fun HandheldWeaponsList(
    snapshot: SurvivalSnapshot,
    onEquip: (TowerType?) -> Unit
) {
    val active = snapshot.equippedTowerWeapon
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "melee_switch") {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = if (active == null) Color(0xFF334D3A) else Color(0xFF253229)),
                border = BorderStroke(1.5.dp, if (active == null) Color(0xFFFFD166) else Color(0xFF40534C))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "🪓 生存近战武器（默认）",
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            "当前：${snapshot.equippedWeapon?.displayName ?: "空手拳击"} · 近战顺劈与采集工具",
                            color = Color(0xFFB7C4B8),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                        )
                    }
                    Button(
                        onClick = { onEquip(null) },
                        enabled = active != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2A9D8F),
                            disabledContainerColor = Color(0xFF52B788)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(if (active == null) "使用中" else "切回近战", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        items(TowerType.BUILDABLE, key = { it.name }) { type ->
            val isEquipped = active == type
            val dmg = SurvivalArsenalCatalog.handheldDamageFor(type).toInt()
            val range = SurvivalArsenalCatalog.handheldRangeFor(type).toInt()
            val role = SurvivalArsenalCatalog.towerRoleLabel(type)
            val emoji = SurvivalArsenalCatalog.emojiForTower(type)
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = if (isEquipped) Color(0xFF334D3A) else Color(0xFF253229)),
                border = BorderStroke(if (isEquipped) 2.dp else 1.2.dp, if (isEquipped) Color(0xFFFFD166) else Color(type.colorHex))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(type.colorHex),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, Color(type.accentHex)),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(emoji, fontSize = 22.sp)
                            }
                        }
                        Column {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    type.displayName,
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Black)
                                )
                                Surface(color = Color(0xFF1B4332), shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        role,
                                        color = Color(0xFF80ED99),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                "伤害 $dmg · 射程 ${range}格 · ${type.category.label}",
                                color = Color(0xFFFFD166),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                type.desc,
                                color = Color(0xFFB7C4B8),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Button(
                        onClick = { onEquip(type) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isEquipped) Color(0xFF52B788) else Color(0xFFFB8500)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("equip_tw_${type.name}")
                    ) {
                        Text(
                            if (isEquipped) "使用中" else "手持",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeployTowersList(
    snapshot: SurvivalSnapshot,
    onDeploy: (TowerType) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "当前已部署 ${snapshot.deployedTowers.size} 座主模式防御塔（自动索敌、享受太阳花光环与猫猫暴击光环）",
                color = Color(0xFF90E0EF),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(bottom = 2.dp)
            )
        }
        items(TowerType.BUILDABLE, key = { it.name }) { type ->
            val cost = SurvivalArsenalCatalog.deployCostFor(type)
            val canAfford = cost.all { (item, needed) ->
                snapshot.inventory.filter { it.item == item }.sumOf { it.count } >= needed
            }
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF253229)),
                border = BorderStroke(1.2.dp, if (canAfford) Color(0xFF80ED99) else Color(0xFF40534C))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(type.colorHex),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, Color(type.accentHex)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(SurvivalArsenalCatalog.emojiForTower(type), fontSize = 20.sp)
                            }
                        }
                        Column {
                            Text(
                                "${type.displayName} · ${SurvivalArsenalCatalog.towerRoleLabel(type)}",
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                cost.forEach { (item, needed) ->
                                    val owned = snapshot.inventory.filter { it.item == item }.sumOf { it.count }
                                    Text(
                                        "${item.emoji}$owned/$needed",
                                        color = if (owned >= needed) Color(0xFF80ED99) else Color(0xFFFF4D6D),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { onDeploy(type) },
                        enabled = canAfford,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2A9D8F),
                            disabledContainerColor = Color(0xFF40534C)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("deploy_tw_${type.name}")
                    ) {
                        Text(if (canAfford) "部署" else "缺料", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun EquipmentGearList(
    snapshot: SurvivalSnapshot,
    ownedSouls: List<MitamaSoul>,
    onEquip: (MitamaSoul) -> Unit,
    onUnequip: (String) -> Unit,
    onForge: (MitamaSet) -> Unit
) {
    val allAvailable = remember(ownedSouls, snapshot.forgedMitamaBag) {
        (snapshot.forgedMitamaBag + ownedSouls).distinctBy { it.id }
            .sortedWith(compareBy<MitamaSoul> { it.set.isComponent }.thenByDescending { it.isRadiant }.thenByDescending { it.rarity.stars })
    }
    val stats = snapshot.gearStats

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Active Gear Summary & Equipped Slots
        item(key = "gear_summary") {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF202D24)),
                border = BorderStroke(1.5.dp, Color(0xFFFFD166))
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "已穿戴御魂装备 (${snapshot.equippedMitama.size}/${SurvivalArsenalCatalog.MAX_EQUIPPED_MITAMA}) · 点击卸下",
                        color = Color(0xFFFFD166),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
                    )
                    Text(
                        "加成：攻击+${stats.atkFlat.toInt()} (+${(stats.atkPct * 100).toInt()}%) · 攻速+${(stats.atkSpdPct * 100).toInt()}% · 暴击${(stats.critRate * 100).toInt()}% · 减伤+${(stats.defenseBonus * 100).toInt()}%",
                        color = Color(0xFFB7E4C7),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (snapshot.equippedMitama.isEmpty()) {
                            Text("暂未穿戴装备，可从下方主模式背包穿戴或用生存材料锻造神装！", color = Color(0xFF94A3B8), fontSize = 10.sp)
                        } else {
                            snapshot.equippedMitama.forEach { soul ->
                                Surface(
                                    onClick = { onUnequip(soul.id) },
                                    color = Color(soul.set.colorHex).copy(alpha = 0.25f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.5.dp, Color(soul.set.colorHex)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(soul.set.emoji, fontSize = 16.sp)
                                        Text(
                                            "${if (soul.isRadiant) "光明·" else ""}${soul.set.displayName} ✕",
                                            color = Color.White,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Owned main-mode souls
        item(key = "owned_header") {
            Text(
                "🎒 主模式御魂背包（共 ${allAvailable.size} 件，直接穿戴生效）",
                color = Color(0xFF80ED99),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
            )
        }
        if (allAvailable.isEmpty()) {
            item(key = "empty_souls") {
                Text(
                    "主模式背包暂无御魂，可在下方直接使用生存材料锻造神装，或回主模式扭蛋/通关获取！",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        } else {
            items(allAvailable.take(24), key = { it.id }) { soul ->
                val isEquipped = snapshot.equippedMitama.any { it.id == soul.id }
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF253229)),
                    border = BorderStroke(1.2.dp, if (isEquipped) Color(0xFFFFD166) else Color(soul.set.colorHex))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                            Text(
                                "${soul.set.emoji} ${if (soul.isRadiant) "光明·" else ""}${soul.set.displayName} [${soul.rarity.label}]",
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Text(
                                soul.set.twoPieceDesc,
                                color = Color(0xFFB7C4B8),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = { if (isEquipped) onUnequip(soul.id) else onEquip(soul) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isEquipped) Color(0xFF52B788) else Color(0xFF7C3AED)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(if (isEquipped) "卸下" else "穿戴", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Forgeable Completed Mitama Equipment with survival materials!
        item(key = "forge_header") {
            Spacer(Modifier.height(4.dp))
            Text(
                "🔥 荒野锻造 · 直接用生存材料打造主模式神装",
                color = Color(0xFFFFB703),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Black)
            )
        }
        items(MitamaSet.COMPLETED, key = { "forge_${it.id}" }) { set ->
            val cost = SurvivalArsenalCatalog.forgeCostFor(set)
            val canAfford = cost.all { (item, needed) ->
                snapshot.inventory.filter { it.item == item }.sumOf { it.count } >= needed
            }
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF253229)),
                border = BorderStroke(1.2.dp, if (canAfford) Color(set.colorHex) else Color(0xFF40534C))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 6.dp)) {
                        Text(
                            "${set.emoji} ${set.displayName}",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Text(
                            set.twoPieceDesc,
                            color = Color(0xFFB7C4B8),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            cost.forEach { (item, needed) ->
                                val owned = snapshot.inventory.filter { it.item == item }.sumOf { it.count }
                                Text(
                                    "${item.emoji}$owned/$needed",
                                    color = if (owned >= needed) Color(0xFF80ED99) else Color(0xFFFF4D6D),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Button(
                        onClick = { onForge(set) },
                        enabled = canAfford,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFB8500),
                            disabledContainerColor = Color(0xFF40534C)
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("forge_${set.id}")
                    ) {
                        Text(if (canAfford) "锻造" else "缺料", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
