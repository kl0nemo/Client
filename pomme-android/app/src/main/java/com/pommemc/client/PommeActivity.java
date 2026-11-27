package com.pommemc.client;

import android.app.NativeActivity;
import android.view.View;

/** NativeActivity plus pointer capture (mouse look) and immersive full screen. */
public class PommeActivity extends NativeActivity {
    private volatile boolean wantCapture;

    /** Called from native code (any thread). */
    public void pommeSetPointerCapture(boolean on) {
        wantCapture = on;
        runOnUiThread(new Runnable() {
            @Override public void run() { applyCapture(); }
        });
    }

    private void applyCapture() {
        View v = getWindow().getDecorView();
        if (wantCapture) {
            if (v.hasWindowFocus()) v.requestPointerCapture();
        } else {
            v.releasePointerCapture();
        }
    }

    @SuppressWarnings("deprecation")
    private void hideSystemBars() {
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemBars();
            applyCapture();
        }
    }
}
