package com.serenegiant.usb;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * USBMonitor - Monitor and manage USB device connections
 * Handles device attachment, detachment, and permission requests
 */
public class USBMonitor {
    
    private static final String TAG = "USBMonitor";
    private static final String ACTION_USB_PERMISSION = "com.serenegiant.USB_PERMISSION";
    
    private final Context mContext;
    private final UsbManager mUsbManager;
    private final OnDeviceConnectListener mOnDeviceConnectListener;
    private final Handler mHandler;
    
    private final ConcurrentHashMap<UsbDevice, UsbControlBlock> mControlBlocks = new ConcurrentHashMap<>();
    private final List<DeviceFilter> mDeviceFilters = new ArrayList<>();
    
    private volatile boolean mIsRegistered = false;
    
    /**
     * Listener interface for USB device events
     */
    public interface OnDeviceConnectListener {
        /**
         * Called when a USB device is attached
         */
        void onAttach(UsbDevice device);
        
        /**
         * Called when a USB device is detached
         */
        void onDetach(UsbDevice device);
        
        /**
         * Called when USB device connection is established
         */
        void onConnect(UsbDevice device, UsbControlBlock ctrlBlock, boolean createNew);
        
        /**
         * Called when USB device is disconnected
         */
        void onDisconnect(UsbDevice device, UsbControlBlock ctrlBlock);
        
        /**
         * Called when USB permission is cancelled/denied
         */
        void onCancel(UsbDevice device);
    }
    
    /**
     * USB Control Block - Wraps USB device connection
     */
    public static class UsbControlBlock {
        private final UsbDevice mDevice;
        private final UsbDeviceConnection mConnection;
        private final int mFileDescriptor;
        
        private UsbControlBlock(UsbDevice device, UsbDeviceConnection connection) {
            mDevice = device;
            mConnection = connection;
            mFileDescriptor = connection.getFileDescriptor();
        }
        
        public UsbDevice getDevice() {
            return mDevice;
        }
        
        public UsbDeviceConnection getConnection() {
            return mConnection;
        }
        
        public int getFileDescriptor() {
            return mFileDescriptor;
        }
        
        public void close() {
            if (mConnection != null) {
                mConnection.close();
            }
        }
    }
    
    /**
     * Constructor
     */
    public USBMonitor(Context context, OnDeviceConnectListener listener) {
        mContext = context.getApplicationContext();
        mUsbManager = (UsbManager) mContext.getSystemService(Context.USB_SERVICE);
        mOnDeviceConnectListener = listener;
        mHandler = new Handler(Looper.getMainLooper());
        
        // Add default UVC device filter
        mDeviceFilters.add(DeviceFilter.getDeviceFilter());
    }
    
    /**
     * Register USB broadcast receivers
     */
    public synchronized void register() {
        if (mIsRegistered) return;
        
        IntentFilter filter = new IntentFilter();
        filter.addAction(ACTION_USB_PERMISSION);
        filter.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);
        filter.addAction(UsbManager.ACTION_USB_DEVICE_DETACHED);
        
        mContext.registerReceiver(mUsbReceiver, filter);
        mIsRegistered = true;
        
        Log.d(TAG, "USB Monitor registered");
        
        // Check for already connected devices
        checkConnectedDevices();
    }
    
    /**
     * Unregister USB broadcast receivers
     */
    public synchronized void unregister() {
        if (!mIsRegistered) return;
        
        try {
            mContext.unregisterReceiver(mUsbReceiver);
        } catch (Exception e) {
            Log.e(TAG, "Error unregistering receiver", e);
        }
        
        mIsRegistered = false;
        Log.d(TAG, "USB Monitor unregistered");
    }
    
    /**
     * Destroy and cleanup resources
     */
    public void destroy() {
        unregister();
        
        // Close all control blocks
        for (UsbControlBlock ctrlBlock : mControlBlocks.values()) {
            try {
                ctrlBlock.close();
            } catch (Exception e) {
                Log.e(TAG, "Error closing control block", e);
            }
        }
        mControlBlocks.clear();
    }
    
    /**
     * Check for already connected USB devices
     */
    private void checkConnectedDevices() {
        HashMap<String, UsbDevice> deviceList = mUsbManager.getDeviceList();
        if (deviceList != null && !deviceList.isEmpty()) {
            for (UsbDevice device : deviceList.values()) {
                if (isTargetDevice(device)) {
                    mHandler.post(() -> processAttach(device));
                }
            }
        }
    }
    
    /**
     * Request permission for USB device
     */
    public void requestPermission(UsbDevice device) {
        if (device == null) return;
        
        if (mUsbManager.hasPermission(device)) {
            // Permission already granted
            processConnect(device);
        } else {
            // Request permission
            try {
                PendingIntent permissionIntent;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    permissionIntent = PendingIntent.getBroadcast(
                        mContext, 
                        0, 
                        new Intent(ACTION_USB_PERMISSION), 
                        PendingIntent.FLAG_MUTABLE
                    );
                } else {
                    permissionIntent = PendingIntent.getBroadcast(
                        mContext, 
                        0, 
                        new Intent(ACTION_USB_PERMISSION), 
                        PendingIntent.FLAG_UPDATE_CURRENT
                    );
                }
                mUsbManager.requestPermission(device, permissionIntent);
                Log.d(TAG, "Permission requested for device: " + device.getDeviceName());
            } catch (Exception e) {
                Log.e(TAG, "Error requesting permission", e);
            }
        }
    }
    
    /**
     * Check if device is a target device (UVC camera)
     */
    private boolean isTargetDevice(UsbDevice device) {
        if (device == null) return false;
        
        // Check against device filters
        for (DeviceFilter filter : mDeviceFilters) {
            if (filter.matches(device)) {
                return true;
            }
        }
        
        return false;
    }
    
    /**
     * Process device attachment
     */
    private void processAttach(UsbDevice device) {
        if (mOnDeviceConnectListener != null) {
            mOnDeviceConnectListener.onAttach(device);
        }
    }
    
    /**
     * Process device detachment
     */
    private void processDetach(UsbDevice device) {
        // Remove and close control block
        UsbControlBlock ctrlBlock = mControlBlocks.remove(device);
        if (ctrlBlock != null) {
            if (mOnDeviceConnectListener != null) {
                mOnDeviceConnectListener.onDisconnect(device, ctrlBlock);
            }
            ctrlBlock.close();
        }
        
        if (mOnDeviceConnectListener != null) {
            mOnDeviceConnectListener.onDetach(device);
        }
    }
    
    /**
     * Process device connection
     */
    private void processConnect(UsbDevice device) {
        if (device == null) return;
        
        try {
            UsbDeviceConnection connection = mUsbManager.openDevice(device);
            if (connection != null) {
                UsbControlBlock ctrlBlock = new UsbControlBlock(device, connection);
                mControlBlocks.put(device, ctrlBlock);
                
                if (mOnDeviceConnectListener != null) {
                    mOnDeviceConnectListener.onConnect(device, ctrlBlock, true);
                }
                
                Log.d(TAG, "Device connected: " + device.getDeviceName());
            } else {
                Log.e(TAG, "Failed to open device connection");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error connecting to device", e);
        }
    }
    
    /**
     * USB Broadcast Receiver
     */
    private final BroadcastReceiver mUsbReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action == null) return;
            
            UsbDevice device = intent.getParcelableExtra(UsbManager.EXTRA_DEVICE);
            
            switch (action) {
                case ACTION_USB_PERMISSION:
                    synchronized (this) {
                        if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                            if (device != null) {
                                Log.d(TAG, "Permission granted for device: " + device.getDeviceName());
                                processConnect(device);
                            }
                        } else {
                            Log.w(TAG, "Permission denied for device: " + 
                                (device != null ? device.getDeviceName() : "null"));
                            if (device != null && mOnDeviceConnectListener != null) {
                                mOnDeviceConnectListener.onCancel(device);
                            }
                        }
                    }
                    break;
                    
                case UsbManager.ACTION_USB_DEVICE_ATTACHED:
                    if (device != null && isTargetDevice(device)) {
                        Log.d(TAG, "Device attached: " + device.getDeviceName());
                        processAttach(device);
                    }
                    break;
                    
                case UsbManager.ACTION_USB_DEVICE_DETACHED:
                    if (device != null) {
                        Log.d(TAG, "Device detached: " + device.getDeviceName());
                        processDetach(device);
                    }
                    break;
            }
        }
    };
}
