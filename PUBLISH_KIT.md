# SlotChemistry v1.0.0 — Modrinth & CurseForge 上架素材包

> 本文件供本机浏览器上架 **Modrinth** 与 **CurseForge** 时直接复制粘贴，所有版本号、依赖、SHA-256 与合规声明均与已封板的三版 JAR 完全核对一致。

---

## 1. 平台基础信息（直接复制粘贴）

- **Project Name / 标题**：`SlotChemistry`
- **Slug / URL 标识**：`slot-chemistry`
- **Modrinth Summary（严格 ≤ 120 字符，当前 100 字符）**：
  `Turn adjacent inventory slots into a pocket laboratory with 6 utility reactions and 4 timed hazards.`
- **CurseForge Summary（一句话简介）**：
  `Turn adjacent inventory slots into a pocket laboratory with 6 utility reactions and 4 timed hazards.`
- **License / 开源协议**：`MIT`
- **Environment / 运行环境**：
  - Modrinth：Client `Optional`，Server `Required`（单人/服务端必需，客户端安装提供提示与中英本地化）
- **External Links / 外部链接**：
  - Source Code：`https://github.com/zhuanli0719/slot-chemistry`
  - Issue Tracker：`https://github.com/zhuanli0719/slot-chemistry/issues`
  - Wiki：`https://github.com/zhuanli0719/slot-chemistry/blob/main/docs/WIKI.md`
- **Categories / 分类勾选**：
  - **Modrinth**：`Game Mechanics`、`Utility`、`Adventure`、`Storage`（可选）
  - **CurseForge**：`Addons / Miscellaneous`（或 `Server Utility` / `Armor, Tools, and Weapons` 按可选列表选 `Utility & QoL` / `Adventure and RPG` / `Technology` 中的 `Utility & QoL` 与 `Server Utility`）
- **CurseForge 必选项**：勾选 **`Allow project distribution`**

---

## 2. 商店页正文（Modrinth & CurseForge 通用 Markdown，直接粘贴）

```markdown
# ⚗️ SlotChemistry — Turn Your Inventory Into a Pocket Laboratory

What happens when you stash a **Lava Bucket** right next to **Raw Iron**, or accidentally drop **TNT** next to a **Torch**?

**SlotChemistry** brings your 9×4 inventory grid to life with **6 utility reactions** and **4 timed hazards** — zero extra blocks, zero clutter, and 100% vanilla-first gameplay.

- **Orthogonal 9×4 Grid**: Place ingredients directly **up, down, left, or right** of each other (hotbar is the bottom row). Diagonals and row wrap-arounds do not count.
- **Fair 3-Second Hazard Warnings**: Every dangerous reaction displays a red **3 → 2 → 1 ActionBar countdown** with a hiss each second. Separate the items at any moment to cancel!
- **Safe & Vanilla-Respecting**: Tools, armor, enchanted items, and Wither Roses are protected. Hazard damage follows vanilla rules (invulnerability frames & Totems of Undying). Creative players keep utility reactions without triggering hazards.
- **Multiplayer & Bilingual**: Runs server-side (install on clients for golden ingredient tooltips and English / Simplified Chinese text).

---

## 🧪 Utility Reactions (6)

| Reaction | Adjacent Ingredients | Result |
| :--- | :--- | :--- |
| **`pocket_smelt`** | Lava Bucket + furnace-smeltable item | **3 s**: Smelts 1 item. Tools, armor, enchanted, and `MAX_DAMAGE` items are excluded. |
| **`wet_concrete`** | Water Bucket + Concrete Powder | **1 s**: Hardens up to 4 blocks of the same color. |
| **`pocket_farm`** | Water Bucket → Dirt → Wheat Seeds | **6 s**: Produces 1 Wheat (50% chance to keep the seed). Both neighbors must touch Dirt. |
| **`craft_firework`** | Gunpowder + Paper | **2 s**: Consumes 1 of each for 1 Flight-Duration-1 Firework Rocket. |
| **`bone_bloom`** | Bone Meal + Sapling or Small Flower | **3 s**: Spends 1 Bone Meal for 2 matching logs or 1 duplicate flower (no Wither Roses). |
| **`ice_chill`** | Blue Ice + Water Bucket | **5 s**: Condenses 1 Ice block whenever a free slot is available. |

---

## ⚠️ Timed Hazard Reactions (4)

*All hazards warn for 3 seconds in red on your ActionBar. Move either item apart to cancel.*

| Reaction | Adjacent Ingredients | Result |
| :--- | :--- | :--- |
| **`pocket_tnt`** | TNT + Flint and Steel, Torch, or Lava Bucket | **3 s**: Consumes 1 TNT, launches the player, and deals 4 base damage (**zero block damage**). |
| **`ender_warp`** | Ender Pearl + Blaze Powder | **3 s**: Spends 1 Ender Pearl to teleport 4–8 blocks if a safe landing spot exists. |
| **`melt_ice`** | Torch or Lava Bucket + Ice | **3 s**: Melts 1 Ice block. |
| **`static_shock`** | Redstone Dust + Copper Ingot or Lightning Rod | **3 s**: Deals 1 base magic damage and grants Speed II for 2 s (no materials consumed). |

Buckets are always reusable. Full mechanics and grid diagrams are available on the [Wiki](https://github.com/zhuanli0719/slot-chemistry/blob/main/docs/WIKI.md).

---

## ⚙️ Configuration (`config/slot_chemistry.json`)

Generated automatically on first launch. Edit and restart to apply:

```json
{
  "safeModeOnly": false,
  "scanIntervalTicks": 20,
  "enabledReactions": {
    "pocket_tnt": false
  }
}
```

- `safeModeOnly` (default `false`): Disable all four hazards while keeping all six utility reactions.
- `scanIntervalTicks` (default `20`): Positive integer controlling new-pair discovery interval (does not alter recipe durations).
- `enabledReactions`: Toggle any of the 10 reaction IDs independently.

---

## 📦 Supported Versions & Requirements

| Minecraft | Loader | Required Dependency | Java |
| :--- | :--- | :--- | :--- |
| **26.3** | Fabric Loader `>= 0.19.5` | **Fabric API** | 25 |
| **26.4.1** | Fabric Loader `>= 0.19.5` | **Fabric API** | 25 |
| **1.21.1** | NeoForge `21.1.x` | None | 21 |

---

## 📄 License & AI Disclosure

Released under the [MIT License](https://github.com/zhuanli0719/slot-chemistry/blob/main/LICENSE).  
AI assisted with writing code and documentation. All builds passed automated unit tests (29/29) and real Minecraft client integration checks (36 assertions). The 512×512 project icon is drawn entirely in Java code (`qa/Icon.java`) and all gallery images are real in-game screenshots — **no AI-generated images are used**.

---

### 简体中文简介（口袋炼金）

将 9×4 背包网格变成随身炼金台：上下左右相邻的物品会自动触发 **6 种实用反应**（口袋烧炼、混凝土硬化、口袋农场、制作烟花、骨粉催生、蓝冰凝结）与 **4 种带 3 秒红色倒计时的危险反应**（口袋爆炸、末影瞬移、冰块融化、静电冲击）。不破坏方块、不误烧装备、支持不死图腾与无敌帧、创造模式自动禁用危险反应，支持 `config/slot_chemistry.json` 独立开关与安全模式。图标纯代码绘制，展示图均为实机截图，不含 AI 生成图片。
```

---

## 3. 三版封板 JAR 上传参数与校验表

上传顺序建议：**先传 `1.21.1 NeoForge` → 再传 `26.3 Fabric` → 最后传 `26.4.1 Fabric`**（让最新版本排在列表顶部）。

| 序号 | 平台版本号 | 文件名 | 本机完整路径 | 游戏版本 | 加载器 | 必选前置依赖 | 文件大小 | SHA-256 |
|---|---|---|---|---|---|---|---|---|
| 1 | `1.0.0+1.21.1-neoforge` | `slot-chemistry-1.0.0+1.21.1-neoforge.jar` | `G:\mc_mods\slot-chemistry-1.21.1-neoforge\build\libs\slot-chemistry-1.0.0+1.21.1-neoforge.jar` | `1.21.1` | `NeoForge` | **无** | 32,778 B | `F24D32E3B77CB6ECFEFC0CCBF48E816BED5CC1C12ECF75DB12B063F30A4A8C5D` |
| 2 | `1.0.0+26.3` | `slot-chemistry-1.0.0+26.3.jar` | `G:\mc_mods\slot-chemistry\build\libs\slot-chemistry-1.0.0+26.3.jar` | `26.3` | `Fabric` | **Fabric API**（Required） | 33,441 B | `10323CEBD8CC184AA45C731971A32788EC61BB26EE8E83C61A8A08983D37AA34` |
| 3 | `1.0.0+26.4.1` | `slot-chemistry-1.0.0+26.4.1.jar` | `G:\mc_mods\slot-chemistry-26.4.1-fabric\build\libs\slot-chemistry-1.0.0+26.4.1.jar` | `26.4.1` | `Fabric` | **Fabric API**（Required） | 33,444 B | `402971099E84306EDB2552E40E25AC77AB10DD01CF760EDDBB19B7CA576ED143` |

### 各版本上传 Changelog（直接粘贴）

#### `1.0.0+26.3` (Release · Fabric · MC 26.3)
```markdown
### SlotChemistry v1.0.0+26.3 (Initial Release)
- 9×4 orthogonal inventory reaction engine with 6 utility reactions (`pocket_smelt`, `wet_concrete`, `pocket_farm`, `craft_firework`, `bone_bloom`, `ice_chill`) and 4 timed hazards (`pocket_tnt`, `ender_warp`, `melt_ice`, `static_shock`).
- 3-second red ActionBar countdown + hiss warnings for hazards; separate items to cancel.
- Protects tools, armor, enchanted items, and Wither Roses; respects vanilla invulnerability frames, Totems of Undying, and Creative mode.
- Configurable via `config/slot_chemistry.json` (`safeModeOnly`, `scanIntervalTicks`, `enabledReactions`).
- English & Simplified Chinese localization + golden ingredient tooltips.
- Requires Fabric Loader >= 0.19.5, Fabric API (26.3), and Java 25.
```

#### `1.0.0+26.4.1` (Release · Fabric · MC 26.4.1)
```markdown
### SlotChemistry v1.0.0+26.4.1 (Initial Release)
- Full feature parity for Minecraft 26.4.1 (Fabric): 6 utility reactions, 4 timed hazard reactions with 3-second ActionBar warnings, Creative/vanilla-damage safety, bilingual localization, and `config/slot_chemistry.json`.
- Requires Fabric Loader >= 0.19.5, Fabric API (26.4.1), and Java 25.
```

#### `1.0.0+1.21.1-neoforge` (Release · NeoForge · MC 1.21.1)
```markdown
### SlotChemistry v1.0.0+1.21.1-neoforge (Initial Release)
- Native NeoForge 1.21.1 port (`[21.1,21.2)`) with full feature parity: 6 utility reactions, 4 timed hazard reactions with 3-second ActionBar warnings, Creative/vanilla-damage safety, bilingual localization, and `config/slot_chemistry.json`.
- Standalone build (no required external library dependencies); requires NeoForge 21.1.x and Java 21.
```

---

## 4. 图标与 5 张实机画廊上传顺序与配文

- **项目图标（512×512 PNG，9,147 B，纯代码绘制）**：
  `G:\mc_mods\slot-chemistry\src\main\resources\assets\slot_chemistry\icon.png`
- **实机截图目录（均为 1280×720）**：
  `G:\mc_mods\slot-chemistry\screenshots\`

| 展示顺序 | 文件名 | 是否封面 | 英文标题（Gallery Title） | 英文说明（Description） |
|---|---|---|---|---|
| 1 | `03-utility-reaction.png` | **Featured / 封面** | Pocket Smelting & Utility Reactions | Place a Lava Bucket beside Raw Iron or Water next to Concrete Powder to trigger automatic pocket reactions with particle and audio feedback. |
| 2 | `01-inventory-grid.png` | 否 | 9×4 Orthogonal Inventory Grid | Items react only when touching orthogonally (up, down, left, right) across your main inventory and hotbar—never diagonally or across row edges. |
| 3 | `02-item-tooltip.png` | 否 | Golden Ingredient Tooltips | Client-side golden tooltips clearly mark every item that participates in a SlotChemistry reaction. |
| 4 | `04-hazard-warning.png` | 否 | 3-Second Hazard Countdown | Dangerous pairings like TNT + Torch warn you with a red 3-second ActionBar countdown and hiss—separate the items to cancel safely. |
| 5 | `05-static-shock.png` | 否 | Static Shock Speed Burst | Redstone Dust beside a Copper Ingot or Lightning Rod zaps you for 1 damage and grants Speed II for 2 seconds without consuming items. |

---

## 5. 双平台提审前最终自查清单

- [ ] **图标合规**：上传 `icon.png`（512×512，纯代码绘制，无任何 AI 图片）
- [ ] **画廊合规**：上传 5 张实机图并将 `03-utility-reaction.png` 设为 Featured / 封面
- [ ] **AI 披露**：商店页正文底部保留 `License & AI Disclosure` 段（如实披露 AI 辅助代码与文案 + 零 AI 图片）
- [ ] **Modrinth 依赖**：`1.0.0+26.3` 和 `1.0.0+26.4.1` 均已绑定 `Fabric API`（`Required`）；`1.0.0+1.21.1-neoforge` 无前置依赖
- [ ] **CurseForge 关键设置**：已勾选 **`Allow project distribution`**，两个 Fabric 文件已关联 `Fabric API`（`Required Dependency`）
- [ ] **外部链接**：Source / Issues / Wiki 均正确指向 `zhuanli0719/slot-chemistry`

---

## 6. 附：本机一键补传三版 JAR 至 GitHub Release `v1.0.0`

本仓库已创建 GitHub Release `v1.0.0`。如需把本机 `G:\` 已封板的三版 JAR 同步附到 GitHub Release，可在 Windows PowerShell 直接执行：

```powershell
gh release upload v1.0.0 `
  "G:\mc_mods\slot-chemistry\build\libs\slot-chemistry-1.0.0+26.3.jar" `
  "G:\mc_mods\slot-chemistry-26.4.1-fabric\build\libs\slot-chemistry-1.0.0+26.4.1.jar" `
  "G:\mc_mods\slot-chemistry-1.21.1-neoforge\build\libs\slot-chemistry-1.0.0+1.21.1-neoforge.jar" `
  -R zhuanli0719/slot-chemistry
```

---

## 7. 过审后 Reddit 英文引流帖草稿（r/ModdedMinecraft / r/feedthebeast）

- **Title**:
  `[Mod Release] SlotChemistry — Your 9×4 inventory becomes a pocket laboratory (Fabric 26.3 / 26.4.1 & NeoForge 1.21.1)`
- **Body**:
  ```markdown
  I just released **SlotChemistry**, a lightweight vanilla-first mod where adjacent items in your 9×4 inventory grid react automatically—no extra blocks or machines needed.

  **How it works**
  - Only orthogonal neighbors (up/down/left/right, hotbar = bottom row) react; diagonals and row wrap-arounds don't count.
  - **6 Utility Reactions**:
    - Lava Bucket + ore/food → Pocket Smelt (tools, armor, and enchanted items are protected)
    - Water Bucket + Concrete Powder → Instant batch hardening (up to 4/sec)
    - Water Bucket → Dirt → Wheat Seeds → Pocket Farm
    - Gunpowder + Paper → Flight-1 Firework Rockets on the go
    - Bone Meal + Sapling/Small Flower → Logs or duplicate flowers (no Wither Roses)
    - Blue Ice + Water Bucket → Condense Ice whenever you have a free slot
  - **4 Timed Hazards** (with a red 3-second ActionBar warning & hiss so you can always move them apart):
    - TNT + Torch/Flint & Steel/Lava → Pocket blast launch (no block damage, Totem-safe)
    - Ender Pearl + Blaze Powder → Short-range safe warp (4–8 blocks)
    - Ice + Torch/Lava → Melts ice
    - Redstone + Copper Ingot/Lightning Rod → Static Shock (1 magic damage + Speed II burst, consumes nothing)
  - Fully configurable via `config/slot_chemistry.json` (including `safeModeOnly` and per-reaction toggles).

  **Links**
  - Modrinth: `<paste Modrinth URL after approval>`
  - CurseForge: `<paste CurseForge URL after approval>`
  - GitHub (MIT): https://github.com/zhuanli0719/slot-chemistry

  Feedback and new reaction ideas are very welcome!
  ```
