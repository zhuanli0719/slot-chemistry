# Changelog

All notable changes to **SlotChemistry** (`slot_chemistry`) are documented in this file.

## [1.0.0] - 2026-12-23

Initial multi-version release for Minecraft **26.3 (Fabric)**, **26.4.1 (Fabric)**, and **1.21.1 (NeoForge)**.

### Added
- **9×4 Orthogonal Inventory Grid (`SlotGrid`)**: Detects up/down/left/right adjacent items across the 36-slot player inventory (hotbar as the bottom row). No diagonal matching and no wrap-around across row edges.
- **6 Utility Reactions**:
  - `pocket_smelt` — Lava Bucket + furnace-smeltable item → smelts 1 item every 3 s (automatically excludes tools, armor, enchanted items, and any item carrying `MAX_DAMAGE`).
  - `wet_concrete` — Water Bucket + Concrete Powder → hardens up to 4 blocks of the same color every 1 s.
  - `pocket_farm` — Water Bucket → Dirt → Wheat Seeds (both touching Dirt) → produces 1 Wheat every 6 s with a 50% chance to keep the seed.
  - `craft_firework` — Gunpowder + Paper → consumes 1 of each every 2 s to craft 1 Flight-Duration-1 Firework Rocket.
  - `bone_bloom` — Bone Meal + Sapling / Azalea / Mangrove Propagule / Small Flower → spends 1 Bone Meal every 3 s for 2 matching logs or 1 duplicate flower (`wither_rose` excluded).
  - `ice_chill` — Blue Ice + Water Bucket → condenses 1 Ice block every 5 s when a free slot is available.
- **4 Timed Hazard Reactions** (3-second red ActionBar countdown + `CREEPER_PRIMED` hiss every second; separate items to cancel):
  - `pocket_tnt` — TNT + Flint and Steel / Torch / Lava Bucket → consumes 1 TNT, launches the player upward, and deals 4.0 base explosion damage without breaking blocks.
  - `ender_warp` — Ender Pearl + Blaze Powder → consumes 1 Ender Pearl to teleport 4–8 blocks to a validated safe landing spot.
  - `melt_ice` — Torch or Lava Bucket + Ice → melts 1 Ice block.
  - `static_shock` — Redstone Dust + Copper Ingot / Lightning Rod → deals 1.0 base magic damage and grants Speed II for 2 s without consuming materials.
- **Safety & Vanilla Integration**:
  - All hazard damage passes through vanilla damage pipelines (`explosion` / `magic`), respecting invulnerability frames and Totems of Undying.
  - Creative mode preserves utility reactions while preventing and immediately canceling hazard countdowns.
  - Full-inventory protection reserves output space before consuming inputs to prevent item loss.
  - Reusable buckets across all bucket-based reactions.
- **Configuration & Localization**:
  - `config/slot_chemistry.json` with `safeModeOnly`, `scanIntervalTicks` (default `20`), and per-reaction toggles under `enabledReactions`; falls back to safe mode if the config file is malformed.
  - English (`en_us`) and Simplified Chinese (`zh_cn`) translations, plus golden item tooltips for participating ingredients.
- **Pure-Code Icon**:
  - 512×512 PNG (`src/main/resources/assets/slot_chemistry/icon.png`, 9,147 bytes) generated programmatically via `qa/Icon.java` (zero AI-generated imagery).

### Verified Release Builds

| Version | Minecraft | Loader | Required API | Java | Size | SHA-256 |
|---|---|---|---|---|---|---|
| `1.0.0+26.3` | 26.3 | Fabric (`>=0.19.5`) | Fabric API | 25 | 33,441 B | `10323CEBD8CC184AA45C731971A32788EC61BB26EE8E83C61A8A08983D37AA34` |
| `1.0.0+26.4.1` | 26.4.1 | Fabric (`>=0.19.5`) | Fabric API | 25 | 33,444 B | `402971099E84306EDB2552E40E25AC77AB10DD01CF760EDDBB19B7CA576ED143` |
| `1.0.0+1.21.1-neoforge` | 1.21.1 | NeoForge (`[21.1,21.2)`) | None | 21 | 32,778 B | `F24D32E3B77CB6ECFEFC0CCBF48E816BED5CC1C12ECF75DB12B063F30A4A8C5D` |

### Verification
- **Unit tests**: 29/29 JUnit 5.12.2 tests passed (`SlotGridTest` + `ChemistryEngineTest`).
- **Client integration**: 2/2 automated Minecraft client QA suites passed (36 `CHEM_PASS` assertions covering safe mode, Creative mode, Totem of Undying survival at 1 HP, anti-smelt/wither-rose guards, full-inventory safety, and tooltips). See [`CLIENT_TEST_REPORT.md`](CLIENT_TEST_REPORT.md).
