# 智能照明与环境记录 · Smart lighting and environmental history

[中文](#中文) · [English](#english) · `Intelligence`

## 中文

通过 TCP 接收温度、光照、运动和告警状态，向设备发送照明与阈值指令。历史记录可以写入本地数据库并查询。

### 运行环境与入口

- Java · Android SDK  `compileSdk 33` · `minSdk 24` · `targetSdk 33`
- Android Gradle Plugin 8.0.2 · Gradle 8.0 · 建议使用 JDK 17 运行 Gradle
- 应用标识  `com.example.home_automation`
- 启动页面  [MainActivity](app/src/main/java/com/example/home_automation/MainActivity.java) · [应用清单](app/src/main/AndroidManifest.xml) · [布局目录](app/src/main/res/layout)
- 相关实现
  - [ServiceConnect](app/src/main/java/com/example/home_automation/dao/ServiceConnect.java) — TCP 连接与数据流
  - [StorageSystemDao](app/src/main/java/com/example/home_automation/dao/StorageSystemDao.java) — 历史记录存取
  - [StorageInfo](app/src/main/java/com/example/home_automation/entity/StorageInfo.java) — 历史记录模型
  - [ChartActivity](app/src/main/java/com/example/home_automation/ChartActivity.java) — 历史与实时图表代码
- 相关组件  SQLite, MPAndroidChart v3.1.0, Gson 2.10.1, RecyclerView 1.2.1
- [模块依赖](app/build.gradle) · [工程配置](settings.gradle) · [Gradle Wrapper](gradle/wrapper/gradle-wrapper.properties)

### 快速开始

1. 用 Android Studio 打开包含 `settings.gradle` 的工程根目录。安装 Android SDK Platform 33，选择上面的 Gradle JDK，并同步依赖。
2. 在工程根目录的 PowerShell 执行 `.\gradlew.bat :app:assembleDebug`，或在 Android Studio 选择 `app` 并运行。
3. 网络部分需要可达的测试 TCP 对端。地址与端口以自己的测试环境为准，手机和电脑可接入同一局域网。

### 操作与验证

在测试网络中填写服务地址与端口。用下方模拟消息验证实时区域，开启存储后再发送历史记录，最后查询本地数据。

#### 最小联调示例

`ServiceConnect` 收到 TCP 文本后由 `MainActivity.DataHandle` 解析。以下为模拟实时上报，可观察温度和光照区域。

```json
{"Server":"yes","Tem":24.5,"Light":320,"State":"0","sport":"0","Date":"12:00:00","Status":"demo","ST_Alarm":"0","Bulb":"0"}
```

把 `Server` 改为 `History` 可检查开启存储后的写入路径。灯光指令使用 `android` 和 `light_ctrl` 字段。测试时用模拟接收端查看请求。

### 版本说明与限制

- ChartActivity 和图表代码都在，但主页面跳转代码被注释。当前演示以实时数据显示和历史列表为主。
- 本机缺少 RecyclerView 1.2.1 / MPAndroidChart v3.1.0 的离线缓存，构建停在依赖解析阶段。联网同步后再验证。

### 参考与来源

本说明依据该版本的源码、资源和构建配置整理。第三方库的版本见模块依赖，许可按各自项目说明执行。

---

## English

Receive temperature, light, motion and alarm state over TCP. Send lighting and threshold commands and store historical readings for local queries.

### Environment and entry point

- Java · Android SDK  `compileSdk 33` · `minSdk 24` · `targetSdk 33`
- Android Gradle Plugin 8.0.2 · Gradle 8.0 · suggested JDK 17 for Gradle
- Application ID  `com.example.home_automation`
- Launcher  [MainActivity](app/src/main/java/com/example/home_automation/MainActivity.java) · [Manifest](app/src/main/AndroidManifest.xml) · [Layouts](app/src/main/res/layout)
- Related code
  - [ServiceConnect](app/src/main/java/com/example/home_automation/dao/ServiceConnect.java) — TCP connection and streams
  - [StorageSystemDao](app/src/main/java/com/example/home_automation/dao/StorageSystemDao.java) — history persistence
  - [StorageInfo](app/src/main/java/com/example/home_automation/entity/StorageInfo.java) — history record
  - [ChartActivity](app/src/main/java/com/example/home_automation/ChartActivity.java) — historical and live chart code
- Components  SQLite, MPAndroidChart v3.1.0, Gson 2.10.1, RecyclerView 1.2.1
- [Module dependencies](app/build.gradle) · [Project settings](settings.gradle) · [Gradle Wrapper](gradle/wrapper/gradle-wrapper.properties)

### Getting started

1. Open the directory containing `settings.gradle` in Android Studio. Install Android SDK Platform 33, select the Gradle JDK above and sync dependencies.
2. Run `.\gradlew.bat :app:assembleDebug` in PowerShell at the project root, or select `app` and run it from Android Studio.
3. For networking, use a reachable TCP test peer with your own address and port. The phone and computer can share a local network.

### Usage and verification

Enter the test server address and port. Try the live message below, enable storage, send a historical record and query the local data.

#### Minimal integration check

`ServiceConnect` receives TCP text and `MainActivity.DataHandle` parses it. Send this synthetic live reading to check the temperature and light fields.

```json
{"Server":"yes","Tem":24.5,"Light":320,"State":"0","sport":"0","Date":"12:00:00","Status":"demo","ST_Alarm":"0","Bulb":"0"}
```

Change `Server` to `History` to inspect persistence with storage enabled. Lighting commands use the `android` and `light_ctrl` fields. Inspect requests with a mock receiver.

### Revision notes and limitations

- ChartActivity exists, but its launch code in the main screen is commented out. Demonstrate the live fields and history list separately.
- The local offline cache lacks RecyclerView 1.2.1 / MPAndroidChart v3.1.0. Dependency resolution stopped the build. Verify after online sync.

### References and attribution

This guide follows the source, resources and build files in this snapshot. See the module dependencies for library versions and consult each upstream project for its license.
