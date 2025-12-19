# DSLR Camera Android App

## 📱 Project Overview

An Android application written in Java that uses the **libuvccamera** and **usbCameraCommon** libraries to detect, connect, and render live video from an external DSLR camera (Nikon D5100) connected through an HDMI-to-USB video capture card.

The app runs on a **Huawei MatePad SE tablet** and displays the live camera feed in a custom XML View layout using `UVCCameraTextureView`.

---

## 🎯 Features

- ✅ **External UVC Camera Support** - Detects and connects to UVC-compliant USB cameras
- ✅ **DSLR via HDMI Capture Card** - Supports Nikon D5100 (and other DSLRs) through HDMI capture cards
- ✅ **Live Preview Rendering** - Real-time video preview using `UVCCameraTextureView`
- ✅ **USB Permission Handling** - Proper permission requests for Android 12+ (API 31+)
- ✅ **Lifecycle Management** - Handles device attach/detach, app pause/resume
- ✅ **Modern Android Support** - Min SDK 28, Target SDK 34

---

## 📋 Requirements

### Hardware
- Android tablet/phone with **USB OTG support** (tested on Huawei MatePad SE)
- **DSLR Camera** (Nikon D5100 or similar with HDMI output)
- **HDMI to USB Video Capture Card** (UVC-compliant)
- USB cable/adapter for connection

### Software
- **Android Studio** Hedgehog (2023.1.1) or later
- **Android SDK** - API Level 28 (minimum) to 34 (target)
- **Gradle** 8.2.0 or higher
- **Java Development Kit (JDK)** 8 or higher

---

## 🏗️ Project Structure

```
DSLR Camera/
├── app/                          # Main application module
│   ├── src/main/
│   │   ├── java/com/example/dslrcamera/
│   │   │   └── MainActivity.java          # Main activity with USB & camera logic
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   └── activity_main.xml      # UI layout with UVCCameraTextureView
│   │   │   ├── values/
│   │   │   │   ├── strings.xml
│   │   │   │   ├── colors.xml
│   │   │   │   └── themes.xml
│   │   │   └── xml/
│   │   │       └── device_filter.xml      # USB device filter for UVC cameras
│   │   └── AndroidManifest.xml            # App permissions and USB intents
│   └── build.gradle
│
├── libuvccamera/                 # UVC Camera library module
│   ├── src/main/
│   │   ├── java/com/serenegiant/usb/
│   │   │   ├── UVCCamera.java             # UVC camera controller
│   │   │   └── widget/
│   │   │       └── UVCCameraTextureView.java  # Custom TextureView for preview
│   │   ├── jniLibs/                       # Native libraries (.so files)
│   │   │   ├── armeabi-v7a/
│   │   │   ├── arm64-v8a/
│   │   │   ├── x86/
│   │   │   └── x86_64/
│   │   └── AndroidManifest.xml
│   └── build.gradle
│
├── usbCameraCommon/              # USB common utilities module
│   ├── src/main/
│   │   ├── java/com/serenegiant/usb/
│   │   │   ├── USBMonitor.java            # USB device monitoring
│   │   │   └── DeviceFilter.java          # Device filtering logic
│   │   └── AndroidManifest.xml
│   └── build.gradle
│
├── settings.gradle               # Project modules configuration
├── build.gradle                  # Root build configuration
└── gradle.properties             # Gradle properties
```

---

## 🔧 Setup Instructions

### 1. Clone the Project

```bash
# Clone the repository
git clone <repository-url>
cd DSLR-Camera
```

### 2. Open in Android Studio

1. Launch **Android Studio**
2. Select **File → Open**
3. Navigate to the project directory and click **OK**
4. Wait for Gradle sync to complete

### 3. Add Native Libraries (CRITICAL STEP)

⚠️ **IMPORTANT**: The native UVC camera libraries (`.so` files) are **NOT** included in this repository due to licensing and file size constraints.

You need to obtain the native libraries from the official **saki4510t/UVCCamera** repository:

#### Option A: Download from Official Repository

1. Visit: https://github.com/saki4510t/UVCCamera
2. Clone or download the repository
3. Navigate to `libuvccamera/src/main/jniLibs/`
4. Copy all architecture folders and their `.so` files to your project:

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

#### Option B: Build Native Libraries

If you prefer to build the native libraries yourself:

1. Install **Android NDK** (Tools → SDK Manager → SDK Tools → NDK)
2. Clone the UVCCamera repository
3. Follow the build instructions in their README
4. Copy the generated `.so` files to your project

### 4. Sync and Build

```bash
# From Android Studio menu
Build → Clean Project
Build → Rebuild Project
```

Or from command line:
```bash
./gradlew clean build
```

### 5. Deploy to Device

1. Enable **Developer Options** on your Android device
2. Enable **USB Debugging**
3. Connect device to computer via USB
4. Click **Run** (▶️) in Android Studio
5. Select your device from the list

---

## 🚀 Usage

### First-Time Setup

1. **Connect the Hardware**:
   - Connect DSLR camera to HDMI capture card via HDMI cable
   - Connect HDMI capture card to Android tablet via USB OTG cable
   - Ensure DSLR is set to **HDMI output mode** (check camera settings)

2. **Launch the App**:
   - Open the **DSLR Camera** app on your tablet
   - The app will detect the USB camera automatically

3. **Grant USB Permission**:
   - A permission dialog will appear
   - Tap **OK** to grant USB access
   - Optionally check "Use by default for this USB device"

4. **Live Preview**:
   - The camera feed should start displaying automatically
   - Status text will show "Live Preview Active"

### Troubleshooting

#### Camera Not Detected
- Check USB OTG cable connection
- Verify HDMI capture card is properly connected
- Ensure DSLR is powered on and outputting HDMI signal
- Try unplugging and reconnecting the USB cable

#### Permission Denied
- Unplug the USB device
- Close and reopen the app
- Reconnect the USB device
- Grant permission when prompted

#### Black Screen / No Preview
- Check DSLR HDMI output settings
- Verify capture card is UVC-compliant
- Try different resolution settings on camera
- Check app logs: `adb logcat -s DSLRCamera`

#### App Crashes on Launch
- Ensure native libraries (`.so` files) are installed
- Check Android Studio Build logs
- Verify minimum SDK version compatibility

---

## 📱 Supported Devices

### Tested On
- **Huawei MatePad SE** (Android 10+)

### Requirements
- Android 9.0 (API 28) or higher
- USB OTG support
- Adequate processing power for video decoding

### Camera Compatibility
- **Nikon D5100** (via HDMI capture card) ✅
- Any UVC-compliant USB camera ✅
- HDMI capture cards that appear as UVC devices ✅

---

## 🔍 Technical Details

### Architecture

#### Modules
1. **app** - Main application with UI and activity logic
2. **libuvccamera** - Native UVC camera library wrapper
3. **usbCameraCommon** - USB device monitoring and management

#### Key Classes

**MainActivity.java**
- Manages app lifecycle
- Handles USB device events
- Controls camera preview

**USBMonitor.java**
- Monitors USB device attach/detach
- Handles permission requests
- Manages USB connections

**UVCCamera.java**
- Native camera control wrapper
- Preview size configuration
- Camera parameter controls

**UVCCameraTextureView.java**
- Custom TextureView for rendering
- Aspect ratio handling
- Surface lifecycle management

**DeviceFilter.java**
- Filters UVC-compliant devices
- Interface class matching
- Device identification

### USB Device Detection

The app uses a device filter to identify UVC cameras:

```xml
<!-- device_filter.xml -->
<usb-device class="239" subclass="2" protocol="1" />
```

This matches:
- USB Video Class (class 14/0x0E)
- Miscellaneous Device Class with video (class 239, subclass 2, protocol 1)

### Camera Preview Flow

1. USB device attached → `onAttach()` called
2. Request USB permission → User approves/denies
3. Permission granted → `onConnect()` called
4. Open camera → Create `UVCCamera` instance
5. Set preview size → Configure resolution
6. Start preview → Render to `UVCCameraTextureView`

---

## 🛠️ Development

### Building from Source

```bash
# Clone repository
git clone <repository-url>
cd DSLR-Camera

# Add native libraries (see Setup Instructions)
# ...

# Build with Gradle
./gradlew assembleDebug

# Install on connected device
./gradlew installDebug
```

### Debugging

Enable detailed logging:

```bash
# View app logs
adb logcat -s DSLRCamera

# View USB logs
adb logcat -s USBMonitor

# View all logs
adb logcat | grep -E "DSLRCamera|USBMonitor|UVCCamera"
```

### Code Modifications

#### Change Preview Resolution

Edit `MainActivity.java`:

```java
// Change from default 1280x720 to 1920x1080
mUVCCamera.setPreviewSize(
    1920,  // width
    1080,  // height
    UVCCamera.FRAME_FORMAT_MJPEG
);
```

#### Add Custom Controls

Add camera control methods:

```java
// Set brightness
mUVCCamera.setCtrlValue(UVCCamera.CTRL_BRIGHTNESS, 128);

// Set contrast
mUVCCamera.setCtrlValue(UVCCamera.CTRL_CONTRAST, 32);
```

---

## 📄 Permissions

The app requires the following permissions:

```xml
<!-- USB host mode support -->
<uses-feature android:name="android.hardware.usb.host" android:required="true" />

<!-- USB permission -->
<uses-permission android:name="android.permission.USB_PERMISSION" />

<!-- Camera permission (optional) -->
<uses-permission android:name="android.permission.CAMERA" />

<!-- Wake lock (keep screen on during preview) -->
<uses-permission android:name="android.permission.WAKE_LOCK" />
```

---

## 📚 Resources

### Official Libraries
- **UVCCamera Library**: https://github.com/saki4510t/UVCCamera
- **Android USB Host**: https://developer.android.com/guide/topics/connectivity/usb/host

### Documentation
- **USB Video Class Spec**: https://www.usb.org/document-library/video-class-v15-document-set
- **Android USB API**: https://developer.android.com/reference/android/hardware/usb/package-summary

---

## ⚠️ Known Limitations

1. **Native Libraries Required** - Must be obtained separately from saki4510t/UVCCamera
2. **UVC Compliance** - Capture card must be UVC-compliant
3. **Resolution Support** - Available resolutions depend on capture card capabilities
4. **Recording Not Implemented** - Current version only supports live preview
5. **Single Camera** - Only one camera supported at a time

---

## 🤝 Contributing

Contributions are welcome! Please follow these guidelines:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📝 License

This project uses the **libuvccamera** library by saki4510t, which is licensed under the Apache License 2.0.

Please refer to the original library for licensing details:
https://github.com/saki4510t/UVCCamera

---

## 👥 Authors

- **GensparkAI** - Initial implementation

---

## 🙏 Acknowledgments

- **saki4510t** for the excellent UVCCamera library
- **Android USB Host API** documentation and examples
- The Android developer community

---

## 📧 Support

For issues, questions, or suggestions:
- Open an issue on GitHub
- Check the Troubleshooting section above
- Review saki4510t/UVCCamera issues for common problems

---

**Last Updated**: December 2024
**Version**: 1.0.0
