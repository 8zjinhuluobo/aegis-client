# Aegis Client

一个**纯客户端** Fabric 战斗/视觉辅助模组。

- 环境：`environment = client`，**不需要装在服务端**，可在未装此模组的服务器正常使用。
- 版本：Minecraft **1.21.11**（`mc1.21.11/`）与 **1.21.1**（`mc1.21.1/`）。两套源码功能一致，仅原版 API 名不同。
- 需要 Java 21，不依赖 Fabric API。

## 下载成品

已构建好的 jar 放在 [`dist/`](dist/) 目录，也可以在 [Releases](https://github.com/8zjinhuluobo/aegis-client/releases) 页下载：

最新 **1.1.0**：

| 文件 | Minecraft | 加载器 | SHA-256 |
| --- | --- | --- | --- |
| [`dist/aegis-client-1.1.0-mc1.21.11.jar`](dist/aegis-client-1.1.0-mc1.21.11.jar) | 1.21.11 | Fabric | `5935c16686e56deb05f1d17f1e64cd9f7fa85749dc9baf231a9ea3a621019651` |
| [`dist/aegis-client-1.1.0-mc1.21.1.jar`](dist/aegis-client-1.1.0-mc1.21.1.jar) | 1.21.1 | Fabric | `eaaed538ef7d41e1a40253652afe0475d345dce9d2c346f2ddeac58514b7dcd4` |

旧版 **1.0.0**：

| 文件 | Minecraft | 加载器 | SHA-256 |
| --- | --- | --- | --- |
| [`dist/aegis-client-1.0.0-mc1.21.11.jar`](dist/aegis-client-1.0.0-mc1.21.11.jar) | 1.21.11 | Fabric | `aff5809862495daf547a4ec01246f3e7ad95e145555a1b221fb23a12471855115` |
| [`dist/aegis-client-1.0.0-mc1.21.1.jar`](dist/aegis-client-1.0.0-mc1.21.1.jar) | 1.21.1 | Fabric | `40b4ce5d4c84920cf380cb2e5d5b430c7d390ee1ab630093a248411c4a7ccf87` |

Modrinth 页面（审核中）：<https://modrinth.com/mod/aegis-client>

> **提示**：本模组为第三方纯客户端工具，可能存在问题；杀戮光环、搭路等功能在公共服务器使用可能违反服务器规则，存在被封禁的风险。请先在单人存档中测试，使用后果自负。

## 更新日志

### 1.1.0

- **ESC 面板接入「金胡萝卜的工具包」（MM，mod id `mm`）**：检测到 `mm` 模组时，AEGIS 面板在「详细设置…」上方多出一行「金胡萝卜的工具包 ›」入口，点击直接打开 MM 的工具包设置界面（反射调用 `dev.mm.MMClient.openConfigScreen`，不产生编译期依赖）。未装载 `mm` 时该行不显示，面板与 1.0.0 完全一致。
- 面板高度随入口行自适应（+17px），面板标题版本号改为 `v1.1`。
- 配套关系（由 MM 1.1.0 提供）：Aegis Client 已装载时，MM 的工具包入口收纳进本模组的 ESC 面板，原版「选项」界面不再重复出现入口；未装载 Aegis Client 时，原版「选项」界面左下角出现「金胡萝卜的工具包…」入口。
- 1.21.1 与 1.21.11 同步升级到 1.1.0。

### 1.0.0

- 首个版本：杀戮光环（含隔墙档）、水桶激流飞行、鞘翅换胸甲、基岩版搭路、实体高光、玩家定位条、投掷物落点预览、ESC 设置面板。

## 功能

| 模块 | 说明 |
| --- | --- |
| KillAura 杀戮光环 | 可调范围（2.0–6.0 格、1–20 CPS）；另有一档「隔墙档」：自定义格数内无视视线、**不转视角**直接攻击；「**界面打开时继续攻击**」默认开，背包 / ESC / 设置界面照打，开启后单人模式 ESC 不再暂停世界 |
| RiptideFlight 水桶激流飞行 | 低头放水 → 切三叉戟 → 抬头蓄力 → 松手起飞 → 落地/落水后用空桶把水收回，桶循环不消耗 |
| ElytraSwap 自动换甲 | 长矛/重锤即将命中实体时，自动把鞘翅换成胸甲（普通背包点击，服务端合法），可选落地后换回 |
| Scaffold 基岩版搭路 | 脚下自动垫方块 |
| EntityHighlight 实体高光 | 自选生物实体列表加高光描边，列表与颜色可自定义（纯客户端渲染） |
| LocatorBar 玩家定位条 | 1.21.11 复用原生 LocatorBar 只改位置；1.21.1 无原生功能，客户端自绘；位置可自定义（九宫格锚点或 0–1 的 X/Y） |
| ProjectilePreview 投掷物落点 | 逐 tick 积分 + 方块 raycast，画轨迹点与落点十字；支持雪球、鸡蛋、末影珍珠、经验瓶、药水、三叉戟与 1.21.11 风弹 |
| ESC 设置面板 | 暂停菜单左侧 AEGIS 面板（默认居左，可拖动 / 切换锚点 / 自定义 X/Y），含「战斗与移动」「视觉与 HUD」两页；检测到 MM（`mm`）时在「详细设置…」上方多一行「金胡萝卜的工具包 ›」入口 |

设置保存在 `.minecraft/config/aegis-client.json`，也可以在游戏内 ESC → AEGIS 客户端 → **详细设置…** 中修改。

## 构建

需要 JDK 21。

```bash
cd mc1.21.11   # 或 mc1.21.1
./gradlew build
# 产物：build/libs/aegis-client-1.1.0.jar
```

1.21.11：Loom 1.17.x + Gradle 9.x；1.21.1：Loom 1.7.4 + Gradle 8.10.2。

## 安装

把对应版本的 `aegis-client-1.1.0-mc1.21.xx.jar` 放进 `.minecraft/mods`（Fabric），只装在客户端即可。

## 实现要点

- 所有交互走原版输入链路（模拟右键、背包点击），不发明自定义包，所以纯客户端可用。
- 投掷物预览用相机逆四元数算视线，逐 tick 先乘阻力再加重力，每 tick 用 raycast 判命中。
- 水桶激流不手搓 `BlockHitResult`（会被客户端判 FAIL），而是「低头 → 下一 tick 点准星 → 走原版右键输入」。
- 「界面打开时继续攻击」通过 `ScreenPauseMixin` 在开启该选项时让暂停界面 `shouldPause()` 返回 false。
- 「金胡萝卜的工具包」入口通过 `FabricLoader.isModLoaded("mm")` 判断是否显示，点击用反射调用 `dev.mm.MMClient.openConfigScreen(Screen)`，Aegis 对 MM 无编译期依赖。
