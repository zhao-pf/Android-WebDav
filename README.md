<div align="center">

# WebDAV Client for Android

**一个现代化、功能完整的 Android WebDAV 文件管理器**

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![API](https://img.shields.io/badge/API-23%2B-green?logo=android&logoColor=white)](https://developer.android.com)
[![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk&logoColor=white)](https://openjdk.org)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE.txt)

**[中文](#功能特性)** | **[English](#english-version)**

</div>

---

## 功能特性

- **通用 WebDAV 支持** — 兼容所有 WebDAV 协议服务器（坚果云、NextCloud、群晖、Apache、Nginx 等）
- **完整文件管理** — 浏览、上传、下载、删除、重命名、新建文件夹
- **目录导航** — 点击文件夹进入，返回键返回上级目录
- **安全存储** — 凭据通过 Android Keystore + EncryptedSharedPreferences 加密存储
- **现代架构** — Repository 模式、ExecutorService 线程池、规范的生命周期管理
- **下拉刷新** — SwipeRefreshLayout 刷新文件列表
- **Material Design** — Material 3 组件，FAB 悬浮按钮，现代化 UI

## 截图

![](https://raw.githubusercontent.com/zhao-pf/zhao-pf.github.io/master/screenshots/2020/13/1.gif)

## 快速开始

### 环境要求

- Android Studio Hedgehog 或更高版本
- JDK 17
- Android SDK API 34

### 构建

```bash
git clone https://github.com/zhao-pf/Android-WebDav.git
cd Android-WebDav
./gradlew assembleDebug
```

APK 输出路径：`app/build/outputs/apk/debug/app-debug.apk`

### 配置连接

在登录界面输入你的 WebDAV 服务器信息：

| 字段 | 示例 |
|------|------|
| 服务器地址 | `https://dav.jianguoyun.com/dav/` |
| 账号 | your@email.com |
| 密码 | 应用专用密码 |

点击 **测试连接并保存** 即可。

## 技术栈

| 组件 | 技术 |
|------|------|
| 语言 | Java 17 |
| 构建 | AGP 8.7.3 + Gradle 8.9 |
| WebDAV | [sardine-android v0.9](https://github.com/thegrizzlylabs/sardine-android) |
| UI | Material Components + RecyclerView + SwipeRefreshLayout |
| 安全 | EncryptedSharedPreferences (Android Keystore) |
| 最低 SDK | 23 (Android 6.0) |
| 目标 SDK | 34 (Android 14) |

## 项目架构

```
com.zhaopf.webdav/
├── WebDavApp.java              # Application（单例 Sardine + 加密偏好）
├── model/
│   ├── ServerConfig.java       # 连接配置值对象
│   └── WebDavFile.java         # 文件/文件夹数据模型
├── callback/
│   └── Callback.java           # 泛型异步回调接口
├── repository/
│   └── WebDavRepository.java   # 所有 WebDAV 操作（线程池 + 主线程回调）
├── adapter/
│   ├── FileListAdapter.java    # RecyclerView 适配器
│   └── OnFileItemClickListener.java
├── util/
│   ├── PrefsHelper.java        # 加密偏好读写工具
│   └── FileHelper.java         # MIME 类型检测 + 大小格式化
└── ui/
    ├── login/LoginActivity.java
    └── browser/FileBrowserActivity.java
```

## 兼容的 WebDAV 服务器

| 服务器 | 状态 | 备注 |
|--------|------|------|
| 坚果云 (JianGuoYun) | ✅ 已测试 | 免费版每月 1GB 上传 / 3GB 下载 |
| NextCloud | ✅ 兼容 | 自建或托管均可 |
| 群晖 NAS (Synology) | ✅ 兼容 | 需安装 WebDAV Server 套件 |
| Apache mod_dav | ✅ 兼容 | 标准 WebDAV 协议 |
| Nginx dav module | ✅ 兼容 | `ngx_http_dav_module` |
| Box | ✅ 兼容 | 支持 WebDAV 端点 |
| OwnCloud | ✅ 兼容 | 自建私有云 |
| 任意 WebDAV 服务器 | ✅ 兼容 | 同时支持 HTTP 和 HTTPS |

## Star 趋势

[![Star History Chart](https://api.star-history.com/svg?repos=zhao-pf/Android-WebDav&type=Date)](https://star-history.com/#zhao-pf/Android-WebDav&Date)

## 更新日志

### 2026-04-19 v3.0 — 全面重构

- 采用 Repository 模式重新设计完整架构
- 通用 WebDAV 支持（不再仅限坚果云，兼容所有 WebDAV 服务器）
- 目录导航，标题栏显示当前路径
- 支持上传、下载、删除、重命名、新建文件夹
- ExecutorService 替代已废弃的 AsyncTask 和裸线程
- 凭据加密存储（Android Keystore）
- Material Design UI，SwipeRefreshLayout + FAB
- 正确的 MIME 类型检测
- 支持 HTTP 明文连接（自建 NAS/本地服务器）
- 下拉刷新文件列表
- 空文件夹提示
- 文件大小和修改日期显示
- 文件/文件夹图标区分

### 2026-04-19 v2.0 — 构建系统升级 & Bug 修复

- AGP 3.6.1 → 8.7.3, Gradle 5.6.4 → 8.9, SDK 29 → 34
- 修复 25 个 Bug（9 Critical, 11 Medium, 5 Low）
- 替换废弃的 ProgressDialog 和 LFilePicker
- 新增 EncryptedSharedPreferences 加密存储

## 许可证

Apache License 2.0 — 详见 [LICENSE.txt](LICENSE.txt)

---

<a id="english-version"></a>

<div align="center">

## WebDAV Client for Android

**A modern, full-featured WebDAV file manager for Android**

</div>

### Features

- **Universal WebDAV Support** — Works with any WebDAV server (JianGuoYun, NextCloud, Synology, Apache, Nginx, etc.)
- **Full File Management** — Browse, upload, download, delete, rename, and create folders
- **Directory Navigation** — Tap to enter folders, back button to go up
- **Secure Storage** — Credentials encrypted with Android Keystore via EncryptedSharedPreferences
- **Modern Architecture** — Repository pattern, ExecutorService, proper lifecycle handling
- **Pull to Refresh** — SwipeRefreshLayout to reload file list
- **Material Design** — Material 3 components with FAB

### Getting Started

```bash
git clone https://github.com/zhao-pf/Android-WebDav.git
cd Android-WebDav
./gradlew assembleDebug
```

Requirements: Android Studio, JDK 17, Android SDK API 34.

### Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Java 17 |
| Build | AGP 8.7.3 + Gradle 8.9 |
| WebDAV | [sardine-android v0.9](https://github.com/thegrizzlylabs/sardine-android) |
| UI | Material Components + RecyclerView + SwipeRefreshLayout |
| Security | EncryptedSharedPreferences (Android Keystore) |
| Min / Target SDK | 23 / 34 |

### Supported Servers

JianGuoYun, NextCloud, Synology NAS, Apache, Nginx, Box, OwnCloud, and any standard WebDAV server. Both HTTP and HTTPS are supported.

### Star History

[![Star History Chart](https://api.star-history.com/svg?repos=zhao-pf/Android-WebDav&type=Date)](https://star-history.com/#zhao-pf/Android-WebDav&Date)

### License

Apache License 2.0 — see [LICENSE.txt](LICENSE.txt).
