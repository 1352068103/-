package com.example.game

data class StoryRewardTier(
    val id: String,
    val mapId: String,
    val label: String,
    val targetWave: Int,
    val rewardDiamonds: Int,
    val rewardEssence: Int,
    val rewardChipRarity: MitamaRarity? = null
)

data class StoryChapter(
    val chapterNumber: Int,
    val mapId: String,
    val title: String,
    val mapName: String,
    val introLine: String,
    val climaxLine: String,
    val accentHex: Long,
    val rewardTiers: List<StoryRewardTier>
)

object StoryCatalog {
    val CHAPTERS: List<StoryChapter> = listOf(
        StoryChapter(
            chapterNumber = 1,
            mapId = "sakura_garden",
            title = "第一章 · 晨曦果园",
            mapName = "阳光果园",
            introLine = "刚晒完早安太阳的金色萝卜，突然听见南北两扇木门嘎吱作响——粉泥怪和闪电兔悄悄结盟来偷菜啦！",
            climaxLine = "守住双路汇合的果园小径，别让贪吃的怪兽碰掉一片嫩叶！",
            accentHex = 0xFF52C77E,
            rewardTiers = listOf(
                StoryRewardTier("orchard_w10", "sakura_garden", "通关 10 波", 10, 120, 80, MitamaRarity.EPIC),
                StoryRewardTier("orchard_w20", "sakura_garden", "精通 20 波", 20, 200, 120, null)
            )
        ),
        StoryChapter(
            chapterNumber = 2,
            mapId = "golden_desert",
            title = "第二章 · 绿洲谜影",
            mapName = "黄金沙洲",
            introLine = "追着怪兽脚印闯入炽热沙洲，东西两座沙门同时开启，厚壳铁甲龟正从左右两侧夹击最后的清泉！",
            climaxLine = "在中央绿洲架起光环阵列，一套火力同时照顾两条战线！",
            accentHex = 0xFFF4A261,
            rewardTiers = listOf(
                StoryRewardTier("desert_w10", "golden_desert", "通关 10 波", 10, 160, 100, MitamaRarity.EPIC),
                StoryRewardTier("desert_w20", "golden_desert", "精通 20 波", 20, 240, 150, null)
            )
        ),
        StoryChapter(
            chapterNumber = 3,
            mapId = "frost_valley",
            title = "第三章 · 寒晶三重",
            mapName = "冰晶雪谷",
            introLine = "暴雪吹开冰谷封印，三道霜晶通道同时涌出泡泡怪与雪兔群，寒风吹得萝卜叶片沙沙作响。",
            climaxLine = "冰火交织封锁三路星芒交汇点，冻住每一个偷袭者！",
            accentHex = 0xFF72D5FF,
            rewardTiers = listOf(
                StoryRewardTier("snow_w10", "frost_valley", "通关 10 波", 10, 200, 130, MitamaRarity.MYTHIC),
                StoryRewardTier("snow_w20", "frost_valley", "精通 20 波", 20, 280, 180, null)
            )
        ),
        StoryChapter(
            chapterNumber = 4,
            mapId = "sakura_sanctuary",
            title = "第四章 · 落英结界",
            mapName = "樱花秘境",
            introLine = "穿过雪谷来到飘满粉樱的双环长廊，古老石灯笼重新亮起，小飞鼠群和尖角王正沿花瓣环道逼近。",
            climaxLine = "趁超长盘旋路线叠满光环与减速，让樱花雨变成怪兽终点！",
            accentHex = 0xFFFF8FAB,
            rewardTiers = listOf(
                StoryRewardTier("sakura_w10", "sakura_sanctuary", "通关 10 波", 10, 240, 160, MitamaRarity.MYTHIC),
                StoryRewardTier("sakura_w20", "sakura_sanctuary", "精通 20 波", 20, 320, 220, null)
            )
        ),
        StoryChapter(
            chapterNumber = 5,
            mapId = "volcano_fortress",
            title = "第五章 · 魔王王座",
            mapName = "熔岩堡垒",
            introLine = "终局警报拉响！四面火山闸门轰然打开，戴着金冠的紫晶魔王率领精锐军团围攻中央萝卜王座！",
            climaxLine = "四方守卫全线开火，击败魔王就能赢下整片阳光果园的和平！",
            accentHex = 0xFFFF6B35,
            rewardTiers = listOf(
                StoryRewardTier("volcano_w10", "volcano_fortress", "通关 10 波", 10, 320, 240, MitamaRarity.MYTHIC),
                StoryRewardTier("volcano_w20", "volcano_fortress", "精通 20 波", 20, 480, 360, null)
            )
        )
    )

    fun forMap(mapId: String): StoryChapter =
        CHAPTERS.firstOrNull { it.mapId == mapId } ?: CHAPTERS.first()

    fun allTiers(): List<StoryRewardTier> = CHAPTERS.flatMap { it.rewardTiers }
}
