package com.example.dslrcamera;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import android.util.Log;
import android.view.Surface;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.serenegiant.usb.DeviceFilter;
import com.serenegiant.usb.USBMonitor;
import com.serenegiant.usb.UVCCamera;
import com.serenegiant.usb.widget.UVCCameraTextureView;

import java.util.List;

/**
 * MainActivity for DSLR Camera App
 * Handles USB camera detection, permission requests, and live preview rendering
 */
public class MainActivity extends AppCompatActivity {
    
    private static final String TAG = "DSLRCamera";
    private static final String ACTION_USB_PERMISSION = "com.example.dslrcamera.USB_PERMISSION";
    
    // UI Components
    private UVCCameraTextureView mCameraView;
    private TextView mStatusText;
    
    // USB and Camera Components
    private USBMonitor mUSBMonitor;
    private UVCCamera mUVCCamera;
    
    // State flags
    private boolean mIsPreviewActive = false;
    private boolean mIsPermissionGranted = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        
        // Initialize UI
        mCameraView = findViewById(R.id.camera_view);
        mStatusText = findViewById(R.id.status_text);
        
        // Set aspect ratio (16:9 for most HDMI capture cards)
        mCameraView.setAspectRatio(UVCCamera.DEFAULT_PREVIEW_WIDTH / (float) UVCCamera.DEFAULT_PREVIEW_HEIGHT);
        
        // Initialize USB Monitor
        initUSBMonitor();
        
        Log.d(TAG, "MainActivity created");
    }
    
    /**
     * Initialize USB Monitor to detect and handle USB devices
     */
    private void initUSBMonitor() {
        mUSBMonitor = new USBMonitor(this, mOnDeviceConnectListener);
        
        // Register USB monitor
        mUSBMonitor.register();
        
        Log.d(TAG, "USB Monitor initialized and registered");
    }
    
    /**
     * USB Device Connection Listener
     * Handles device attach, detach, connect, disconnect, and permission events
     */
    private final USBMonitor.OnDeviceConnectListener mOnDeviceConnectListener = new USBMonitor.OnDeviceConnectListener() {
        
        @Override
        public void onAttach(final UsbDevice device) {
            Log.d(TAG, "USB Device attached: " + device.getDeviceName());
            updateStatus("Camera detected: " + device.getProductName());
            
            // Request permission for the device
            if (mUSBMonitor != null) {
                mUSBMonitor.requestPermission(device);
            }
        }
        
        @Override
        public void onDetach(final UsbDevice device) {
            Log.d(TAG, "USB Device detached: " + device.getDeviceName());
            updateStatus(getString(R.string.camera_disconnected));
            
            // Close camera if it was open
            if (mUVCCamera != null) {
                closeCamera();
            }
        }
        
        @Override
        public void onConnect(final UsbDevice device, final USBMonitor.UsbControlBlock ctrlBlock, final boolean createNew) {
            Log.d(TAG, "USB Device connected: " + device.getDeviceName());
            updateStatus(getString(R.string.camera_connected));
            
            // Open and start camera
            openCamera(ctrlBlock);
        }
        
        @Override
        public void onDisconnect(final UsbDevice device, final USBMonitor.UsbControlBlock ctrlBlock) {
            Log.d(TAG, "USB Device disconnected: " + device.getDeviceName());
            updateStatus(getString(R.string.camera_disconnected));
            
            // Close camera
            if (mUVCCamera != null) {
                closeCamera();
            }
        }
        
        @Override
        public void onCancel(final UsbDevice device) {
            Log.d(TAG, "USB Permission cancelled for device: " + device.getDeviceName());
            updateStatus(getString(R.string.permission_denied));
            Toast.makeText(MainActivity.this, R.string.permission_denied, Toast.LENGTH_LONG).show();
        }
    };
    
    /**
     * Open UVC Camera and start preview
     */
    private void openCamera(final USBMonitor.UsbControlBlock ctrlBlock) {
        if (mUVCCamera != null) {
            closeCamera();
        }
        
        try {
            // Create UVC Camera instance
            mUVCCamera = new UVCCamera();
            mUVCCamera.open(ctrlBlock);
            
            Log.d(TAG, "UVC Camera opened successfully");
            updateStatus(getString(R.string.camera_opened));
            
            // Set preview size (common resolutions for HDMI capture cards)
            // Try 1280x720 first, fallback to 640x480 if not supported
            try {
                mUVCCamera.setPreviewSize(
                    UVCCamera.DEFAULT_PREVIEW_WIDTH, 
                    UVCCamera.DEFAULT_PREVIEW_HEIGHT,
                    UVCCamera.FRAME_FORMAT_MJPEG
                );
            } catch (final IllegalArgumentException e) {
                Log.w(TAG, "Default preview size not supported, trying alternative");
                try {
                    mUVCCamera.setPreviewSize(
                        640, 
                        480,
                        UVCCamera.FRAME_FORMAT_MJPEG
                    );
                } catch (final IllegalArgumentException e2) {
                    Log.e(TAG, "Failed to set preview size", e2);
                }
            }
            
            // Start preview
            final Surface surface = mCameraView.getSurface();
            if (surface != null) {
                mUVCCamera.setPreviewDisplay(surface);
                mUVCCamera.startPreview();
                mIsPreviewActive = true;
                
                Log.d(TAG, "Preview started");
                updateStatus("Live Preview Active");
                
                // Hide status text after 3 seconds
                mStatusText.postDelayed(() -> mStatusText.setVisibility(View.GONE), 3000);
            } else {
                Log.e(TAG, "Surface is null, cannot start preview");
                mCameraView.postDelayed(() -> openCamera(ctrlBlock), 500);
            }
            
        } catch (final Exception e) {
            Log.e(TAG, "Error opening camera", e);
            updateStatus(getString(R.string.camera_error));
            Toast.makeText(this, "Camera error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            closeCamera();
        }
    }
    
    /**
     * Close UVC Camera and stop preview
     */
    private void closeCamera() {
        if (mUVCCamera != null) {
            try {
                if (mIsPreviewActive) {
                    mUVCCamera.stopPreview();
                    mIsPreviewActive = false;
                }
                mUVCCamera.close();
                mUVCCamera.destroy();
            } catch (final Exception e) {
                Log.e(TAG, "Error closing camera", e);
            } finally {
                mUVCCamera = null;
            }
            Log.d(TAG, "Camera closed");
        }
    }
    
    /**
     * Update status text on UI thread
     */
    private void updateStatus(final String status) {
        runOnUiThread(() -> {
            mStatusText.setText(status);
            mStatusText.setVisibility(View.VISIBLE);
            Log.d(TAG, "Status: " + status);
        });
    }
    
    @Override
    protected void onStart() {
        super.onStart();
        if (mUSBMonitor != null) {
            mUSBMonitor.register();
        }
        Log.d(TAG, "onStart");
    }
    
    @Override
    protected void onStop() {
        if (mUSBMonitor != null) {
            mUSBMonitor.unregister();
        }
        super.onStop();
        Log.d(TAG, "onStop");
    }
    
    @Override
    protected void onDestroy() {
        // Close camera
        closeCamera();
        
        // Destroy USB monitor
        if (mUSBMonitor != null) {
            mUSBMonitor.destroy();
            mUSBMonitor = null;
        }
        
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }
    
    @Override
    protected void onPause() {
        // Stop preview but don't close camera
        if (mUVCCamera != null && mIsPreviewActive) {
            mUVCCamera.stopPreview();
            mIsPreviewActive = false;
        }
        super.onPause();
        Log.d(TAG, "onPause");
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // Preview will be restarted automatically when camera is connected
        Log.d(TAG, "onResume");
    }
}
