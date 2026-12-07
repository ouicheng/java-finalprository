# 枪火突围 / Gunfire Breakout

**中文 |** [**한국어 보고서**](README.ko.md)

> 2026 学年度第二学期《Java 程序设计》期末项目  
> 作者：오이청（Ouicheng） · 学号：24143954  
> GitHub：(https://github.com/ouicheng/java-finalprository) 
> 难度定位：中等 · 单人 · 2D 俯视角射击  
> 版本：v2.0（六区域战役 + 三选一强化 + 无尽模式）

!\[主菜单](docs/images/menu.png)

## 项目简介

《枪火突围》是一个使用 Java Swing 和 Java2D 编写的 2D 俯视角射击小游戏。玩家需要穿过六个主题不同的封锁区域，利用三把武器、冲刺、掩体和区域结束后的强化选择击败敌人，最终关闭封锁核心。

在原来的单局波次玩法基础上，v2.0 增加了以下主要内容：

* 六个大关卡，每关拥有独立的场地布局、色调、波次组成和敌人生成；
* 每完成一个大关卡，进入三选一强化界面；
* 四种新敌人：冲锋兵、盾卫、狙击兵和最终 Boss“终焉核心”；
* 独立菜单入口的无尽模式，波次无限、敌人持续增强，每清空一波也能三选一；
* 战役与无尽分别保存最高分、最高区域或最高波次。

项目没有使用任何第三方库、图片素材、音频素材或游戏引擎。角色、敌人、场景、粒子、HUD、强化界面和菜单全部由 Java2D 实时绘制，克隆仓库后只需要 JDK 就可以运行。

### 主要特性

* 6 个战役区域，每关 2 波敌人，共 96 个敌人；
* 两种游戏模式：战役模式和无尽模式；
* 每完成一个区域或无尽波次，从 3 张强化卡中选择 1 张；
* 10 种可叠加强化，包含永久能力和即时补给道具；
* 3 把武器、6 种普通敌人、2 个 Boss；
* 掩体阻挡移动、子弹和敌人视线；
* 不同区域使用不同掩体布局和主题色；
* 指挥官、Boss 血条、波次进度、强化数量和最高分记录；
* 全矢量画面，不依赖外部资源文件。

## 项目信息

|项目|内容|
|-|-|
|作者|오이청（Ouicheng）|
|学号|24143954|
|GitHub|[github.com/ouicheng](https://github.com/ouicheng)|
|课程|2026 学年度第二学期 Java 程序设计|
|项目类型|个人期末项目|
|难度定位|中等|
|游戏模式|战役模式（6 区域）/ 无尽模式|
|运行环境|JDK 17 或以上，Windows / macOS / Linux|
|图形界面|Java Swing + Java2D|
|文档语言|中文 / 한국어|
|外部依赖|无|
|存档位置|`\~/.gunfire-breakout/save.txt`|
|代码规模|34 个 Java 文件，约 5,300 行有效代码与注释（不计空行）|

## 快速开始

### 环境要求

* JDK 17 或以上；
* 鼠标和键盘；
* 屏幕可用分辨率不小于 1024 × 680。

项目使用 `javac --release 17` 编译，没有 Maven 或 Gradle 依赖。

### Windows

在项目根目录打开命令提示符或 PowerShell：

```bat
build.bat
run.bat
```

`run.bat` 会在没有构建产物时自动调用 `build.bat`。构建成功后的 jar 位于：

```text
build\\GunfireBreakout.jar
```

也可以直接运行：

```bat
java -jar build\\GunfireBreakout.jar
```

### macOS / Linux

```sh
chmod +x build.sh run.sh
./run.sh
```

也可以先运行 `./build.sh`，再通过 `java -jar build/GunfireBreakout.jar` 启动。

### 使用 IntelliJ IDEA

1. 用 IDEA 打开项目根目录；
2. 将 `src/main/java` 标记为 Sources Root；
3. Project SDK 选择 JDK 17 或更高版本；
4. 运行 `com.gunfire.Main`。

构建脚本显式指定了 `-encoding UTF-8`。如果在 IDE 中看到中文乱码，请把项目编码设置为 UTF-8。

## 操作说明

### 主菜单

|操作|效果|
|-|-|
|`1` / `Enter` / `Space`|开始战役模式|
|`2` / `E`|开始无尽模式|
|鼠标点击卡片|进入对应模式|
|`H`|打开操作说明|

### 战斗中

|操作|按键|
|-|-|
|移动|`W` `A` `S` `D`|
|瞄准|移动鼠标|
|射击|按住鼠标左键|
|冲刺|`Space`（冲刺期间无敌，但不能射击）|
|换弹|`R`|
|切换武器|`1` / `2` / `3`，或使用鼠标滚轮|
|暂停|`Esc` 或 `P`|

### 强化选择

|操作|效果|
|-|-|
|`1` / `2` / `3`|选择对应位置的强化|
|鼠标点击卡片|选择该强化|

### 结算界面

|操作|效果|
|-|-|
|`R` / `Enter`|以相同模式重新开始|
|`Esc`|返回主菜单|

游戏窗口失去焦点时会自动暂停，避免切换窗口时角色继续受到伤害。

!\[操作说明](docs/images/help.png)

## 一、项目选题理由

### 1.1 选题背景

期末项目要求独立完成一个具备一定规模和完成度的 Java 程序。与单纯的信息管理系统相比，游戏程序会同时用到绘图、事件处理、动画循环、集合、继承、多态、文件读写和异常处理等内容，比较适合把一学期学到的知识串起来。

我选择了 2D 俯视角射击游戏，因为它有三个适合个人项目的特点：

1. 操作和反馈非常直接。玩家移动、瞄准、射击，马上就能看到结果；
2. 模块之间边界清楚。玩家、武器、敌人、子弹、波次和界面可以分别实现；
3. 难度可以通过规则组合自然扩展，而不必堆砌大量剧情文本。

### 1.2 为什么继续扩展

最初的版本只有 5 个波次和 1 个 Boss。虽然能完整玩通，但重复游玩时路线基本固定：每局都是同一张地图、同一套敌人顺序，玩家在熟悉之后缺少继续挑战的动力。

因此这次扩展把重点放在两件事上：

* **让一局有长期成长**：将玩法拆成 6 个区域，每个区域结束后提供三选一强化，让玩家在同一局内形成不同的能力组合；
* **让游戏可以反复玩**：增加无尽模式，敌人压力会持续增加，玩家需要利用强化和走位尽可能坚持更久。

这样做不需要引入复杂的剧情、联机或物理系统，却明显提升了项目的内容量和完整度。

### 1.3 为什么仍定位为中等难度

项目没有做联网、3D 渲染、物理引擎或自定义资源加载器。关卡生成、AI、强化系统和界面都建立在 Java 标准库之上。

与高难度项目相比，本项目的重点不是技术栈的广度，而是**把一个相对完整的游戏循环做扎实**：从菜单进入游戏，完成区域，选择强化，进入下一区域，最终胜利；同时提供无尽模式和本地记录。这种范围仍然可以由一个人在课程周期内完成、调试和讲解。

### 1.4 课程知识对应

|课程内容|项目中的使用|
|-|-|
|类、对象、继承、多态|`Enemy` 抽象类及 8 个具体敌人类型|
|集合与泛型|实体、粒子、波次和强化选择列表|
|枚举|游戏模式、游戏状态、波次阶段、敌人类型、强化类型|
|Swing 事件|键盘、鼠标、窗口失焦、模式选择和强化选择|
|Java2D|场景、角色、HUD、菜单、强化卡和 Boss 血条|
|异常处理|存档文件读写失败时不破坏游戏流程|
|文件 I/O|分别保存战役和无尽模式的最高记录|
|基础算法|向量、圆/矩形/线段碰撞、局部绕障、随波次缩放|

### 1.5 项目目标

* 做出能从第一关玩到最终 Boss 的完整流程；
* 强化选择要能实际改变玩法，而不是只显示文字；
* 无尽模式要有明确的难度增长曲线；
* 菜单、HUD、强化和结算界面风格统一；
* 项目可直接 clone、构建和运行，README 能让第一次接触项目的人独立上手。

## 二、相关研究

### 2.1 俯视角射击与波次结构

俯视角射击通常把移动和瞄准分开。早期的《Robotron: 2084》（1982）已经采用双摇杆式的移动与射击分离，《Geometry Wars: Retro Evolved》（2005）进一步强化了粒子反馈、连击和分数追逐。

波次生存类游戏则把战斗拆成短回合。例如《Vampire Survivors》和《Brotato》都用波次之间的成长制造节奏。本项目的区域结构受到这类游戏启发：每个区域有两波敌人，区域结束后给玩家一个强化选择，既是奖励也是下一次构筑的机会。

### 2.2 三选一与构建多样性

三选一是 Rogue-lite 游戏中常见的决策形式。《Hades》的祝福选择和《Slay the Spire》的卡牌奖励都通过“从有限选项中挑一个”来制造每局差异。其共同点是：

* 选项数量少，玩家可以快速做决定；
* 不同选项会改变后续战斗方式；
* 选择不可逆，从而产生取舍。

本项目没有做卡组或武器词条，只保留了强化选择这一层。10 种强化分别影响伤害、生命、射速、换弹、移速、冲刺、减伤、吸血、拾取范围和即时补给。它们都能叠加，因此同一局中可以形成偏向输出的构筑，也可以选择更稳的生存路线。关于“选择”在游戏体验中的作用，也可以参考 Schell 对游戏设计镜头的讨论\[10]。

### 2.3 游戏循环与更新方法

Nystrom 在《Game Programming Patterns》中讨论了游戏循环、更新方法和对象池等模式\[4]。本项目用 Swing Timer 作为循环驱动，每帧先计算真实时间差，然后依次更新玩家、敌人、子弹、补给和波次，最后统一绘制。

《Game Feel》强调输入响应、动画和粒子等要素对“手感”的影响\[6]。本项目没有音效，因此把资源投入到可见反馈上：枪口火光、弹壳、命中闪白、击毁粒子、Boss 血条、准星命中标记和受击红色边缘。

### 2.4 敌人移动与转向

Reynolds 的群集模型介绍了 seek、separation 等 steering behavior\[5]。本项目借鉴了“多个期望速度叠加”的思路：近战兵追踪玩家，射手保持距离，敌人之间互相排斥，避免堆叠。

简单直线追踪在有掩体的地图里容易卡住，因此加入了被挡后沿掩体切线绕行的局部避障。盾卫的转向速度也被刻意限制，让玩家有机会绕到它的侧后方，而不是永远只能打到正面的护盾。

### 2.5 难度与失败体验

Csikszentmihalyi 的“心流”理论认为，当挑战难度和玩家能力大致匹配时，人更容易保持投入\[8]。本项目通过逐步引入敌人类型和增加同屏数量提升压力，并在区域之间提供恢复和强化机会。

Juul 在《The Art of Failure》中指出，失败只有被玩家理解时才可能转化为继续尝试的动力\[9]。因此结算页会显示到达区域或波次、击杀数、命中率、存活时间和最高记录，帮助玩家判断问题出在哪里。无尽模式也保存最高波次，给玩家一个下一次挑战的目标。

### 2.6 参考作品与取舍

|参考对象|可借鉴的机制|本项目的取舍|
|-|-|-|
|Robotron: 2084|移动与瞄准分离、竞技场战斗|采用移动/鼠标瞄准分离|
|Geometry Wars|粒子反馈、分数驱动|保留粒子与分数，不做连击倍率|
|Vampire Survivors|波次节奏、升级选择|保留每波奖励，不做自动攻击|
|Brotato|短回合、区域之间的成长|保留区域补给和强化，不做商店|
|Hades / Slay the Spire|三选一的构筑取舍|保留 10 种可叠加强化，不做卡组|
|Enter the Gungeon|冲刺、换枪、Boss 战|保留冲刺和换枪，不做房间生成|

这些作品为项目提供了玩法层面的参考。项目没有复制其中的代码、美术、音效或关卡数据，所有实现都是在 Java 标准库上重新完成的。

### 2.7 技术资料

界面和绘图主要参考 Oracle 的 Java 教程：Swing 自定义绘制说明了 `paintComponent` 的使用方式\[1]，Concurrency in Swing 说明了事件分发线程和 Swing Timer 的注意点\[2]，Java2D 官方文档提供了图形、变换和抗锯齿相关 API\[3]。这些资料用于理解标准库行为，项目代码仍由自己组织。

## 三、程序设计

### 3.1 需求分析

#### 功能需求

|模块|需求|
|-|-|
|模式选择|主菜单选择战役模式或无尽模式|
|战役|6 个区域，每个区域 2 波敌人，全部清空后选择强化并进入下一区域|
|无尽|波次无限，敌人逐渐增强，每波结束后选择强化|
|强化|每次提供 3 个不同选项，可点击或按数字键选择，效果在本局内叠加|
|玩家|移动、瞄准、射击、冲刺、受伤、生命、武器切换和换弹|
|武器|手枪、霰弹枪、步枪，各自拥有弹匣、备弹、射速、伤害和散布|
|敌人|6 种普通敌人和 2 个 Boss，行为与外观均不同|
|场景|每关独立掩体布局，阻挡移动、子弹和视线|
|波次|准备、战斗、清空、奖励四个阶段|
|补给|生命补给、弹药补给，带拾取范围和过期机制|
|数据|战役与无尽分别保存最高分，无尽额外保存最高波次|
|界面|菜单、帮助、HUD、强化卡、暂停、失败和胜利结算|

#### 非功能需求

* 不依赖外部资源和第三方库；
* 固定 1024 × 680 画布，所有布局和碰撞在该坐标系内完成；
* 更新逻辑在 Swing 事件线程中运行，避免多线程修改集合；
* 帧间隔设置上限，防止卡顿后实体穿透；
* 存档失败只打印错误信息，不影响游戏；
* 窗口失焦自动暂停；
* 代码按数据、实体、世界和渲染分层。

### 3.2 项目结构

```text
gunfire-breakout/
├── src/main/java/com/gunfire/
│   ├── Main.java                 程序入口
│   ├── GameFrame.java            固定尺寸窗口、图标、失焦暂停
│   ├── GamePanel.java            游戏循环、输入监听和状态切换
│   ├── GameConfig.java           尺寸、颜色、字体等常量
│   ├── GameState.java            菜单/游戏/强化/暂停/结算状态
│   ├── GameMode.java             战役/无尽模式
│   ├── InputState.java           键盘鼠标状态与单帧按键
│   ├── Collision.java            圆、矩形、线段碰撞
│   ├── SaveData.java             战役与无尽记录读写
│   ├── World.java                实体管理、关卡推进、无尽难度、计分
│   ├── LevelDefinition.java      一个区域的名称、色调、掩体和波次
│   ├── LevelCatalog.java         六个区域的静态数据表
│   ├── WaveDefinition.java       单个波次的敌人组成
│   ├── EndlessDirector.java      无尽波次生成和难度缩放
│   ├── Upgrade.java              10 种强化数据
│   ├── entity/
│   │   ├── Player.java
│   │   ├── Weapon.java
│   │   ├── WeaponType.java
│   │   ├── Bullet.java
│   │   ├── Enemy.java
│   │   ├── EnemyKind.java
│   │   ├── Runner.java
│   │   ├── Shooter.java
│   │   ├── Tank.java
│   │   ├── Charger.java
│   │   ├── Aegis.java
│   │   ├── Sniper.java
│   │   ├── Commander.java
│   │   ├── Overlord.java
│   │   ├── Pickup.java
│   │   ├── PickupType.java
│   │   ├── Particle.java
│   │   └── Obstacle.java
│   └── render/
│       └── GameRenderer.java     场景、HUD、菜单、强化和结算绘制
├── docs/images/                  运行截图
├── build.bat / build.sh
├── run.bat / run.sh
├── README.md
└── README.ko.md
```

### 3.3 总体结构

```mermaid
classDiagram
    class GamePanel
    class World
    class Player
    class Enemy
    class Runner
    class Shooter
    class Tank
    class Charger
    class Aegis
    class Sniper
    class Commander
    class Overlord
    class Weapon
    class WeaponType
    class Bullet
    class Pickup
    class Particle
    class Obstacle
    class LevelDefinition
    class LevelCatalog
    class WaveDefinition
    class EndlessDirector
    class Upgrade
    class GameRenderer
    class InputState
    class SaveData
    class GameMode

    GamePanel --> World
    GamePanel --> GameRenderer
    GamePanel --> InputState
    GamePanel --> SaveData
    GamePanel --> GameMode
    World --> LevelCatalog
    World --> LevelDefinition
    World --> WaveDefinition
    World --> EndlessDirector
    World --> Upgrade
    World "1" o-- "1" Player
    World "1" o-- "0..\*" Enemy
    World "1" o-- "0..\*" Bullet
    World "1" o-- "0..\*" Pickup
    World "1" o-- "0..\*" Particle
    LevelDefinition "1" o-- "2" WaveDefinition
    LevelDefinition "1" o-- "4..6" Obstacle
    Player "1" \*-- "3" Weapon
    Weapon --> WeaponType
    Enemy <|-- Runner
    Enemy <|-- Shooter
    Enemy <|-- Tank
    Enemy <|-- Charger
    Enemy <|-- Aegis
    Enemy <|-- Sniper
    Enemy <|-- Commander
    Enemy <|-- Overlord
```

设计上继续避免把所有逻辑塞进 `GamePanel`：

* `GamePanel` 负责窗口循环、状态切换和输入；
* `World` 负责实体更新、碰撞、关卡流程、计分和强化选择状态；
* `LevelCatalog` 集中存放六个区域的数据，避免在 `World` 里堆大量 switch；
* `EndlessDirector` 独立生成无尽波次和难度系数；
* 实体类负责自身状态和绘制；
* `GameRenderer` 负责场景氛围、HUD、模式和奖励界面；
* `SaveData` 单独处理文件读写。

### 3.4 核心类职责

|类|职责|
|-|-|
|`GamePanel`|16 ms Timer、帧时间、菜单/游戏/强化/结算切换、输入事件|
|`InputState`|保存按住键、单帧按键、鼠标位置和鼠标按键|
|`World`|玩家、敌人、子弹、补给、粒子、掩体、波次、奖励和计分|
|`LevelDefinition`|一个区域的名称、主题色、掩体列表和波次列表|
|`LevelCatalog`|六个战役区域和通用场地布局|
|`WaveDefinition`|单波敌人的类型和数量|
|`EndlessDirector`|无尽波次生成、类型解锁、Boss 插入和属性缩放|
|`Upgrade`|强化的名称、描述、颜色、类别和展示标签|
|`Player`|移动、冲刺、瞄准、生命、武器、强化属性|
|`Weapon` / `WeaponType`|武器运行时状态和固定参数|
|`Enemy`|敌人公共属性、受伤、接触伤害、血条和绕障|
|`Runner`|快速近战追踪|
|`Shooter`|保持距离、蓄力射击|
|`Tank`|高生命近战压迫|
|`Charger`|蓄力冲刺|
|`Aegis`|正面护盾与慢速转向|
|`Sniper`|远距离红线锁定和高伤害射击|
|`Commander`|第一个 Boss：扇形和环形弹幕|
|`Overlord`|最终 Boss：扇形、环形、螺旋弹幕和狂暴阶段|
|`GameRenderer`|场地、粒子、HUD、菜单、强化、暂停和结算|
|`SaveData`|战役/无尽最高记录|
|`Collision`|圆与矩形、线段与圆、线段与矩形检测|

### 3.5 游戏状态

窗口层面使用 `GameState` 表示当前界面：

```mermaid
stateDiagram-v2
    \[\*] --> MENU
    MENU --> PLAYING: 1 / 2 / 点击模式卡
    MENU --> MENU: H 打开/关闭说明
    PLAYING --> PAUSED: Esc / P
    PAUSED --> PLAYING: Esc / P
    PLAYING --> UPGRADE: 区域或波次清空
    UPGRADE --> PLAYING: 选择强化后进入下一区域/下一波
    UPGRADE --> VICTORY: 第六区域强化选择完成
    PLAYING --> GAME\_OVER: 玩家生命归零
    GAME\_OVER --> PLAYING: R / Enter
    GAME\_OVER --> MENU: Esc
    VICTORY --> PLAYING: R / Enter
    VICTORY --> MENU: Esc
```

世界内部的波次状态机：

* `PREPARING`：等待下一波，显示倒计时；
* `FIGHTING`：场上存在敌人；
* `CLEARING`：本波清空，结算奖励、清除敌方子弹并生成补给；
* `REWARD`：清空后的休整阶段结束，生成三选一强化，等待玩家选择。

游戏状态和波次状态分开，因为强化界面需要冻结整个战斗世界，而暂停只是暂时停止更新。

### 3.6 六个战役区域

|区域|名称|场地特点|新增威胁|敌人总数|结束条件|
|-|-|-|-|-:|-|
|A-01|外围通道|四块基础掩体，适合熟悉操作|无|12|清空第 2 波|
|B-02|废弃仓储|货箱排列出多条射击通道|冲锋兵|18|清空第 2 波|
|C-03|反应堆下层|中央十字区域被四块掩体分割|盾卫|15|清空第 2 波|
|D-04|维修隧道|两条长竖墙形成狭长视野|狙击兵|15|清空第 2 波|
|E-05|指挥中枢|密集小掩体，适合中距离交火|混合精英|15|清空第 2 波，重装指挥官出现|
|F-06|封锁核心|核心区四周开阔，Boss 压迫感强|终焉核心|21|击败最终 Boss|

每个区域使用不同的主题色和掩体布局。敌人类型会随着区域推进逐步叠加，但不会在第一个区域就把全部机制同时抛给玩家。

### 3.7 战役波次组成

|区域|第 1 波|第 2 波|
|-|-|-|
|A-01|4 近战兵|5 近战兵 + 3 枪手|
|B-02|4 近战兵 + 2 枪手 + 2 冲锋兵|4 近战兵 + 2 枪手 + 4 冲锋兵|
|C-03|2 近战兵 + 3 枪手 + 2 盾卫|2 枪手 + 3 冲锋兵 + 2 盾卫 + 1 重装兵|
|D-04|3 近战兵 + 2 冲锋兵 + 2 狙击兵|3 冲锋兵 + 1 盾卫 + 2 狙击兵 + 2 重装兵|
|E-05|3 枪手 + 2 冲锋兵 + 2 盾卫 + 1 重装兵|2 冲锋兵 + 2 盾卫 + 2 狙击兵 + 指挥官|
|F-06|3 冲锋兵 + 3 盾卫 + 3 狙击兵 + 2 重装兵|4 枪手 + 3 冲锋兵 + 2 盾卫 + 终焉核心|

整段战役共 96 个敌人，理论最高分为 35,350。

### 3.8 敌人类型

|敌人|生命|速度|接触伤害|击败得分|行为|
|-|-:|-:|-:|-:|-|
|近战兵|35|132|9|100|追踪玩家并加入蛇形摆动|
|枪手|55|84|6|150|保持 190–300 像素距离，有视线时蓄力 0.42 秒射击|
|重装兵|190|56|18|300|缓慢逼近，生命高|
|冲锋兵|70|94|14|220|蓄力 0.55 秒后以 470 像素/秒冲刺 0.28 秒|
|盾卫|120|62|12|280|正面护盾开启 2.4 秒、过载 1.5 秒；正面伤害降低 65%，转向较慢|
|狙击兵|65|72|7|230|0.9 秒红线瞄准后发射 1120 像素/秒、18 伤害的子弹|
|重装指挥官|640|47|22|1500|交替发射 7 发扇形弹幕和 16 发环形弹幕|
|终焉核心|1700|42|30|4000|扇形、环形、五轮螺旋弹幕；生命低于 50% 后攻击加速|

### 3.9 武器参数

三把武器共用 `Weapon` 类，具体差异由 `WeaponType` 提供。

|武器|单发伤害|弹匣|初始备弹|射击间隔|换弹时间|特点|
|-|-:|-:|-:|-:|-:|-|
|手枪|20|12|无限|0.18 s|1.15 s|稳定、无限备弹，适合保底|
|霰弹枪|12 × 7|6|18|0.80 s|1.60 s|近距离爆发，7 颗弹丸呈扇形|
|战术步枪|10|30|90|0.09 s|1.70 s|射速快，适合中远距离持续输出|

霰弹枪每颗弹丸独立计算伤害和命中，因此贴近敌人时总伤害很高。弹药补给会同时补充霰弹枪和步枪的备弹。切换武器会取消当前换弹。

### 3.10 强化系统

每次区域或无尽波次完成后，`World` 从 10 种强化中随机抽出 3 个不重复的选项。玩家选择后，强化会立即生效，并在本局中持续叠加。

|强化|类别|效果|
|-|-|-|
|穿甲弹头|能力强化|所有武器伤害 +15%|
|强化装甲|能力强化|生命上限 +20，并回复 20 点生命|
|高速扳机|能力强化|射击速度 +8%|
|快速换弹|能力强化|换弹速度 +15%|
|轻型外骨骼|能力强化|移动速度 +7%|
|冲刺电容|能力强化|冲刺冷却 -12%|
|复合护甲|能力强化|受到的伤害 -8%（乘法叠加）|
|吸血弹头|能力强化|击败敌人后回复 2 点生命|
|磁力回收|能力强化|补给拾取范围 +25|
|战地补给|战地道具|补满全部弹药，并回复 25 点生命|

强化界面会显示当前生命、伤害倍率、射速、换弹、移速和减伤，方便比较选项。所有强化都可以叠加，没有硬性上限；无尽模式后期主要依靠强化组合对抗不断增强的敌人。

战役每进入新区域时还会自动恢复 20% 最大生命并补满备弹，让玩家能以相对完整的资源面对新区域。无尽模式没有自动补满，每波之间只能依靠补给掉落和强化选择来维持状态。

### 3.11 无尽模式

无尽模式从第 1 波开始，敌人类型按波次逐步解锁：

|波次|解锁内容|
|-|-|
|1|近战兵|
|2|枪手|
|3|冲锋兵|
|4|盾卫|
|5|狙击兵、重装指挥官（第 5 波 Boss）|
|6|重装兵|
|10|终焉核心（每 10 波替换指挥官）|

难度规则：

* 每波敌人预算为 `5 + 波次 × 2`，上限 28；
* 普通敌人数量上限为 20；
* 生命倍率：`1 + 0.085 × (波次 - 1)`，最高 7 倍；
* 速度倍率：`1 + 0.009 × (波次 - 1)`，最高 1.35 倍；
* 伤害倍率：`1 + 0.04 × (波次 - 1)`，最高 3.4 倍；
* 第 5、15、25……波出现重装指挥官；第 10、20、30……波替换为终焉核心；
* 每清空一波都能进行一次三选一强化；
* 无尽模式不会胜利，记录最高分和最高波次。

无尽模式每波会按顺序轮换六个战役区域的掩体布局和主题色，保证长时间游玩时场景不至于完全重复。

### 3.12 计分与存档

计分由三部分组成：

1. 击杀不同类型的敌人获得不同分数；
2. 清空战役波次获得 `200 + 区域编号 × 80 + 波次编号 × 40`；
3. 每个区域的最后一波额外获得 `区域编号 × 250` 的完成奖励。

无尽模式的清空奖励为 `250 + 波次 × 70`。

最高记录保存在用户目录下的 `.gunfire-breakout/save.txt`：

```text
# Gunfire Breakout local record
campaignBest=35350
campaignBestLevel=6
endlessBest=33230
endlessBestWave=13
```

战役和无尽分别记录分数与进度。游戏结束时只有刷新了任意一项才会写入文件；如果读取到旧版本只有 `best=` 的存档，会把它当作战役最高分处理。

## 四、程序实现

### 4.1 游戏循环与输入

游戏循环由 `GamePanel` 中的 `javax.swing.Timer` 驱动，间隔为 16 ms。每次 tick 先用 `System.nanoTime()` 计算时间差，并限制在 0.05 秒以内：

```java
long now = System.nanoTime();
double dt = (now - lastFrameNanos) / 1\_000\_000\_000.0;
lastFrameNanos = now;
dt = Math.max(0, Math.min(0.05, dt));
```

这样做可以避免不同机器帧率不同、窗口拖动后实体穿透等问题。所有更新仍在 EDT 上完成，不需要给实体集合加锁。

输入由 `InputState` 保存，并区分“按住”和“本帧刚按下”：

* 移动和持续射击读取按住状态；
* 冲刺、换弹、切换武器、暂停读取单帧状态；
* 每帧结束调用 `endFrame()` 清空单帧输入；
* 窗口失焦时调用 `clear()`，防止按键卡住。

### 4.2 两种模式与战役推进

`World` 中的 `GameMode` 决定关卡来源：

* `startCampaign()`：清空运行状态，创建玩家，加载第 1 个区域；
* `startEndless()`：创建玩家并调用 `beginEndlessWave(1)`；
* `loadCampaignLevel()`：切换掩体、主题色、波次和 HUD 数据，并清除上一区域残留的敌人、子弹、粒子和补给；
* `beginEndlessWave()`：生成无尽波次、应用属性倍率、轮换场地，并重置玩家位置。

战役每个区域固定有两波。`completeWave()` 负责清空敌方子弹、生成补给、加分，并将阶段切换到 `CLEARING`。在休整计时结束后：

* 如果当前区域还有下一波，波次加一并进入 `PREPARING`；
* 如果当前区域已经完成，进入 `beginUpgrade()`，等待玩家从三张卡中选择。

无尽模式在每一波清空后都直接进入 `beginUpgrade()`。

### 4.3 强化选择的实现

强化流程分成三部：

1. `World.beginUpgrade()` 随机生成三个不同的 `Upgrade`，设置 `upgradePending = true`，进入 `REWARD` 阶段；
2. `GamePanel` 检测到 `world.isUpgradePending()` 后把窗口状态切换为 `UPGRADE`，暂停世界更新，显示强化卡；
3. 玩家选择后调用 `world.chooseUpgrade(index)`，由 `Player.applyUpgrade()` 应用效果，再由 `World` 决定进入下一区域、下一波或胜利。

`Player` 中的强化属性使用乘法叠加：

```java
case DAMAGE:
    damageMultiplier \*= 1.15;
    break;
case VITALITY:
    maxHealth += 20;
    heal(20);
    break;
case FIRE\_RATE:
    fireRateMultiplier \*= 1.08;
    break;
case ARMOR:
    damageTakenMultiplier \*= 0.92;
    break;
```

这种写法使不同强化之间可以互相放大，例如“高射速 + 穿甲弹头”会比单独拿其中一个更强。射击冷却和换弹时间分别通过 `Weapon.fire(cooldownScale)` 和 `Weapon.startReload(speedMultiplier)` 接受倍率，不需要为每把武器复制一套改造逻辑。

### 4.4 射击与弹道

玩家开火时，从角色中心向外 7 像素处生成子弹，而不是直接在枪口外生成。这样贴脸敌人不会落在“玩家中心”和“枪口”之间，避免近距离打不中的问题。

子弹碰撞使用线段与圆的距离，而不是只判断当前位置：

```java
public static boolean segmentCircle(double x1, double y1, double x2, double y2,
                                    double cx, double cy, double radius) {
    return Line2D.ptSegDistSq(x1, y1, x2, y2, cx, cy) <= radius \* radius;
}
```

步枪子弹速度约为 1100 像素/秒，如果只检测当前位置，一帧可能已经越过较薄的目标。记录上一帧位置并使用线段检测后，高速子弹仍然能正确命中。

盾卫的受伤接口额外接收攻击方向，由 `Aegis.damage(amount, impactDirection)` 判断是否从正面命中。护盾开启且攻击来自正面时，伤害降到 35%；护盾过载或从侧后方攻击时按正常伤害计算。

### 4.5 敌人 AI 与新增行为

所有敌人共享 `Enemy` 基类，负责生命、血条、接触冷却、击退和局部绕障。具体行为由子类实现：

* `Runner`：追踪玩家并叠加轻微摆动；
* `Shooter`：保持射击距离，有视线时蓄力；
* `Tank`：缓慢逼近，高生命高接触伤害；
* `Charger`：远距离蓄力，锁定方向后高速冲刺；
* `Aegis`：护盾开启和过载交替，自身转向速度有限；
* `Sniper`：远离玩家，用红色瞄准线提示 0.9 秒，再发射高速子弹；
* `Commander`：在扇形和环形弹幕之间交替；
* `Overlord`：扇形、环形和五轮螺旋弹幕，低生命时缩短攻击间隔。

敌人每帧计算期望速度，再叠加邻近敌人的分离速度。移动时先用 x/y 轴滑动，如果两个方向都被挡住，就沿掩体切线绕行并维持 0.9 秒方向，避免在拐角处反复抖动。

### 4.6 无尽难度缩放

`EndlessDirector` 负责生成波次和提供倍率。敌人创建后调用：

```java
enemy.scaleStats(healthScale, speedScale, damageScale);
```

其中生命、速度和接触伤害分别缩放。敌方子弹伤害则在 `World.spawnEnemyBullet()` 中统一乘以 `enemyDamageMultiplier`，因此新的敌人类型不需要各自处理无尽难度。

无尽波次按照“预算 + 单位上限”的方式生成，避免高波次一次生成过多敌人导致画面和碰撞计算失控。第 5、10 波等节点插入 Boss，使无尽模式在持续压力之外有阶段性的高潮。

### 4.7 场景、HUD 与视觉

`GameRenderer` 负责所有非实体界面的绘制。项目没有使用外部贴图，角色和场景由基本图形组合而成：

* 玩家：圆形躯干、肩甲、枪管、随移动相位摆动的脚部；
* 近战兵：菱形外壳、双爪和红色核心；
* 枪手：紫色六边形外壳、蓄力射线和枪口；
* 重装兵：履带、八边形装甲和双层血条；
* 冲锋兵：黄色楔形装甲和冲刺尾迹；
* 盾卫：蓝色装甲和动态弧形护盾；
* 狙击兵：细长枪管、瞄准红线和白色核心；
* 指挥官：红色重装环、金色核心和独立 Boss 血条；
* 终焉核心：旋转齿轮环、金色核心和狂暴状态光晕。

场地包含网格、中心标线、掩体、主题色、边缘暗角和浮动尘埃。六个区域使用不同的强调色，进入无尽模式后每一波会轮换一个区域的布局。

HUD 显示生命、冲刺、强化数量、区域、波次、剩余目标、分数和 Boss 血量。强化界面会显示当前构筑的数值，结算界面根据模式显示“到达区域”或“到达波次”。

### 4.8 最高记录与失焦处理

`SaveData` 分别保存：

* 战役最高分、战役最高区域；
* 无尽最高分、无尽最高波次。

记录写入用户目录，避免污染仓库。窗口失焦时 `GameFrame` 调用 `GamePanel.onWindowDeactivated()`，如果处于战斗状态就自动暂停；同时输入状态清空，防止 Alt+Tab 后角色持续移动。

## 五、程序的运行与结果

### 5.1 测试环境

|项目|值|
|-|-|
|操作系统|Windows 11|
|JDK|Oracle JDK 21.0.12|
|编译目标|Java 17|
|构建方式|`javac --release 17` + `jar`|
|窗口尺寸|1024 × 680|
|构建产物|`build/GunfireBreakout.jar`|

构建命令 `build.bat` 实测可以生成 jar，`Main-Class` 为 `com.gunfire.Main`。

### 5.2 运行截图

主菜单和模式选择：

!\[主菜单](docs/images/menu.png)

战役第五区域 Boss 战：

!\[战役截图](docs/images/gameplay.png)

区域完成后的三选一强化：

!\[强化选择](docs/images/upgrade.png)

无尽模式第 10 波：

!\[无尽模式](docs/images/endless.png)

最终通关结算：

!\[通关结算](docs/images/victory.png)

操作说明：

!\[操作说明](docs/images/help.png)

### 5.3 功能测试

|编号|测试内容|操作|预期结果|实际结果|
|-|-|-|-|-|
|1|启动与主菜单|运行 jar|显示两个模式卡片，无报错|通过|
|2|模式选择|按 1 / 2，或点击卡片|分别进入战役/无尽|通过|
|3|玩家移动|WASD|八方向移动，边界和掩体不可穿越|通过|
|4|瞄准与射击|鼠标移动、按住左键|角色朝向鼠标，准星与弹道一致|通过|
|5|三把武器|1/2/3、滚轮|武器切换，HUD 同步，换枪冷却正常|通过|
|6|强化生效|选择伤害/生命/射速等|数值和战斗表现立即改变|通过|
|7|区域奖励|完成区域第 2 波|出现 3 张不同强化卡|通过|
|8|胜利条件|完成第六区域并选择强化|显示通关结算|通过|
|9|无尽模式|连续清空波次|波次持续增加，每波都有三选一|通过|
|10|冲刺|Space|短距离高速移动，期间无敌|通过|
|11|冲锋兵|靠近等待蓄力|冲刺前有明显预警，可侧移躲避|通过|
|12|盾卫|正面射击、侧面绕射|正面有减伤，护盾熄灭或侧后方可正常伤害|通过|
|13|狙击兵|看到红线后躲入掩体|子弹被掩体阻挡|通过|
|14|最终 Boss|第五、第六区域|出现对应 Boss 血条和弹幕|通过|
|15|存档|刷新记录后重启|两个模式的记录分别保留|通过|
|16|暂停|Esc / P，切换窗口|游戏暂停，失焦自动暂停|通过|

### 5.4 自动化回归结果

开发过程中使用了临时的自动输入程序。为了单独验证流程，脚本会在测试期间固定玩家生命值，避免随机失误导致流程测试中断。

**战役测试：**

* 完成 6 个区域；
* 跑通 12 个波次与 2 个 Boss；
* 击杀全部 96 个敌人；
* 完成 6 次三选一强化；
* 最终分数 35,350；
* 正确触发最终胜利。

**无尽测试：**

* 清空 12 个波次，进入第 13 波；
* 击杀 107 个敌人；
* 完成 12 次强化选择；
* 第 5 波和第 10 波分别触发指挥官和终焉核心；
* 分数 33,230，无异常崩溃。

这些脚本使用固定生命值，因此只用于验证流程和数值边界，不代表正常玩家的生存能力。正常游玩时，玩家需要依靠走位、冲刺、掩体和强化组合来存活。

### 5.5 性能观察

使用离屏画布进行了 600 帧的“更新 + 绘制”基准测试（1024 × 680，包含终焉核心 Boss 场景），平均每帧约 14.5 ms，低于 60 FPS 所需的 16.7 ms 帧预算。在场景敌人较多、粒子较密集时仍然保持可玩帧率。

### 5.6 开发中遇到的问题

**问题一：贴脸敌人打不中。**  
最初子弹从枪口位置生成。玩家和敌人贴在一起时，敌人可能位于角色中心与枪口之间，子弹生成出来后已经越过了敌人。把子弹生成点改到角色中心向外 7 像素的位置后，视觉上仍保留枪口火光，但命中检测不再漏掉近身目标。

**问题二：敌人卡在掩体角。**  
最早只做 x/y 轴滑动，敌人被推向矩形拐角时会同时被两个轴挡住。后来加入绕障状态：检测到有效位移不足时，沿掩体的切线方向移动，并维持 0.9 秒。新的六个区域掩体布局更复杂，因此这一机制尤其重要。

**问题三：盾卫的护盾过强。**  
最初的盾卫一直面向玩家，正面护盾等于常驻减伤，玩家只能硬打。后来改成护盾周期性过载，并降低盾卫的转向速度，让玩家既可以等护盾关闭，也可以主动绕到侧面。

**问题四：无尽模式后期限入无限刷血。**  
如果只按波次线性增加敌人，玩家拿到多次强化后很快会无敌；如果无限提高生命倍率，又会变成纯粹的血量海绵。最后采用“数量预算 + 生命/伤害倍率上限”的组合，并增加 Boss 波次，在可玩性和挑战性之间做了折中。

**问题五：强化界面会继续计时。**  
一开始奖励界面仍让世界更新，玩家可能被残留子弹击杀。后来增加 `GameState.UPGRADE`，在 `World` 进入 `REWARD` 阶段后停止整个战斗更新，玩家选完卡才继续。

**问题六：中文字体显示成方块。**  
菜单底部的操作提示使用了等宽字体，中文被渲染成方块。之后统一了中文字体获取逻辑，并让 `drawKeycap` 根据文本是否包含非 ASCII 字符选择字体。

**问题七：窗口切换导致按键卡住。**  
Alt+Tab 后 `keyReleased` 可能不会触发，角色会持续移动。最终在窗口失焦和 KeyListener 失焦时都清空输入，并自动暂停。

## 六、结果分析与讨论

### 6.1 完成度

本次扩展完成了以下目标：

* 六个有独立场景和主题色的战役区域；
* 每关结束后三选一强化，且强化会真实改变战斗数值；
* 4 种新敌人和 1 个最终 Boss；
* 拥有独立入口、无尽波次和难度缩放的无尽模式；
* 分模式的最高分与最高进度存档；
* 适配战役、无尽和强化流程的新 HUD、菜单与结算界面。

战役模式一局约包含 96 个敌人，完整流程按玩家熟练度大约需要 20–30 分钟。无尽模式的单波时间会随玩家构筑和敌人强度变化，测试脚本在第 10 波的 Boss 战中耗时最长。

### 6.2 难度与平衡

强化系统显著改变了后期体验。如果玩家选择多个伤害和射速强化，可以在中距离快速击破射手和狙击兵；如果选择生命、护甲和吸血，则更适合在掩体间慢慢消耗。不同方向都能通关，但侧重点不同。

难度主要通过以下方式递进：

* 敌人数量增加，接触伤害叠加概率变大；
* 射手、狙击兵和盾卫要求玩家同时处理位置、视线和护盾窗口；
* Boss 战将玩家从普通掩体对射拉回到持续移动和躲弹；
* 无尽模式每波增加生命和伤害，迫使玩家利用强化、补给和场地保持优势。

自动化测试验证了全部流程可完成，但固定生命的脚本不能证明正常玩家的难度曲线完全合适。实际游玩中，第一次进入第 5、6 区域可能需要多次尝试。

### 6.3 项目不足

1. **没有声音。**  
这是最明显的不足。没有枪声、爆炸和命中声，战斗反馈会弱一些，也会影响演示视频的表现。
2. **地图仍是固定布局。**  
每个区域只有一张固定掩体图，虽然无尽模式会循环切换，但长时间游玩后仍会熟悉。
3. **强化没有稀有度和协同提示。**  
目前随机抽 3 个强化，没有稀有度、流派标签或组合预览，玩家需要自己判断收益。
4. **敌人绕障仍是局部规则。**  
对六个区域的简单矩形掩体已经足够，但换成更复杂的地图时需要 A\* 或导航网格。
5. **固定窗口尺寸。**  
没有根据屏幕分辨率缩放，也没有全屏选项。
6. **测试主要是临时脚本。**  
没有引入 JUnit 等测试框架，逻辑测试主要依赖自动输入脚本和人工操作。正式项目应该把碰撞、强化和记录读写拆成可单元测试的模块。
7. **局外成长有限。**  
战役和强化都只在本局内生效，重开后会重置。没有永久解锁、角色或武器升级，重复游玩动力主要来自挑战更高分。

### 6.4 可以继续改进的方向

* 加入音乐和音效，并使用合法来源或自己合成的波形；
* 给每个区域增加更多波次和随机事件，例如空投、精英怪或限时挑战；
* 为强化增加稀有度、流派标签和组合效果；
* 使用 A\* 或导航网格改善复杂地图中的敌人寻路；
* 加入局外解锁：新武器、角色皮肤、难度词条；
* 增加键位设置、鼠标灵敏度、音量和屏幕缩放；
* 将测试拆成 JUnit 单元测试，并为关卡数据增加自动校验；
* 增加每日挑战或固定种子的竞速模式。

### 6.5 个人体会

这次扩展让我感受到“内容量”和“可维护性”之间的张力。新增关卡本身只是数据，但要让关卡、敌人、强化、HUD、存档和界面状态一起工作，需要不断梳理状态边界。例如强化界面出现时，世界必须停下来；选择后又要正确进入下一关；Boss 死后，残余敌人仍然要清空；无尽模式每一波还要更新掩体和难度。

我也刻意没有引入数据库、网络或第三方引擎，而是继续使用 Java Swing 和 Java2D。项目从最初 5 个波次的小游戏，扩展成拥有两种模式、6 个区域、8 类敌人和 10 种强化的完整作品。这个过程比单独写一个功能更能锻炼结构设计能力。

## 七、参考文献

\[1] Oracle. Trail: Creating a GUI With Swing — Performing Custom Painting\[EB/OL]. https://docs.oracle.com/javase/tutorial/uiswing/painting/, 访问于 2026-12-04.

\[2] Oracle. Trail: Creating a GUI With Swing — Concurrency in Swing\[EB/OL]. https://docs.oracle.com/javase/tutorial/uiswing/concurrency/, 访问于 2026-12-04.

\[3] Oracle. Java 2D API\[EB/OL]. https://docs.oracle.com/javase/8/docs/technotes/guides/2d/, 访问于 2026-12-04.

\[4] NYSTROM R. Game Programming Patterns\[M]. Genever Benning, 2014. https://gameprogrammingpatterns.com/.

\[5] REYNOLDS C W. Flocks, Herds and Schools: A Distributed Behavioral Model\[C]//Proceedings of SIGGRAPH '87. 1987: 25-34. DOI: 10.1145/37401.37406.

\[6] SWINK S. Game Feel: A Game Designer's Guide to Virtual Sensation\[M]. Burlington: Morgan Kaufmann, 2008.

\[7] FULLERTON T. Game Design Workshop: A Playcentric Approach to Creating Innovative Games\[M]. 4th ed. Boca Raton: CRC Press, 2018.

\[8] CSIKSZENTMIHALYI M. Flow: The Psychology of Optimal Experience\[M]. New York: Harper \& Row, 1990.

\[9] JUUL J. The Art of Failure: An Essay on the Pain of Playing Video Games\[M]. Cambridge: MIT Press, 2013.

\[10] SCHELL J. The Art of Game Design: A Book of Lenses\[M]. 3rd ed. Boca Raton: CRC Press, 2019.

\[11] GitHub Docs. About READMEs\[EB/OL]. https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-readmes, 访问于 2026-12-04.

## 八、源代码、注释与原创说明

### 8.1 源代码入口

* 程序入口：[`Main.java`](src/main/java/com/gunfire/Main.java)
* 窗口和循环：[`GameFrame.java`](src/main/java/com/gunfire/GameFrame.java)、[`GamePanel.java`](src/main/java/com/gunfire/GamePanel.java)
* 核心世界：[`World.java`](src/main/java/com/gunfire/World.java)
* 关卡数据：[`LevelCatalog.java`](src/main/java/com/gunfire/LevelCatalog.java)、[`LevelDefinition.java`](src/main/java/com/gunfire/LevelDefinition.java)、[`WaveDefinition.java`](src/main/java/com/gunfire/WaveDefinition.java)
* 无尽模式：[`EndlessDirector.java`](src/main/java/com/gunfire/EndlessDirector.java)
* 强化系统：[`Upgrade.java`](src/main/java/com/gunfire/Upgrade.java)、[`Player.java`](src/main/java/com/gunfire/entity/Player.java)
* 玩家和武器：[`Player.java`](src/main/java/com/gunfire/entity/Player.java)、[`Weapon.java`](src/main/java/com/gunfire/entity/Weapon.java)、[`WeaponType.java`](src/main/java/com/gunfire/entity/WeaponType.java)
* 敌人：[`Enemy.java`](src/main/java/com/gunfire/entity/Enemy.java)、[`Runner.java`](src/main/java/com/gunfire/entity/Runner.java)、[`Shooter.java`](src/main/java/com/gunfire/entity/Shooter.java)、[`Tank.java`](src/main/java/com/gunfire/entity/Tank.java)、[`Charger.java`](src/main/java/com/gunfire/entity/Charger.java)、[`Aegis.java`](src/main/java/com/gunfire/entity/Aegis.java)、[`Sniper.java`](src/main/java/com/gunfire/entity/Sniper.java)、[`Commander.java`](src/main/java/com/gunfire/entity/Commander.java)、[`Overlord.java`](src/main/java/com/gunfire/entity/Overlord.java)
* 绘制：[`GameRenderer.java`](src/main/java/com/gunfire/render/GameRenderer.java)
* 存档：[`SaveData.java`](src/main/java/com/gunfire/SaveData.java)
* 构建脚本：[`build.bat`](build.bat)、[`build.sh`](build.sh)、[`run.bat`](run.bat)、[`run.sh`](run.sh)

所有源码均包含类级或方法级中文注释，关键算法（线段碰撞、波次切换、绕障、强化应用、存档）附近有额外说明。README 的章节组织和图片引用方式参考了 GitHub 的 README 指南\[11]。

### 8.2 原创说明

本项目除 Java SE 标准库外没有引入任何第三方库，也没有使用外部图片、音频或字体文件。游戏中的角色、场景、粒子、HUD、菜单、强化卡和结算界面均由 Java2D 绘制。

项目中的代码、界面布局和本文档为本课程项目独立完成。玩法设计参考了文末列出的公开游戏和设计资料，但没有复制任何游戏的源代码、资源文件或关卡数据。

如果后续在项目中加入他人代码或公开素材，会在 README 和对应源文件中标注作者、来源和许可证，并明确说明修改部分。

## 九、项目提交记录

项目按开发阶段分多次提交到 Git：

1. 搭建项目结构、输入状态与基础数据层；
2. 实现玩家、武器、敌人、子弹和初始五波战斗流程；
3. 完成窗口、HUD、菜单、帮助和结算界面；
4. 补充初始版本的构建脚本、运行截图与项目文档；
5. 扩展为六区域战役、三选一强化、新敌人类型和无尽模式；
6. 更新 v2.0 运行截图、构建脚本与项目说明文档；
7. 补充韩语版项目报告，方便韩语阅读。

仓库中不包含构建产物、IDE 配置和本地存档，这些内容已写入 `.gitignore`。

