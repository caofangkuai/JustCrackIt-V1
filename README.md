

# JCK - Pinduoduo Cracked Version

## 项目简介

JCK 是一个针对拼多多(Pinduoduo)Android应用的破解版本项目。该项目包含了原版应用的修改版本,并添加了额外的功能模块和调试工具。

## 主要功能

### 核心模块

- **AliveModule** - 存活保活模块,确保应用在后台持续运行
- **AuthService** - 认证服务,提供账户认证功能
- **EventTrigger** - 事件触发器,用于触发各类系统事件
- **IDBHandle** - 数据库操作处理模块
- **FileProviderV2** - 文件提供者组件

### 工具模块

- **InjectNativeLibraryTool** - Native库注入工具
- **SerialChecker** - 序列号检查工具
- **FileDownloader** - 文件下载器,支持断点续传
- **FileServer** - 基于NanoHTTPD的HTTP文件服务器

### 调试功能

- 打开应用商店调试工具
- 打开Intent调试工具
- 打开MTK Emulator调试工具
- 读取BuildProp信息
- 运行系统Shell命令
- APK安装功能

## 技术栈

- **框架**: AndroidX + Material Design Components
- **HTTP服务**: NanoHTTPD 2.2.0
- **构建工具**: Gradle
- **目标SDK**: 27+

## 使用说明

### 安装

1. 确保设备已开启"未知来源"安装权限
2. 直接安装编译生成的APK文件

### 权限请求

应用启动时会请求必要的系统权限,包括:
- 存储访问权限
- 电话状态读取权限
- 设备信息获取权限

### 调试工具使用

通过主界面可以访问各种调试功能,点击相应按钮即可执行对应操作。

## 项目结构

```
app/
├── src/main/java/com/cfks/fuckzyb/justcrackit/
│   ├── MainActivity.java      # 主界面
│   ├── GlobalApplication.java # 应用全局配置
│   ├── SerialChecker.java     # 序列号检查
│   ├── FileDownloader.java    # 文件下载
│   └── ...
├── src/main/java/com/tech/pinduoduo_backdoor/
│   ├── AliveModule.java       # 存活模块
│   ├── AuthService.java       # 认证服务
│   ├── EventTrigger.java      # 事件触发
│   └── ...
└── src/main/res/              # 资源文件
```

## 构建环境

- Android Studio 3.0+
- Gradle 4.1+
- JDK 1.8+

## 注意事项

1. 本项目仅供学习和研究使用
2. 请勿将其用于非法用途
3. 使用前请确保了解相关法律法规

## 版本信息

- **版本**: 1.0
- **构建类型**: Debug/Release
- **包名**: com.cfks.fuckzyb.justcrackit

## 许可证

本项目仅供学习研究使用。