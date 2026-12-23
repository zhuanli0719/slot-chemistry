# SlotChemistry 1.0.0+26.3 终审回归报告

2026-12-23（本机时间），Windows，Java 25.0.5.1，Gradle 9.6.0，Loom 1.17.21，Minecraft 26.3，Fabric Loader 0.20.1，Fabric API 0.170.0+26.3。

## 发布包与隔离检查

- 文件：`G:\mc_mods\slot-chemistry\build\libs\slot-chemistry-1.0.0+26.3.jar`
- 大小：33,441 字节
- SHA-256：`10323CEBD8CC184AA45C731971A32788EC61BB26EE8E83C61A8A08983D37AA34`，客户端测试前后一致。
- 逐项检查 20 个非目录条目：`io/github/zhuanli0719/slotchemistry/` 下 14 个正式 class，另有 META-INF/MANIFEST.MF、LICENSE、fabric.mod.json、assets/slot_chemistry 下的 icon.png 和 lang/{en_us,zh_cn}.json。两个入口类存在，无旧 chem/、qa/、测试类、交接文件或 README。PNG 文件头宽、高均为 512。

## 修复

1. 生产、客户端与测试包统一为 `io.github.zhuanli0719.slotchemistry`，清理旧空目录，更新入口与 QA 引用。
2. TNT 使用 explosion，静电使用 magic，通过 hurtServer 进入原版伤害流程。创造模式不发现危险配方，并取消已有危险计时，保留实用配方。
3. 烧炼匹配和执行均过滤可损耗、有耐久上限或附魔的物品。凋灵玫瑰不再作为骨粉复制目标。提示使用相同的材料判定。
4. qa/Icon.java 保留 16×16 图案和调色板，以 32 倍绘制 PNG。
5. 更新 .gitignore，安全模式测试从 qa/safe/ 复制配置到忽略的运行目录。新增英中 README、MIT 与 AI 辅助声明。最终人工审核尚待确认。

## 实际执行与结果

项目根目录下通过 sc-build.bat 使用 G 盘 JDK、缓存、用户目录与临时目录。三条命令均 BUILD SUCCESSFUL，退出码 0。

```powershell
.\sc-build.bat clean test build --offline
.\sc-build.bat runClient -PclientQA -PsafeQA --offline
.\sc-build.bat runClient -PclientQA --offline
```

- JUnit 5.12.2：29/29，失败、错误、跳过均为 0。SlotGridTest 2 项覆盖 36×36 槽位组合及边界；ChemistryEngineTest 27 项覆盖十种反应、3→2→1 预警、短暂中断、组件变化、配置开关、非默认间隔与种植布局。新增 4 项创造模式取消并阻止危险计时、1 项创造模式保留实用配方。证据：`build/test-results/test/`。
- Fabric 客户端：同一发布 JAR，单人世界集成服务器自然推进 tick，两个场景 2/2，共 36 条 CHEM_PASS（不是 36 个独立 GameTest）。
- safeQA：14:28:18–14:28:25，5 条。确认生存模式，安全模式下四组危险材料相邻 125 ticks，无消耗、传送、伤害或迅捷，火箭仍能制作。日志：`qa-safe-run/logs/latest.log`。
- clientQA：14:29:21–14:30:12，31 条。生存模式下铁镐、铁胸甲、附魔粗铁、凋灵玫瑰均不显示反应提示判定，等待 100 ticks 后物品和骨粉保留。创造模式保留火箭合成且四组危险反应均未触发。回归满包防丢料、精确合并、槽位复用、共用材料、中断清零、六种实用反应、融冰、客户端同步与烧炼提示、4–8 格瞬移。日志：`qa-run/logs/latest.log`。
- 伤害分开触发以避开原版受击无敌帧。14:30:04 TNT 使生命 20→16，14:30:08 静电 16→15，伤害来源非空，迅捷 II 和催化剂保留。14:30:12 以 1 点生命触发致命 TNT，副手图腾消耗、玩家存活并获得再生。未人工观察红闪或单独验证死亡消息。

## 日志说明

无失败测试。两次开发客户端各出现 4 条 ERROR（用户属性、Realms 功能标志、Realms 连接及 Anisotropic Filtering 值 0）与 1 条 WARN（缺少 minecraft:end_of_frame 后处理效果）。均未阻断本地单人测试。未覆盖在线 Realms、逐色混凝土及概率统计。
