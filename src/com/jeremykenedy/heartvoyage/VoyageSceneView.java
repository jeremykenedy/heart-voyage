package com.jeremykenedy.heartvoyage;

import android.content.Context;
import android.content.SharedPreferences;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import java.util.Random;

public final class VoyageSceneView extends GLSurfaceView {
  private final VoyageRenderer renderer;
  private final Handler handler = new Handler(Looper.getMainLooper());
  private boolean running;
  private long previous;
  private final Runnable tick =
      new Runnable() {
        @Override
        public void run() {
          if (!running) return;
          long now = SystemClock.uptimeMillis();
          renderer.seconds += Math.min(.1f, Math.max(0, now - previous) * .001f);
          previous = now;
          requestRender();
          handler.postDelayed(this, 33);
        }
      };

  public VoyageSceneView(Context context) {
    super(context);
    SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
    String[] values = new String[VoyageOptions.SCHEMA.length];
    for (int i = 0; i < values.length; i++)
      values[i] = prefs.getString(VoyageOptions.SCHEMA[i][0], VoyageOptions.SCHEMA[i][2]);
    renderer =
        new VoyageRenderer(
            context,
            new VoyageOptions(values, new Random(), prefs.getBoolean("randomize_all", false)));
    setEGLContextClientVersion(2);
    setEGLConfigChooser(8, 8, 8, 0, 0, 0);
    setRenderer(renderer);
    setRenderMode(RENDERMODE_WHEN_DIRTY);
  }

  @Override
  protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
    super.onSizeChanged(width, height, oldWidth, oldHeight);
    if (width <= 0 || height <= 0) return;
    // Limit fragment work on TV GPUs while preserving the display aspect.
    float scale = Math.min(1f, 1440f / Math.max(width, height));
    getHolder().setFixedSize(Math.round(width * scale), Math.round(height * scale));
  }

  public void start() {
    if (running) return;
    running = true;
    previous = SystemClock.uptimeMillis();
    onResume();
    handler.post(tick);
  }

  public void stop() {
    if (!running) return;
    running = false;
    handler.removeCallbacks(tick);
    onPause();
  }

  public void release() {
    stop();
  }

  @Override
  protected void onDetachedFromWindow() {
    stop();
    super.onDetachedFromWindow();
  }
}
