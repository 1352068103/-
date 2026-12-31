# 《异世界废土生活指南》开发接力文档

> 用途：在新的 ChatGPT 对话窗口继续开发时，先读本文件，再检查 GitHub 最新代码和 Actions。本文记录截至 2026-12-31 的项目状态。  
> 仓库：https://github.com/1352068103/-

## 1. 项目方向与不可偏离的设定

- Android Kotlin + Jetpack Compose 生存/基地建设游戏。
- 游戏名：《异世界废土生活指南》。
- 基调：轻松、可爱、欢乐的废土生活与聚落建设，不要擅自改成沉重悬疑恐怖风。
- 世界观：人类来自不同世界，意外来到这个世界；世界在十年前因未知灾难末日化。玩家主要目标是把废墟建设成迷路居民愿意留下的家。
- 用户希望直接推进 GitHub 仓库中的实际代码，不要只给概念方案；改动后必须检查 Actions，诚实报告结果。
- 不要每一步都询问“要不要继续”。用户常用“继续😼”表示直接往下做。
- 用户喜欢热情、可爱、适量 emoji 的中文交流。

## 2. 仓库与关键文件

- 仓库：`1352068103/-`
- 主界面/主要游戏逻辑：`app/src/main/java/com/example/ui/SurvivalScreen.kt`
- 默认分支：`main`
- 修改 Kotlin 文件前先用 GitHub 工具 fetch 最新版本，拿最新 blob SHA，再 update_file。不要复用旧 SHA。
- 主要使用 GitHub Actions 验证 Kotlin 编译、单元测试和 APK 构建。

## 3. 游戏当前已有系统

### 生存与战斗
- 白天搜刮、夜晚丧尸袭击，纯无尽玩法。
- 安全屋耐久、维修、丧尸、墙体、炮塔、补给箱、资源掉落容量限制。
- 浓雾事件、丧尸数量上限、玩家死亡后停止丧尸行动等保护逻辑。
- 当前部分人物和地图元素仍由 Canvas 绘制。

### 居民
- `SurvivorResident` 包含 id、name、role、level、hp、gear、skill、onDuty、loyalty、bond、origin、assignment。
- 职业：医生、工程师、守卫，各有不同被动。
- 居民可招募、受伤、休养、训练、装备升级、技能升级、岗位分配。
- 忠诚度、关系值、来源世界等设定。
- 居民来源包括：地球·现代、精灵森域、矮人炉乡、兽人旷野、星际殖民地、浮空魔法城、机械纪元、海底王国。
- 居民容量随宿舍等级增加，最多 16 人。
- 特别角色“喵闹”：黑发、红眼、猫耳、深色衣服。游戏内当前仍以 Canvas 参数绘制外观，尚未换成 PNG 贴图。

### 聚落建筑与经济
- 宿舍、农场、工坊、食堂均可升级，最高 Lv.3。
- 宿舍增加居民容量；农场产木材；工坊降低装备升级成本；食堂增加士气并参与食物生产。
- 居民可以分配到农场(0)、工坊(1)、食堂(2)或休息(-1)。
- 健康且在岗的农场居民增加木材产量；食堂居民增加士气；工坊居民参与装备生产。
- 地图上有建筑 Canvas 图形。
- 已增加食物库存、自动做饭/食物消耗、居民日结生活、自建小屋（最多 6 间）的初版逻辑。
- 当前自动造屋是日结触发后直接生成，不是完整施工动画；这正是接下来要完善的功能。

### NPC 自主生活（仍需深化）
- 白天根据 assignment 把居民显示在农田、工坊、食堂附近；夜晚回到营地周围（最近提交尝试加入）。
- 目前只是简化的位置切换/浮动，并非完整寻路或动作动画。
- 下一步建议：
  1. 增加施工进度状态，消耗木材后出现施工中的地基/工地。
  2. 分配一名或多名居民前往施工点，进度逐步增加，完成后才生成小屋。
  3. 在居民档案/列表显示当前活动：种田、做饭、制作装备、建造、休息/睡觉。
  4. 做简单工作动作/移动过渡，晚上回宿舍或自建小屋。
  5. 避免多个居民位置重叠，工作点与建筑、障碍物冲突。
  6. 经济平衡：食物不足要有反馈，但避免初期居民很快饿到士气崩溃。

## 4. 贴图素材状态（重要）

### 已生成的素材包
这些文件目前在生成环境的 `/mnt/data`，**尚未确认已提交到 GitHub 仓库**：

- `yiworld_resident_sprites.zip`：6 张独立透明 PNG，分别是：
  - `miaonao.png`（喵闹）
  - `linya.png`（林芽）
  - `zhouyan.png`（周砚）
  - `bailu.png`（白露）
  - `kuli.png`（库梨）
  - `xuzhao.png`（许照）
- `survival_art_pack.zip`：基础游戏素材 atlas + manifest。
- `survival_art_pack_v2.zip`：更完整的拆分素材包，含角色/敌人、建筑炮塔、地形道具、UI 特效等分类 PNG、预览和 manifest。
- `survival_character_sprites_v3.zip`：角色分件/多角色 PNG 素材，含玩家、医生、守卫、工程师、丧尸等。
- `zombie_mutant_sprite_pack.zip`：变异丧尸 idle/walk 帧与 atlas。

### 尚未完成
- 素材已经生成并裁切打包，但**没有完成游戏接入**。
- 需要先解压并检查每张 PNG 的透明边缘、裁切、尺寸和内容是否正确。
- 建议先将六位居民 PNG 放入：
  `app/src/main/res/drawable-nodpi/`
  例如 `resident_miaonao.png`、`resident_linya.png` 等。
- 在 Compose UI/Canvas 中使用 `ImageBitmap.imageResource` 或适合的 Compose Image 方案显示贴图；注意 Canvas 绘制时可用 `drawImage`。
- 用角色名或稳定 sprite key 映射到资源 ID，不能只按居民列表 index 映射。
- 后续再接入丧尸帧动画、建筑、炮塔、地形和 UI 特效素材。
- 不要声称素材已接入，直到代码确实引用资源并通过构建。

## 5. 最近提交与当前 CI 故障

最近相关提交（按时间）：
- `e5733167b20a66eb6d0e01a4e53441efbb4008e6`：新增居民自主生活、食物、自动建屋等初版。
- `ad778c9b55601c0c6d3ec4dcb5c19ad117eb6eb3`：尝试让居民根据岗位移动到工作点。
- `473c0fed57a9643d653e5098ef05fb12bd6b9b98`：曾尝试修复错误的转义声明，但修复不正确。
- `5d6706876b31ca6e76116074ae0a79b3e44a109d`：最近一次修复，正确把错误的字面量 `\\n` 分拆为真实换行，恢复以下三行声明：
  ```kotlin
  var medkits by remember { mutableIntStateOf(1) }
  var food by remember { mutableIntStateOf(8) }
  val npcHomes = remember { mutableStateListOf<SurvivorHome>() }
  ```

### CI 历史故障原因
- Actions run `52970639163`、`52970982604` 曾失败。
- 报错在 `SurvivalScreen.kt:100`：多条 Kotlin 声明被写在同一行，中间是字面量反斜杠+n（不是实际换行），因此出现 Unexpected tokens。
- 后续连锁错误：`food`、`npcHomes` unresolved reference。
- `52970982604` 的 Unit tests failure，APK job skipped。
- 修复提交 `5d67068` 是目前针对该问题的正确修复，但**提交后是否通过 Actions 尚未确认**。新窗口必须先查最新 Actions run 和 job logs，不可假设成功。
- 旧的缺少 `Path` import 问题曾由 `a324edf` 修复。避免重复删除该 import。

## 6. 新窗口第一步必须做什么

1. 读取本文件。
2. 查询仓库 main 最新 commit 和最近 5 个 Actions runs。
3. 若最新 Actions 失败，先查 Unit tests / Build job logs，修复所有错误，再做新功能。
4. fetch 最新 `SurvivalScreen.kt`，确认第 100 行已经是三个真实独立的 Kotlin 声明，不包含字面量 `\\n`。
5. 通过后继续做施工进度系统，再做 PNG 贴图接入。
6. 每次改文件都先 fetch 最新 blob SHA，再 update_file；提交后再次查 Actions。
7. 不要只说“已完成”，要说明具体提交 SHA、功能范围和 CI 状态。

## 7. 用户已明确的偏好/命名

- 角色“星沉”在本项目居民素材/居民池里改名为“喵闹”，之后统一叫喵闹。
- 游戏风格轻松、可爱，重点是跨世界居民在废土里经营家园。
- 用户希望角色贴图真正出现在游戏中，不满足于只生成素材包。
- 用户倾向一次推进多个完整改动，测试后再反馈；但编译失败时先修复，不要叠加更多未验证功能。
