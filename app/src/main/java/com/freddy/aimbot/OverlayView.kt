package com.freddy.aimbot

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.Toast

class OverlayView : Service() {
    private lateinit var wm: WindowManager
    private lateinit var floatBtn: Button

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        floatBtn = Button(this).apply {
            text = "AIM ON"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#CCFF0000")) // Đỏ tươi
            textSize = 14f
            setOnClickListener {
                AimEngine.enabled = !AimEngine.enabled
                text = if (AimEngine.enabled) "AIM ON" else "AIM OFF"
            }
        }

        // Ép kiểu cửa sổ cho Android 8 (API 26+)
        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, 
            WindowManager.LayoutParams.WRAP_CONTENT,
            type, 
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { 
            gravity = Gravity.TOP or Gravity.START
            x = 200
            y = 400 
        }

        // Cho phép kéo thả nút đi lung tung
        floatBtn.setOnTouchListener(object : View.OnTouchListener {
            var lastX = 0; var lastY = 0; var initX = 0; var initY = 0
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        lastX = event.rawX.toInt(); lastY = event.rawY.toInt()
                        initX = params.x; initY = params.y; return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initX + (event.rawX.toInt() - lastX)
                        params.y = initY + (event.rawY.toInt() - lastY)
                        wm.updateViewLayout(floatBtn, params); return true
                    }
                }
                return false
            }
        })
        
        wm.addView(floatBtn, params)
        Toast.makeText(this, "Đã bật nút nổi AIM", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::floatBtn.isInitialized) wm.removeView(floatBtn)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
