# JCK - Pinduoduo Cracked Version

## Project Overview

JCK is a cracked version project targeting the Pinduoduo Android application. This project includes a modified version of the original app, with additional functional modules and debugging tools integrated.

## Main Features

### Core Modules

- **AliveModule** - Persistence module to ensure the app remains active in the background
- **AuthService** - Authentication service providing account verification functionality
- **EventTrigger** - Event trigger for initiating various system events
- **IDBHandle** - Database operation handling module
- **FileProviderV2** - File provider component

### Utility Modules

- **InjectNativeLibraryTool** - Native library injection tool
- **SerialChecker** - Serial number validation tool
- **FileDownloader** - File downloader with support for resumable downloads
- **FileServer** - HTTP file server based on NanoHTTPD

### Debugging Features

- Enable App Store debugging tools
- Enable Intent debugging tools
- Enable MTK Emulator debugging tools
- Read BuildProp information
- Execute system shell commands
- APK installation functionality

## Technology Stack

- **Framework**: AndroidX + Material Design Components
- **HTTP Server**: NanoHTTPD 2.2.0
- **Build Tool**: Gradle
- **Target SDK**: 27+

## Usage Instructions

### Installation

1. Ensure your device has "Unknown Sources" installation permission enabled
2. Directly install the compiled APK file

### Permission Requests

Upon launch, the app requests necessary system permissions, including:
- Storage access permission
- Phone state read permission
- Device information retrieval permission

### Using Debugging Tools

Various debugging functions can be accessed via the main interface; simply click the corresponding button to execute the associated operation.

## Project Structure

```
app/
├── src/main/java/com/cfks/fuckzyb/justcrackit/
│   ├── MainActivity.java      # Main interface
│   ├── GlobalApplication.java # Global application configuration
│   ├── SerialChecker.java     # Serial number checker
│   ├── FileDownloader.java    # File downloader
│   └── ...
├── src/main/java/com/tech/pinduoduo_backdoor/
│   ├── AliveModule.java       # Persistence module
│   ├── AuthService.java       # Authentication service
│   ├── EventTrigger.java      # Event trigger
│   └── ...
└── src/main/res/              # Resource files
```

## Build Environment

- Android Studio 3.0+
- Gradle 4.1+
- JDK 1.8+

## Notes

1. This project is intended solely for learning and research purposes.
2. Do not use it for any illegal purposes.
3. Ensure you understand relevant laws and regulations before use.

## Version Information

- **Version**: 1.0
- **Build Type**: Debug/Release
- **Package Name**: com.cfks.fuckzyb.justcrackit

## License

This project is provided solely for learning and research purposes.