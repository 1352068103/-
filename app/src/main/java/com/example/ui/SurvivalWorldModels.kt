package com.example.ui

import androidx.compose.ui.graphics.Color

/** Lightweight world and resident-event records shared by the survival screen. */
internal data class SurvivorConstruction(val x: Float, val y: Float, val builderId: Int, val progress: Float = 0f)
internal data class SurvivorStoryEvent(val id: Int, val title: String, val text: String, val choiceA: String, val choiceB: String)
internal val residentNames = listOf("林芽", "周砚", "小满", "陈默", "阿禾", "苏木", "顾川", "宁宁", "叶舟", "唐梨", "许照", "白露", "程野", "乔安", "闻溪", "陆沉", "夏禾", "沈星", "喵闹", "库梨")
internal val visitorOrigins = listOf("地球·现代", "精灵森域", "矮人炉乡", "兽人旷野", "星际殖民地", "浮空魔法城", "机械纪元", "海底王国")
internal data class SurvivorZombie(var x: Float, var y: Float, var hp: Float = 3f, val kind: Int = 0)
internal data class SurvivorWall(val x: Float, val y: Float, val kind: Int, var hp: Int = 8)
internal data class SurvivorLoot(val x: Float, val y: Float, val wood: Int, val scrap: Int, val ammo: Int, val medkits: Int = 0)
internal data class SurvivorPlace(val id: String, val name: String, val x: Float, val y: Float, val tint: Color)
internal data class SurvivorHome(val x: Float, val y: Float, val level: Int = 1)

