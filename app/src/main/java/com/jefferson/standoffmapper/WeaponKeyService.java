package com.jefferson.standoffmapper;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.SharedPreferences;
import android.graphics.Path;
import android.graphics.Point;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;

public class WeaponKeyService extends AccessibilityService {
    private static final String GAME_PACKAGE = "com.axlebolt.standoff2";
    private long lastRun = 0L;
    private boolean capturedKey2 = false;
    private String activePackage = "";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event != null && event.getPackageName() != null) {
            activePackage = event.getPackageName().toString();
        }
    }

    @Override
    public void onInterrupt() {
        capturedKey2 = false;
    }

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        if (event.getKeyCode() != KeyEvent.KEYCODE_2) return super.onKeyEvent(event);

        if (event.getAction() == KeyEvent.ACTION_UP) {
            boolean wasCaptured = capturedKey2;
            capturedKey2 = false;
            return wasCaptured;
        }

        if (event.getAction() != KeyEvent.ACTION_DOWN || event.getRepeatCount() != 0) {
            return capturedKey2;
        }

        if (!GAME_PACKAGE.equals(activePackage)) return false;

        capturedKey2 = true;
        long now = System.currentTimeMillis();
        if (now - lastRun >= 350L) {
            lastRun = now;
            performWeaponDrag();
        }
        return true;
    }

    private void performWeaponDrag() {
        try {
            SharedPreferences prefs = getSharedPreferences("mapper", MODE_PRIVATE);
            float sx = clamp(Float.parseFloat(prefs.getString("sx", "88"))) / 100f;
            float sy = clamp(Float.parseFloat(prefs.getString("sy", "82"))) / 100f;
            float ex = clamp(Float.parseFloat(prefs.getString("ex", "88"))) / 100f;
            float ey = clamp(Float.parseFloat(prefs.getString("ey", "70"))) / 100f;

            Point size = new Point();
            WindowManager wm = (WindowManager) getSystemService(WINDOW_SERVICE);
            if (wm == null) return;
            wm.getDefaultDisplay().getRealSize(size);
            if (size.x <= 0 || size.y <= 0) return;

            Path path = new Path();
            path.moveTo(sx * size.x, sy * size.y);
            path.lineTo(ex * size.x, ey * size.y);
            GestureDescription gesture = new GestureDescription.Builder()
                .addStroke(new GestureDescription.StrokeDescription(path, 0L, 180L))
                .build();
            dispatchGesture(gesture, null, null);
        } catch (RuntimeException ignored) {
            // Invalid user input must never crash the accessibility service.
        }
    }

    private float clamp(float value) {
        return Math.max(0f, Math.min(100f, value));
    }
}
