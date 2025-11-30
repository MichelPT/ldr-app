# Setup Guide for VS Code + Android Development

## Prerequisites

### 1. Install Java Development Kit (JDK)
- Download JDK 17 from [Oracle](https://www.oracle.com/java/technologies/downloads/)
- Or use OpenJDK: `choco install openjdk17` (if using Chocolatey)
- Set `JAVA_HOME` environment variable

### 2. Install Android SDK
Download Android Studio or install SDK separately:
```powershell
# Using Chocolatey
choco install android-sdk

# Or download Android Studio
# https://developer.android.com/studio
```

Set environment variables:
```powershell
# Add to System Environment Variables
ANDROID_HOME = C:\Users\<YourUsername>\AppData\Local\Android\Sdk
```

Add to PATH:
```
%ANDROID_HOME%\platform-tools
%ANDROID_HOME%\tools
%ANDROID_HOME%\tools\bin
```

### 3. Install Required SDK Packages
```powershell
# Open Android SDK Manager
sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
sdkmanager "system-images;android-34;google_apis;x86_64"
```

## VS Code Setup

### 1. Install VS Code Extensions
- **Android for VS Code** (by Aman Harwara)
- **Gradle for Java** (by Microsoft)
- **Extension Pack for Java** (by Microsoft)
- **Kotlin** (by Mathias Fröhlich)

### 2. Configure VS Code Settings
Create `.vscode/settings.json`:
```json
{
  "java.configuration.updateBuildConfiguration": "automatic",
  "java.home": "C:\\Program Files\\Java\\jdk-17",
  "android.home": "C:\\Users\\<YourUsername>\\AppData\\Local\\Android\\Sdk"
}
```

### 3. Build Project
```powershell
# Navigate to project
cd C:\Projects\ldr

# Make gradlew executable (if on Unix)
# chmod +x gradlew

# Build project
.\gradlew build

# Or clean and build
.\gradlew clean build
```

### 4. Run on Emulator

#### Create Emulator
```powershell
# Create AVD (Android Virtual Device)
avdmanager create avd -n Pixel_6_API_34 -k "system-images;android-34;google_apis;x86_64" -d "pixel_6"

# List available AVDs
avdmanager list avd
```

#### Start Emulator
```powershell
# Start emulator
emulator -avd Pixel_6_API_34

# Or with GPU
emulator -avd Pixel_6_API_34 -gpu host
```

#### Install App
```powershell
# Build APK
.\gradlew assembleDebug

# Install on emulator/device
adb install app\build\outputs\apk\debug\app-debug.apk

# Or use
.\gradlew installDebug
```

### 5. Run on Physical Device

#### Enable Developer Options
1. Settings → About Phone
2. Tap "Build Number" 7 times
3. Settings → Developer Options
4. Enable "USB Debugging"

#### Connect Device
```powershell
# Connect via USB
adb devices

# Should show your device
# List of devices attached
# XXXXXXXXXXXXXX   device

# Install app
.\gradlew installDebug
```

## Alternative: Use Android Studio

### Recommended Approach
For best experience, use **Android Studio** alongside VS Code:

1. **Android Studio** for:
   - Building and running
   - Emulator management
   - Debugging
   - Layout preview

2. **VS Code** for:
   - Code editing
   - Git operations
   - Terminal work

### Import Project in Android Studio
1. Open Android Studio
2. File → Open
3. Select `C:\Projects\ldr`
4. Wait for Gradle sync
5. Click Run ▶️

## Common Commands

### Gradle Tasks
```powershell
# List all tasks
.\gradlew tasks

# Clean build
.\gradlew clean

# Build debug APK
.\gradlew assembleDebug

# Build release APK
.\gradlew assembleRelease

# Run tests
.\gradlew test

# Check for dependency updates
.\gradlew dependencyUpdates
```

### ADB Commands
```powershell
# List devices
adb devices

# Install app
adb install app-debug.apk

# Uninstall app
adb uninstall com.ldrconnect.app

# View logs
adb logcat

# Clear app data
adb shell pm clear com.ldrconnect.app

# Take screenshot
adb shell screencap -p /sdcard/screen.png
adb pull /sdcard/screen.png
```

## Debugging

### View Logs in VS Code
```powershell
# Filter logs by package
adb logcat | Select-String "com.ldrconnect"

# Or by tag
adb logcat -s "LDRConnect"
```

### Firebase Debugging
```powershell
# Test Cloud Functions locally
cd functions
npm run serve

# View Firestore data
firebase firestore:get users

# View function logs
firebase functions:log
```

## Hot Reload (Not Available in Pure VS Code)
For hot reload/instant run, you'll need Android Studio or use:
```powershell
# Watch for changes and rebuild
.\gradlew build --continuous
```

## Troubleshooting

### Gradle Daemon Issues
```powershell
# Stop daemon
.\gradlew --stop

# Clean and rebuild
.\gradlew clean build --refresh-dependencies
```

### ADB Not Found
Add to PATH:
```
C:\Users\<YourUsername>\AppData\Local\Android\Sdk\platform-tools
```

### Emulator Won't Start
```powershell
# Check HAXM (Intel) or WHPX (AMD) is enabled
# Enable in BIOS: Virtualization Technology

# On Windows, enable Hyper-V
Enable-WindowsOptionalFeature -Online -FeatureName Microsoft-Hyper-V -All
```

### Build Failed
```powershell
# Clear cache
.\gradlew clean
.\gradlew --stop

# Delete .gradle folders
Remove-Item -Recurse -Force .gradle
Remove-Item -Recurse -Force app\.gradle
```

## Production Build

### Generate Signed APK
1. Generate keystore:
```powershell
keytool -genkey -v -keystore ldr-release-key.keystore -alias ldr-key -keyalg RSA -keysize 2048 -validity 10000
```

2. Add to `app/build.gradle.kts`:
```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file("../ldr-release-key.keystore")
            storePassword = "your-password"
            keyAlias = "ldr-key"
            keyPassword = "your-password"
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

3. Build:
```powershell
.\gradlew assembleRelease
```

APK location: `app/build/outputs/apk/release/app-release.apk`

---

**Ready to develop!** 🚀
