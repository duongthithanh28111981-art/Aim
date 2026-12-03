package com.freddy.aimbot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

class AimService : AccessibilityService() {
    companion object { 
        var instance: AimService? = null 
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onDestroy() {
        instance = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val pkg = event.packageName?.toString()
            // Tự động bật Aim nếu vào Free Fire VN
            if (pkg == AimEngine.TARGET_PACKAGE) {
                AimEngine.enabled = true
            } 
            // Tự động tắt nếu mở app khác (trừ màn hình khóa/systemui)
            else if (pkg != null && pkg != "com.android.systemui") {
                AimEngine.enabled = false
            }
        }
    }

    fun swipe(x1: Float, y1: Float, x2: Float, y2: Float, duration: Long = 20) {
        val path = Path().apply { moveTo(x1, y1); lineTo(x2, y2) }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, duration))
            .build()
        dispatchGesture(gesture, null, null)
    }

    override fun onInterrupt() {}
}
