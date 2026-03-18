# 📒 记账本 (BookKeeping)

一款面向小型商业/个体经营者的 Android 记账应用，支持收支记录、账单管理、统计分析等功能。界面简洁友好，专为中老年用户优化了大字体和大按键设计。

## ✨ 功能特性

### 🏠 首页
- 今日收支总览（收入/支出/结余）
- 多账户余额卡片展示（微信、支付宝、银行卡、现金）
- 金额隐藏/显示切换（保护隐私）
- 最近 5 条记录快速查看
- 自定义时间范围选择

### 📋 账单
- 按月查看完整账单记录
- 支持按 日/周/月 维度切换查看
- 月度收入/支出/结余汇总
- 支持编辑和删除记录

### 📊 统计
- 按月/按年统计收支概览
- 支出分类占比分析（进度条 + 百分比）
- 各分类金额明细

### ✏️ 记账
- 支持收入和支出两种类型
- 自定义大数字键盘（适合中老年用户）
- 支出分类：进货采购、房租水电、人工工资、运输物流、餐饮招待、杂费其他
- 收入分类：客户汇款、营业收入
- 支持选择账户、日期、备注
- 支持记录汇款人信息

## 🛠️ 技术栈

| 技术 | 说明 |
|------|------|
| **语言** | Java 17 |
| **架构** | MVVM (Model-View-ViewModel) |
| **数据库** | Room (SQLite) |
| **页面导航** | Navigation Component + BottomNavigationView |
| **响应式** | ViewModel + LiveData |
| **UI 组件** | Material Design 3、CardView、RecyclerView |
| **图表** | MPAndroidChart v3.1.0 |
| **最低支持** | Android 7.0 (API 24) |
| **目标版本** | Android 14 (API 34) |

## 📁 项目结构

```
com.bookkeeping/
├── App.java                           # Application 入口
├── data/                              # 数据层
│   ├── db/
│   │   ├── AppDatabase.java           # Room 数据库（单例模式）
│   │   ├── dao/                       # 数据访问对象
│   │   │   ├── RecordDao.java
│   │   │   └── AccountDao.java
│   │   └── entity/                    # 数据实体
│   │       ├── Record.java            # 记账记录
│   │       ├── Account.java           # 账户
│   │       └── ...                    # 查询结果 POJO
│   └── repository/                    # 数据仓库
│       ├── RecordRepository.java
│       └── AccountRepository.java
├── ui/                                # UI 层
│   ├── MainActivity.java              # 主界面（底部导航）
│   ├── home/                          # 首页模块
│   ├── bill/                          # 账单模块
│   ├── stats/                         # 统计模块
│   ├── record/                        # 记账模块
│   └── widget/
│       └── NumberKeyboard.java        # 自定义数字键盘
└── util/                              # 工具类
    ├── CategoryHelper.java            # 分类辅助
    └── DateHelper.java                # 日期辅助
```

## 🚀 部署指南

### 环境要求

| 工具 | 版本要求 |
|------|----------|
| **Android Studio** | Arctic Fox (2021.1) 或更高版本 |
| **JDK** | 17 或更高版本 |
| **Android SDK** | API 34 (Android 14) |
| **Gradle** | 项目自带 Gradle Wrapper，无需额外安装 |

### 方式一：Android Studio 打开运行（推荐开发调试）

1. **克隆项目**
   ```bash
   git clone https://github.com/Benxaomin/BookKeeping.git
   cd BookKeeping
   ```

2. **用 Android Studio 打开**
   - 打开 Android Studio → `File` → `Open` → 选择项目根目录
   - 等待 Gradle 同步完成（首次可能需要几分钟下载依赖）

3. **配置 SDK**
   - 打开 `File` → `Project Structure` → `SDK Location`
   - 确保 Android SDK 路径正确，且已安装 API 34

4. **运行**
   - 连接 Android 手机（需开启 USB 调试）或启动模拟器
   - 点击 Android Studio 工具栏的 ▶️ Run 按钮
   - 选择目标设备，等待编译安装完成

### 方式二：命令行编译 Debug APK

适用于快速生成调试版安装包：

```bash
# 1. 克隆项目
git clone https://github.com/Benxaomin/BookKeeping.git
cd BookKeeping

# 2. 编译 Debug APK
./gradlew assembleDebug

# 3. APK 输出位置
# app/build/outputs/apk/debug/app-debug.apk
```

> ⚠️ Debug APK 需要在手机上开启「允许安装未知来源应用」才能安装。

### 方式三：生成签名 Release APK（用于分发给他人）

1. **创建签名密钥**（首次需要）
   ```bash
   keytool -genkey -v \
     -keystore bookkeeping-key.jks \
     -keyalg RSA -keysize 2048 \
     -validity 9125 \
     -alias bookkeeping
   ```
   按提示输入密码和证书信息。

2. **通过 Android Studio 生成**
   - 菜单栏 → `Build` → `Generate Signed Bundle / APK...`
   - 选择 `APK`
   - 选择密钥库文件（`.jks`），输入密码
   - 选择 `release` 版本
   - 点击 `Create`，等待构建完成

3. **APK 输出位置**
   ```
   app/release/app-release.apk
   ```

4. **分发安装**
   - 将 APK 文件压缩为 `.zip` 后通过微信/QQ 发送（避免被加后缀）
   - 或通过邮件、网盘直接发送 APK 文件
   - 接收方在手机上打开文件安装即可

### 安装注意事项

- 手机系统需为 **Android 7.0 及以上**
- 首次安装需在手机设置中允许「安装未知来源应用」
- 数据存储在手机本地，卸载应用会丢失数据
- 每个设备的数据独立，不同手机之间不会互相影响

## 📝 数据说明

- **存储方式**：本地 SQLite 数据库（Room）
- **数据库文件**：`bookkeeping_db`
- **存储位置**：`/data/data/com.bookkeeping/databases/`
- **无网络权限**：应用不联网，数据完全离线存储，保护隐私安全
- **卸载须知**：卸载应用将删除所有本地数据，请谨慎操作

## 📄 License

本项目仅供个人学习和使用。
