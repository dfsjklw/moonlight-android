package com.limelight.ui;

import android.content.Context;
import android.graphics.SurfaceTexture;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;

/**
 * TextureView based stream display used for portrait streaming.
 *
 * Unlike SurfaceView, a TextureView is drawn as part of the normal view hierarchy,
 * so it can be oversized and clipped by its parent container to show a centered
 * crop of the decoded frame. The trade-off is that HDR output is not supported on
 * this path.
 */
public class StreamTextureView extends TextureView implements StreamDisplay {
    private double desiredAspectRatio;
    private InputCallbacks inputCallbacks;
    private SurfaceCallback surfaceCallback;
    private Surface surface;
    private boolean surfaceTextureAvailable;

    private final SurfaceTextureListener surfaceTextureListener = new SurfaceTextureListener() {
        @Override
        public void onSurfaceTextureAvailable(SurfaceTexture surfaceTexture, int width, int height) {
            surfaceTextureAvailable = true;
            surface = new Surface(surfaceTexture);

            if (surfaceCallback != null) {
                surfaceCallback.onSurfaceCreated(surface);
                surfaceCallback.onSurfaceChanged(surface, width, height);
            }
        }

        @Override
        public void onSurfaceTextureSizeChanged(SurfaceTexture surfaceTexture, int width, int height) {
            if (surfaceCallback != null && surface != null) {
                surfaceCallback.onSurfaceChanged(surface, width, height);
            }
        }

        @Override
        public boolean onSurfaceTextureDestroyed(SurfaceTexture surfaceTexture) {
            surfaceTextureAvailable = false;

            if (surfaceCallback != null && surface != null) {
                surfaceCallback.onSurfaceDestroyed(surface);
            }

            if (surface != null) {
                surface.release();
                surface = null;
            }

            // Allow the framework to release the SurfaceTexture as well
            return true;
        }

        @Override
        public void onSurfaceTextureUpdated(SurfaceTexture surfaceTexture) {
        }
    };

    public StreamTextureView(Context context) {
        super(context);
        init();
    }

    public StreamTextureView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public StreamTextureView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    public StreamTextureView(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        init();
    }

    private void init() {
        setOpaque(true);
        setSurfaceTextureListener(surfaceTextureListener);
    }

    @Override
    public View getView() {
        return this;
    }

    @Override
    public void setDesiredAspectRatio(double aspectRatio) {
        this.desiredAspectRatio = aspectRatio;
        requestLayout();
    }

    @Override
    public void setInputCallbacks(InputCallbacks callbacks) {
        this.inputCallbacks = callbacks;
    }

    @Override
    public void setSurfaceCallback(SurfaceCallback callback) {
        this.surfaceCallback = callback;

        // The SurfaceTexture may have become available before the owner was ready
        // to receive callbacks, so deliver the pending notification now.
        if (surfaceTextureAvailable && surface != null) {
            callback.onSurfaceCreated(surface);
            callback.onSurfaceChanged(surface, getWidth(), getHeight());
        }
    }

    @Override
    public Surface getSurface() {
        return surface;
    }

    @Override
    public boolean isSurfaceValid() {
        return surface != null && surface.isValid();
    }

    @Override
    public void setFixedSize(int width, int height) {
        // The decoder configures the SurfaceTexture buffer size from the stream format
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        // If no fixed aspect ratio has been provided, simply use the default onMeasure() behavior
        if (desiredAspectRatio == 0) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec);
            return;
        }

        int widthSize = MeasureSpec.getSize(widthMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);

        int measuredHeight, measuredWidth;
        if (widthSize > heightSize * desiredAspectRatio) {
            measuredHeight = heightSize;
            measuredWidth = (int)(measuredHeight * desiredAspectRatio);
        } else {
            measuredWidth = widthSize;
            measuredHeight = (int)(measuredWidth / desiredAspectRatio);
        }

        setMeasuredDimension(measuredWidth, measuredHeight);
    }

    @Override
    public boolean onKeyPreIme(int keyCode, KeyEvent event) {
        // This callback allows us to override dumb IME behavior like when
        // Samsung's default keyboard consumes Shift+Space.
        if (inputCallbacks != null) {
            if (event.getAction() == KeyEvent.ACTION_DOWN) {
                if (inputCallbacks.handleKeyDown(event)) {
                    return true;
                }
            }
            else if (event.getAction() == KeyEvent.ACTION_UP) {
                if (inputCallbacks.handleKeyUp(event)) {
                    return true;
                }
            }
        }

        return super.onKeyPreIme(keyCode, event);
    }
}
