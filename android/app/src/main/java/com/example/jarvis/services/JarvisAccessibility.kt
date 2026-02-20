package com.example.jarvis.services

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.util.Log

class JarvisAccessibility : AccessibilityService() {
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.i("JkAccess", "Jk Hands Connected.")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // This is where Jk "sees" the screen.
        // You can inspect event.text, event.className etc.
        // For privacy, we only log here, but you can send screen context to Brain if requested.
    }

    override fun onInterrupt() {
        Log.w("JkAccess", "Jk Hands Interrupted.")
    }
}
