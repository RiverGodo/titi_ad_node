TT 广告节点终端（Android）

## 项目简介

本项目是一个运行在 Android 设备上的“梯梯广告节点终端”应用，用于：
- **接入电梯/终端控制板**，采集并处理来自串口、网络等接口的数据；
- **与上位机/平台进行通信**，上报状态、接收下发指令；
- **管理广告或屏幕显示内容**，根据配置/调度策略进行播放或显示控制；
- **监控与告警**，在异常情况下进行告警或记录日志，便于远程维护。

项目整体采用多模块结构：
- `app`：Android 主应用，包含业务逻辑、Service、Activity 等；
- `Common`：通用工具库（如常量、字节处理、二维码工具等）；
- `SerialPortLib`：串口通信 JNI 封装与相关工具类。

## 运行环境

- **操作系统**：Windows / macOS / Linux（用于开发与打包）
- **Android Studio**：建议使用较新的 Android Studio（例如 2022 之后版本）
- **JDK**：JDK 8 或兼容版本
- **Gradle**：使用项目自带的 `gradlew`/`gradlew.bat` 即可，无需单独安装
- **Android 设备**：一台支持串口/USB 转串口的 Android 设备（如电梯广告机、安卓盒子等）

## 工程结构概览

- **根目录**
  - `settings.gradle`：包含 `app`、`Common`、`SerialPortLib` 三个模块；
  - `build.gradle`、`gradle.properties`：全局构建配置；
  - `cmd-*.bat`：Windows 下方便开发/打包的命令脚本。

- **app 模块**
  - `src/main/java/com/yhj/titiadnode`：
    - `AdNodeAppContext` / `MyApplication`：应用入口与全局上下文；
    - `logic`：如 `ElevatorManager`、`NettyDataManager`、`SerialPortManager` 等核心逻辑；
    - `network`：HTTP、模拟网络及与主机通信的客户端实现；
    - `service`：后台服务，如 `AdNodeContextService`、`AlarmService`；
    - `thread`：任务线程池、消息处理线程等；
    - `utils`：日志、常量、SharedPreference 工具等；
    - `views`：`MainActivity`、配置页面等界面相关代码。
  - `src/main/res`：布局、图片资源、主题与样式。

- **Common 模块**
  - `com.yhj.common.Utils`：通用工具与常量，例如 `ByteUtil`、`Constants`、`QRCodeBitmapUtils` 等。

- **SerialPortLib 模块**
  - `src/main/cpp`：串口 JNI 的 C++ 实现（`SerialPort.cpp`、`SerialPortJNI.cpp` 等）；
  - `src/main/java/com/yhj/serialportlib`：串口配置、数据实体、回调与线程管理等。

## 快速开始

### 1. 导入项目

1. 打开 **Android Studio**；
2. 选择 **Open**，指向本项目根目录（包含 `settings.gradle` 的目录）；
3. 等待 Gradle 自动同步，下载依赖。

如首次导入速度较慢，可检查：
- 网络代理配置是否正确；
- Gradle 源是否可用（如需，可在 `gradle.properties` 或 `build.gradle` 中配置国内镜像）。

### 2. 配置签名（可选）

如果只是调试运行到本地设备，使用默认的 debug 签名即可；  
如需生成正式发布 APK，请在：
- `app/build.gradle` 中配置 `signingConfigs`；
- 或通过 Android Studio 的 **Build > Generate Signed Bundle / APK...** 向导进行配置。

### 3. 编译与运行

#### 使用 Android Studio

1. 连接开发设备（USB 调试模式已开启）；
2. 在工具栏中选择要运行的模块和目标设备；
3. 点击 **Run** 按钮（绿色三角）；
4. 观察 Logcat 日志，确认应用正常启动，并能进行串口/网络通信。

#### 使用命令行（Windows）

在项目根目录执行：

```bash
gradlew.bat assembleDebug
```

生成的 APK 一般位于：
- `app/build/outputs/apk/debug/`

可手动安装到设备进行测试：

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

（请根据实际模块名称和输出路径进行调整，如有变化以 Gradle 输出为准）

## 串口与网络说明（简要）

- **串口通信**
  - 底层实现位于 `SerialPortLib` 的 C++ 代码与 `SerialPortJNI`；
  - Java 层通过 `SerialPortDataHandle`、`SerialPortThreads` 等类进行读写与回调处理；
  - 业务层由 `SerialPortManager`、`SerialPortProxy` 进行封装和协调。

- **网络通信**
  - HTTP 请求工具位于 `OkHttpUtils` 与 `INetCallBack` 等类中；
  - 与主机或平台的专用协议在 `network/Simulate`、`ToHostClient` 下实现；
  - 部分消息格式定义可能使用 `proto` 文件（在 `Simulate` 目录中）。

## 常见问题（FAQ）

- **Q：Gradle 构建失败，提示依赖下载不了？**  
  **A：** 请检查网络，必要时设置代理或更换 Gradle/Maven 源；也可以在公司内网使用统一的私有仓库。

- **Q：串口无法打开或没有数据？**  
  **A：**
  - 确认设备已 root 或具备相应串口访问权限；
  - 检查串口路径、波特率等配置是否与硬件一致；
  - 查看日志（`LogUtils`）中是否有具体报错。

- **Q：应用启动后界面正常，但与电梯控制板没有交互？**  
  **A：** 请检查：
  - 串口线缆是否连接正确；
  - 控制板协议版本是否兼容当前程序；
  - `AdNodeConfig` 中的配置是否正确（如地址、楼层数量、设备 ID 等）。

## 贡献与维护

- **wsq** - 924384288@qq.com

## ☕ 支持作者

如果这个项目对你有帮助，请作者喝杯奶茶吧！

![打赏二维码](https://raw.githubusercontent.com/RiverGodo/gallery/main/pay.png)