package com.romadr.solitaire;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

/**
 * Accessibility integration scaffold. User must explicitly enable this service.
 * It does not yet identify cards or tap game controls automatically.
 */
public class GameAccessibilityService extends AccessibilityService {
    @Override public void onAccessibilityEvent(AccessibilityEvent event) {
        // Next development step: inspect permitted UI nodes and connect card recognition.
    }
    @Override public void onInterrupt() {}
    @Override public void onServiceConnected() { super.onServiceConnected(); }
}
