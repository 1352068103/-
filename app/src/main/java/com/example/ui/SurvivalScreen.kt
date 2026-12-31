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

private data class SurvivorZombie(var x: Float, var y: Float, var hp: Float = 3f)
private data class SurvivorWall(val x: Float, val y: Float, val kind: Int, var hp: Int = 8)

@Composable
fun SurvivalScreen(onExit: () -> Unit) {
    var px by remember { mutableFloatStateOf(0.5f) }
    var py by remember { mutableFloatStateOf(0.55f) }
    var hp by remember { mutableIntStateOf(100) }
    var wood by remember { mutableIntStateOf(12) }
    var scrap by remember { mutableIntStateOf(6) }
    var ammo by remember { mutableIntStateOf(30) }
    var day by remember { mutableIntStateOf(1) }
    var night by remember { mutableStateOf(false) }
    var kills by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("白天搜集物资，夜晚守住安全屋！") }
    var attackCooldown by remember { mutableIntStateOf(0) }
    val zombies = remember { mutableStateListOf<SurvivorZombie>() }
    val walls = remember { mutableStateListOf<SurvivorWall>() }
    var turretCount by remember { mutableIntStateOf(0) }
    var buildMode by remember { mutableIntStateOf(0) }
    val turretPositions = remember { mutableStateListOf<Offset>() }
    var elapsed by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            elapsed++
            if (attackCooldown > 0) attackCooldown--
            if (elapsed % 24 == 0) {
                night = !night
                if (!night) day++
                message = if (night) "🌙 第 $day 天夜袭！守住安全屋！" else "☀️ 天亮了！出去搜刮物资！"
                if (night) repeat(3 + day) { zombies.add(SurvivorZombie(Random.nextFloat(), if (Random.nextBoolean()) 0.03f else 0.97f)) }
            }
            if (night && elapsed % 4 == 0) zombies.add(SurvivorZombie(Random.nextFloat(), if (Random.nextBoolean()) 0.02f else 0.98f))
            zombies.forEach { z ->
                val dx = px - z.x
                val dy = py - z.y
                val d = hypot(dx, dy).coerceAtLeast(0.001f)
                val wall = walls.firstOrNull { hypot(it.x - z.x, it.y - z.y) < 0.055f }
                if (wall != null) { if (elapsed % 2 == 0) wall.hp-- }
                else if (d > 0.035f) { z.x += dx / d * 0.012f; z.y += dy / d * 0.012f }
                else hp = (hp - 2).coerceAtLeast(0)
                if (elapsed % 3 == 0) {
                    val coveringTurrets = turretPositions.count { p -> hypot(p.x / 10000f - z.x, p.y / 10000f - z.y) < 0.34f }
                    if (coveringTurrets > 0) z.hp -= coveringTurrets * 0.28f
                }
            }
            walls.removeAll { it.hp <= 0 }
            val dead = zombies.filter { it.hp <= 0f }
            if (dead.isNotEmpty()) {
                zombies.removeAll(dead.toSet())
                kills += dead.size
                scrap += dead.size
            }
            if (hp == 0) message = "💀 安全屋失守！你坚持了 $day 天，击杀 $kills 只丧尸。"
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
            if (target.hp <= 0f) { zombies.remove(target); kills++; scrap += 1; wood += 1 }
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
            walls.add(SurvivorWall(x, y, 0))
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
        wood += Random.nextInt(2, 6)
        scrap += Random.nextInt(1, 4)
        ammo += Random.nextInt(3, 8)
        message = "🎒 搜刮成功：获得木材、废铁和弹药"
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
                Text("🪵 $wood", color = Color(0xFFFFD18A))
                Text("🔩 $scrap", color = Color(0xFFB9D7E8))
                Text("🔫 $ammo", color = Color.White)
                Text("☠️ $kills", color = Color(0xFFFFB3A8))
            }
            Text(message, color = Color(0xFFFFE8B0), fontWeight = FontWeight.Bold)
            Canvas(Modifier.weight(1f).fillMaxWidth().border(2.dp, Color(0xFF78927A), RoundedCornerShape(14.dp)).background(Color(0xFF526D4C), RoundedCornerShape(14.dp)).pointerInput(buildMode, wood, scrap) { detectTapGestures { tap -> placeBuilding(tap.x / size.width, tap.y / size.height) } }) {
                val w = size.width
                val h = size.height
                for (i in 0..12) drawLine(Color(0x22502F25), Offset(w * i / 12f, 0f), Offset(w * i / 12f, h), 1f)
                for (i in 0..10) drawLine(Color(0x22502F25), Offset(0f, h * i / 10f), Offset(w, h * i / 10f), 1f)
                drawRoundRect(Color(0xFF8B7356), Offset(w * 0.29f, h * 0.30f), androidx.compose.ui.geometry.Size(w * 0.42f, h * 0.40f), androidx.compose.ui.geometry.CornerRadius(18f))
                walls.forEach { drawRoundRect(Color(0xFFB88B54), Offset(w * it.x, h * it.y), androidx.compose.ui.geometry.Size(20f, 15f), androidx.compose.ui.geometry.CornerRadius(4f)) }
                turretPositions.forEach { p -> drawCircle(Color(0xFFB9D7E8), 12f, Offset(w * (p.x / 10000f), h * (p.y / 10000f))); drawCircle(Color(0xFF38566A), 5f, Offset(w * (p.x / 10000f), h * (p.y / 10000f))) }
                zombies.forEach { drawCircle(Color(0xFF9DBB78), 11f, Offset(w * it.x, h * it.y)); drawCircle(Color(0xFF3B2424), 3f, Offset(w * it.x - 4f, h * it.y - 2f)) }
                drawCircle(Color(0xFFFFD36E), 13f, Offset(w * px, h * py))
                drawCircle(Color(0xFF553B29), 5f, Offset(w * px, h * py - 3f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Button(onClick = { move(0f, -0.06f) }) { Text("↑") }
                Button(onClick = { move(-0.06f, 0f) }) { Text("←") }
                Button(onClick = { move(0.06f, 0f) }) { Text("→") }
                Button(onClick = { move(0f, 0.06f) }) { Text("↓") }
                Button(onClick = ::attack, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB94E3D))) { Text("攻击") }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Button(onClick = ::scavenge, modifier = Modifier.weight(1f)) { Text("🎒 搜刮") }
                Button(onClick = ::buildWall, modifier = Modifier.weight(1f)) { Text("🪵 建木墙") }
                Button(onClick = ::buildTurret, modifier = Modifier.weight(1f)) { Text("🔫 建炮塔") }
            }
            Text("已建造：木墙 ${walls.size} · 炮塔 ${turretCount}。墙壁可阻挡丧尸，点击地图自由放置。", color = Color(0xFFD4E0C9))
            if (hp <= 0) Button(onClick = { hp = 100; wood = 12; scrap = 6; ammo = 30; day = 1; kills = 0; night = false; zombies.clear(); walls.clear(); turretPositions.clear(); turretCount = 0; elapsed = 0; px = 0.5f; py = 0.55f; buildMode = 0; message = "新的幸存者旅程开始！" }, modifier = Modifier.fillMaxWidth()) { Text("重新开始") }
        }
    }
}
