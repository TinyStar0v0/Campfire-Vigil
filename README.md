<div align="center">
  <img alt="logo" src="docs/image/logo.png" width="160">
  <h1 align="center" style="margin-top: 0">Campfire Vigil</h1>
</div>

### 介绍

Campfire Vigil（篝火守夜）是一个适用于 **Minecraft 1.21.1**（Fabric）的模组：夜晚或雷雨时，玩家可以在点燃的篝火旁或床上休息，众人一起守夜让长夜快速过去。

模组延续自 [Chronopyre](https://github.com/friedkeenan/chronopyre) 的点子，重新命名为 Campfire Vigil，并重做了床铺与休息机制；支持单人、多人联机与专用服务器。

### 功能

- [X] **篝火休息**：夜晚或雷雨时，空手右键点燃的篝火即可在篝火旁休息
- [X] **加速夜晚**：休息人数达到要求后时间流速加快，夜晚快速跳过
- [X] **床铺模式**：`allowBedSleeping=true` 时保留原版睡觉；设为 `false` 时床铺仍可正常躺下，并与篝火一起参与加速夜晚，起床立刻取消贡献
- [X] **休息人数**：沿用原版 `playersSleepingPercentage`，床上睡觉与篝火休息的玩家可以混合计数
- [X] **加速倍率**：`restTimeSpeed` 可调（每个服务端 tick 推进的天数刻，默认 `20`）
- [X] **篝火范围**：`campfireRestRadius` 可调（默认 `7.5` 格），以篝火为中心的上半球范围，玩家需要位于篝火垂直中心之上且处于球形半径内
- [X] **默认熄灭**：`campfireUnlitByDefault=true` 时新放置的篝火默认熄灭，可用打火石重新点燃；设为 `false` 则放置即点燃
- [X] **天亮熄火**：有玩家靠篝火成功跳过夜晚后，黎明时仍在使用的篝火会自动熄灭；中途取消休息或离开范围不会立刻熄灭篝火
- [X] **多人提示**：休息状态提示、幻翼计时、猫在篝火旁放松、帐篷结构、战利品表与多语言均已保留

### 安装

1. 安装 Minecraft 1.21.1、Fabric Loader（`>=0.16.0`）与 Fabric API
2. 把 `campfirevigil-1.1.0+1.21.1.jar` 放进 `mods/`（客户端与服务端都需要）
3. 启动一次游戏，生成 `config/campfirevigil.json`
4. 夜晚或雷雨时空手右键点燃的篝火即可休息，也可以用 `/campfirevigil` 调整配置

> 需要 Java 21 或更高版本。
>
> 发布包可在 [Releases](https://github.com/TinyStar0v0/Campfire-Vigil/releases) 下载。

### 配置

配置文件位于 `config/campfirevigil.json`，首次启动时自动生成：

```json
{
  "allowBedSleeping": true,
  "campfireUnlitByDefault": true,
  "restTimeSpeed": 20,
  "campfireRestRadius": 7.5
}
```

- `allowBedSleeping`：`true` 为原版床铺睡觉；`false` 时床铺正常躺下，并与篝火一起参与加速夜晚，起床取消该玩家的贡献
- `restTimeSpeed`：休息时每个服务端 tick 推进的天数刻，最小 `1`
- `campfireUnlitByDefault`：`true` 时新放置的篝火默认熄灭（默认）；`false` 时放置即点燃，已有篝火不受影响
- `campfireRestRadius`：以篝火为中心的上半球半径（格），最小 `0.5`

旧版配置文件启动时会自动补全缺失项并重写。

### 指令

所有指令都在 `/campfirevigil` 下：

```text
/campfirevigil show
/campfirevigil reload
/campfirevigil set allowBedSleeping <true|false>
/campfirevigil set restTimeSpeed <1..100000>
/campfirevigil set campfireUnlitByDefault <true|false>
/campfirevigil set campfireRestRadius <0.5..64>
```

- `show` 所有有指令权限的玩家都可用
- `reload` 与 `set` 需要权限等级 2（OP）
- `set` 立即更新并保存 `config/campfirevigil.json`
- 大部分修改无需重启或重载；`campfireUnlitByDefault` 只影响之后放置的篝火

### 语言

模组内置以下语言的休息提示、指令反馈与右键篝火提示：

- 英语（`en_us`）、简体中文（`zh_cn`）、日语（`ja_jp`）、韩语（`ko_kr`）、西班牙语（`es_es` / `es_mx`）、俄语（`ru_ru`）
- 保留原有土耳其语（`tr_tr`）与乌克兰语（`uk_ua`）翻译

### 版本支持

> 需要 Minecraft 1.21.1、Fabric Loader `>=0.16.0`、Fabric API 与 Java 21
>
> 模组以 Java 21 为目标编译

- Minecraft 1.21.1（开发与测试环境）
- 单人、多人联机、专用服务器
- 兼容原版床铺与 `playersSleepingPercentage` 游戏规则
- 涉及睡眠或篝火逻辑的其他模组请自行测试

### Q&A

> Q: 为什么右键篝火没有反应？
>
> A: 需要空手右键、篝火已点燃、时间在夜晚或雷雨，并且满足休息条件（不在床上、不在禁止睡眠的维度等）。如果提示无法休息，可按屏幕提示检查篝火是否点燃以及人数是否足够。

> Q: `allowBedSleeping=false` 后为什么不能瞬间跳过夜晚？
>
> A: 这是加速床铺模式：玩家仍会正常躺在床上，但不会瞬间跳过夜晚，而是与篝火一起按 `restTimeSpeed` 加速；下床会取消自己的贡献。

> Q: 篝火为什么放下去是灭的？
>
> A: `campfireUnlitByDefault` 默认为 `true`，可用打火石点燃，或在游戏内执行 `/campfirevigil set campfireUnlitByDefault false` 让之后放置的篝火默认点燃。

> Q: 改了配置需要重启吗？
>
> A: 不需要。`/campfirevigil set` 会直接保存并生效；手动改文件后执行 `/campfirevigil reload`。`campfireUnlitByDefault` 仅对之后放置的篝火生效。

### 许可

代码以 **GPL-3.0**（或更新版本）发布，见 [LICENSE](LICENSE)。

原始 [Chronopyre](https://github.com/friedkeenan/chronopyre) 部分由 friedkeenan 以 ISC 协议发布，版权与许可声明及变更说明见 [NOTICE.md](NOTICE.md)。

### 致谢

- **friedkeenan**：原始模组 [Chronopyre](https://github.com/friedkeenan/chronopyre)
- **Fabric / Fabric API**：模组加载与 API 支持
- **MixinExtras**：Mixin 扩展支持
- Campfire Vigil 贡献者与中文社区：测试、反馈与翻译
