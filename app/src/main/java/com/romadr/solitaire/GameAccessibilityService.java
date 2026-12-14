package com.romadr.solitaire;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.accessibilityservice.AccessibilityService.ScreenshotResult;
import android.graphics.Bitmap;
import android.graphics.ColorSpace;
import android.graphics.Path;
import android.hardware.HardwareBuffer;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.view.Display;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.concurrent.Executor;

/**
 * Device-side bridge for the ROMA Solitaire player.
 * The user must explicitly enable this accessibility service.
 * Screen capture and gesture primitives are provided; card recognition and
 * the complete Klondike decision loop are still separate work.
 */
public class GameAccessibilityService extends AccessibilityService {
    private static volatile GameAccessibilityService instance;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Executor mainExecutor = command -> mainHandler.post(command);
    private volatile boolean captureInProgress;
    public static volatile Bitmap latestFrame;

    @Override public void onServiceConnected() {
        super.onServiceConnected();
        instance = this;
    }

    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && !captureInProgress) {
            captureScreen();
        }
    }

    private void captureScreen() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R || captureInProgress) return;
        captureInProgress = true;
        takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, new TakeScreenshotCallback() {
            @Override public void onSuccess(ScreenshotResult result) {
                HardwareBuffer buffer = result.getHardwareBuffer();
                try {
                    Bitmap frame = Bitmap.wrapHardwareBuffer(buffer, result.getColorSpace());
                    if (frame != null) latestFrame = frame.copy(Bitmap.Config.ARGB_8888, false);
                } finally {
                    buffer.close();
                    captureInProgress = false;
                }
            }
            @Override public void onFailure(int errorCode) {
                captureInProgress = false;
            }
        });
    }

    /** Dispatch a tap after the game board has been recognized and validated. */
    public static boolean tap(float x, float y) {
        GameAccessibilityService service = instance;
        if (service == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return false;
        Path path = new Path();
        path.moveTo(x, y);
        return service.dispatchGesture(new GestureDescription.Builder()
            .addStroke(new GestureDescription.StrokeDescription(path, 0, 80)).build(), null, null);
    }

    @Override public void onInterrupt() {
        instance = null;
    }
}
