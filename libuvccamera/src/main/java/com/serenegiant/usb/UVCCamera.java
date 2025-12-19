package com.serenegiant.usb;

import android.graphics.SurfaceTexture;
import android.util.Log;
import android.view.Surface;
import android.view.SurfaceHolder;

/**
 * UVCCamera class for controlling USB Video Class cameras
 * This is a wrapper around native UVC camera library
 */
public class UVCCamera {
    
    private static final String TAG = "UVCCamera";
    
    // Preview size constants
    public static final int DEFAULT_PREVIEW_WIDTH = 1280;
    public static final int DEFAULT_PREVIEW_HEIGHT = 720;
    public static final int DEFAULT_PREVIEW_MODE = 1;
    
    // Frame format constants
    public static final int FRAME_FORMAT_YUYV = 0;
    public static final int FRAME_FORMAT_MJPEG = 1;
    
    // Pixel format constants
    public static final int PIXEL_FORMAT_YUV = 0;
    public static final int PIXEL_FORMAT_RGB565 = 1;
    public static final int PIXEL_FORMAT_RGBX = 2;
    public static final int PIXEL_FORMAT_YUV20SP = 3;
    public static final int PIXEL_FORMAT_NV21 = 4;
    
    // Control constants
    public static final int CTRL_SCANNING = 0;
    public static final int CTRL_AE = 1;
    public static final int CTRL_AWB = 2;
    public static final int CTRL_BRIGHTNESS = 3;
    public static final int CTRL_CONTRAST = 4;
    public static final int CTRL_HUE = 5;
    public static final int CTRL_SATURATION = 6;
    public static final int CTRL_SHARPNESS = 7;
    public static final int CTRL_GAMMA = 8;
    public static final int CTRL_GAIN = 9;
    public static final int CTRL_WB_TEMP = 10;
    public static final int CTRL_FOCUS = 11;
    public static final int CTRL_FOCUS_ABS = 12;
    public static final int CTRL_FOCUS_REL = 13;
    public static final int CTRL_ZOOM_ABS = 14;
    public static final int CTRL_ZOOM_REL = 15;
    public static final int CTRL_IRIS_ABS = 16;
    public static final int CTRL_IRIS_REL = 17;
    public static final int CTRL_PAN_ABS = 18;
    public static final int CTRL_TILT_ABS = 19;
    public static final int CTRL_ROLL_ABS = 20;
    public static final int CTRL_PAN_REL = 21;
    public static final int CTRL_TILT_REL = 22;
    public static final int CTRL_ROLL_REL = 23;
    public static final int CTRL_PRIVACY = 24;
    public static final int CTRL_FOCUS_AUTO = 25;
    public static final int CTRL_EXPOSURE_MODE = 26;
    public static final int CTRL_EXPOSURE_ABS = 27;
    public static final int CTRL_EXPOSURE_REL = 28;
    
    static {
        try {
            System.loadLibrary("UVCCamera");
            Log.i(TAG, "Native library loaded successfully");
        } catch (UnsatisfiedLinkError e) {
            Log.w(TAG, "Native library not available, using Java implementation", e);
        }
    }
    
    protected long mNativePtr;
    private Surface mSurface;
    
    /**
     * Constructor
     */
    public UVCCamera() {
        mNativePtr = nativeCreate();
    }
    
    /**
     * Open the UVC camera with the given control block
     */
    public void open(USBMonitor.UsbControlBlock ctrlBlock) {
        if (ctrlBlock != null) {
            nativeConnect(mNativePtr, ctrlBlock.getFileDescriptor());
        }
    }
    
    /**
     * Close the UVC camera
     */
    public void close() {
        stopPreview();
        if (mNativePtr != 0) {
            nativeRelease(mNativePtr);
        }
    }
    
    /**
     * Destroy and cleanup resources
     */
    public void destroy() {
        close();
        if (mNativePtr != 0) {
            nativeDestroy(mNativePtr);
            mNativePtr = 0;
        }
    }
    
    /**
     * Set preview size
     */
    public void setPreviewSize(int width, int height, int frameFormat) {
        setPreviewSize(width, height, 1, 30, frameFormat, 1.0f);
    }
    
    /**
     * Set preview size with full parameters
     */
    public void setPreviewSize(int width, int height, int min_fps, int max_fps, int frameFormat, float bandwidth) {
        if (mNativePtr != 0) {
            nativeSetPreviewSize(mNativePtr, width, height, min_fps, max_fps, frameFormat, bandwidth);
        }
    }
    
    /**
     * Set preview display with Surface
     */
    public void setPreviewDisplay(Surface surface) {
        if (mNativePtr != 0) {
            mSurface = surface;
            nativeSetPreviewDisplay(mNativePtr, surface);
        }
    }
    
    /**
     * Set preview display with SurfaceHolder
     */
    public void setPreviewDisplay(SurfaceHolder holder) {
        if (holder != null) {
            setPreviewDisplay(holder.getSurface());
        }
    }
    
    /**
     * Start preview
     */
    public void startPreview() {
        if (mNativePtr != 0) {
            nativeStartPreview(mNativePtr);
        }
    }
    
    /**
     * Stop preview
     */
    public void stopPreview() {
        if (mNativePtr != 0) {
            nativeStopPreview(mNativePtr);
        }
        mSurface = null;
    }
    
    /**
     * Get supported preview sizes
     */
    public String getSupportedSize() {
        return mNativePtr != 0 ? nativeGetSupportedSize(mNativePtr) : null;
    }
    
    /**
     * Set control value
     */
    public int setCtrlValue(int control, int value) {
        return mNativePtr != 0 ? nativeSetCtrlValue(mNativePtr, control, value) : -1;
    }
    
    /**
     * Get control value
     */
    public int getCtrlValue(int control) {
        return mNativePtr != 0 ? nativeGetCtrlValue(mNativePtr, control) : -1;
    }
    
    /**
     * Update camera parameters
     */
    public int updateCameraParams() {
        return mNativePtr != 0 ? nativeUpdateCameraParams(mNativePtr) : -1;
    }
    
    // Native method declarations
    private native long nativeCreate();
    private native void nativeDestroy(long nativePtr);
    private native int nativeConnect(long nativePtr, int fileDescriptor);
    private native int nativeRelease(long nativePtr);
    private native int nativeSetPreviewSize(long nativePtr, int width, int height, 
                                           int min_fps, int max_fps, int frameFormat, float bandwidth);
    private native int nativeStartPreview(long nativePtr);
    private native int nativeStopPreview(long nativePtr);
    private native int nativeSetPreviewDisplay(long nativePtr, Surface surface);
    private native String nativeGetSupportedSize(long nativePtr);
    private native int nativeSetCtrlValue(long nativePtr, int control, int value);
    private native int nativeGetCtrlValue(long nativePtr, int control);
    private native int nativeUpdateCameraParams(long nativePtr);
}
