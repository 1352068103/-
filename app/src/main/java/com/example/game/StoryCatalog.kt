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

/**
 * Main-story premise:
 * The Dawn Seed keeps the floating Toy Kingdom bright and alive. A cracked violet
 * crystal has begun calling monsters toward its five ancient seals. Each chapter
 * restores one seal and reveals that the final enemy is a corrupted former guardian.
 */
object StoryCatalog {
    const val PROLOGUE =
        "玩具王国的晨曦种子维系着整片云上乐园。紫晶碎片突然苏醒，五道古老封印接连失光；萝卜守卫团必须沿着碎片留下的线索，找回失落的晨光。"

    const val FINALE_REVEAL =
        "紫晶魔王曾是晨曦种子的守护者。真正操纵怪潮的，是寄生在王冠中的暗晶回声。"

    val CHAPTERS: List<StoryChapter> = listOf(
        StoryChapter(
            chapterNumber = 1,
            mapId = "sakura_garden",
            title = "第一章 · 晨光失窃",
            mapName = "阳光果园",
            introLine = "晨曦种子的一缕光从果园喷泉中消失，地上只留下发紫的晶屑。粉泥怪和闪电兔并非来偷菜，它们正被一阵陌生的呼唤牵引。",
            climaxLine = "守住南北两条果园小径，击退第一波怪潮，并找回喷泉底部的紫晶碎片。",
            accentHex = 0xFF52C77E,
            rewardTiers = listOf(
                StoryRewardTier("orchard_w10", "sakura_garden", "通关 10 波", 10, 120, 80, MitamaRarity.EPIC),
                StoryRewardTier("orchard_w20", "sakura_garden", "精通 20 波", 20, 200, 120, null)
            )
        ),
        StoryChapter(
            chapterNumber = 2,
            mapId = "golden_desert",
            title = "第二章 · 绿洲断流",
            mapName = "黄金沙洲",
            introLine = "晶屑指向沙海深处。绿洲泉眼被紫光封住，铁甲龟群堵在东西沙门之间；泉水每暗一分，远方的晶体呼唤就更响一分。",
            climaxLine = "守住东西两路并夺回泉眼，让绿洲重新流动，追踪下一道封印的光。",
            accentHex = 0xFFF4A261,
            rewardTiers = listOf(
                StoryRewardTier("desert_w10", "golden_desert", "通关 10 波", 10, 160, 100, MitamaRarity.EPIC),
                StoryRewardTier("desert_w20", "golden_desert", "精通 20 波", 20, 240, 150, null)
            )
        ),
        StoryChapter(
            chapterNumber = 3,
            mapId = "frost_valley",
            title = "第三章 · 雪谷回声",
            mapName = "冰晶雪谷",
            introLine = "第三枚封印藏在雪谷冰层下。紫晶回声借暴风雪扩散，三道霜晶通道同时亮起，泡泡怪与雪兔群循着回声向山谷中心聚集。",
            climaxLine = "守住三条冰谷通道，击碎共鸣冰核，阻止回声传向最后两处遗迹。",
            accentHex = 0xFF72D5FF,
            rewardTiers = listOf(
                StoryRewardTier("snow_w10", "frost_valley", "通关 10 波", 10, 200, 130, MitamaRarity.MYTHIC),
                StoryRewardTier("snow_w20", "frost_valley", "精通 20 波", 20, 280, 180, null)
            )
        ),
        StoryChapter(
            chapterNumber = 4,
            mapId = "sakura_sanctuary",
            title = "第四章 · 樱灯旧约",
            mapName = "樱花秘境",
            introLine = "古老石灯笼映出一段被遗忘的约定：紫晶王冠原本用于守护晨曦种子。如今灯火被暗晶污染，飞鼠与尖角王沿双环花径逼近。",
            climaxLine = "守住双环长廊并重新点亮祭坛石灯，找到通往王座的封印钥匙。",
            accentHex = 0xFFFF8FAB,
            rewardTiers = listOf(
                StoryRewardTier("sakura_w10", "sakura_sanctuary", "通关 10 波", 10, 240, 160, MitamaRarity.MYTHIC),
                StoryRewardTier("sakura_w20", "sakura_sanctuary", "精通 20 波", 20, 320, 220, null)
            )
        ),
        StoryChapter(
            chapterNumber = 5,
            mapId = "volcano_fortress",
            title = "第五章 · 王冠之下",
            mapName = "熔岩堡垒",
            introLine = "封印钥匙打开火山王座。紫晶魔王现身后，萝卜守卫团终于看清真相：他曾是晨曦种子的守护者，如今却被王冠中的暗晶回声吞噬。",
            climaxLine = "守住四方闸门，击碎暗晶核心而非摧毁守护者；让晨曦种子重新照亮玩具王国！",
            accentHex = 0xFFFF6B35,
            rewardTiers = listOf(
                StoryRewardTier("volcano_w10", "volcano_fortress", "通关 10 波", 10, 320, 240, MitamaRarity.MYTHIC),
                StoryRewardTier("volcano_w20", "volcano_fortress", "精通 20 波", 20, 480, 360, null)
            )
        )
    )

    fun findForMap(mapId: String): StoryChapter? =
        CHAPTERS.firstOrNull { it.mapId == mapId }

    fun forMap(mapId: String): StoryChapter =
        findForMap(mapId) ?: CHAPTERS.first()

    fun allTiers(): List<StoryRewardTier> = CHAPTERS.flatMap { it.rewardTiers }
}
