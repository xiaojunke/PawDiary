# 毛球日记 · PawDiary

《Android 移动应用开发》期末项目（第 1 组）：给养宠家庭用的轻量健康小本。

- 包名：`com.xiaojunke.pawdiary`
- 工具链：AGP 9.3.0 / Gradle 9.5.0 / JDK 21 / compileSdk 37 / minSdk 26
- 技术栈：Kotlin + Jetpack Compose + Material 3 + Navigation Compose + ViewModel/StateFlow + SQLiteOpenHelper + Retrofit/OkHttp + DataStore/SharedPreferences + Coil

## 当前进度

| 阶段 | 内容 | 状态 |
|---|---|---|
| P0 | 工程骨架：4 Tab 路由、暖橙主题、中英字符串、6 张表的 `DbHelper` 与 model | 已完成 |
| P1 | 首页宠物档案 + 今日护理；健康提醒 + 体重 + 开销；能不能吃 + 安抚电台；登录 / 注册 / 我的 / 设置 | 已完成 |
| P2 | 登录门与本地回退、电台前台服务 + 通知栏 + 定时 + 耳机广播、提醒闹钟 + 通知、头像相册/拍照、图表、搜索筛选、多语言与主题 | 已完成 |
| P3 | 单元测试（19 条）、模拟器全流程走查、DB 核对、调试包 | 已完成（见“验证记录”） |
| P4 | 期末报告与答辩 PPT、截图包 | 待小组完成 |

## 构建与运行

```bash
cd PawDiary
./gradlew :app:assembleDebug          # 调试包：app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:testDebugUnitTest      # 单元测试（19 条）
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.xiaojunke.pawdiary/.MainActivity
```

## 功能清单

- **登录门**：未登录先进登录页；网络优先调 `https://www.crs811.com/Json/user_login.php`（`username` / `pwd`，3 秒超时，`code` 200 成功 / 401 用户名不存在 / 402 密码错误）；网络通过后把账号补进本地 `user` 表并记“网络”通道；网络拒绝或不可达时回退本地校验（命中记“本地”通道）；注册只写本地；支持“记住密码”回填。
- **首页**：多宠物卡片（左右箭头切换 + 名称胶囊点选）、今日护理 4 项打卡（喂食 / 换水 / 铲屎遛狗 / 梳毛，落库 `care_log`）、最近 3 条提醒、最新体重、四个快捷入口（记体重 / 记一笔 / 能不能吃 / 安抚电台）；无宠物时引导添加。
- **宠物档案**：新增 / 编辑（名字、种类、品种、性别、生日、头像）；相册选图走 `PickVisualMedia`，拍照走 `TakePicture` + `FileProvider`（失败回退相册）；图片统一复制到 `filesDir/avatars/`，库里只存路径；删除宠物级联清理打卡 / 提醒 / 体重 / 开销。
- **健康**：顶部选宠物 + 三个子页签。
  - 提醒：列表按启用优先、到期时间排序；点“完成”写 `last_done_at`，一次性提醒停用、重复提醒把 `due_at` 推到下一周期；新增 / 编辑页可设类型、标题、日期 + 时间、重复周期（一次 / 7 / 30 / 90 / 365 天）、备注、启用开关；保存后用 `AlarmManager.setAndAllowWhileIdle` 排闹钟，到点由 `ReminderReceiver` 发通知，点通知进入健康页。提醒闹钟跟随登录态（`ReminderAlarmSync`）：退出登录取消全部提醒闹钟并撤掉残留的提醒通知（数据库记录保留），登录或启动时只为当前账号启用的提醒重挂；完成提醒后同步重排（重复提醒挂到下一周期）或取消（一次性提醒）闹钟。
  - 体重：最新体重 + 较上次差值、Canvas 自绘折线图（含面积与数据点）、区间说明、全部记录与删除。
  - 开销：本月合计、Canvas 自绘环形图 + 分类占比图例、全部开销与删除；对话框录入金额、分类（5 类）、备注。
  - 首次进入健康页申请 `POST_NOTIFICATIONS`。
- **工具**：能不能吃入口、安抚电台卡片（播放中显示当前音轨与暂停 / 停止快捷按钮）。
- **能不能吃**：`assets/foods.json` 40 条种子数据（首次启动导入只读 `food` 表）；列表支持分类胶囊 + 中英文关键字搜索；详情页显示安全等级徽标（禁食 / 慎食 / 安全）、一句话结论、风险与处理建议。
- **安抚电台**：4 条合成白噪音（雨声 / 海浪 / 篝火 / 呼噜，`res/raw` 循环播放）；`RadioPlayer` 单例持 `MediaPlayer` 与 `StateFlow`；`RadioService` 前台服务（`mediaPlayback`）+ 通知栏（音轨名、暂停/播放、关闭）+ 定时关闭（15 / 30 / 60 分钟，到点自动暂停）+ 耳机拔出自动暂停；页面通过 `bindService` 拿 Binder，界面状态统一订阅 `RadioPlayer.state`。
- **我的**：账号卡片（用户名 + 登录通道）、宠物数 / 健康记录数统计、语言（简体中文 / English，即时切换并持久化）、主题（跟随系统 / 浅色 / 深色）、关于、退出登录。
- **应用图标**：暖珊瑚橙渐变底 + 奶油色爪印，与主色 `#E8633C` 一致；`drawable/ic_launcher_background.xml`、`ic_launcher_foreground.xml`（矢量，落在自适应图标 66dp 安全区内）、`ic_launcher_monochrome.xml`（Android 13+ 主题图标单色层）；`mipmap-anydpi-v26` 为自适应图标，各密度 `mipmap-{m,h,xh,xxh,xxxh}dpi` 放 `ic_launcher.png` / `ic_launcher_round.png` 兼容旧桌面。

## 数据库（`pawdiary.db`，版本 2）

| 表 | 字段 | 说明 |
|---|---|---|
| `user` | id, username(UNIQUE), password, create_time | 本地账号 |
| `pet` | id, username, name, species, breed, gender, birthday, avatar, created_at | 按 `username` 归属 |
| `care_log` | id, pet_id, item_key, date, done_at，UNIQUE(pet_id,item_key,date) | 今日护理打卡 |
| `reminder` | id, pet_id, type, title, due_at, repeat_days, enabled, note, last_done_at, created_at | 健康提醒 |
| `weight_record` | id, pet_id, weight, recorded_at, note | 体重记录 |
| `expense`（v2 新增） | id, pet_id, category, amount, note, spent_at | 开销记录 |
| `food` | id, name, alias, category, safety, summary, detail | 只读种子数据（40 条） |

索引：`idx_pet_user`、`idx_care_log_item`、`idx_reminder_pet`、`idx_weight_pet`、`idx_expense_pet`。
`onUpgrade` 只做加法：v1 → v2 补建 `expense` 表与索引，已有数据不动。

与规划 v1.0 的取舍：P0 已冻结 6 张表与 5 个 model，因此护理项采用固定四项（不建 `care_item`）、提醒完成历史只记 `last_done_at`（不建 `reminder_log`）；仅按需要新增 `expense` 表并把 `DB_VERSION` 升到 2。

## 代码结构

```
app/src/main/java/com/xiaojunke/pawdiary/
├─ PawApplication.kt / AppContainer.kt / MainActivity.kt
├─ data/
│  ├─ SessionStore.kt（DataStore 当前用户与通道）  SettingsStore.kt（语言/主题/记住密码）
│  ├─ local/   DbHelper、UserDao、PetDao、CareDao、ReminderDao、WeightDao、ExpenseDao、FoodDao、FoodSeeder
│  ├─ model/   User、Pet、Reminder、WeightRecord、ExpenseRecord、Food
│  ├─ remote/  AuthApi、LoginResponse
│  └─ repo/    AuthRepository、PetRepository、ReminderRepository、HealthRepository、FoodRepository
├─ service/    RadioPlayer（播放器单例 + StateFlow）、RadioService（前台服务/通知/定时）、ReminderReceiver
├─ util/       DateUtils、AgeCalc、ReminderRules、StatsCalculator、FoodFilter（纯函数）+ ImageStore、ReminderScheduler、NotificationHelper、LocaleHelper
└─ ui/
   ├─ PawDiaryApp.kt / AppViewModel.kt
   ├─ theme/         Color、Theme（浅色 / 深色两套）
   ├─ navigation/    Routes、MainScaffold（4 Tab + 6 个二级页）
   ├─ components/    CommonUi（头像/胶囊/空态/徽标/卡片）、Labels（枚举→文案）、Charts（Canvas 折线/分类条/环形图）
   ├─ login/         AuthViewModel、AuthScreen（LoginScreen + RegisterScreen，AuthFlow 路由）
   ├─ home/          HomeViewModel、HomeScreen
   ├─ pet/           PetEditViewModel、PetEditScreen
   ├─ health/        HealthViewModel、HealthScreen、ReminderEditViewModel、ReminderEditScreen
   ├─ tools/         ToolsScreen
   ├─ food/          FoodsViewModel、FoodsScreen、FoodDetailViewModel、FoodDetailScreen
   ├─ radio/         RadioScreen
   └─ mine/          MineViewModel、MineScreen
app/src/main/assets/foods.json      食物百科种子数据（40 条）
app/src/main/res/raw/               合成白噪音 rain / waves / fire / snore
app/src/main/res/xml/file_paths.xml FileProvider 可共享目录（avatars/）
app/src/test/java/.../util/         5 个测试类，19 条用例
```

## 分工与归属

| 成员 | 学号 | 负责 | 主要目录 | 字符串前缀 |
|---|---|---|---|---|
| 肖隽可 | 2024120630 | 项目搭建、登录注册、我的与设置、路由总装、会话/主题/语言 | `ui/login`、`ui/mine`、`ui/navigation`、`data/remote`、`AuthRepository`、`SessionStore`、`SettingsStore` | `login_`、`mine_`、`setting_`、`common_` |
| 付朝炜 | 2024120805 | 首页、宠物档案、今日护理打卡、头像相册/拍照 | `ui/home`、`ui/pet`、`PetRepository`、`PetDao`/`CareDao`、`ImageStore` | `home_`、`pet_` |
| 沈世涛 | 2024070923 | 健康提醒、体重、开销、图表、提醒通知 | `ui/health`、`ReminderRepository`、`HealthRepository`、`ReminderDao`/`WeightDao`/`ExpenseDao`、`ReminderReceiver`、`ReminderScheduler` | `health_`、`remind_`、`weight_`、`expense_` |
| 龚晨曦 | 2024120511 | 能不能吃、安抚电台、食物种子数据 | `ui/tools`、`ui/food`、`ui/radio`、`service/`、`FoodDao`、`FoodSeeder`、`assets/foods.json`、`res/raw` | `food_`、`radio_`、`tools_` |

约定沿用：只改自己的目录与对应 DAO / Repository；公共文件（`MainScaffold.kt`、`Routes.kt`、`strings.xml`、`values-en/strings.xml`、`AppContainer.kt`）改前先在群里说；新增中文字符串必须同步补 `values-en/strings.xml`；表结构只加字段不改名，改表同时处理 `onCreate` 与 `onUpgrade` 并提升 `DB_VERSION`。

## 验证记录（2026-12-19，Pixel_8 模拟器 API 35）

- `./gradlew :app:assembleDebug` 成功；`./gradlew :app:testDebugUnitTest` 19 条全部通过（AgeCalc / DateUtils / ReminderRules / StatsCalculator / FoodFilter）。
- 注册 `crs` 自动登录（本地通道）→ 添加宠物 Mimi → 勾选“喂食”显示 1/4；杀进程重启后登录态与打卡仍在。
- 记体重 4.2 → 4.5：显示“最新体重 4.5 kg / 较上次 +0.3 kg / 区间 4.2 ~ 4.5 kg”，折线图两点连线。
- 记开销 12.5（医疗保健）+ 30（主粮零食）：本月合计 ¥42.50，分类 71% / 29%，环形图正常。
- 新建 02:04 到期提醒 → 到点收到通知（标题 `Deworm`、正文 `Mimi · 驱虫`）；点通知直接进入健康页；点“完成”后数据库 `enabled=0`、`last_done_at` 非空、列表显示“已完成”。
- 能不能吃：搜索 `apple` 命中苹果，详情页展示安全横幅、一句话结论与详细说明。
- 安抚电台：播放后出现前台通知（`radio_playback`，含暂停/关闭两个动作）；切到“海浪”不叠加；暂停/停止状态正确，停止后前台通知移除；定时 15 分钟可设置。
- 我的：语言切到 English 后界面即时变英文，切回简体中文正常；深色主题生效；退出登录后再登录会自动回填记住的账号密码（通道“本地”）。
- 数据库拉取核对：`user/pet/care_log/reminder/weight_record/expense/food` 7 张表与 5 个索引齐全，`food` 40 行。
- 头像：相册选择器（PhotoPicker）与系统相机（`CaptureActivity`）均能通过 FileProvider 正常唤起；未在本次自动化中实际选图/拍照落盘，需人工在模拟器点一遍。
- 登录边界实测：空用户名 / 空密码分别提示“用户名不能为空”“密码不能为空”并标红输入框；重复注册提示“这个用户名已经被注册了”；本地已有 `crs` 输错密码提示“密码错误”（修复前误报离线且本地无账号）；取消勾选“记住密码”后 `settings.xml` 中账号密码键立即删除，随后登录并退出不再回填；退出登录时正在播放的安抚电台停止，电台通知与 `RadioService` 均被清理。
- 提醒与登录态联动实测（应用 uid `u0a219` 未出现在 `Pending alarms per uid` 即视为未挂闹钟）：`crs` 新增 02:40 到期提醒后 `dumpsys alarm` 出现 `REMINDER_3`；退出登录后 uid 从待触发列表消失、通知 0 条、库中 `enabled` 仍为 1；注册并登录 `bob` 后仍无该 uid 的闹钟（不误挂上一账号提醒）；重新登录 `crs` 后待触发列表恢复 `u0a219:1`，已过期的 `Deworm` 立即补发通知，`SwitchTest` 到点（亮屏后）正常送达；标记 `DoneTest` 完成后 `enabled=0`、`last_done_at` 非空且闹钟即时取消。
- 应用图标实测：重装后桌面 Dock 出现橙色爪印图标（无障碍名称 `PawDiary`，中文系统下为“毛球日记”），点击可正常拉起 `MainActivity`；自适应图标在各形状遮罩下居中无裁切，旧模板绿底网格图标与 `.webp` 已移除。

## 已知限制

- 设备重启后闹钟本身不恢复（未加 `BOOT_COMPLETED`），下次启动应用登录后由 `ReminderAlarmSync.armForUser` 按当前账号重新排程；AlarmManager 用 `setAndAllowWhileIdle` 非精确闹钟，Doze 状态下同一应用 9 分钟内只允许触发一次，可能延迟到亮屏或下一个维护窗口才送达。
- 电台通知与提醒通知文案已按应用语言包一层 Context（与界面一致）；通知渠道名只在首次安装时创建一次。
- 白噪音为脚本合成的 6 秒循环素材（非真实录音）；食物百科说明为中文、`alias` 提供英文名，英文界面下详情正文仍为中文。
- 退出登录清 DataStore 会话与登录通道显示，同时停掉安抚电台前台服务并取消全部提醒闹钟、撤掉提醒通知；各账号业务数据与提醒记录保留在本地库，重新登录后恢复排程。密码为教学用途明文存储。
- 应用语言通过 `attachBaseContext` + `recreate()` 实现，切换瞬间有一次重建；系统语言为英文且应用设置为中文时，系统级控件（如通知渠道设置页）跟随应用语言，但权限弹窗等系统 UI 跟随系统。
