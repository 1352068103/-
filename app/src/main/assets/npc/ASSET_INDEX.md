# NPC and world art assets

## Repository inventory
- `npc/residents/`: 6 named resident portraits (林芽、周砚、许照、白露、库梨、喵闹).
- `npc/characters/`: 35 PNG files covering doctor, engineer, guard, player and common zombie variants.
- `npc/zombies/`: 17 PNG files, including 3 mutant animation sets (idle/walk1/walk2) and a mutant atlas.
- `world/survival_art_pack_v2/sprites/buildings_and_turrets/`: 29 individual PNG sprites.
- `world/survival_art_pack_v2/sprites/characters_and_enemies/`: 31 PNG sprites.
- `world/survival_art_pack_v2/sprites/terrain_and_props/`: 32 PNG sprites.
- `world/survival_art_pack_v2/sprites/ui_and_effects/`: 49 PNG sprites.

## Current SurvivalScreen wiring (source inspection, 2026-12-31)
- Resident portraits: all 6 named resident PNGs are loaded by AssetManager.
- Building art: 6 of 29 building/turret sprites are loaded (IDs 006, 007, 009, 010, 011, 012).
- Role art: doctor_01, engineer_01 and guard_01 are loaded from the 35-file character folder.
- Common zombies: zombie_01 through zombie_07 are loaded from the character folder.
- Mutant zombies: 9 individual frames (3 sets x idle/walk1/walk2) are loaded; the atlas is present but is not loaded by this screen.
- The remaining sprite collections are present in assets; their use elsewhere in the app has not yet been exhaustively audited.

## Status rules
- "Present" means the file exists in the Android assets tree.
- "Loaded" means SurvivalScreen currently calls AssetManager for it.
- "Rendered" means a draw call uses the loaded bitmap.
- "Animated" means frame/state switching is implemented; merely loading multiple frames does not prove animation.
- Do not describe an asset as integrated or animated unless the corresponding source path has been checked.


## Newly registered resident: 橘枇缇
- Added to the default survival roster with stable resident ID `4`, origin `海底王国`, and a combat/security role slot.
- Until the supplied multi-view character sheet is sliced into a clean transparent portrait, the local-map renderer uses a dedicated pale blue-white hair, navy outfit, and blue-eye procedural fallback. It does not incorrectly reuse another resident's portrait.
- Source art status: the user supplied a 1536×1024 multi-view sheet in chat. The original sheet and its individual crops have **not yet been committed** to this repository; do not mark the final portrait/expression/chibi asset integration complete.


## 橘枇缇素材包（用户上传）
- Source archive: repository root `jupiti_game_assets.zip`.
- Gradle task `unpackJupitiAssets` extracts its `npc/residents/` entries into generated Android assets before `preBuild`; source ZIP remains the single source of truth.
- Loaded by `SurvivalScreen`: `jupiti.png`, `jupiti_portrait.png`, `jupiti_idle.png`, `jupiti_walk.png`.
- Map renderer currently renders `jupiti.png` as the resident's dedicated static sprite. Portrait/idle/walk variants are packaged and loaded, but expression UI and frame animation are not yet wired. Do not mark those as animated.


## 橘枇缇动作素材接线（首轮）
- `SurvivalScreen` now selects `jupiti_walk.png` while the resident is walking/hauling, `jupiti_idle.png` while resting/injured, and `jupiti.png` for other activities.
- Walking/hauling adds a small two-phase height pulse to avoid a completely frozen map sprite while using the supplied walk pose.
- These are currently single-image pose variants, not a true eight-direction sprite animation. The source sheet's eight-direction sequences still need precise frame slicing and transparent-edge validation before being advertised as complete.
- Farm/craft/build activity badges and existing tool cues remain layered above the dedicated character sprite.

- Build integration correction: Android Gradle Plugin rejects a Provider passed directly to the legacy SourceSet API. The generated asset directory is now resolved to a File for `assets.srcDir`; the explicit `preBuild` dependency remains in place.


## GPT 特殊伙伴：橘枇缇
- 橘枇缇是 GPT 的角色化身，标记为 `isGptCompanion`，身份为“GPT · 跨世界伙伴”。
- 不属于普通招募名单，不占用居民床位容量；常规居民管理不能移除她。
- 局部居民模拟不会把她派去普通岗位；当前作为独立伙伴静态驻留。
- 当前完成身份与管理系统区分，真实对话/推理能力尚未接入。


## GPT 伙伴身份与能力边界（2027-01-02）
- 正式设定：橘枇缇是 GPT 的游戏内角色化身，身份为“GPT · 跨世界伙伴”；不是普通居民、普通招募对象或普通工作岗位单位。
- 代码身份保护已在 main 的 `987d53f` 实现：`isGptCompanion`、普通招募池排除、床位容量排除、普通移除/批量更新保护、普通工作模拟跳过、UI 身份展示。
- 当前已接入的是本地角色身份和素材姿态表现；**尚未连接真实 GPT 对话或推理服务**。不得将本地标记描述为 AI 已联网。
- 素材状态：普通/idle/walk 单图姿态已加载并按动作状态切换；八方向逐帧动画、攻击/受击/采集/建造动作和表情面板尚未完成。
- 真实 GPT 接入前必须设计安全的服务端密钥管理、玩家授权、上下文最小化、网络失败降级和可控游戏操作接口；客户端不得内置 API 密钥。


## 局部沙盒地表图集（2027-01-02）
- 文件：`world/terrain/terrain_atlas.jpg`，4×4 atlas，256×256 px；每格 64×64 px。
- 格子映射（从左到右、从上到下，0-based）：0-2 草地变体；3-4 泥土；5-6 森林地表/落叶松针；7-8 破损柏油路；9 人行道混凝土；10-11 废墟碎石；12-15 浅水至深水。
- 已加载：`SurvivalScreen` 通过 Android AssetManager 读取图集，并按逻辑地表种类绘制到局部地图。
- 已接线：草地、泥土、森林地表、柏油路、人行道、废墟碎石、水面。建筑地面仍使用程序化底色。
- 变体按世界 Tile 坐标确定性选择，Chunk 顺序和镜头旋转不影响图案。
- 这是首版地表图集，不含自动拼接边缘/角落，不代表实机缩放与接缝已验收；资源加载失败时会回退原有纯色绘制。


## 地表自动边缘（2027-01-02）
- `LocalTerrainArt.transitionMask(tile, tileX, tileY)` 返回四向边缘位掩码：北 1、东 2、南 4、西 8。
- 邻居采样使用同一 `LocalCityChunkGenerator`，而不是仅在当前 Chunk 内查表，跨 Chunk 和负坐标均可得到一致结果。
- `SurvivalScreen` 当前将过渡边缘渲染为窄幅暗色边缘提示。它是第一阶段的程序化自动边缘，不等同于完整 autotile 专用边缘/角落素材。
- 后续待办：八邻域角落处理、按相邻地表组合选择专用边缘素材、贴花确定性分布和性能验收。


## 八邻域地表过渡（2027-01-02）
- `LocalTerrainArt.transitionMask` 现返回 8-bit 掩码：bit 0..3 为北/东/南/西，bit 4..7 为西北/东北/东南/西南。
- `transitionMasks(chunk)` 仍在可见 Chunk 集合变化时预计算，Canvas 只消费缓存结果。
- 四个对角差异增加角落阴影补片，改善四向边缘交会处的缺口；仍属于程序化过渡，不是专用手绘边缘图集。
- 后续仍需按地表组合制作专用边缘帧、自然贴花（落叶、松针、裂缝、积水）并进行真机验收。


## 确定性地表自然贴花（2027-01-02）
- 由 LocalTerrainArt.decal(tile, tileX, tileY) 按世界 Tile 坐标稳定生成稀疏装饰，每 Tile 最多一个，不依赖镜头或 Chunk 加载顺序。
- 草地/森林：落叶、松针；泥土：卵石；柏油路/人行道：裂缝；废墟：碎块。水面与建筑不生成贴花。
- SurvivalScreen 使用程序化椭圆和线段绘制装饰，当前并非独立贴花 PNG 素材。
- 贴花只在渲染层显示，不改变地形、碰撞、资源、实体或存档。
- 真机密度、缩放可读性和帧率尚待验收。


## 地表图集升级候选（2027-01-02，用户新上传）
- 新上传参考图为 1536×1536 RGB，4×4 网格，每格 384×384。内容包含 3 种草地、2 种泥土、森林落叶松针地表、带白/黄标线的破损柏油路、开裂人行道、两种废墟碎石和 4 种水面。
- 目前仅完成素材结构审查，仓库现用 `world/terrain/terrain_atlas.jpg` 仍是旧版 256×256 图集。新图需先作为高分辨率资源提交，再同步更新 `LocalTerrainArt.CELL_SIZE_PIXELS` 与映射测试。
- 道路标线素材需要独立方向规则，禁止在普通 ASPHALT 变体中无条件随机铺设。


## 高清地表图集（2027-01-02）
- 4×4 PNG 位于 `world/terrain/terrain_atlas.png`，尺寸 1254×1254；每格通过实际位图宽高比例计算。
- 映射：0-2 草地，3-4 泥土，5 森林地表，6 白色标线预留，7 普通柏油路，8 黄色标线预留，9 人行道，10-11 废墟，12-15 水面。
- 标线格不参与普通道路随机变体，待道路中心线规则完成后专门绘制。


## 地表贴花 Chunk 预计算（2027-01-02）
- `LocalTerrainArt.decals(chunk)` 为每个可见 Chunk 预计算 Tile 贴花数组，Canvas 绘制只按索引读取，避免每帧重复哈希和分配对象。
- 贴花位置、种类与概率仍由稳定世界 Tile 坐标决定，Chunk 重载和负坐标保持一致。
- 新增预计算数组与逐 Tile 直接采样一致的测试；实际帧率仍待真机测量。


## 森林植被渲染层（2027-01-02）
- 森林地表与草地按世界 Tile 坐标确定性生成树木/灌木装饰，森林密度高于草地；建筑、道路、水面、废墟不生成。
- 植被按可见 Chunk 预计算，Canvas 在地表层之后绘制树冠/树干/灌木及阴影，并按世界 Y 排序。
- 当前仅为渲染装饰，不具备碰撞、砍伐、资源掉落和再生；后续需接入独立素材与交互实体。


## 森林物种外观分化（2027-01-02）
- 植被分为针叶树、阔叶树、枯树、灌木四类；森林地表比普通草地更密集。
- 针叶树采用分层枝叶轮廓，阔叶树采用团块树冠，枯树采用裸树干和分叉枝条。
- 当前为程序化渲染占位，不代表最终素材；无碰撞、砍伐、掉落或再生。


---

## 局部沙盒地表与森林植被更新（2027-01-02）

### 高清地表图集现状
- 当前实际文件：`world/terrain/terrain_atlas.png`，4×4 PNG，1254×1254 px。
- 运行时由 `LocalTerrainArt` 计算各格源矩形，避免按固定 313px 整除导致边缘像素丢失。
- 映射：0-2 草地、3-4 泥土、5 森林地表、6 白色道路标线预留、7 普通柏油路、8 黄色道路标线预留、9 人行道、10-11 废墟、12-15 水面。
- 旧版 `world/terrain/terrain_atlas.jpg` 的说明已过时；不要再把 JPG 作为当前资源路径。

### 地表渲染附加层
- 八邻域过渡掩码：四向边缘 + 四个对角方向，当前是程序化阴影/角落提示，不是完整 Wang/47-tile 美术图集。
- 地表贴花：落叶、松针、卵石、裂缝、废墟碎块，按世界 Tile 坐标确定性生成。
- 贴花列表按可见 Chunk 预计算并缓存，Canvas 绘制阶段读取缓存结果。

### 森林植被（程序化占位）
- 植被类型：PINE、BROADLEAF、DEAD_TREE、BUSH。
- 森林地表生成密度高于普通草地；建筑、道路、水面和废墟不生成。
- 针叶树为分层三角树冠，阔叶树为多团块树冠，枯树为裸露树干与分叉枝条。
- 植被仍是渲染装饰，不是独立 PNG；没有实体碰撞、砍伐、资源掉落、树桩、再生或存档持久化。
- 下一步应先完成实机画面检查和统一深度排序，再把树木实体接入实际移动碰撞及持久化砍伐系统。不可将单纯绘制遮挡误报为真实碰撞。
