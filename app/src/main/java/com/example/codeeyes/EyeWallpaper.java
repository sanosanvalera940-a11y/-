package com.example.codeeyes;

import android.graphics.Canvas;
import android.os.Handler;
import android.os.Looper;
import android.service.wallpaper.WallpaperService;
import android.view.MotionEvent;
import android.view.SurfaceHolder;

public class EyeWallpaper extends WallpaperService {
    @Override
    public Engine onCreateEngine() {
        return new EyeEngine();
    }

    private class EyeEngine extends Engine {
        private final EyeRenderer eye = new EyeRenderer();
        private final Handler handler = new Handler(Looper.getMainLooper());
        private final Runnable frame = this::drawFrame;
        private boolean visible;

        @Override
        public void onCreate(SurfaceHolder holder) {
            super.onCreate(holder);
            setTouchEventsEnabled(true);
        }

        @Override
        public void onVisibilityChanged(boolean v) {
            visible = v;
            handler.removeCallbacks(frame);
            if (v) {
                eye.core.style = getSharedPreferences("eyes", MODE_PRIVATE).getInt("style", 0);
                drawFrame();
            }
        }

        @Override
        public void onTouchEvent(MotionEvent e) {
            eye.touch(e.getX(), e.getY());
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            visible = false;
            handler.removeCallbacks(frame);
        }

        private void drawFrame() {
            handler.removeCallbacks(frame);
            if (!visible) return;
            SurfaceHolder holder = getSurfaceHolder();
            Canvas canvas = null;
            try {
                canvas = holder.lockHardwareCanvas();
                if (canvas != null) eye.draw(canvas, canvas.getWidth(), canvas.getHeight());
            } finally {
                if (canvas != null) holder.unlockCanvasAndPost(canvas);
            }
            handler.postDelayed(frame, 33);
        }
    }
}
