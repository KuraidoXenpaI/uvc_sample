# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}

# Keep UVCCamera classes
-keep class com.serenegiant.usb.** { *; }
-keep interface com.serenegiant.usb.** { *; }

# Keep encoder classes
-keep class com.serenegiant.encoder.** { *; }
