package com.freddy.aimbot

import android.graphics.Bitmap
import kotlin.math.sqrt

object AimEngine {
    const val TARGET_PACKAGE = "com.garena.ffvn"
    
    var enabled = false
    
    // TĂNG LÊN 0.9 ĐỂ GIẬT CỰC MẠNH VÀ NHANH (CHỈ DÙNG ĐỂ TEST)
    var smooth = 0.9f 
    
    // TĂNG LÊN 800F ĐỂ QUÉT GẦN NHƯ TOÀN MÀN HÌNH
    var fovRadius = 800f 
    
    fun processFrame(bmp: Bitmap): Boolean {
        if (!enabled || AimService.instance == null) return false

        val width = bmp.width
        val height = bmp.height
        val cx = width / 2f
        val cy = height / 2f

        var bestX = -1f
        var bestY = -1f
        var bestDist = Float.MAX_VALUE
        val step = 6

        for (y in 0 until height step step) {
            for (x in 0 until width step step) {
                val pixel = bmp.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF

                // Quét màu đỏ
                if (r > 170 && g < 80 && b < 80) {
                    val dx = x - cx
                    val dy = y - cy
                    val dist = sqrt(dx * dx + dy * dy)
                    
                    if (dist < fovRadius && dist < bestDist) {
                        bestDist = dist
                        bestX = x.toFloat()
                        bestY = y.toFloat()
                    }
                }
            }
        }

        if (bestX != -1f && bestY != -1f) {
            // Ngắm xuống đầu địch
            val targetY = bestY + 65f 
            val dx = (bestX - cx) * smooth
            val dy = (targetY - cy) * smooth
            
            // Khoảng cách tối thiểu (deadzone) giảm xuống 10 để nó bám sát hơn
            if (dx * dx + dy * dy > 10) {
                AimService.instance?.swipe(cx, cy, cx + dx, cy + dy, 12)
            }
            return true
        }
        return false
    }
}
