# 醒日 · 一日重启人生 (Awakened Day / Life Reset One Day)

[![License](https://img.shields.io/badge/License-Apache_2.0-3B6E52.svg)](./LICENSE)

基于 Dan Koe 文章《How to Fix Your Entire Life in 1 Day》理念打造的原生 Android 应用。
定位为**“身份重塑与人生方向校准手账”**——不是一份装满 20 件事的待办清单，而是用 1 天时间梳理现状、建立个人规则，之后每天聚焦 2–3 件关键小事、随时保持清醒觉察的轻量个人操作系统。

* **桌面应用名**：`醒日`
* **Application ID**：`com.lifereset.oneday`
* **视觉基调**：温润纸感 / 手账日记风（米白纸张 `#FAF6F0`、暖炭黑墨水 `#2C2825`、鼠尾草绿 `#3B6E52`、陶土红 `#B85042`、暖赭石金 `#C48334`）
* **隐私承诺**：纯本地离线存储，**零网络权限、零数据上传**，禁用系统云自动备份。

---

## 1. 下载与安装

前往本仓库右侧的 **[Releases](../../releases)** 页面，下载最新版已签名的 `xingri-app-v1.0.0.apk`（仅约 2.2 MB），在 Android 8.0（API 26）及以上手机中直接安装即可。

---

## 2. 核心使用闭环（1 天启动 + 每天 3 步）

1. **第 1 天 · 「协议」Tab（人生重启日）**
   * **1. 早晨 · 心理挖掘**：3 步向导式引导（直面当前痛苦 → 构建反愿景 → 未来生活切片与新身份宣言），内置 20 分钟专注计时器、参考范例弹窗与紧凑手写纸张拍照留档。
   * **2. 白天 · 打断惯性状态**：重启日自动激活 6 次带随机抖动的轻提醒，帮你抓出无意识刷手机或拖延的瞬间。
   * **3. 晚上 · 制定规则**：自动汇总当天白天觉察，引导浓缩出「一句话反愿景、一句话愿景、1 年核心目标、本月重点攻坚、2–3 件每日固定关键小事与日常底线规则」，一键生成「今日」行动面板（完成后提醒频率自动降回舒适的 3 次/天）。
2. **第 2 天起 · 「今日」Tab（每日行动面板）**
   * **双向锚点与冲动急救（SOS）**：顶部常驻红色反愿景与绿色愿景/新身份宣言；想摆烂或破戒时，点击 **「想摆烂？清醒 15s」** 进入全屏 15 秒呼吸唤醒模式，把冲动拦截在发生前。
   * **年度目标 & 本月重点攻坚**：实时拖动更新本月项目进度，配合「重启第 X 天 + Lv.X 经验进度条」。
   * **今日关键小事 & 专注计时器**：支持 **每日固定模板**（每天醒来自动延续，无需重复录入）；每条小事支持开启 **25 / 45 / 60 分钟专注倒计时**，结束后自动打卡奖励 XP；昨日未完成小事支持「顺延今日」或诚实「归因」（连续推迟 ≥ 2 天标红提醒）。
   * **日常底线规则**：每日打卡「守约 / 破戒」，破戒时弹出简短目的论反思并沉淀至觉察手账。
3. **随时 / 每晚 · 「觉察」Tab（三段式独立视图）**
   * **即时觉察**：收到白天随机提醒或走神时花 60 秒快记，标记方向（走向理想 / 停滞观望 / 滑向厌恶）与是否为旧习惯找借口。
   * **周期复盘**：支持 **每晚复盘**（可顺手定好明日小事）、**7 天审计**、**月末总结（+100 XP）**，到达周期自动高亮待办，点击通知直达本页。
   * **手账档案**：内置 **近 7 天 / 30 天清醒度与鲜活感趋势折线图**（含平均鲜活感、走向理想占比、底线守约率），集中归档全部历史记录与手写照片。
4. **隐私保护与桌面小组件**
   * **4 位 PIN 隐私锁 + 手机指纹/锁屏密码兜底**：离开前台超过 300 秒（5 分钟）自动重新锁定；忘记 PIN 码可通过手机系统指纹/面容/锁屏密码安全验证并重置，绝不锁死丢数据。
   * **一键导出 Markdown**：在「设置」中随时将全部协议、觉察与复盘导出为 `.md` 文件。
   * **纸感桌面小组件**：基于 Jetpack Glance，桌面常驻反愿景、等级进度与今日关键小事，支持直接点击打卡。

---

## 3. 技术栈与项目结构

| 模块 | 技术选型 |
| :--- | :--- |
| **语言与架构** | Kotlin `2.0.21` · 单 Activity + Jetpack Compose + MVVM (`AndroidViewModel` + `StateFlow`) |
| **构建工具** | AGP `8.7.3` · Gradle `8.9` · **JDK 17 或 JDK 21** |
| **SDK 范围** | `compileSdk = 35` · `minSdk = 26` · `targetSdk = 35` |
| **UI 与小组件** | Jetpack Compose BOM `2024.12.01` · Material 3 · Glance `1.1.1` |
| **本地持久化** | Room `2.6.1` (KSP) + `SharedPreferences` |
| **本地提醒** | `AlarmManager` (`setAndAllowWhileIdle`，无需敏感精确闹钟权限) + `BootReceiver` |
| **发布优化** | Release 已开启 R8 代码压缩与资源缩减（APK 体积约 `2.2 MB`） |

```text
app/src/
├── main/
│   ├── AndroidManifest.xml
│   ├── res/                             # 方案 B 自适应图标、浅色状态栏主题、小组件配置
│   └── java/com/lifereset/oneday/
│       ├── MainActivity.kt              # 底部 4 栏导航、300s 后台自动锁屏、通知直达路由
│       ├── data/                        # Room 实体/DAO/数据库、模型枚举、本地偏好
│       ├── notifications/               # 通知渠道、防麻木随机提醒调度、开机恢复
│       ├── ui/
│       │   ├── LifeResetViewModel.kt    # 全局状态、固定小事延续、XP/审计、Markdown 导出
│       │   ├── components/              # 手账卡片、3 页新手引导/指南/范例、SOS/专注计时/PIN 锁
│       │   ├── screens/                 # 今日面板、人生重启日、觉察与复盘、设置与隐私声明
│       │   └── theme/                   # 温和纸感配色与字体系统
│       ├── util/                        # 核心领域纯规则 (DomainRules)、相机拍照工具
│       └── widget/                      # Jetpack Glance 桌面小组件
└── test/                                # 核心领域规则单元测试 (DomainRulesTest)
```

---

## 4. 本地开发与签名构建

### 4.1 环境要求
* **JDK 17 或 JDK 21**
* **Android SDK**（含 API 35 Platform）

### 4.2 运行单元测试与 Debug 构建
```bash
# 运行单元测试
./gradlew testDebugUnitTest

# 构建 Debug APK
./gradlew assembleDebug
```

### 4.3 正式签名 Release 构建
项目默认通过根目录的 `keystore.properties` 读取签名配置（该文件与 `*.keystore` 已加入 `.gitignore`，**切勿提交到仓库**）。

1. 生成签名密钥（如尚未拥有）：
   ```bash
   keytool -genkeypair -v -keystore release.keystore -alias xingri \
     -keyalg RSA -keysize 2048 -validity 10000
   ```
2. 在项目根目录创建 `keystore.properties`：
   ```properties
   storeFile=../release.keystore
   storePassword=你的密钥库密码
   keyAlias=xingri
   keyPassword=你的别名密码
   ```
3. 执行正式打包：
   ```bash
   ./gradlew assembleRelease
   ```
   产物位于：`app/build/outputs/apk/release/app-release.apk`。

---

## 5. 开源协议

本项目基于 **[Apache License 2.0](./LICENSE)** 开源。你可以自由学习、修改与分发，但需保留原始版权与许可声明，修改文件需注明改动，且未经许可不得使用「醒日」名称或商标进行背书。
