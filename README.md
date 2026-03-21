# Breakout Demo

Breakout Demo 是使用 [libGDX](https://libgdx.com/) 製作的自製打磚塊遊戲，支援 Android 與 Windows。

目前內容包含：

- 多個關卡與選關畫面
- 不同硬度的磚塊
- 分裂彈、爆炸彈、加速彈
- 球拍伸長、縮短、全長度效果
- 旋轉磚、可位移磚與特殊關卡配置
- 音效、HUD 與基本分數系統

## 專案結構

- `core`
  - 遊戲主要邏輯與畫面
- `android`
  - Android 平台啟動與打包
- `lwjgl3`
  - Windows / 桌面版啟動與打包
- `assets`
  - 圖像、音效、設定檔等資源

## 環境需求

- JDK 17
- Gradle Wrapper
- Android Studio + Android SDK 34

## 執行 Android 版本

### 使用 Android Studio

1. 用 Android Studio 開啟專案。
2. 等待 Gradle sync 完成。
3. 選擇 `android` module。
4. 直接執行到裝置或模擬器。

### 產生 Debug APK

```powershell
.\gradlew.bat android:assembleDebug
```

APK 位置：

```text
android/build/outputs/apk/debug/android-debug.apk
```

## 執行 Windows 版本

### 直接執行桌面版

```powershell
.\gradlew.bat lwjgl3:run
```

### 產生 JAR

```powershell
.\gradlew.bat lwjgl3:jar
```

JAR 位置：

```text
lwjgl3/build/lib/Breakout Demo-1.0.0.jar
```

### 打包 Windows 版本

```powershell
.\gradlew.bat lwjgl3:packageWinX64
```

輸出位置通常會在：

```text
lwjgl3/build/
```

## 常用 Gradle 指令

```powershell
.\gradlew.bat build
.\gradlew.bat android:assembleDebug
.\gradlew.bat lwjgl3:run
.\gradlew.bat lwjgl3:jar
.\gradlew.bat lwjgl3:packageWinX64
```

## 設定值如何修改

遊戲設定主要分成兩個檔案：

- `assets/data/config/app.properties`
  - 負責畫面與場景尺寸相關設定，例如視窗大小、牆厚、球拍尺寸、磚塊欄數與背景參數。
- `assets/data/config/gameplay.xml`
  - 負責玩法與平衡數值，例如球速、球拍速度、道具掉落率、關卡磚塊數量、持續時間與特殊效果參數。

建議修改流程：

1. 直接編輯對應的設定檔。
2. 儲存後重新執行桌面版，確認實際效果：
   ```powershell
   .\gradlew.bat lwjgl3:run
   ```
3. 如果只想先確認程式是否能正常編譯，可以先執行：
   ```powershell
   .\gradlew.bat core:compileJava lwjgl3:compileJava
   ```

