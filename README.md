# Breakout Demo

Breakout Demo 是一個使用 [libGDX](https://libgdx.com/) 製作的打磚塊遊戲，支援 Android 與 Windows 桌面版。

玩家要控制底部擋板反彈球，清除畫面上的磚塊。遊戲目前包含：

- 大廳與關卡選擇畫面
- 兩個關卡
- 道具系統
  - 增加生命
  - 擴大擋板
  - 提升球傷害
- 總分累積與本地分數存檔
- 背景音樂與音效

## 專案結構

- `core`：共用遊戲邏輯與畫面
- `android`：Android 啟動器與 Android 專案設定
- `lwjgl3`：Windows / 桌面版啟動器與封裝設定
- `assets`：圖片、字型、音效與遊戲資料

## 環境需求

- JDK 17
- Gradle Wrapper（專案已內建 `gradlew` / `gradlew.bat`）
- Android Studio + Android SDK 34（建置 Android 時需要）

## 如何安裝 Android App

### 方法一：使用 Android Studio

1. 用 Android Studio 開啟此專案。
2. 等待 Gradle sync 完成。
3. 準備一台 Android 裝置或模擬器。
   - `minSdkVersion = 26`
4. 執行 `android` module。
5. Android Studio 會自動建置並安裝到裝置上。

### 方法二：使用命令列產生 APK

在專案根目錄執行：

```powershell
.\gradlew.bat android:assembleDebug
```

產生的 APK 位置：

```text
android/build/outputs/apk/debug/android-debug.apk
```

之後可以用 Android Studio、`adb install`，或手動將 APK 安裝到裝置。

## 如何製作 Windows App

### 1. 直接執行桌面版

在專案根目錄執行：

```powershell
.\gradlew.bat lwjgl3:run
```

### 2. 製作可執行 JAR

```powershell
.\gradlew.bat lwjgl3:jar
```

輸出位置：

```text
lwjgl3/build/lib/Breakout Demo-1.0.0.jar
```

### 3. 封裝 Windows App

此專案已設定 `construo`，可直接封裝 Windows x64 版本：

```powershell
.\gradlew.bat lwjgl3:packageWinX64
```

說明：

- 第一次執行會下載 Windows 封裝需要的 JDK 與相關工具
- 封裝輸出會放在 `lwjgl3/build/` 底下的相關目錄

## 常用 Gradle 指令

```powershell
.\gradlew.bat build
.\gradlew.bat android:assembleDebug
.\gradlew.bat lwjgl3:run
.\gradlew.bat lwjgl3:jar
.\gradlew.bat lwjgl3:packageWinX64
```
