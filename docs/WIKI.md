# SlotChemistry — Official Wiki / 口袋炼金百科

Turn your 9×4 player inventory into a living pocket laboratory — zero extra blocks, zero extra items, 100% vanilla-friendly.

---

## 1. Installation & Compatibility

| Minecraft | Loader | Required API | Java | Release Version |
|---|---|---|---|---|
| **26.3** | Fabric Loader `>= 0.19.5` (tested `0.20.1`) | **Fabric API** (`0.170.0+26.3`+) | Java 25 | `1.0.0+26.3` |
| **26.4.1** | Fabric Loader `>= 0.19.5` | **Fabric API** (`0.170.1+26.4.1`+) | Java 25 | `1.0.0+26.4.1` |
| **1.21.1** | NeoForge `21.1.x` (`[21.1,21.2)`) | None | Java 21 | `1.0.0+1.21.1-neoforge` |

- **Single-player**: Drop the matching JAR (plus Fabric API on Fabric) into `mods/`.
- **Multiplayer**:
  - **Server (required)**: Runs all inventory scanning, timers, reactions, sounds, particles, and ActionBar warnings.
  - **Client (recommended / optional)**: Adds golden `⚗ Slot Chemistry` tooltips on participating items and localized English / Simplified Chinese text.

---

## 2. The 9×4 Inventory Grid & Adjacency Rules

SlotChemistry treats your 36 main + hotbar slots as a **9 columns × 4 rows** grid:

```text
Row 0 (Top Inventory):    [ 9][10][11][12][13][14][15][16][17]
Row 1 (Middle Inventory): [18][19][20][21][22][23][24][25][26]
Row 2 (Bottom Inventory): [27][28][29][30][31][32][33][34][35]
Row 3 (Hotbar):           [ 0][ 1][ 2][ 3][ 4][ 5][ 6][ 7][ 8]
```

### Key Rules
1. **Orthogonal Only**: Two items react only when they are directly **up, down, left, or right** of each other (`|rowA - rowB| + |colA - colB| == 1`).
2. **No Diagonals & No Wrap-Around**: Diagonal neighbors do not react, and the right edge of one row (e.g. slot `17`) does **not** touch the left edge of the next row (slot `18`).
3. **Hotbar Included**: The hotbar forms the bottom row (`Row 3`), so slot `0` is directly below slot `27`, slot `1` is below slot `28`, and so on.
4. **Reset on Move or Change**: Moving any required ingredient away—or changing its item type/components (such as durability or enchantments)—immediately resets that reaction's progress.
5. **Reusable Buckets**: Lava Buckets and Water Buckets are never consumed.
6. **Full-Inventory Safety**: Utility reactions verify there is room (an empty slot, a compatible stack, or the slot freed by consuming the final input item) before consuming ingredients so nothing is ever lost.

---

## 3. Complete Reaction Reference

### Utility Reactions (6)

These reactions run continuously while ingredients stay adjacent and work in both **Survival** and **Creative** mode.

| ID | Ingredients | Time | Output & Mechanics | Safeguards & Notes |
|---|---|---|---|---|
| `pocket_smelt` | **Lava Bucket** + any furnace-smeltable item | **3 s** | Smelts **1** item using vanilla `SMELTING` recipes (`FLAME` particles + lava extinguish sound). | Automatically excludes **tools, armor, enchanted items**, and any item with `MAX_DAMAGE` (including unbreakable gear). |
| `wet_concrete` | **Water Bucket** + any **Concrete Powder** | **1 s** | Hardens up to **4** Concrete Powder of that stack into matching Concrete (`GENERIC_SPLASH` sound). | Preserves exact dye color. |
| `pocket_farm` | **Water Bucket** → **Dirt** → **Wheat Seeds** | **6 s** | Produces **1 Wheat**; **50%** chance to keep the seed. | **Both** the Water Bucket and Wheat Seeds must touch the same Dirt slot orthogonally (e.g., straight line or L-shape around the Dirt). |
| `craft_firework` | **Gunpowder** + **Paper** | **2 s** | Consumes 1 Gunpowder + 1 Paper → **1 Flight-Duration-1 Firework Rocket**. | If inventory is full, safely reuses the slot of a 1-count ingredient. |
| `bone_bloom` | **Bone Meal** + **Sapling / Azalea / Mangrove Propagule / Small Flower** | **3 s** | Spends 1 Bone Meal → **2 matching Logs** (for saplings/azalea/propagule) or **1 duplicate Flower**. | **Wither Roses are excluded**. Azalea & Flowering Azalea yield Oak Logs; Mangrove Propagule yields Mangrove Logs. |
| `ice_chill` | **Blue Ice** + **Water Bucket** | **5 s** | Condenses **1 Ice** block. | Requires at least one completely empty slot (`getFreeSlot() >= 0`); neither Blue Ice nor Water Bucket is consumed. |

### Timed Hazard Reactions (4)

Hazards show a **red 3-second ActionBar countdown** (`3 → 2 → 1`) and play a `CREEPER_PRIMED` hiss every second. **Move either item apart before 0 to cancel safely.**

- **Creative mode**: Automatically blocks new hazard discoveries and immediately cancels any running hazard countdown.
- **Vanilla damage rules**: Damage goes through `hurtServer` (`explosion` / `magic`), so **invulnerability frames**, armor/resistance where applicable, and **Totems of Undying** work just like vanilla Minecraft.
- **Fresh countdown**: After a hazard fires, it must be rediscovered on the next scan for a brand-new 3-second countdown (never rapid-fires without warning).

| ID | Ingredients | Warning | Effect | Safeguards & Notes |
|---|---|---|---|---|
| `pocket_tnt` | **TNT** + **Flint and Steel**, **Torch**, or **Lava Bucket** | **3 s** | Consumes 1 TNT, plays a cosmetic explosion, launches the player upward (`+0.65` Y velocity), and deals **4.0** base explosion damage. | **Zero block destruction** (`ExplosionInteraction.NONE`). Catalyst is not consumed. |
| `ender_warp` | **Ender Pearl** + **Blaze Powder** | **3 s** | Consumes 1 Ender Pearl and teleports the player **4–8 blocks** away (`PORTAL` particles + Enderman teleport sound). | Only triggers if a valid safe landing exists (within world border, 2 empty blocks of headroom, solid full-block floor, not Magma/Cactus/fluid). |
| `melt_ice` | **Torch** or **Lava Bucket** + **Ice** | **3 s** | Melts **1 Ice** block (`CLOUD` particles + fire extinguish sound). | Catalyst is not consumed. |
| `static_shock` | **Redstone Dust** + **Copper Ingot** or **Lightning Rod** | **3 s** | Deals **1.0** base magic damage and grants **Speed II** for **2 s** (`ELECTRIC_SPARK` particles + thunder sound). | **Consumes no materials**—can be used intentionally as a risky sprint boost or avoided by separating the items. |

---

## 4. Configuration (`config/slot_chemistry.json`)

Generated automatically on first launch in `config/slot_chemistry.json`. Edit and restart the server (or game in single-player) to apply changes.

```json
{
  "safeModeOnly": false,
  "scanIntervalTicks": 20,
  "enabledReactions": {
    "pocket_smelt": true,
    "wet_concrete": true,
    "pocket_farm": true,
    "craft_firework": true,
    "bone_bloom": true,
    "ice_chill": true,
    "pocket_tnt": true,
    "ender_warp": true,
    "melt_ice": true,
    "static_shock": true
  }
}
```

| Field | Type | Default | Description |
|---|---|---|---|
| `safeModeOnly` | `boolean` | `false` | When `true`, disables all four hazard reactions (`pocket_tnt`, `ender_warp`, `melt_ice`, `static_shock`) while keeping all six utility reactions active. |
| `scanIntervalTicks` | `integer >= 1` | `20` | How often (in ticks) the engine scans for newly formed adjacent pairs. Does **not** alter reaction durations. |
| `enabledReactions` | `object<string, boolean>` | All `true` | Toggle any of the 10 reaction IDs individually by setting its value to `false`. |

> **Corrupt config fallback**: If `slot_chemistry.json` is invalid JSON, missing `enabledReactions`, or has `scanIntervalTicks < 1`, SlotChemistry logs the error and safely falls back to defaults with `safeModeOnly = true`.

---

## 5. FAQ / 常见问题

- **Q: Why didn't my iron pickaxe or enchanted raw iron smelt next to a lava bucket?**  
  A: `pocket_smelt` intentionally refuses any damageable, enchanted, or `MAX_DAMAGE` item so you never accidentally turn your gear into a nugget.
- **Q: Why didn't two items in the top-right and middle-left slots react?**  
  A: Rows do not wrap around. Only orthogonally touching slots inside the 9×4 grid count.
- **Q: Can `pocket_tnt` destroy my base or chests?**  
  A: No. `pocket_tnt` uses `ExplosionInteraction.NONE` and deals zero block damage.
- **Q: Does `bone_bloom` duplicate Wither Roses?**  
  A: No. Wither Roses are explicitly excluded for balance.
- **Q: Does this work on a server if clients don't install it?**  
  A: Yes! Reactions run server-side. Installing on the client is optional and adds golden ingredient tooltips and localized strings.
