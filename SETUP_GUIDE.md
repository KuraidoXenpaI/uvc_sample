# 🚀 Quick Setup Guide - DSLR Camera App

## Step-by-Step Setup

### 1️⃣ Prerequisites

Before you begin, ensure you have:
- ✅ Android Studio Hedgehog (2023.1.1) or later
- ✅ Android SDK (API 28 - API 34)
- ✅ Java JDK 8 or higher
- ✅ Git installed on your system

### 2️⃣ Clone the Project

```bash
git clone <repository-url>
cd DSLR-Camera
```

### 3️⃣ Open in Android Studio

1. Launch Android Studio
2. Click **File → Open**
3. Navigate to the cloned project directory
4. Click **OK** and wait for Gradle sync

### 4️⃣ Add Native Libraries (CRITICAL!)

⚠️ **The app will NOT work without these libraries!**

#### Download Native Libraries

1. Open your browser and go to:
   ```
   https://github.com/saki4510t/UVCCamera
   ```

2. Click the green **Code** button → **Download ZIP**

3. Extract the downloaded ZIP file

4. Navigate to:
   ```
   UVCCamera-master/libuvccamera/src/main/jniLibs/
   ```

5. Copy the entire `jniLibs` folder structure to your project:
   ```
   Source: UVCCamera-master/libuvccamera/src/main/jniLibs/
   
   Destination: YOUR_PROJECT/libuvccamera/src/main/jniLibs/
   ```

6. Verify you have the following structure:
   ```
   libuvccamera/src/main/jniLibs/
   ├── armeabi-v7a/
   │   └── libUVCCamera.so
   ├── arm64-v8a/
   │   └── libUVCCamera.so
   ├── x86/
   │   └── libUVCCamera.so
   └── x86_64/
       └── libUVCCamera.so
   ```

### 5️⃣ Sync and Build

In Android Studio:
1. Click **File → Sync Project with Gradle Files**
2. Wait for sync to complete
3. Click **Build → Clean Project**
4. Click **Build → Rebuild Project**

Or from terminal:
```bash
./gradlew clean build
```

### 6️⃣ Connect Your Device

1. On your Android device:
   - Go to **Settings → About Phone**
   - Tap **Build Number** 7 times to enable Developer Options
   - Go to **Settings → Developer Options**
   - Enable **USB Debugging**

2. Connect your device to computer via USB

3. When prompted on device, tap **Allow USB Debugging**

### 7️⃣ Run the App

1. In Android Studio, click the **Run** button (▶️)
2. Select your device from the list
3. Click **OK**
4. Wait for app to install and launch

---

## 📱 Hardware Setup

### Connect Your DSLR Camera

1. **Camera Setup**:
   - Turn on your Nikon D5100 (or other DSLR)
   - Navigate to camera settings
   - Enable **HDMI Output**
   - Set HDMI output to **Live View** or **Monitor Mode**

2. **Hardware Connections**:
   ```
   [DSLR Camera] 
        ↓ (HDMI Cable)
   [HDMI Capture Card] 
        ↓ (USB Cable)
   [USB OTG Adapter] 
        ↓
   [Android Tablet]
   ```

3. **Power On Sequence**:
   - Turn on DSLR camera
   - Connect HDMI cable to capture card
   - Connect USB to Android device
   - Launch the app

---

## ✅ Testing

### First Launch Checklist

- [ ] App opens without crashing
- [ ] Status message shows "Waiting for USB camera…"
- [ ] Connect USB camera
- [ ] Permission dialog appears
- [ ] Grant USB permission
- [ ] Camera preview appears on screen
- [ ] Status shows "Live Preview Active"

### If Something Goes Wrong

#### App Crashes on Launch
```bash
# Check logcat for errors
adb logcat -s DSLRCamera:E AndroidRuntime:E

# Common cause: Missing native libraries
# Solution: Re-check Step 4 above
```

#### Camera Not Detected
```bash
# Check USB devices
adb shell lsusb

# Verify USB OTG support
adb shell getprop sys.usb.state

# Common causes:
# - USB OTG not supported on device
# - Capture card not UVC-compliant
# - Cable connection issue
```

#### Permission Denied
```bash
# Solution:
# 1. Unplug USB device
# 2. Close app
# 3. Reopen app
# 4. Reconnect USB device
# 5. Grant permission again
```

---

## 🔍 Verify Installation

### Check Native Libraries

From terminal:
```bash
# Navigate to project directory
cd /path/to/DSLR-Camera

# Check if .so files exist
ls -la libuvccamera/src/main/jniLibs/*/lib*.so

# Expected output:
# libuvccamera/src/main/jniLibs/arm64-v8a/libUVCCamera.so
# libuvccamera/src/main/jniLibs/armeabi-v7a/libUVCCamera.so
# libuvccamera/src/main/jniLibs/x86/libUVCCamera.so
# libuvccamera/src/main/jniLibs/x86_64/libUVCCamera.so
```

### Check APK Contents

After building:
```bash
# Extract APK
unzip -l app/build/outputs/apk/debug/app-debug.apk | grep libUVCCamera.so

# You should see:
# lib/arm64-v8a/libUVCCamera.so
# lib/armeabi-v7a/libUVCCamera.so
```

---

## 📝 Common Issues & Solutions

### Issue 1: Gradle Sync Failed
**Solution**:
- Check internet connection
- Update Gradle wrapper: `./gradlew wrapper --gradle-version=8.2`
- Invalidate Caches: **File → Invalidate Caches / Restart**

### Issue 2: NDK Not Found
**Solution**:
- Open **Tools → SDK Manager**
- Go to **SDK Tools** tab
- Check **NDK (Side by side)**
- Click **Apply** and wait for download

### Issue 3: Build Tools Version Mismatch
**Solution**:
- Open **Tools → SDK Manager**
- Go to **SDK Tools** tab
- Install **Android SDK Build-Tools 34.0.0**

### Issue 4: Java Version Conflict
**Solution**:
- Check Java version: `java -version`
- Install JDK 11 or 17 if needed
- Set in Android Studio: **File → Project Structure → SDK Location → JDK Location**

---

## 🎓 Additional Resources

### Video Tutorials
- UVC Camera Setup: https://github.com/saki4510t/UVCCamera/wiki
- Android USB Host: https://developer.android.com/guide/topics/connectivity/usb/host

### Documentation
- Project README: `README.md`
- API Documentation: See `/docs` folder

### Community Support
- GitHub Issues: [Project Issues Page]
- Stack Overflow: Tag `uvccamera` or `android-usb`

---

## ✨ Next Steps

After successful setup:
1. Test with your DSLR camera
2. Experiment with different resolutions
3. Add custom features (see `README.md` for code examples)
4. Report any issues on GitHub

---

## 📞 Need Help?

If you're stuck:
1. Check the **Troubleshooting** section in `README.md`
2. Review Android Studio's **Build Output** window
3. Check logcat: `adb logcat -s DSLRCamera`
4. Open an issue on GitHub with:
   - Your error message
   - Android Studio version
   - Device model and Android version
   - Steps to reproduce

---

**Happy Coding! 📸**
