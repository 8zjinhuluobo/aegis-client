# Aegis Client

一个**纯客户端** Fabric 战斗/视觉辅助模组。

- 环境：`environment = client`，**不需要装在服务端**，可在未装此模组的服务器正常使用。
- 版本：Minecraft **1.21.11**（`mc1.21.11/`）与 **1.21.1**（`mc1.21.1/`）。两套源码功能一致，仅原版 API 名不同。

## 功能

| 模块 | 说明 |
| --- | --- |
| KillAura 杀戮光环 | 可调范围；另有一档「隔墙档」：自定义格数内无视视线、**不转视角**直接攻击 |
| RiptideFlight 水桶激流飞行 | 低头放水 → 切三叉戟 → 抬头蓄力 → 松手起飞 → 落地/落水后用空桶把水收回，桶循环不消耗 |
| ElytraSwap 自动换甲 | 长矛/重锤即将命中实体时，自动把鞘翅换成胸甲（背包点击，服务端合法） |
| Scaffold 基岩版搭路 | 脚下自动垫方块 |
| EntityHighlight 实体高光 | 自选生物类型加青色描边（纯客户端渲染） |
| LocatorBar 玩家定位条 | 1.21.11 复用原生 LocatorBar 只改位置；1.21.1 无原生功能，自绘 |
| ProjectilePreview 投掷物落点 | 逐 tick 积分 + 方块 raycast，画轨迹点与落点十字 |
| ESC 设置面板 | 暂停菜单左侧 AEGIS 面板，位置默认左、可在菜单内自定义 |

## 构建

需要 JDK 21。

```bash
cd mc1.21.11   # 或 mc1.21.1
./gradlew build
# 产物：build/libs/aegis-client-1.0.0.jar
```

1.21.11：Loom 1.17.x + Gradle 9.x；1.21.1：Loom 1.7.4 + Gradle 8.10.2。

## 安装

把 `aegis-client-1.0.0.jar` 丢进 `.minecraft/mods`，只装在客户端。配置在 `.minecraft/config/aegis-client.json`。

## 实现要点

- 所有交互走原版输入链路（模拟右键、背包点击），不发明自定义包，所以纯客户端可用。
- 投掷物预览用相机逆四元数算视线，逐 tick 先乘阻力再加重力，每 tick 用 raycast 判命中。
- 水桶激流不手搓 `BlockHitResult`（会被客户端判 FAIL），而是「低头 → 下一 tick 点准星」。
