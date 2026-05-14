# JustCrackIt - Android 14 优化版本

## 修改内容总结

### 1. Gradle 构建配置更新

#### build.gradle (项目级)
- 升级 Android Gradle Plugin 到 8.2.0
- 升级 Kotlin Gradle Plugin 到 1.9.20
- 更新 Maven 仓库地址（移除已弃用的 bintray/clojars）
- 添加阿里云中央仓库镜像

#### app/build.gradle
- 使用现代 Gradle 语法 (`compileSdk` 替代 `compileSdkVersion`)
- 启用 ViewBinding 支持
- 更新依赖库到最新版本
- 使用 `proguard-android-optimize.txt`

#### gradle.properties
- 添加 UTF-8 编码支持
- 启用 R8 全模式
- 优化构建配置

### 2. Android 14 兼容性

#### AndroidManifest.xml
- 更新存储权限以兼容 Android 14：
  - READ_EXTERNAL_STORAGE 限制到 maxSdkVersion 32
  - 添加 WRITE_EXTERNAL_STORAGE 限制到 maxSdkVersion 28
  - 添加 Android 13 媒体权限
  - 添加 Android 14 部分权限
- 添加网络状态、后台服务等权限
- 添加 FileProvider 配置
- 更新服务前台服务类型

### 3. 下载功能增强

#### FileDownloader.java
- **OkHttp 引擎**：替换旧的 HttpURLConnection
- **自动重试机制**：失败自动重试最多 3 次
- **系统通知栏进度**：下载时显示系统通知栏进度条
- **智能断点续传**：支持 Range 请求
- **线程安全**：使用 ConcurrentHashMap
- **增强的取消机制**：支持随时取消
- **批量管理**：提供 cancelAll() 和 isDownloading()
- **32KB 缓冲区**：提升下载速度

### 4. UI 优化

#### activity_main.xml
- 使用 CoordinatorLayout 替代 LinearLayout
- 使用 NestedScrollView 支持滚动
- 添加 MaterialCardView 卡片布局
- 使用 MaterialButton 替代传统 Button
- 添加图标和分组
- 现代化 Material Design 风格

#### colors.xml
- 更新主题颜色为 Material Design 蓝色系
- 添加新的颜色资源

#### styles.xml
- 更新主题到 Theme.MaterialComponents
- 添加按钮和卡片样式

### 5. 新增资源文件

- `network_security_config.xml`：网络安全配置
- `file_paths.xml`：FileProvider 路径配置

## Android Studio 编译指南

### 环境要求
- Android Studio Hedgehog (2023.1.1) 或更高版本
- JDK 17 或更高版本
- Android SDK API 34
- Gradle 8.2

### 编译步骤

1. 打开 Android Studio
2. File -> Open -> 选择项目根目录
3. 等待 Gradle 同步完成
4. Build -> Rebuild Project
5. Run -> Run 'app' 或 Shift+F10

### 可能遇到的问题

#### 1. Gradle 同步失败
解决方案：
- 检查网络连接
- 在 `gradle.properties` 中启用代理（如果需要）
- 清除 Gradle 缓存：`gradlew clean`

#### 2. JDK 版本不匹配
解决方案：
- File -> Settings -> Build, Execution, Deployment -> Build Tools -> Gradle
- 设置 Gradle JDK 为 JDK 17

#### 3. SDK 版本问题
解决方案：
- Tools -> SDK Manager
- 安装 Android 14 (API 34) SDK

#### 4. 依赖下载失败
解决方案：
- 检查 Maven 仓库配置
- 确保网络可以访问阿里云镜像

## 设备运行要求

- Android 7.0 (API 24) 或更高版本
- 完整兼容 Android 14 (API 34)
- 需要 USB 调试权限
- 需要存储权限（Android 11 以下）
- 需要 MANAGE_EXTERNAL_STORAGE 权限（Android 11+）

## 功能列表

- 测试读取权限
- 打开任意 Intent
- 通过应用商店安装 APK
- 打开 MTK Engineer Mode
- 打开应用商店 Debug 工具
- 注入 liblogan.so
- 执行 System Shell 命令

## 版本历史

### v2.0
- 支持 Android 14
- 增强下载功能（OkHttp、重试、通知）
- 现代化 UI（Material Design）
- 优化构建配置

### v1.0
- 初始版本
- 基本功能实现
