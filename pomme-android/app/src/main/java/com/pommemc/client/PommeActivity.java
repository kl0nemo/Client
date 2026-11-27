package com.pommemc.client;

import android.app.NativeActivity;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;

/** NativeActivity plus pointer capture (mouse look) and immersive full screen. */
public class PommeActivity extends NativeActivity {
    private volatile boolean wantCapture;
    private Process server;

    /** Singleplayer: launch.txt pointing at 127.0.0.1:25565 starts the bundled Pumpkin. */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        try {
            File launch = new File(getFilesDir(), "launch.txt");
            String args = launch.exists() ? new String(Files.readAllBytes(launch.toPath())) : "";
            if (args.contains("127.0.0.1:25565")) startServer();
        } catch (Exception e) {
            Log.e("pomme", "server start failed", e);
        }
        super.onCreate(savedInstanceState);
    }

    private void startServer() throws Exception {
        File dir = new File(getFilesDir(), "server");
        dir.mkdirs();
        File cfg = new File(dir, "pumpkin.toml");
        if (!cfg.exists()) {
            try (InputStream in = getAssets().open("pumpkin.toml");
                 OutputStream out = new FileOutputStream(cfg)) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            }
        }
        // Одиночна = «чіти увімкнені»: команди (/tp, /gamemode, /time…) для власника.
        // Pumpkin переписує конфіг повністю, тож правимо і вже наявний файл.
        try {
            String text = new String(java.nio.file.Files.readAllBytes(cfg.toPath()), "UTF-8");
            if (text.contains("default_op_level = 0")) {
                text = text.replace("default_op_level = 0", "default_op_level = 4");
                java.nio.file.Files.write(cfg.toPath(), text.getBytes("UTF-8"));
            }
        } catch (Exception ignored) {
        }
        String exe = getApplicationInfo().nativeLibraryDir + "/libpumpkin.so";
        ProcessBuilder pb = new ProcessBuilder("/system/bin/nice", "-n", "10", exe).directory(dir).redirectErrorStream(true)
                .redirectOutput(ProcessBuilder.Redirect.appendTo(new File(dir, "server.log")));
        pb.environment().put("HOME", dir.getAbsolutePath());
        server = pb.start();
        Log.i("pomme", "pumpkin started: " + exe);
    }

    @Override
    protected void onDestroy() {
        if (server != null) {
            try {
                server.getOutputStream().write("stop\n".getBytes());
                server.getOutputStream().flush();
                if (!server.waitFor(5, java.util.concurrent.TimeUnit.SECONDS)) server.destroy();
            } catch (Exception e) {
                server.destroy();
            }
        }
        super.onDestroy();
    }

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
