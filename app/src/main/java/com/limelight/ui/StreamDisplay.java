package com.limelight.ui;

import android.view.KeyEvent;
import android.view.Surface;
import android.view.View;

/**
 * Abstraction over the view that receives decoded video frames.
 *
 * Two implementations exist: the low-latency SurfaceView based {@link StreamView}
 * used in the default landscape mode, and the {@link StreamTextureView} used when
 * the stream is rotated into portrait mode (a SurfaceView's surface does not follow
 * view transforms, but a TextureView does).
 */
public interface StreamDisplay {
    View getView();

    void setDesiredAspectRatio(double aspectRatio);

    void setInputCallbacks(InputCallbacks callbacks);

    void setSurfaceCallback(SurfaceCallback callback);

    Surface getSurface();

    boolean isSurfaceValid();

    void setFixedSize(int width, int height);

    interface InputCallbacks {
        boolean handleKeyUp(KeyEvent event);
        boolean handleKeyDown(KeyEvent event);
    }

    interface SurfaceCallback {
        void onSurfaceCreated(Surface surface);
        void onSurfaceChanged(Surface surface, int width, int height);
        void onSurfaceDestroyed(Surface surface);
    }
}
