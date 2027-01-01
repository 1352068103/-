package com.example.game

import kotlin.random.Random

object RelicCatalog {
    val ALL: List<RoguelikeRelic> by lazy { listOf(
        // ─── 普通 (核心节奏/功能增益) ───
        RoguelikeRelic(
            RelicId.EXECUTIONER, "斩杀印记",
            "对生命值低于 45% 的敌人额外造成 +35% 伤害（可叠加）",
            0xFFEF4444, RelicRarity.COMMON, "🗡️"
        ),
        RoguelikeRelic(
            RelicId.SHIELD_BREAKER, "破盾重锤",
            "所有攻击对护盾与次数盾造成额外 +100% 伤害",
            0xFF38BDF8, RelicRarity.COMMON, "🔨"
        ),
        RoguelikeRelic(
            RelicId.CHEAP_UPGRADE, "工匠折扣",
            "防御塔升级费用 -18%（最高叠加 3 层至 -54%）",
            0xFFF5B727, RelicRarity.COMMON, "🏷️"
        ),
        RoguelikeRelic(
            RelicId.WAVE_INTEREST, "复利金库",
            "每波结束获得当前金币 8% 的利息（单层上限 +120 金）",
            0xFFE09F3E, RelicRarity.COMMON, "🏦"
        ),
        RoguelikeRelic(
            RelicId.SPLASH_AMP, "爆破扩圈",
            "全体溅射范围 +24%，范围技能伤害 +22%",
            0xFFD9532F, RelicRarity.COMMON, "💣"
        ),
        RoguelikeRelic(
            RelicId.FAST_LEVELING, "战地历练",
            "每波结束随机为 1 座友塔免费升 +1 级（可叠加）",
            0xFF26A65B, RelicRarity.COMMON, "⬆️"
        ),
        RoguelikeRelic(
            RelicId.RADISH_AEGIS, "萝卜圣盾",
            "萝卜回血 +6 且上限 +3；雷电风暴充能速度 +45%",
            0xFF10B981, RelicRarity.COMMON, "🛡️"
        ),

        // ─── 稀有 (机制联动/元素连锁) ───
        RoguelikeRelic(
            RelicId.SHATTER_ICE_NOVA, "碎冰引爆",
            "物理或爆炸攻击击中【冰冻】敌人时触发 1.6 格 65% 碎冰爆发!",
            0xFF06B6D4, RelicRarity.RARE, "❄️"
        ),
        RoguelikeRelic(
            RelicId.CONDUCTIVE_CHAIN, "超导链暴",
            "所有链式闪电弹射 +2；【感电】敌人每次受击 45% 几率溅射电弧",
            0xFF00B4D8, RelicRarity.RARE, "⚡"
        ),
        RoguelikeRelic(
            RelicId.PLAGUE_SPREAD, "瘟疫传染",
            "带有中毒或灼烧的怪死亡时，将全部层数传染给 2 格内最多 4 名敌人",
            0xFF558B2F, RelicRarity.RARE, "☣️"
        ),
        RoguelikeRelic(
            RelicId.KNOCKBACK_GALE, "狂风击退",
            "全体塔暴击时 22% 几率将非首领怪往回击退 0.65 格",
            0xFF2EC4B6, RelicRarity.RARE, "🌪️"
        ),
        RoguelikeRelic(
            RelicId.BOSS_SLAYER, "弑神巨刃",
            "对精英与首领造成 +45% 伤害，全塔破甲额外 +12%",
            0xFF9B2226, RelicRarity.RARE, "👑"
        ),
        RoguelikeRelic(
            RelicId.AURA_OVERDRIVE, "交响共鸣",
            "光环太阳花与招财战鼓猫光环加成 +45%，光环覆盖范围 +20%",
            0xFFC58C00, RelicRarity.RARE, "🎶"
        ),

        // ─── 史诗 (构筑质变核心) ───
        RoguelikeRelic(
            RelicId.LONE_WOLF, "孤狼狙击",
            "周围 1.5 格内没有任何友塔的防御塔：攻击 +55%、射程 +22%",
            0xFF6366F1, RelicRarity.EPIC, "🐺"
        ),
        RoguelikeRelic(
            RelicId.ELITE_SQUAD, "密集矩阵",
            "九宫格内每紧邻 1 座友塔，自身攻速 +16%、暴伤 +22%",
            0xFFEC4899, RelicRarity.EPIC, "💠"
        ),
        RoguelikeRelic(
            RelicId.ECHO_CAST, "奥术回响",
            "全体攻击 22% 几率立刻追加 1 发 75% 伤害的追踪奥术回响弹",
            0xFF8B5CF6, RelicRarity.EPIC, "✨"
        ),
        RoguelikeRelic(
            RelicId.ARCANE_OVERLOAD, "超载狂热",
            "立刻获 +2 能量豆；能量豆持续延长 3 秒且额外附带 +50% 暴击率",
            0xFFFF9F1C, RelicRarity.EPIC, "🔋"
        ),
        RoguelikeRelic(
            RelicId.CHRONO_RIFT, "时停裂缝",
            "每 9 秒自动冻结全场怪物 1.2 秒，并造成 4% 已损生命的真实伤害",
            0xFF3B82F6, RelicRarity.EPIC, "⏳"
        ),

        // ─── 禁忌契约 (高风险高回报双刃剑) ───
        RoguelikeRelic(
            RelicId.CURSED_GLASS_CANNON, "血肉献祭契约",
            "【禁忌】全塔攻击 +55% 攻速 +20%｜代价：萝卜生命上限锁定减半",
            0xFFE63946, RelicRarity.CURSED, "🩸"
        ),
        RoguelikeRelic(
            RelicId.CURSED_BLOOD_BOUNTY, "贪婪血税契约",
            "【禁忌】击杀金币 +55% 暴伤 +40%｜代价：全体怪物移速 +16%",
            0xFFD90429, RelicRarity.CURSED, "💀"
        ),
        RoguelikeRelic(
            RelicId.CURSED_IRON_TRIAL, "钢铁试炼契约",
            "【禁忌】立刻获 260 金币 + 280 星尘｜代价：所有怪物护甲与法抗 +30%",
            0xFF9B2226, RelicRarity.CURSED, "⛓️"
        ),
        // ─── 新增 50 款肉鸽天赋与禁忌契约 ───
        RoguelikeRelic(RelicId.VOID_BATTERY, "虚空电池", "每波开始获得 +25 能量点，能量充能速度 +35%", 0xFF8B5CF6, RelicRarity.EPIC, "🔋"),
        RoguelikeRelic(RelicId.BLOOD_PACT, "鲜血契约", "【禁忌】每次击杀怪物回血 +1｜代价：塔攻击速度降低 15%", 0xFFEF4444, RelicRarity.CURSED, "🩸"),
        RoguelikeRelic(RelicId.FROST_ORBIT, "冰霜星轨", "全体攻击有 14% 几率冻结敌人 0.8 秒；重复获取提高触发率，首领只冻结 0.25 秒", 0xFF06B6D4, RelicRarity.RARE, "❄️"),
        RoguelikeRelic(RelicId.THUNDER_PRISM, "雷霆棱镜", "闪电攻击伤害 +45%，并额外弹射 1 个目标", 0xFF00B4D8, RelicRarity.RARE, "⚡"),
        RoguelikeRelic(RelicId.GOLDEN_TOUCH, "聚宝金蟾", "击杀获得金币 +30%，每波固定额外 +45 金币", 0xFFE09F3E, RelicRarity.COMMON, "🐸"),
        RoguelikeRelic(RelicId.BERSERK_CORE, "狂战士核心", "萝卜核心血量越低塔攻击越高（最多 +80%）", 0xFFD90429, RelicRarity.EPIC, "🔥"),
        RoguelikeRelic(RelicId.PHANTOM_BLADE, "幽影残刃", "塔攻击有 18% 几率造成 2 倍暴击伤害", 0xFF6366F1, RelicRarity.RARE, "🗡️"),
        RoguelikeRelic(RelicId.METEOR_SHOWER, "流星火雨", "每隔 8 秒召唤 3 颗陨石轰砸全屏怪物", 0xFFFF8C24, RelicRarity.EPIC, "☄️"),
        RoguelikeRelic(RelicId.VENOM_BLADE, "剧毒淬刃", "全体塔攻击附加每秒 15 点剧毒持续 3 秒", 0xFF558B2F, RelicRarity.COMMON, "🧪"),
        RoguelikeRelic(RelicId.SOLAR_CROWN, "烈日之冕", "太阳花塔光环效果翻倍，且每秒对周围敌人灼烧", 0xFFF5B727, RelicRarity.EPIC, "☀️"),
        RoguelikeRelic(RelicId.ASTRAL_FOCUS, "星界专注", "技能冷却缩减 -25%，全塔法术伤害 +30%", 0xFF7C3AED, RelicRarity.RARE, "🌟"),
        RoguelikeRelic(RelicId.IRON_DEFENDER, "钢铁壁垒", "所有塔基础生命与护甲 +50%，受击减伤 20%", 0xFF4A5759, RelicRarity.COMMON, "🛡️"),
        RoguelikeRelic(RelicId.VAMPIRIC_DRAIN, "嗜血吸取", "塔造成伤害的 8% 转化为萝卜核心生命回复", 0xFFB91C1C, RelicRarity.RARE, "🦇"),
        RoguelikeRelic(RelicId.OVERCLOCK_CHIP, "超频矩阵", "所有塔攻速 +30%，但射程小幅缩减 10%", 0xFF0EA5E9, RelicRarity.EPIC, "💻"),
        RoguelikeRelic(RelicId.LUCKY_COIN, "幸运金币", "每波结束有 50% 几率额外获得 100 金币", 0xFFFBBF24, RelicRarity.COMMON, "🪙"),
        RoguelikeRelic(RelicId.SHADOW_STEP, "影袭步法", "怪物移速减慢 12%，塔对减速目标伤害 +25%", 0xFF312E81, RelicRarity.RARE, "👣"),
        RoguelikeRelic(RelicId.GIGA_DRILL, "钻头核心", "破甲效果翻倍，对高护甲敌人额外造成 +50% 伤害", 0xFFD97706, RelicRarity.RARE, "🔩"),
        RoguelikeRelic(RelicId.CRYSTAL_HEART, "水晶之心", "萝卜核心初始生命上限 +15，每次通关回血 +4", 0xFFEC4899, RelicRarity.EPIC, "💖"),
        RoguelikeRelic(RelicId.TEMPEST_GALE, "风暴之眼", "全体范围塔攻击范围 +30%，击退力度 +50%", 0xFF14B8A6, RelicRarity.RARE, "🌪️"),
        RoguelikeRelic(RelicId.DIVINE_GRACE, "神圣恩赐", "每波开始随机获得 1 个强力增益效果", 0xFFFDE047, RelicRarity.EPIC, "✨"),
        RoguelikeRelic(RelicId.CURSED_GREED, "贪婪深渊", "【禁忌】金币获取 +100%｜代价：每次放塔费用 +25%", 0xFF991B1B, RelicRarity.CURSED, "💰"),
        RoguelikeRelic(RelicId.ABYSSAL_GAZE, "深渊凝视", "屏幕内怪物护甲与法抗降低 20%", 0xFF581C87, RelicRarity.EPIC, "👁️"),
        RoguelikeRelic(RelicId.BLAZE_WALK, "烈焰足迹", "敌人经过的路径会留下持续燃烧的烈焰地带", 0xFFEA580C, RelicRarity.RARE, "🔥"),
        RoguelikeRelic(RelicId.CHRONO_WEAVER, "时空织者", "游戏整体流逝速度减缓 10%（操作更从容）", 0xFF2563EB, RelicRarity.EPIC, "⏳"),
        RoguelikeRelic(RelicId.TOXIC_CLOUD, "毒雾发生器", "击杀敌人时释放毒云，使周围敌人中毒、叠层并受到重伤", 0xFF65A30D, RelicRarity.RARE, "🟢"),
        RoguelikeRelic(RelicId.THUNDER_LORD, "雷神降临", "每次暴击有 15% 几率召唤雷击劈向随机敌怪", 0xFF0284C7, RelicRarity.EPIC, "⚡"),
        RoguelikeRelic(RelicId.NIGHTMARE_PACT, "噩梦契约", "【禁忌】所有塔攻击翻倍｜代价：怪物生命值翻倍", 0xFF7F1D1D, RelicRarity.CURSED, "💀"),
        RoguelikeRelic(RelicId.FROST_HEART, "冰心护体", "首次受到致命伤害时免疫并冰冻全屏 2 秒（每局 1 次）", 0xFF0891B2, RelicRarity.COMMON, "🧊"),
        RoguelikeRelic(RelicId.CELESTIAL_BLESSING, "星穹祝福", "每 5 波自动获得一尊随机基础散件装备", 0xFFA855F7, RelicRarity.RARE, "🌌"),
        RoguelikeRelic(RelicId.WEALTH_IS_POWER, "钞能力", "每拥有 100 金币，全体塔攻击力 +3%（上限 +60%）", 0xFFFCA5A5, RelicRarity.EPIC, "💸"),
        RoguelikeRelic(RelicId.ARCANE_SHIELD, "奥术护盾", "每次放塔为萝卜核心提供 2 点临时护盾", 0xFF4F46E5, RelicRarity.COMMON, "🔮"),
        RoguelikeRelic(RelicId.TITAN_STRENGTH, "泰坦之力", "单体高伤塔（如狙击/导弹）伤害 +40%", 0xFFB45309, RelicRarity.RARE, "🦾"),
        RoguelikeRelic(RelicId.SWARM_KILLER, "清道夫", "对普通小怪与 swarm 怪物伤害 +35%", 0xFF16A34A, RelicRarity.COMMON, "🧹"),
        RoguelikeRelic(RelicId.BOSS_HUNTER, "首领猎手", "对 Boss 伤害 +50%，暴击率对 Boss 翻倍", 0xFFDC2626, RelicRarity.EPIC, "🎯"),
        RoguelikeRelic(RelicId.MYSTIC_ECHO, "秘法回音", "技能释放后 3 秒内下一次攻击必定暴击", 0xFF9333EA, RelicRarity.RARE, "🎶"),
        RoguelikeRelic(RelicId.GOLDEN_SPARK, "鎏金火花", "攻击有 10% 几率掉落额外金币", 0xFFF59E0B, RelicRarity.COMMON, "🌟"),
        RoguelikeRelic(RelicId.SHADOW_DANCER, "影舞者", "攻速随着连续攻击不断叠加（最多 +40%）", 0xFF4338CA, RelicRarity.RARE, "💃"),
        RoguelikeRelic(RelicId.ABYSS_CHAIN, "深渊锁链", "攻击会向附近的额外 2 个敌人弹射暗影锁链", 0xFF581C87, RelicRarity.EPIC, "⛓️"),
        RoguelikeRelic(RelicId.PHOENIX_FEATHER, "凤凰羽翼", "萝卜核心血量归零时原地满血复活一次（每局 1 次）", 0xFFEF4444, RelicRarity.EPIC, "🪶"),
        RoguelikeRelic(RelicId.STORM_CALLER, "风暴召唤师", "雷电风暴技能冷却时间缩短 40%", 0xFF0284C7, RelicRarity.RARE, "🌩️"),
        RoguelikeRelic(RelicId.CRYSTAL_SHARD, "水晶碎片", "每局初始星尘 +150", 0xFF38BDF8, RelicRarity.COMMON, "💎"),
        RoguelikeRelic(RelicId.BERSERK_RAGE, "狂暴之怒", "敌怪每突破 5 只，全塔狂暴 5 秒（攻速 +50%）", 0xFF991B1B, RelicRarity.RARE, "💢"),
        RoguelikeRelic(RelicId.ELITE_SLAYER, "精英克星", "对精英怪物伤害 +45%", 0xFFB91C1C, RelicRarity.RARE, "⚔️"),
        RoguelikeRelic(RelicId.SACRED_HALO, "圣光庇护", "萝卜受到的单次伤害不超过最大生命的 25%", 0xFFFACC15, RelicRarity.COMMON, "😇"),
        RoguelikeRelic(RelicId.VOID_WALKER, "虚空行者", "怪物移速越慢，受到的伤害越高（最多 +35%）", 0xFF6D28D9, RelicRarity.RARE, "🌌"),
        RoguelikeRelic(RelicId.METEOR_CORE, "陨石核心", "炮塔范围爆炸伤害 +50%", 0xFFC2410C, RelicRarity.EPIC, "☄️"),
        RoguelikeRelic(RelicId.FROST_BITE, "寒冰之咬", "减速效果增强 20%，冰冻时间延长 0.5 秒", 0xFF0284C7, RelicRarity.COMMON, "🥶"),
        RoguelikeRelic(RelicId.BLOOD_HARVEST, "血色收割", "击杀敌人有 15% 几率掉落一个回血萝卜", 0xFF991B1B, RelicRarity.RARE, "🔪"),
        RoguelikeRelic(RelicId.AURA_MASTER, "光环大师", "所有光环塔影响范围 +50%，加成效果 +30%", 0xFFD97706, RelicRarity.EPIC, "👑"),
        RoguelikeRelic(RelicId.INFINITE_GROWTH, "无限成长", "每过 1 波，全塔基础攻击永久 +1%（越战越强）", 0xFF15803D, RelicRarity.EPIC, "🌱"),
        RoguelikeRelic(RelicId.EMBER_BATTERY, "余烬电池", "每波首次击杀精英时爆发余烬：全塔伤害+8%，持续本波。", 0xFFFF7043, RelicRarity.EPIC, "🔥"),
        RoguelikeRelic(RelicId.FROZEN_FRACTURE, "冻土裂隙", "对冰冻目标伤害+28%，冰冻目标被击杀时溅射伤害+20%。", 0xFF7DD3FC, RelicRarity.RARE, "❄️"),
        RoguelikeRelic(RelicId.STATIC_HIVE, "静电蜂巢", "感电目标受到的连锁伤害+30%，闪电塔射程+10%。", 0xFF38BDF8, RelicRarity.RARE, "⚡"),
        RoguelikeRelic(RelicId.PLAGUE_CROWN, "疫病王冠", "中毒目标受到伤害+18%，毒素持续时间+25%。", 0xFF84CC16, RelicRarity.RARE, "☣️"),
        RoguelikeRelic(RelicId.BOUNTY_COMPASS, "悬赏罗盘", "被标记敌人额外掉落金币，所有塔金币收益+12%。", 0xFFFBBF24, RelicRarity.COMMON, "🧭"),
        RoguelikeRelic(RelicId.LAST_STAND, "背水战旗", "萝卜生命低于40%时，全塔攻速+22%、暴击率+8%。", 0xFFEF4444, RelicRarity.EPIC, "🚩"),
        RoguelikeRelic(RelicId.GLASS_TEMPEST, "琉璃风暴", "全塔暴击伤害+35%，但攻击范围-5%。", 0xFF8B5CF6, RelicRarity.EPIC, "🌪️"),
        RoguelikeRelic(RelicId.RICOCHET_GAMBIT, "弹射赌局", "弹射与穿透攻击伤害+18%，射程+12%。", 0xFF0EA5E9, RelicRarity.RARE, "🎯"),
        RoguelikeRelic(RelicId.OVERKILL_ENGINE, "过载引擎", "溢出伤害转化为下一击增幅，攻击力+14%。", 0xFFFF8C24, RelicRarity.EPIC, "⚙️"),
        RoguelikeRelic(RelicId.GOLDEN_ARMORY, "黄金军械库", "每持有100金币，全塔暴击伤害+4%，最多+32%。", 0xFFFACC15, RelicRarity.EPIC, "🏅"),
        RoguelikeRelic(RelicId.WAVE_EATER, "波潮吞噬者", "每波首次击杀首领后，全塔攻速+20%，持续8秒。", 0xFF6366F1, RelicRarity.EPIC, "🌊"),
        RoguelikeRelic(RelicId.ROOTED_FORTRESS, "盘根壁垒", "控制效果延长+25%，减速目标受到伤害+10%。", 0xFF65A30D, RelicRarity.RARE, "🌳"),
        RoguelikeRelic(RelicId.STARFORGED_BARREL, "星铸炮膛", "全塔伤害+12%，射程+8%，暴击率+4%。", 0xFFA855F7, RelicRarity.EPIC, "🌟"),
        RoguelikeRelic(RelicId.HUNTER_MOON, "猎月之契", "对生命值高于80%的敌人伤害+24%，暴击率+6%。", 0xFF312E81, RelicRarity.RARE, "🌙"),
        RoguelikeRelic(RelicId.MIRROR_VOLLEY, "镜像齐射", "全塔攻速+12%，每第七次攻击追加镜像弹。", 0xFFEC4899, RelicRarity.EPIC, "🪞"),
        RoguelikeRelic(RelicId.VOID_TAX, "虚空税契", "怪物护甲穿透+14%，金币收益+8%。", 0xFF581C87, RelicRarity.RARE, "🕳️"),
        RoguelikeRelic(RelicId.CINDER_HEART, "炽焰之心", "燃烧伤害+30%，火焰范围+15%。", 0xFFEA580C, RelicRarity.RARE, "❤️‍🔥"),
        RoguelikeRelic(RelicId.CRITICAL_MASS, "临界质量", "暴击率+10%，暴击伤害+20%。", 0xFFDC2626, RelicRarity.EPIC, "💥"),
        RoguelikeRelic(RelicId.CHAIN_REACTION, "连锁反应堆", "连锁攻击伤害+22%，弹射范围+12%。", 0xFF06B6D4, RelicRarity.RARE, "🔗"),
        RoguelikeRelic(RelicId.AURA_RELAY, "光环中继站", "光环效果+25%，光环范围+15%。", 0xFFFF9F1C, RelicRarity.EPIC, "📡"),
        RoguelikeRelic(RelicId.DEBT_TO_POWER, "借债成神", "攻击力+35%，每波开始损失少量萝卜生命。", 0xFF991B1B, RelicRarity.CURSED, "📜"),
        RoguelikeRelic(RelicId.BLOOD_MOON, "血月盛宴", "击杀回复萝卜生命，暴击伤害+25%。", 0xFFB91C1C, RelicRarity.EPIC, "🌕"),
        RoguelikeRelic(RelicId.TIME_THIEF, "窃时者", "全塔攻速+10%，控制持续时间+18%。", 0xFF2563EB, RelicRarity.RARE, "⌛"),
        RoguelikeRelic(RelicId.BOSS_TROPHY, "首领战利品", "对首领伤害+30%，击杀首领额外获得金币。", 0xFFDC2626, RelicRarity.EPIC, "🏆"),
        RoguelikeRelic(RelicId.SWARM_FURNACE, "虫潮熔炉", "对普通与群体怪伤害+24%，溅射范围+12%。", 0xFF16A34A, RelicRarity.RARE, "🐜"),
        RoguelikeRelic(RelicId.SHIELD_EATER, "噬盾者", "对护盾伤害+70%，穿透+8%。", 0xFF38BDF8, RelicRarity.RARE, "🛡️"),
        RoguelikeRelic(RelicId.POISON_ORCHARD, "剧毒果园", "毒素覆盖范围+25%，毒伤+20%。", 0xFF558B2F, RelicRarity.RARE, "🍃"),
        RoguelikeRelic(RelicId.RADISH_RESONANCE, "萝卜共鸣", "萝卜生命越高，全塔伤害越高，最高+18%。", 0xFF10B981, RelicRarity.EPIC, "🥕"),
        RoguelikeRelic(RelicId.RELIC_MAGNET, "遗物磁石", "三选一刷新次数+1，金币收益+10%。", 0xFF8B5CF6, RelicRarity.EPIC, "🧲"),
    ).map(::applyCombatProfile)
    }

    private val combatProfiles = mapOf(
        RelicId.VOID_BATTERY to floatArrayOf(0.06f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.BLOOD_PACT to floatArrayOf(0.12f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.FROST_ORBIT to floatArrayOf(0.08f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.20f),
        RelicId.THUNDER_PRISM to floatArrayOf(0.18f, 0f, 0.08f, 0f, 0f, 0.04f, 0f, 0f, 0f, 0f),
        RelicId.GOLDEN_TOUCH to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0.18f, 0f, 0f, 0f),
        RelicId.BERSERK_CORE to floatArrayOf(0.18f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.PHANTOM_BLADE to floatArrayOf(0f, 0f, 0f, 0.06f, 0.24f, 0f, 0f, 0f, 0f, 0f),
        RelicId.METEOR_SHOWER to floatArrayOf(0.14f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.12f, 0f),
        RelicId.VENOM_BLADE to floatArrayOf(0.10f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.12f),
        RelicId.SOLAR_CROWN to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.22f, 0f, 0f),
        RelicId.ASTRAL_FOCUS to floatArrayOf(0.08f, 0f, 0f, 0.06f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.IRON_DEFENDER to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0.06f, 0f, 0f, 0f, 0f),
        RelicId.VAMPIRIC_DRAIN to floatArrayOf(0.10f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.OVERCLOCK_CHIP to floatArrayOf(0f, 0.18f, -0.05f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.LUCKY_COIN to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0.16f, 0f, 0f, 0f),
        RelicId.SHADOW_STEP to floatArrayOf(0.08f, 0f, 0.10f, 0f, 0f, 0f, 0f, 0f, 0f, 0.08f),
        RelicId.GIGA_DRILL to floatArrayOf(0.12f, 0f, 0f, 0f, 0f, 0.14f, 0f, 0f, 0f, 0f),
        RelicId.CRYSTAL_HEART to floatArrayOf(0.08f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.TEMPEST_GALE to floatArrayOf(0f, 0f, 0.16f, 0f, 0f, 0f, 0f, 0f, 0.10f, 0f),
        RelicId.DIVINE_GRACE to floatArrayOf(0.10f, 0.05f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.CURSED_GREED to floatArrayOf(0.10f, 0f, 0f, 0f, 0f, 0f, 0.30f, 0f, 0f, 0f),
        RelicId.ABYSSAL_GAZE to floatArrayOf(0.08f, 0f, 0f, 0f, 0f, 0.12f, 0f, 0f, 0f, 0f),
        RelicId.BLAZE_WALK to floatArrayOf(0.12f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.12f, 0.08f),
        RelicId.CHRONO_WEAVER to floatArrayOf(0f, 0.10f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.08f),
        RelicId.TOXIC_CLOUD to floatArrayOf(0.16f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.18f, 0.18f),
        RelicId.THUNDER_LORD to floatArrayOf(0.08f, 0f, 0f, 0.06f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.NIGHTMARE_PACT to floatArrayOf(0.50f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.FROST_HEART to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.12f),
        RelicId.CELESTIAL_BLESSING to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0.08f, 0f, 0f, 0f),
        RelicId.WEALTH_IS_POWER to floatArrayOf(0.15f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.ARCANE_SHIELD to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0.05f, 0f, 0f, 0f, 0f),
        RelicId.TITAN_STRENGTH to floatArrayOf(0.20f, 0f, 0f, 0f, 0f, 0.04f, 0f, 0f, 0f, 0f),
        RelicId.SWARM_KILLER to floatArrayOf(0.14f, 0.06f, 0f, 0f, 0f, 0f, 0f, 0f, 0.10f, 0f),
        RelicId.BOSS_HUNTER to floatArrayOf(0.18f, 0f, 0f, 0.04f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.MYSTIC_ECHO to floatArrayOf(0f, 0f, 0f, 0.08f, 0.08f, 0f, 0f, 0f, 0f, 0f),
        RelicId.GOLDEN_SPARK to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0.12f, 0f, 0f, 0f),
        RelicId.SHADOW_DANCER to floatArrayOf(0f, 0.16f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.ABYSS_CHAIN to floatArrayOf(0.12f, 0f, 0.08f, 0f, 0f, 0f, 0f, 0f, 0.08f, 0f),
        RelicId.PHOENIX_FEATHER to floatArrayOf(0.10f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.STORM_CALLER to floatArrayOf(0f, 0.12f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.CRYSTAL_SHARD to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0.08f, 0f, 0f, 0f),
        RelicId.BERSERK_RAGE to floatArrayOf(0f, 0.18f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.ELITE_SLAYER to floatArrayOf(0.15f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.SACRED_HALO to floatArrayOf(0f, 0f, 0.08f, 0f, 0f, 0f, 0f, 0.08f, 0f, 0f),
        RelicId.VOID_WALKER to floatArrayOf(0.08f, 0f, 0f, 0f, 0f, 0.10f, 0f, 0f, 0f, 0.08f),
        RelicId.METEOR_CORE to floatArrayOf(0.12f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.25f, 0f),
        RelicId.FROST_BITE to floatArrayOf(0.06f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.24f),
        RelicId.BLOOD_HARVEST to floatArrayOf(0.08f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.AURA_MASTER to floatArrayOf(0f, 0f, 0.08f, 0f, 0f, 0f, 0f, 0.22f, 0f, 0f),
        RelicId.INFINITE_GROWTH to floatArrayOf(0.12f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.EMBER_BATTERY to floatArrayOf(0.08f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.08f, 0f),
        RelicId.FROZEN_FRACTURE to floatArrayOf(0.34f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.26f, 0f),
        RelicId.STATIC_HIVE to floatArrayOf(0.30f, 0f, 0.10f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.PLAGUE_CROWN to floatArrayOf(0.18f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.25f),
        RelicId.BOUNTY_COMPASS to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0.12f, 0f, 0f, 0f),
        RelicId.LAST_STAND to floatArrayOf(0f, 0.22f, 0f, 0.08f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.GLASS_TEMPEST to floatArrayOf(0f, 0f, 0f, 0f, 0.35f, 0f, 0f, 0f, 0f, 0f),
        RelicId.RICOCHET_GAMBIT to floatArrayOf(0.18f, 0f, 0.12f, 0f, 0f, 0.10f, 0f, 0f, 0f, 0f),
        RelicId.OVERKILL_ENGINE to floatArrayOf(0.14f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.GOLDEN_ARMORY to floatArrayOf(0f, 0f, 0f, 0f, 0.32f, 0f, 0f, 0f, 0f, 0f),
        RelicId.WAVE_EATER to floatArrayOf(0f, 0.20f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.ROOTED_FORTRESS to floatArrayOf(0.10f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.25f),
        RelicId.STARFORGED_BARREL to floatArrayOf(0.12f, 0f, 0.08f, 0.04f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.HUNTER_MOON to floatArrayOf(0.24f, 0f, 0f, 0.06f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.MIRROR_VOLLEY to floatArrayOf(0f, 0.12f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.VOID_TAX to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0.14f, 0.08f, 0f, 0f, 0f),
        RelicId.CINDER_HEART to floatArrayOf(0.10f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.15f, 0.20f),
        RelicId.CRITICAL_MASS to floatArrayOf(0f, 0f, 0f, 0.10f, 0.20f, 0f, 0f, 0f, 0f, 0f),
        RelicId.CHAIN_REACTION to floatArrayOf(0.22f, 0f, 0.12f, 0f, 0f, 0f, 0f, 0f, 0.10f, 0f),
        RelicId.AURA_RELAY to floatArrayOf(0f, 0f, 0.15f, 0f, 0f, 0f, 0f, 0.25f, 0f, 0f),
        RelicId.DEBT_TO_POWER to floatArrayOf(0.35f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.BLOOD_MOON to floatArrayOf(0f, 0f, 0f, 0f, 0.25f, 0f, 0f, 0f, 0f, 0f),
        RelicId.TIME_THIEF to floatArrayOf(0f, 0.10f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.18f),
        RelicId.BOSS_TROPHY to floatArrayOf(0.30f, 0f, 0f, 0f, 0f, 0f, 0.12f, 0f, 0f, 0f),
        RelicId.SWARM_FURNACE to floatArrayOf(0.24f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.12f, 0f),
        RelicId.SHIELD_EATER to floatArrayOf(0.12f, 0f, 0f, 0f, 0f, 0.08f, 0f, 0f, 0f, 0f),
        RelicId.POISON_ORCHARD to floatArrayOf(0.20f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.25f, 0.18f),
        RelicId.RADISH_RESONANCE to floatArrayOf(0.18f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        RelicId.RELIC_MAGNET to floatArrayOf(0f, 0f, 0f, 0f, 0f, 0f, 0.10f, 0f, 0f, 0f)
    )

    private fun applyCombatProfile(relic: RoguelikeRelic): RoguelikeRelic {
        val p = combatProfiles[relic.id] ?: return relic
        val parts = mutableListOf<String>()
        if (p[0] != 0f) parts.add("伤害 " + (p[0] * 100).toInt() + "%")
        if (p[1] != 0f) parts.add("攻速 " + (p[1] * 100).toInt() + "%")
        if (p[2] != 0f) parts.add("射程 " + (p[2] * 100).toInt() + "%")
        if (p[3] != 0f) parts.add("暴击率 " + (p[3] * 100).toInt() + "%")
        if (p[4] != 0f) parts.add("暴击伤害 " + (p[4] * 100).toInt() + "%")
        if (p[5] != 0f) parts.add("穿透 " + (p[5] * 100).toInt() + "%")
        if (p[6] != 0f) parts.add("金币 " + (p[6] * 100).toInt() + "%")
        if (p[7] != 0f) parts.add("光环 " + (p[7] * 100).toInt() + "%")
        if (p[8] != 0f) parts.add("范围 " + (p[8] * 100).toInt() + "%")
        if (p[9] != 0f) parts.add("控制 " + (p[9] * 100).toInt() + "%")
        val legacyDormant = relic.id !in setOf(RelicId.SHATTER_ICE_NOVA, RelicId.CONDUCTIVE_CHAIN, RelicId.PLAGUE_SPREAD, RelicId.LONE_WOLF, RelicId.ELITE_SQUAD, RelicId.EXECUTIONER, RelicId.SHIELD_BREAKER, RelicId.KNOCKBACK_GALE, RelicId.ECHO_CAST, RelicId.ARCANE_OVERLOAD, RelicId.CHEAP_UPGRADE, RelicId.WAVE_INTEREST, RelicId.BOSS_SLAYER, RelicId.SPLASH_AMP, RelicId.AURA_OVERDRIVE, RelicId.FAST_LEVELING, RelicId.RADISH_AEGIS, RelicId.CHRONO_RIFT, RelicId.FROST_ORBIT, RelicId.TOXIC_CLOUD, RelicId.CURSED_GLASS_CANNON, RelicId.CURSED_BLOOD_BOUNTY, RelicId.CURSED_IRON_TRIAL)
        val nextDesc = when {
            relic.id == RelicId.DEBT_TO_POWER -> "禁忌：全塔伤害 +35%，萝卜生命上限 -20%。"
            legacyDormant -> "重制效果（永久属性）：" + parts.joinToString("、")
            else -> relic.desc
        }
        return relic.copy(
            desc = nextDesc,
            rarity = if (legacyDormant && relic.isCursed && relic.id != RelicId.DEBT_TO_POWER) RelicRarity.EPIC else relic.rarity,
            atkPct = p[0], ratePct = p[1], rangePct = p[2],
            critRatePct = p[3], critDamagePct = p[4], piercePct = p[5],
            goldPct = p[6], auraPct = p[7], splashPct = p[8], controlPct = p[9]
        )
    }

    fun pickThree(wave: Int = 1, existingRelics: List<RoguelikeRelic> = emptyList()): List<RoguelikeRelic> {
        val eligible = ALL.filter { candidate ->
            val currentStacks = totalStacks(existingRelics, candidate.id)
            when {
                candidate.isCursed && currentStacks >= 1 -> false
                currentStacks >= 3 -> false
                candidate.isCursed && wave < 3 -> false
                else -> true
            }
        }
        if (eligible.size <= 3) return eligible.shuffled()

        val chosen = mutableListOf<RoguelikeRelic>()
        var cursedPicked = false

        // On Wave 1 starter draft, guarantee at least 1 build-defining RARE/EPIC relic so the run starts exciting!
        if (wave <= 1) {
            val highTier = eligible.filter { it.rarity == RelicRarity.EPIC || it.rarity == RelicRarity.RARE }
            highTier.randomOrNull()?.let { chosen += it }
        }

        var safety = 0
        while (chosen.size < 3 && safety < 40) {
            safety++
            val roll = Random.nextFloat()
            val targetRarity = when {
                wave >= 4 && !cursedPicked && roll < 0.14f -> RelicRarity.CURSED
                roll < 0.34f -> RelicRarity.EPIC
                roll < 0.68f -> RelicRarity.RARE
                else -> RelicRarity.COMMON
            }
            val pool = eligible.filter { it !in chosen && it.rarity == targetRarity && (!it.isCursed || !cursedPicked) }
            val pick = pool.randomOrNull() ?: eligible.filter { it !in chosen && (!it.isCursed || !cursedPicked) }.randomOrNull()
            if (pick != null) {
                chosen += pick
                if (pick.isCursed) cursedPicked = true
            }
        }
        return chosen
    }

    fun totalStacks(relics: List<RoguelikeRelic>, id: RelicId): Int =
        relics.firstOrNull { it.id == id }?.stacks ?: 0
}
