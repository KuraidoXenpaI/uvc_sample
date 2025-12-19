# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep UVCCamera classes
-keep class com.serenegiant.usb.** { *; }
-keep interface com.serenegiant.usb.** { *; }
