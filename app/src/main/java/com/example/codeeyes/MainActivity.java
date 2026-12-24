package com.example.codeeyes;

import android.app.Activity;
import android.app.WallpaperManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        SharedPreferences prefs = getSharedPreferences("eyes", MODE_PRIVATE);
        EyeView view = new EyeView(this);
        view.eye.core.style = prefs.getInt("style", 0);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF000000);
        root.setFitsSystemWindows(true);
        root.addView(view, new LinearLayout.LayoutParams(-1, 0, 1));

        for (int i = 0; i < EyeCore.NAMES.length; i++) {
            final int style = i;
            Button b = new Button(this);
            b.setText(EyeCore.NAMES[i]);
            b.setOnClickListener(v -> {
                view.eye.core.style = style;
                prefs.edit().putInt("style", style).apply();
            });
            root.addView(b, new LinearLayout.LayoutParams(-1, -2));
        }

        Button set = new Button(this);
        set.setText("УСТАНОВИТЬ НА ОБОИ");
        set.setOnClickListener(v -> {
            Intent intent = new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
            intent.putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    new ComponentName(this, EyeWallpaper.class));
            startActivity(intent);
        });
        root.addView(set, new LinearLayout.LayoutParams(-1, -2));
        setContentView(root);
    }

    static class EyeView extends View {
        final EyeRenderer eye = new EyeRenderer();

        EyeView(Context context) {
            super(context);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            eye.draw(canvas, getWidth(), getHeight());
            postInvalidateDelayed(33);
        }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            eye.touch(e.getX(), e.getY());
            return true;
        }
    }
}
