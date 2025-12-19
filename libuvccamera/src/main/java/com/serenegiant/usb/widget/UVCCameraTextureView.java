package com.serenegiant.usb.widget;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.util.AttributeSet;
import android.util.Log;
import android.view.Surface;
import android.view.TextureView;

/**
 * UVCCameraTextureView - A TextureView for displaying UVC camera preview
 */
public class UVCCameraTextureView extends TextureView implements TextureView.SurfaceTextureListener {
    
    private static final String TAG = "UVCCameraTextureView";
    
    private Surface mSurface;
    private float mAspectRatio = 16.0f / 9.0f;
    
    public UVCCameraTextureView(Context context) {
        this(context, null);
    }
    
    public UVCCameraTextureView(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }
    
    public UVCCameraTextureView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setSurfaceTextureListener(this);
    }
    
    /**
     * Set the aspect ratio for this view
     */
    public void setAspectRatio(float aspectRatio) {
        if (aspectRatio < 0) {
            throw new IllegalArgumentException("Aspect ratio must be positive");
        }
        if (mAspectRatio != aspectRatio) {
            mAspectRatio = aspectRatio;
            requestLayout();
        }
    }
    
    /**
     * Get the current aspect ratio
     */
    public float getAspectRatio() {
        return mAspectRatio;
    }
    
    /**
     * Get the surface for rendering
     */
    public Surface getSurface() {
        return mSurface;
    }
    
    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        
        if (mAspectRatio > 0) {
            // Calculate dimensions that maintain aspect ratio
            float viewAspectRatio = (float) width / height;
            
            if (viewAspectRatio > mAspectRatio) {
                // View is wider than desired ratio, adjust width
                width = (int) (height * mAspectRatio);
            } else {
                // View is taller than desired ratio, adjust height
                height = (int) (width / mAspectRatio);
            }
        }
        
        setMeasuredDimension(width, height);
    }
    
    // SurfaceTextureListener callbacks
    
    @Override
    public void onSurfaceTextureAvailable(SurfaceTexture surface, int width, int height) {
        Log.d(TAG, "onSurfaceTextureAvailable: " + width + "x" + height);
        mSurface = new Surface(surface);
    }
    
    @Override
    public void onSurfaceTextureSizeChanged(SurfaceTexture surface, int width, int height) {
        Log.d(TAG, "onSurfaceTextureSizeChanged: " + width + "x" + height);
    }
    
    @Override
    public boolean onSurfaceTextureDestroyed(SurfaceTexture surface) {
        Log.d(TAG, "onSurfaceTextureDestroyed");
        if (mSurface != null) {
            mSurface.release();
            mSurface = null;
        }
        return true;
    }
    
    @Override
    public void onSurfaceTextureUpdated(SurfaceTexture surface) {
        // Called when the SurfaceTexture is updated
        // This is called frequently, so we don't log here
    }
}
