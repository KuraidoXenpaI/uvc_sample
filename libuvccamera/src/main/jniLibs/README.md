# Native Libraries Directory

⚠️ **IMPORTANT: Native libraries are NOT included in this repository**

## Required Files

This directory should contain the compiled native libraries (`.so` files) for UVC camera support:

```
jniLibs/
├── armeabi-v7a/
│   └── libUVCCamera.so
├── arm64-v8a/
│   └── libUVCCamera.so
├── x86/
│   └── libUVCCamera.so
└── x86_64/
    └── libUVCCamera.so
```

## How to Obtain

### Option 1: Download from Official Repository (Recommended)

1. Visit: https://github.com/saki4510t/UVCCamera
2. Clone or download the repository
3. Navigate to `libuvccamera/src/main/jniLibs/`
4. Copy all `.so` files to this directory

### Option 2: Build from Source

1. Install Android NDK
2. Clone the UVCCamera repository
3. Build the native libraries following their instructions
4. Copy the generated `.so` files to this directory

## Verification

After adding the libraries, this directory should contain approximately 15-20 MB of `.so` files.

To verify:
```bash
ls -lah
# Should show libUVCCamera.so in each architecture folder
```

## Why Not Included?

The native libraries are not included because:
- They are large binary files (not suitable for git)
- They are covered by the Apache License 2.0 from the original project
- They may need to be rebuilt for specific NDK versions

## License

The native UVCCamera libraries are licensed under Apache License 2.0.
Please refer to the original project for licensing details:
https://github.com/saki4510t/UVCCamera
