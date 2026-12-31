package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.random.Random

private data class SurvivorZombie(var x: Float, var y: Float, var hp: Float = 3f, val kind: Int = 0)
private data class SurvivorWall(val x: Float, val y: Float, val kind: Int, var hp: Int = 8, var maxHp: Int = 8)
private data class SurvivorLoot(val x: Float, val y: Float, val wood: Int, val scrap: Int, val ammo: Int, val medkits: Int = 0)
private data class SurvivorPlace(val id: String, val name: String, val x: Float, val y: Float, val tint: Color)

@Composable
fun SurvivalScreen(onExit: () -> Unit) {
    var px by remember { mutableFloatStateOf(0.5f) }
    var py by remember { mutableFloatStateOf(0.55f) }
    var hp by remember { mutableIntStateOf(100) }
    var baseHp by remember { mutableIntStateOf(100) }
    var baseLevel by remember { mutableIntStateOf(1) }
    var wallLevel by remember { mutableIntStateOf(1) }
    var turretLevel by remember { mutableIntStateOf(1) }
    var medBayLevel by remember { mutableIntStateOf(1) }
    var storageLevel by remember { mutableIntStateOf(1) }
    var workbenchLevel by remember { mutableIntStateOf(1) }
    var doctorResidents by remember { mutableIntStateOf(0) }
    var engineerResidents by remember { mutableIntStateOf(0) }
    var guardResidents by remember { mutableIntStateOf(0) }
    val residents = doctorResidents + engineerResidents + guardResidents
    val baseMaxHp = 100 + (baseLevel - 1) * 50
    var wood by remember { mutableIntStateOf(12) }
    var scrap by remember { mutableIntStateOf(6) }
    var ammo by remember { mutableIntStateOf(30) }
    var medkits by remember { mutableIntStateOf(1) }
    var day by remember { mutableIntStateOf(1) }
    var night by remember { mutableStateOf(false) }
    var foggy by remember { mutableStateOf(false) }
    var kills by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("白天搜集物资，夜晚守住安全屋！") }
    var attackCooldown by remember { mutableIntStateOf(0) }
    val zombies = remember { mutableStateListOf<SurvivorZombie>() }
    val walls = remember { mutableStateListOf<SurvivorWall>() }
    var turretCount by remember { mutableIntStateOf(0) }
    var buildMode by remember { mutableIntStateOf(0) }
    val turretPositions = remember { mutableStateListOf<Offset>() }
    var elapsed by remember { mutableIntStateOf(0) }
    val searchedPlaces = remember { mutableStateListOf<String>() }
    val lootCrates = remember {
        mutableStateListOf(
            SurvivorLoot(0.16f, 0.22f, 5, 1, 4, 1),
            SurvivorLoot(0.82f, 0.22f, 1, 5, 6, 2),
            SurvivorLoot(0.17f, 0.78f, 2, 2, 10, 1),
            SurvivorLoot(0.84f, 0.78f, 4, 3, 2, 0)
        )
    }
    val places = remember {
        listOf(
            SurvivorPlace("market", "废弃超市", 0.18f, 0.22f, Color(0xFFFFD36E)),
            SurvivorPlace("hospital", "旧医院", 0.82f, 0.22f, Color(0xFFB9D7E8)),
            SurvivorPlace("police", "警察局", 0.18f, 0.78f, Color(0xFF9DBBFF)),
            SurvivorPlace("station", "加油站", 0.84f, 0.78f, Color(0xFFFF9D72))
        )
    }
    val bagCapacity = 60 + (storageLevel - 1) * 20
    val bagUsed = wood + scrap + ammo + medkits
    val nearbyPlace = places.minByOrNull { hypot(it.x - px, it.y - py) }?.takeIf { hypot(it.x - px, it.y - py) < 0.17f }

    fun spawnZombie() {
        val roll = Random.nextInt(100)
        val kind = when {
            day >= 3 && roll < 16 -> 2
            night && roll < 42 -> 1
            roll < 22 -> 1
            else -> 0
        }
        val hp = when (kind) { 1 -> 2.4f; 2 -> 8f; else -> 3f }
        zombies.add(SurvivorZombie(Random.nextFloat().coerceIn(0.04f, 0.96f), if (Random.nextBoolean()) 0.03f else 0.97f, hp, kind))
    }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            elapsed++
            if (attackCooldown > 0) attackCooldown--
            if (!night && baseHp > 0 && elapsed % 8 == 0 && hp in 1..99) hp = (hp + medBayLevel + doctorResidents * 2).coerceAtMost(100)
            if (!night && baseHp > 0 && elapsed % 12 == 0 && baseHp < baseMaxHp && engineerResidents > 0) baseHp = (baseHp + engineerResidents * 2).coerceAtMost(baseMaxHp)
            if (!night && elapsed % 12 == 0 && engineerResidents > 0) walls.filter { it.hp < it.maxHp }.take(engineerResidents).forEach { it.hp = (it.hp + 2).coerceAtMost(it.maxHp) }
            if (elapsed % 24 == 0) {
                night = !night
                if (!night) { day++; searchedPlaces.clear(); foggy = false }
                message = if (night) "🌙 第 $day 天夜袭！守住安全屋！" else "☀️ 天亮了！出去搜刮物资！"
                if (night) {
                    if (hp > 0 && baseHp > 0) repeat((3 + day).coerceAtMost(12)) { spawnZombie() }
                    foggy = false
                    when (Random.nextInt(3)) {
                        0 -> { if (hp > 0 && baseHp > 0) repeat((4 + day).coerceAtMost(12)) { spawnZombie() }; message = "🚨 尸潮来袭！大量丧尸正在逼近！" }
                        1 -> { foggy = true; message = "🌫️ 浓雾笼罩营地！视线变得模糊，注意四周！" }
                        else -> {
                            val x = Random.nextFloat().coerceIn(0.08f, 0.92f)
                            val y = Random.nextFloat().coerceIn(0.12f, 0.88f)
                            lootCrates.add(SurvivorLoot(x, y, 2, 3, 5, if (Random.nextBoolean()) 1 else 0))
                            message = "🚚 夜间发现补给车残骸！地图上出现了新的补给箱。"
                        }
                    }
                }
            }
            if (hp > 0 && baseHp > 0 && night && elapsed % 4 == 0 && zombies.size < 35) spawnZombie()
            zombies.forEach { z ->
                if (hp <= 0 || baseHp <= 0) return@forEach
                val dx = 0.5f - z.x
                val dy = 0.5f - z.y
                val d = hypot(dx, dy).coerceAtLeast(0.001f)
                val wall = walls.firstOrNull { hypot(it.x - z.x, it.y - z.y) < 0.055f }
                if (wall != null) {
                    if (elapsed % 2 == 0) wall.hp -= if (z.kind == 2) 2 else 1
                } else if (d > 0.045f) {
                    val speed = when (z.kind) { 1 -> 0.020f; 2 -> 0.007f; else -> 0.012f }
                    z.x += dx / d * speed
                    z.y += dy / d * speed
                } else if (elapsed % 2 == 0) {
                    baseHp = (baseHp - when (z.kind) { 2 -> 5; 1 -> 3; else -> 2 }).coerceAtLeast(0)
                }
                if (elapsed % 3 == 0) {
                    val coveringTurrets = turretPositions.count { p -> hypot(p.x / 10000f - z.x, p.y / 10000f - z.y) < 0.34f }
                    if (coveringTurrets > 0) z.hp -= coveringTurrets * 0.28f * turretLevel * (1f + guardResidents * 0.18f)
                }
            }
            walls.removeAll { it.hp <= 0 }
            val dead = zombies.filter { it.hp <= 0f }
            if (dead.isNotEmpty()) {
                zombies.removeAll(dead.toSet())
                kills += dead.size
                val freeSlots = (bagCapacity - wood - ammo - medkits - scrap).coerceAtLeast(0)
                scrap += dead.size.coerceAtMost(freeSlots)
            }
            if (hp == 0 || baseHp == 0) message = if (baseHp == 0) "🏚️ 安全屋被摧毁！你坚持了 $day 天，击杀 $kills 只丧尸。" else "💀 你已倒下！坚持了 $day 天，击杀 $kills 只丧尸。"
        }
    }

    fun move(dx: Float, dy: Float) {
        if (hp <= 0) return
        px = (px + dx).coerceIn(0.05f, 0.95f)
        py = (py + dy).coerceIn(0.08f, 0.92f)
    }
    fun attack() {
        if (ammo <= 0 || attackCooldown > 0 || hp <= 0) { message = "弹药不足或正在装填！"; return }
        ammo--
        attackCooldown = 2
        val target = zombies.minByOrNull { hypot(it.x - px, it.y - py) }
        if (target != null && hypot(target.x - px, target.y - py) < 0.42f) {
            target.hp -= 2f
            if (target.hp <= 0f) {
                zombies.remove(target)
                kills++
                val freeSlots = (bagCapacity - wood - ammo - medkits - scrap).coerceAtLeast(0)
                if (freeSlots > 0) scrap++
                val afterScrap = (bagCapacity - wood - ammo - medkits - scrap).coerceAtLeast(0)
                if (afterScrap > 0) wood++
            }
            message = "🔫 命中！弹药 -1"
        } else message = "🔫 开火！附近没有目标"
    }
    fun buildWall() {
        buildMode = 1
        message = "点击地图选择木墙位置（3 木材）"
    }
    fun buildTurret() {
        buildMode = 2
        message = "点击地图选择炮塔位置（5 废铁）"
    }
    fun placeBuilding(x: Float, y: Float) {
        if (buildMode == 0) { message = "先选择木墙或炮塔，再点击地图放置"; return }
        if (hypot(x - px, y - py) < 0.09f || walls.any { hypot(it.x - x, it.y - y) < 0.07f } || turretPositions.any { hypot(it.x / 10000f - x, it.y / 10000f - y) < 0.07f }) {
            message = "这里太挤了，换个位置！"; return
        }
        if (buildMode == 1) {
            if (wood < 3) { message = "木材不足，需要 3 木材"; return }
            wood -= 3
            val wallHp = 8 + (wallLevel - 1) * 4
            walls.add(SurvivorWall(x, y, 0, wallHp, wallHp))
            message = "🪵 木墙放置成功！丧尸会先攻击墙壁。"
        } else {
            if (scrap < 5) { message = "废铁不足，需要 5 废铁"; return }
            scrap -= 5
            turretCount++
            turretPositions.add(Offset(x * 10000f, y * 10000f))
            message = "🔫 自动炮塔部署成功！"
        }
    }
    fun scavenge() {
        if (night) { message = "夜晚太危险，白天再外出搜刮！"; return }
        val place = nearbyPlace
        if (place == null) { message = "先移动到地图上的地点附近，再进行搜索！"; return }
        if (place.id in searchedPlaces) { message = "${place.name}今天已经搜过了，明天再来！"; return }
        val room = (bagCapacity - bagUsed).coerceAtLeast(0)
        if (room == 0) { message = "背包已满！先消耗资源或清理背包。"; return }
        searchedPlaces.add(place.id)
        val foundWood: Int
        val foundScrap: Int
        val foundAmmo: Int
        val foundMedkits: Int
        when (place.id) {
            "market" -> {
                foundWood = Random.nextInt(5, 10)
                foundScrap = Random.nextInt(0, 3)
                foundAmmo = Random.nextInt(2, 6)
                foundMedkits = if (Random.nextInt(100) < 15) 1 else 0
            }
            "hospital" -> {
                foundWood = Random.nextInt(0, 3)
                foundScrap = Random.nextInt(0, 2)
                foundAmmo = Random.nextInt(1, 4)
                foundMedkits = Random.nextInt(1, 3)
            }
            "police" -> {
                foundWood = Random.nextInt(0, 2)
                foundScrap = Random.nextInt(1, 4)
                foundAmmo = Random.nextInt(8, 16)
                foundMedkits = if (Random.nextInt(100) < 20) 1 else 0
            }
            else -> {
                foundWood = Random.nextInt(1, 4)
                foundScrap = Random.nextInt(5, 9)
                foundAmmo = Random.nextInt(4, 10)
                foundMedkits = if (Random.nextInt(100) < 10) 1 else 0
            }
        }
        var left = room
        val addWood = foundWood.coerceAtMost(left); left -= addWood
        val addScrap = foundScrap.coerceAtMost(left); left -= addScrap
        val addAmmo = foundAmmo.coerceAtMost(left); left -= addAmmo
        val addMedkits = foundMedkits.coerceAtMost(left)
        wood += addWood; scrap += addScrap; ammo += addAmmo; medkits += addMedkits
        message = "🎒 ${place.name}搜索完成：木材 +$addWood，废铁 +$addScrap，弹药 +$addAmmo，急救包 +$addMedkits"
    }
    fun collectLoot() {
        val crate = lootCrates.minByOrNull { hypot(it.x - px, it.y - py) }
        if (crate == null || hypot(crate.x - px, crate.y - py) >= 0.09f) {
            message = "靠近地图上的补给箱才能拾取！"; return
        }
        val room = (bagCapacity - bagUsed).coerceAtLeast(0)
        if (room == 0) { message = "背包已满，无法拾取补给箱！"; return }
        var left = room
        val addWood = crate.wood.coerceAtMost(left); left -= addWood
        val addScrap = crate.scrap.coerceAtMost(left); left -= addScrap
        val addAmmo = crate.ammo.coerceAtMost(left); left -= addAmmo
        val addMedkits = crate.medkits.coerceAtMost(left)
        wood += addWood; scrap += addScrap; ammo += addAmmo; medkits += addMedkits
        lootCrates.remove(crate)
        message = "📦 拾取补给：木材 +$addWood，废铁 +$addScrap，弹药 +$addAmmo，急救包 +$addMedkits"
    }

    fun upgradeBase() {
        if (baseLevel >= 3) { message = "安全屋已经达到最高等级！"; return }
        val woodCost = if (baseLevel == 1) 10 else 16
        val scrapCost = if (baseLevel == 1) 8 else 12
        if (wood < woodCost || scrap < scrapCost) { message = "升级安全屋需要木材 $woodCost、废铁 $scrapCost！"; return }
        wood -= woodCost; scrap -= scrapCost
        baseLevel++
        baseHp += 50
        message = "🏠 安全屋升级至 Lv.$baseLevel！最大耐久提升至 ${100 + (baseLevel - 1) * 50}。"
    }

    fun reinforceWalls() {
        if (wallLevel >= 3) { message = "围墙已经达到最高等级！"; return }
        val woodCost = 6 + wallLevel * 3
        val scrapCost = 3 + wallLevel * 2
        if (wood < woodCost || scrap < scrapCost) { message = "强化围墙需要木材 $woodCost、废铁 $scrapCost！"; return }
        wood -= woodCost; scrap -= scrapCost
        wallLevel++
        walls.forEach { wall -> wall.maxHp += 4; wall.hp = (wall.hp + 4).coerceAtMost(wall.maxHp) }
        message = "🧱 围墙强化至 Lv.$wallLevel！现有围墙耐久提升，新建围墙也会更坚固。"
    }

    fun upgradeTurrets() {
        if (turretLevel >= 3) { message = "自动炮塔已经达到最高等级！"; return }
        val cost = 6 + turretLevel * 4
        if (scrap < cost) { message = "炮塔升级需要 $cost 废铁！"; return }
        scrap -= cost
        turretLevel++
        message = "🎯 防御火力升级至 Lv.$turretLevel！所有炮塔伤害提升。"
    }

    fun upgradeRoom(room: String) {
        val level = when (room) { "医疗室" -> medBayLevel; "仓库" -> storageLevel; else -> workbenchLevel }
        if (level >= 3) { message = "$room 已达到最高等级！"; return }
        val woodCost = when (room) { "医疗室" -> 5 * level; "仓库" -> 7 * level; else -> 4 * level }
        val scrapCost = when (room) { "医疗室" -> 3 * level; "仓库" -> 2 * level; else -> 5 * level }
        if (wood < woodCost || scrap < scrapCost) { message = "升级${room}需要木材 $woodCost、废铁 $scrapCost！"; return }
        wood -= woodCost; scrap -= scrapCost
        when (room) {
            "医疗室" -> medBayLevel++
            "仓库" -> storageLevel++
            else -> workbenchLevel++
        }
        message = "🛠️ ${room}升级至 Lv.${level + 1}！"
    }

    fun recruitResident(role: String) {
        if (hp <= 0 || baseHp <= 0) return
        if (night) { message = "夜晚不能招募居民，白天再安排新成员加入！"; return }
        if (residents >= 3) { message = "避难所已经住满 3 位居民！"; return }
        if (wood < 8 || scrap < 5) { message = "招募居民需要木材 8、废铁 5！"; return }
        wood -= 8; scrap -= 5
        when (role) { "医生" -> doctorResidents++; "工程师" -> engineerResidents++; else -> guardResidents++ }
        message = when (role) {
            "医生" -> "🩺 医生加入！白天每 4 秒额外恢复 2 点生命。"
            "工程师" -> "🔧 工程师加入！白天定期修复安全屋和围墙。"
            else -> "🛡️ 守卫加入！所有炮塔伤害额外提升 18%。"
        }
    }

    fun craftAmmo() {
        if (hp <= 0 || baseHp <= 0) return
        val batches = if (workbenchLevel >= 3) 2 else 1
        val ammoMade = 5 * batches
        val woodCost = batches
        val scrapCost = 2 * batches
        val room = (bagCapacity - bagUsed).coerceAtLeast(0)
        if (room < ammoMade) { message = "背包空间不足，至少需要 $ammoMade 格！"; return }
        if (wood < woodCost || scrap < scrapCost) { message = "制作弹药需要木材 $woodCost、废铁 $scrapCost！"; return }
        wood -= woodCost; scrap -= scrapCost; ammo += ammoMade
        message = "🔧 工作台制作弹药 +$ammoMade！"
    }

    fun repairBase() {
        if (hp <= 0 || baseHp <= 0) return
        if (baseHp >= baseMaxHp) { message = "🏚️ 安全屋状态良好，无需维修。"; return }
        if (wood < 2) { message = "木材不足，维修安全屋需要 2 木材！"; return }
        wood -= 2
        val restored = (baseMaxHp - baseHp).coerceAtMost(20)
        baseHp += restored
        message = "🔨 消耗 2 木材，安全屋修复 $restored 点耐久！"
    }

    fun heal() {
        if (hp <= 0) return
        if (medkits <= 0) { message = "没有急救包！去医院或其他地点搜刮。"; return }
        if (hp >= 100) { message = "生命值已经满了，不需要治疗。"; return }
        medkits--
        val restored = (100 - hp).coerceAtMost(35)
        hp += restored
        message = "🩹 使用急救包，恢复 $restored 点生命！"
    }

    Surface(Modifier.fillMaxSize(), color = Color(0xFF182A27)) {
        Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("🧟 末日幸存者", color = Color(0xFFFFE8B0), fontWeight = FontWeight.Black)
                    Text("第 $day 天 · ${if (night) "夜晚尸潮" else "白天探索"}", color = Color.White)
                }
                Button(onClick = onExit, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF53645B))) { Text("返回") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("❤️ $hp", color = Color(0xFFFF8C8C))
                Text("🏚️ Lv.$baseLevel $baseHp/$baseMaxHp", color = Color(0xFFFFD18A))
                Text("🪵 $wood", color = Color(0xFFFFD18A))
                Text("🔩 $scrap", color = Color(0xFFB9D7E8))
                Text("🔫 $ammo", color = Color.White)
                Text("☠️ $kills", color = Color(0xFFFFB3A8))
            }
            Text(message, color = Color(0xFFFFE8B0), fontWeight = FontWeight.Bold)
            Text("🎒 背包 $bagUsed/$bagCapacity · 🩹 急救包 $medkits · ${nearbyPlace?.name ?: "附近没有可搜索地点"}", color = Color(0xFFD4E0C9))
            Canvas(Modifier.weight(1f).fillMaxWidth().border(2.dp, Color(0xFF78927A), RoundedCornerShape(14.dp)).background(Color(0xFF526D4C), RoundedCornerShape(14.dp)).pointerInput(buildMode, wood, scrap) { detectTapGestures { tap -> placeBuilding(tap.x / size.width, tap.y / size.height) } }) {
                val w = size.width
                val h = size.height
                for (i in 0..12) drawLine(Color(0x22502F25), Offset(w * i / 12f, 0f), Offset(w * i / 12f, h), 1f)
                for (i in 0..10) drawLine(Color(0x22502F25), Offset(0f, h * i / 10f), Offset(w, h * i / 10f), 1f)
                drawRoundRect(Color(0xFF8B7356), Offset(w * 0.29f, h * 0.30f), androidx.compose.ui.geometry.Size(w * 0.42f, h * 0.40f), androidx.compose.ui.geometry.CornerRadius(18f))
                drawRoundRect(Color(0xFF392B25), Offset(w * 0.40f, h * 0.265f), androidx.compose.ui.geometry.Size(w * 0.20f, 7f), androidx.compose.ui.geometry.CornerRadius(4f))
                drawRoundRect(if (baseHp > 50) Color(0xFF8ED081) else Color(0xFFE56B5B), Offset(w * 0.40f, h * 0.265f), androidx.compose.ui.geometry.Size(w * 0.20f * baseHp / baseMaxHp, 7f), androidx.compose.ui.geometry.CornerRadius(4f))
                places.forEach { place ->
                    drawRoundRect(place.tint, Offset(w * place.x - 17f, h * place.y - 13f), androidx.compose.ui.geometry.Size(34f, 26f), androidx.compose.ui.geometry.CornerRadius(5f))
                    drawCircle(Color(0xFF26352C), 4f, Offset(w * place.x, h * place.y))
                }
                lootCrates.forEach { crate ->
                    drawRoundRect(Color(0xFFFFD36E), Offset(w * crate.x - 8f, h * crate.y - 8f), androidx.compose.ui.geometry.Size(16f, 16f), androidx.compose.ui.geometry.CornerRadius(3f))
                }
                walls.forEach { drawRoundRect(Color(0xFFB88B54), Offset(w * it.x, h * it.y), androidx.compose.ui.geometry.Size(20f, 15f), androidx.compose.ui.geometry.CornerRadius(4f)) }
                turretPositions.forEach { p -> drawCircle(Color(0xFFB9D7E8), 12f, Offset(w * (p.x / 10000f), h * (p.y / 10000f))); drawCircle(Color(0xFF38566A), 5f, Offset(w * (p.x / 10000f), h * (p.y / 10000f))) }
                zombies.forEach {
                    val bodyColor = when (it.kind) { 1 -> Color(0xFFFFB45C); 2 -> Color(0xFF777C83); else -> Color(0xFF9DBB78) }
                    val radius = when (it.kind) { 2 -> 16f; 1 -> 9f; else -> 11f }
                    drawCircle(bodyColor, radius, Offset(w * it.x, h * it.y))
                    drawCircle(Color(0xFF3B2424), 3f, Offset(w * it.x - 4f, h * it.y - 2f))
                }
                if (foggy) drawRect(Color(0xFFCFD8D5).copy(alpha = 0.38f), Offset.Zero, androidx.compose.ui.geometry.Size(w, h))
                drawCircle(Color(0xFFFFD36E), 13f, Offset(w * px, h * py))
                drawCircle(Color(0xFF553B29), 5f, Offset(w * px, h * py - 3f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { move(0f, -0.06f) }) { Text("↑") }
                Button(onClick = { move(-0.06f, 0f) }) { Text("←") }
                Button(onClick = { move(0.06f, 0f) }) { Text("→") }
                Button(onClick = { move(0f, 0.06f) }) { Text("↓") }
                Button(onClick = ::attack, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB94E3D))) { Text("攻击") }
                Button(onClick = ::heal, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF477F68))) { Text("急救") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = ::scavenge, modifier = Modifier.weight(1f)) { Text("🔎 搜索地点") }
                Button(onClick = ::buildWall, modifier = Modifier.weight(1f)) { Text("🪵 建木墙") }
                Button(onClick = ::buildTurret, modifier = Modifier.weight(1f)) { Text("🔫 建炮塔") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = ::collectLoot, modifier = Modifier.weight(1f)) { Text("📦 拾取补给") }
                Button(onClick = ::repairBase, modifier = Modifier.weight(1f), enabled = hp > 0 && baseHp > 0 && baseHp < baseMaxHp && wood >= 2) { Text("🔨 维修安全屋") }
            }
            Text("安全屋 Lv.$baseLevel · 围墙 Lv.$wallLevel · 炮塔 Lv.$turretLevel", color = Color(0xFFFFD18A))
            Text("🏥 医疗室 Lv.$medBayLevel（白天自动恢复） · 📦 仓库 Lv.$storageLevel（容量 $bagCapacity） · 🔧 工作台 Lv.$workbenchLevel · 🧑‍🔧 居民 $residents/3（🩺$doctorResidents 🔧$engineerResidents 🛡️$guardResidents）", color = Color(0xFFD4E0C9))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Button(onClick = ::upgradeBase, modifier = Modifier.weight(1f), enabled = baseLevel < 3 && hp > 0 && baseHp > 0) { Text("🏠基地升级") }
                Button(onClick = ::reinforceWalls, modifier = Modifier.weight(1f), enabled = wallLevel < 3 && hp > 0 && baseHp > 0) { Text("🧱围墙强化") }
                Button(onClick = ::upgradeTurrets, modifier = Modifier.weight(1f), enabled = turretLevel < 3 && hp > 0 && baseHp > 0) { Text("🎯炮塔升级") }
            }
            Text("基地升级提升最大耐久 · 围墙强化提升现有及新建墙体 · 炮塔升级提升全体火力", color = Color(0xFFD4E0C9))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Button(onClick = { upgradeRoom("医疗室") }, modifier = Modifier.weight(1f), enabled = medBayLevel < 3 && hp > 0 && baseHp > 0) { Text("🏥医疗室") }
                Button(onClick = { upgradeRoom("仓库") }, modifier = Modifier.weight(1f), enabled = storageLevel < 3 && hp > 0 && baseHp > 0) { Text("📦仓库") }
                Button(onClick = { upgradeRoom("工作台") }, modifier = Modifier.weight(1f), enabled = workbenchLevel < 3 && hp > 0 && baseHp > 0) { Text("🔧工作台") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = { recruitResident("医生") }, modifier = Modifier.weight(1f), enabled = residents < 3 && !night && hp > 0 && baseHp > 0) { Text("🩺医生") }
                Button(onClick = { recruitResident("工程师") }, modifier = Modifier.weight(1f), enabled = residents < 3 && !night && hp > 0 && baseHp > 0) { Text("🔧工程师") }
                Button(onClick = { recruitResident("守卫") }, modifier = Modifier.weight(1f), enabled = residents < 3 && !night && hp > 0 && baseHp > 0) { Text("🛡️守卫") }
                Button(onClick = ::craftAmmo, modifier = Modifier.weight(1f), enabled = hp > 0 && baseHp > 0 && wood >= 1 && scrap >= 2) { Text("🔧 制作弹药") }
            }
            Text("招募每位消耗木材 8、废铁 5 · 医生治疗 · 工程师维修 · 守卫强化炮塔", color = Color(0xFFD4E0C9))
            Text("已建造：木墙 ${walls.size} · 炮塔 ${turretCount}。地点：超市 / 医院 / 警局 / 加油站。", color = Color(0xFFD4E0C9))
            if (hp <= 0 || baseHp <= 0) Button(onClick = { hp = 100; baseHp = 100; baseLevel = 1; wallLevel = 1; turretLevel = 1; medBayLevel = 1; storageLevel = 1; workbenchLevel = 1; doctorResidents = 0; engineerResidents = 0; guardResidents = 0; wood = 12; scrap = 6; ammo = 30; medkits = 1; day = 1; kills = 0; night = false; foggy = false; zombies.clear(); walls.clear(); turretPositions.clear(); turretCount = 0; elapsed = 0; searchedPlaces.clear(); lootCrates.clear(); lootCrates.addAll(listOf(SurvivorLoot(0.16f, 0.22f, 5, 1, 4, 1), SurvivorLoot(0.82f, 0.22f, 1, 5, 6, 2), SurvivorLoot(0.17f, 0.78f, 2, 2, 10, 1), SurvivorLoot(0.84f, 0.78f, 4, 3, 2, 0))); px = 0.5f; py = 0.55f; buildMode = 0; message = "新的幸存者旅程开始！" }, modifier = Modifier.fillMaxWidth()) { Text("重新开始") }
        }
    }
}
