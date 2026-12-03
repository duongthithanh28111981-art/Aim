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
    private var wm: WindowManager? = null
    private var floatBtn: Button? = null

    override fun onCreate() {
        super.onCreate()
        
        try {
            wm = getSystemService(WINDOW_SERVICE) as WindowManager

            floatBtn = Button(this).apply {
                text = "AIM ON"
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.parseColor("#00FF00")) // Đổi sang màu xanh lá cho dễ thấy
                textSize = 14f
                setOnClickListener {
                    AimEngine.enabled = !AimEngine.enabled
                    text = if (AimEngine.enabled) "AIM ON" else "AIM OFF"
                }
            }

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
                x = 100
                y = 500 
            }

            floatBtn?.setOnTouchListener(object : View.OnTouchListener {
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
                            wm?.updateViewLayout(floatBtn, params); return true
                        }
                    }
                    return false
                }
            })
            
            wm?.addView(floatBtn, params)
            Toast.makeText(this, "Đã bật nút AIM thành công!", Toast.LENGTH_SHORT).show()
            
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Lỗi tạo nút: " + e.message, Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            if (floatBtn != null && wm != null) {
                wm?.removeView(floatBtn)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
