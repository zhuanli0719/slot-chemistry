# SlotChemistry

Turn your inventory into a pocket laboratory. Place ingredients side by side or directly above one another in the 9×4 grid. The hotbar is the bottom row. Diagonals and wrapping between rows do not count. Moving a required item away resets progress. Hazards show a red three-second ActionBar countdown and hiss each second. Separate the items to cancel. Creative players keep utility reactions but cannot trigger hazards.

## Installation

Choose the official build that matches your Minecraft version and mod loader.

| Minecraft | Loader | Required API | Java |
|---|---|---|---|
| 26.3 | Fabric Loader >= 0.19.5 | Fabric API | 25 |
| 26.4.1 | Fabric Loader >= 0.19.5 | Fabric API | 25 |
| 1.21.1 | NeoForge 21.1.x | — | 21 |

Put the matching mod JAR in `mods/`. For Fabric, also put Fabric API in `mods/`. In multiplayer, install on the server for reactions and on clients for tooltips and translations.

## Recipes

| Reaction | Adjacent ingredients | Result |
|---|---|---|
| `pocket_smelt` | Lava bucket + furnace input | 3 s: smelt one. Tools, armor and enchanted items are excluded. |
| `wet_concrete` | Water bucket + concrete powder | 1 s: harden up to four of the same color. |
| `pocket_farm` | Water bucket → dirt → wheat seeds | 6 s: one wheat; 50% chance to keep the seed. Both neighbors must touch the dirt. |
| `craft_firework` | Gunpowder + paper | 2 s: consume one of each for one flight-duration-1 rocket. |
| `bone_bloom` | Bone meal + sapling or small flower | 3 s: spend one bone meal for two matching logs or a duplicate flower. No wither roses. |
| `ice_chill` | Blue ice + water bucket | 5 s: one ice block if a slot is free. |
| `pocket_tnt` | TNT + flint and steel, torch or lava bucket | 3 s: consume one TNT, launch the player and deal 4 base damage without breaking blocks. |
| `ender_warp` | Ender pearl + blaze powder | 3 s: spend one pearl to teleport 4–8 blocks if a safe landing exists. |
| `melt_ice` | Torch or lava bucket + ice | 3 s: melt one ice block. |
| `static_shock` | Redstone dust + copper ingot or lightning rod | 3 s: 1 base damage and Speed II for 2 s. No materials consumed. |

Buckets are reusable. The last four recipes are hazards. Vanilla damage rules apply, including invulnerability frames and Totems of Undying.

## Configuration

Edit `config/slot_chemistry.json` on the server (or in your local game directory for single-player), then restart. Set `safeModeOnly` (default `false`) to `true` to disable all four hazards. `scanIntervalTicks` is a positive integer (default 20) controlling discovery, not recipe duration. Under `enabledReactions`, use the recipe IDs above as boolean keys. All default to `true`. Example disabling only TNT:

```json
{
  "safeModeOnly": false,
  "scanIntervalTicks": 20,
  "enabledReactions": { "pocket_tnt": false }
}
```

## Documentation

- Full mechanics, 9×4 grid layout, and FAQ: [Wiki](docs/WIKI.md)
- Release history and verified build checksums: [Changelog](CHANGELOG.md)

## License and AI Disclosure

[MIT License](LICENSE). AI assisted with the code and documentation. The changes follow the project review checklist and are tested in a real Minecraft client. The icon is drawn entirely in code by `qa/Icon.java`. No AI-generated images are used.

---

# SlotChemistry · 口袋炼金

把材料放进 9×4 背包网格中上下或左右相邻的格子，就会自动发生反应。快捷栏是最下方一行，不算斜角，也不跨行首尾相连。移走材料会重置进度。危险反应有 3 秒红色 ActionBar 倒计时，每秒伴随嘶嘶声，分开物品即可取消。创造模式只保留实用反应。

## 安装

请选择与 Minecraft 版本和加载器匹配的正式构建。

| Minecraft | 加载器 | 必需的 API | Java |
|---|---|---|---|
| 26.3 | Fabric Loader >= 0.19.5 | Fabric API | 25 |
| 26.4.1 | Fabric Loader >= 0.19.5 | Fabric API | 25 |
| 1.21.1 | NeoForge 21.1.x | — | 21 |

将对应版本的模组 JAR 放入 `mods/`。使用 Fabric 时，还需将 Fabric API 放入 `mods/`。多人游戏由服务端执行反应，客户端安装后可显示物品提示和本地化文本。

## 反应表

| 反应 | 相邻材料 | 效果 |
|---|---|---|
| `pocket_smelt` | 岩浆桶 + 可烧炼原料 | 3 秒烧炼 1 个，不烧炼工具、护甲或附魔物品。 |
| `wet_concrete` | 水桶 + 混凝土粉末 | 1 秒硬化 1–4 个，颜色不变。 |
| `pocket_farm` | 水桶 → 泥土 → 小麦种子 | 泥土分别紧邻水桶和种子，6 秒产出 1 个小麦，50% 概率返还种子。 |
| `craft_firework` | 火药 + 纸 | 2 秒各消耗 1 个，合成 1 枚飞行时间 1 的火箭。 |
| `bone_bloom` | 骨粉 + 树苗或小花 | 3 秒消耗 1 份骨粉，产出 2 个对应原木或复制 1 朵花，不复制凋灵玫瑰。 |
| `ice_chill` | 蓝冰 + 水桶 | 有空槽时每 5 秒凝结 1 块冰。 |
| `pocket_tnt` | TNT + 打火石、火把或岩浆桶 | 3 秒后消耗 1 个 TNT，击飞玩家并造成 4 点基础伤害，不破坏方块。 |
| `ender_warp` | 末影珍珠 + 烈焰粉 | 3 秒后若有安全落脚点，消耗 1 颗珍珠，瞬移 4–8 格。 |
| `melt_ice` | 火把或岩浆桶 + 冰 | 3 秒后融化 1 块冰。 |
| `static_shock` | 红石粉 + 铜锭或避雷针 | 3 秒后造成 1 点基础伤害，获得 2 秒迅捷 II，不消耗材料。 |

水桶、岩浆桶均可重复使用。最后四项为危险反应。伤害遵循原版机制，受无敌帧和不死图腾影响。

## 配置

编辑服务端或单人游戏目录中的 `config/slot_chemistry.json` 后重启。示例见英文部分。

- `safeModeOnly`：默认 `false`，设为 `true` 关闭全部危险反应。
- `scanIntervalTicks`：发现新反应的扫描间隔，默认 20，必须为正整数，不改变配方耗时。
- `enabledReactions`：以上表中的反应 ID 为键，默认全部开启。将某项设为 `false` 可单独关闭。

## 文档

- 完整机制、9×4 网格说明与常见问题：[Wiki](docs/WIKI.md)
- 版本更新与三版构建校验值：[Changelog](CHANGELOG.md)

## 许可与 AI 辅助声明

本项目采用 [MIT License](LICENSE)。代码与文档使用 AI 辅助编写。本次修改按项目审查清单执行，并使用真实 Minecraft 客户端自动化测试验证。图标完全由 `qa/Icon.java` 纯代码绘制，不含任何 AI 生成图片。
