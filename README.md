# 毛球日记 · PawDiary

《Android 移动应用开发》期末项目（第 1 组）：给养宠家庭用的轻量健康小本。

- 包名：`com.xiaojunke.pawdiary`
- 工具链：AGP 9.3.0 / Gradle 9.5.0 / JDK 21 / compileSdk 37 / minSdk 26
- 技术栈：Kotlin + Jetpack Compose + Material 3 + Navigation Compose + ViewModel/StateFlow + SQLiteOpenHelper + Retrofit/OkHttp + DataStore/SharedPreferences + Coil

## 当前进度

| 阶段 | 内容 | 状态 |
|---|---|---|
| P0 | 工程骨架：4 Tab 路由与占位页、暖橙主题、中英字符串、6 张表的 `DbHelper` 与 5 个 model、分包与字符串前缀约定 | 已完成，可构建运行 |
| P1 | 首页宠物档案 + 今日护理；健康提醒 + 体重；能不能吃 + 安抚电台；登录 / 我的 / 设置 | 待各模块负责人并行开发 |
| P2 | 登录门与本地回退、电台前台服务 + 通知栏、搜索筛选、多语言与主题补全、联调 | 待开始 |
| P3–P4 | 单元测试、截图、调试包；期末报告与答辩 PPT | 待开始 |

完整规划见仓库上一级目录的 `规划/毛球日记-项目规划.md`（精简版 v2.0）。

## 构建与运行

```bash
cd PawDiary
./gradlew :app:assembleDebug          # 调试包：app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:testDebugUnitTest      # 单元测试
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n com.xiaojunke.pawdiary/.MainActivity
```

## 代码结构（P0）

```
app/src/main/java/com/xiaojunke/pawdiary/
├─ PawApplication.kt              应用入口（P1 在此接入 AppContainer）
├─ MainActivity.kt                单 Activity，只做 setContent
├─ data/
│  ├─ model/                      User、Pet、Reminder、WeightRecord、Food（表结构在 P0 冻结）
│  └─ local/DbHelper.kt           建 pawdiary.db：user、pet、care_log、reminder、weight_record、food + 索引
├─ ui/
│  ├─ theme/                      Color.kt、Theme.kt（暖奶油底 + 珊瑚橙，深浅两套）
│  ├─ navigation/                 Routes.kt（全部路由常量）、MainScaffold.kt（底栏 + NavHost）
│  ├─ common/PlaceholderScreen.kt 占位页
│  ├─ home/  health/  tools/  mine/  login/   各页面目录（P0 为占位页）
├─ service/                       安抚电台（P1）
└─ util/                          DateUtils 等（P1）
```

## 分工与归属

| 成员 | 学号 | 负责 | 主要目录 | 字符串前缀 |
|---|---|---|---|---|
| 肖隽可 | 2024120630 | 项目搭建、登录注册、我的与设置、路由总装 | `ui/login`、`ui/mine`、`ui/navigation`、`data/remote`、`data/repo/AuthRepository` | `login_`、`mine_`、`common_` |
| 付朝炜 | 2024120805 | 首页、宠物档案、今日护理打卡 | `ui/home`、`ui/pet`、`data/repo/PetRepository`、`PetDao`/`CareDao` | `home_`、`pet_` |
| 沈世涛 | 2024070923 | 健康提醒、体重记录 | `ui/health`、`data/repo/ReminderRepository`、`WeightRepository`、`ReminderDao`/`WeightDao` | `remind_`、`weight_` |
| 龚晨曦 | 2024120511 | 能不能吃、安抚电台 | `ui/tools`、`ui/food`、`ui/radio`、`service/`、`FoodDao`、`FoodSeeder` | `food_`、`radio_`、`tools_` |

约定：

- 只改自己的目录与对应 DAO / Repository；公共文件（`MainScaffold.kt`、`Routes.kt`、`strings.xml`、`values-en/strings.xml`）改前先在群里说一声，或交给肖隽可统一合并。
- 新增中文字符串必须同步补 `values-en/strings.xml`。
- 表结构与 model 已冻结：只加字段不改名；`DbHelper` 改表要同时处理 `onCreate` 与 `onUpgrade` 并升级 `DB_VERSION`。
- 二级页（`login`、`petEdit`、`reminderEdit`、`foods`、`foodDetail/{foodId}`、`radio`）在 `Routes.kt` 已定好名字；`MainScaffold` 里 `showBottomBar` 只对 4 个 Tab 为 true，二级页会自动收起底栏。

## 已知限制（P0）

- 登录门未接：启动直接进主界面，“我的 → 打开登录页”是占位页。
- 桌面图标暂用 Android 默认图标，P2 统一换。
