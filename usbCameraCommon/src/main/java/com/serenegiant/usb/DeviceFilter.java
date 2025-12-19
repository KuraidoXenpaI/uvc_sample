package com.serenegiant.usb;

import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbInterface;
import android.util.Log;

/**
 * DeviceFilter - Filter for USB devices
 * Used to identify UVC (USB Video Class) cameras
 */
public class DeviceFilter {
    
    private static final String TAG = "DeviceFilter";
    
    // USB Video Class constants
    public static final int USB_CLASS_VIDEO = 0x0E;
    public static final int USB_CLASS_MISC = 0xEF;
    public static final int USB_SUBCLASS_VIDEO_CONTROL = 0x01;
    public static final int USB_SUBCLASS_VIDEO_STREAMING = 0x02;
    
    // Filter parameters
    private final int mVendorId;
    private final int mProductId;
    private final int mClass;
    private final int mSubclass;
    private final int mProtocol;
    
    /**
     * Constructor with all parameters
     */
    public DeviceFilter(int vendorId, int productId, int deviceClass, int subclass, int protocol) {
        mVendorId = vendorId;
        mProductId = productId;
        mClass = deviceClass;
        mSubclass = subclass;
        mProtocol = protocol;
    }
    
    /**
     * Get default UVC device filter
     */
    public static DeviceFilter getDeviceFilter() {
        // Filter for UVC devices (class 0x0E = Video)
        return new DeviceFilter(-1, -1, USB_CLASS_VIDEO, -1, -1);
    }
    
    /**
     * Check if a device matches this filter
     */
    public boolean matches(UsbDevice device) {
        if (device == null) return false;
        
        // Check vendor ID
        if (mVendorId != -1 && device.getVendorId() != mVendorId) {
            return false;
        }
        
        // Check product ID
        if (mProductId != -1 && device.getProductId() != mProductId) {
            return false;
        }
        
        // Check device class
        if (mClass != -1 && device.getDeviceClass() != mClass) {
            // Also check interface class for composite devices
            boolean hasMatchingInterface = false;
            int interfaceCount = device.getInterfaceCount();
            
            for (int i = 0; i < interfaceCount; i++) {
                UsbInterface usbInterface = device.getInterface(i);
                
                if (matchesInterface(usbInterface)) {
                    hasMatchingInterface = true;
                    break;
                }
            }
            
            if (!hasMatchingInterface) {
                return false;
            }
        }
        
        Log.d(TAG, "Device matches filter: " + device.getDeviceName() + 
              " (VID: " + String.format("0x%04X", device.getVendorId()) +
              ", PID: " + String.format("0x%04X", device.getProductId()) + ")");
        
        return true;
    }
    
    /**
     * Check if an interface matches the filter
     */
    private boolean matchesInterface(UsbInterface usbInterface) {
        if (usbInterface == null) return false;
        
        // Check interface class
        if (mClass != -1 && usbInterface.getInterfaceClass() != mClass) {
            // Special case: check for misc class with video subclass (239/2/1)
            if (!(usbInterface.getInterfaceClass() == USB_CLASS_MISC &&
                  usbInterface.getInterfaceSubclass() == 0x02 &&
                  usbInterface.getInterfaceProtocol() == 0x01)) {
                return false;
            }
        }
        
        // Check interface subclass
        if (mSubclass != -1 && usbInterface.getInterfaceSubclass() != mSubclass) {
            return false;
        }
        
        // Check interface protocol
        if (mProtocol != -1 && usbInterface.getInterfaceProtocol() != mProtocol) {
            return false;
        }
        
        return true;
    }
    
    /**
     * Check if device is a UVC camera
     */
    public static boolean isUVCCamera(UsbDevice device) {
        if (device == null) return false;
        
        // Check device class
        if (device.getDeviceClass() == USB_CLASS_VIDEO) {
            return true;
        }
        
        // Check interfaces for composite devices
        int interfaceCount = device.getInterfaceCount();
        for (int i = 0; i < interfaceCount; i++) {
            UsbInterface usbInterface = device.getInterface(i);
            
            // Check for video class
            if (usbInterface.getInterfaceClass() == USB_CLASS_VIDEO) {
                return true;
            }
            
            // Check for misc class with video subclass (239/2/1)
            if (usbInterface.getInterfaceClass() == USB_CLASS_MISC &&
                usbInterface.getInterfaceSubclass() == 0x02 &&
                usbInterface.getInterfaceProtocol() == 0x01) {
                return true;
            }
        }
        
        return false;
    }
    
    @Override
    public String toString() {
        return "DeviceFilter{" +
               "VendorId=" + (mVendorId == -1 ? "ANY" : String.format("0x%04X", mVendorId)) +
               ", ProductId=" + (mProductId == -1 ? "ANY" : String.format("0x%04X", mProductId)) +
               ", Class=" + (mClass == -1 ? "ANY" : String.format("0x%02X", mClass)) +
               ", Subclass=" + (mSubclass == -1 ? "ANY" : String.format("0x%02X", mSubclass)) +
               ", Protocol=" + (mProtocol == -1 ? "ANY" : String.format("0x%02X", mProtocol)) +
               '}';
    }
}
