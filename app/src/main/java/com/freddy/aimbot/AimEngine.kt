package com.freddy.aimbot

import android.graphics.Bitmap
import android.graphics.PointF
import kotlin.math.sqrt

object AimEngine {
    const val TARGET_PACKAGE = "com.garena.ffvn"
    
    var enabled = false
    var smooth = 0.4f
    var fovRadius = 350f
    
    fun processFrame(bmp: Bitmap, currentAppPackage: String?): Boolean {
        if (!enabled || AimService.instance == null) return false
        if (currentAppPackage != TARGET_PACKAGE) return false

        val width = bmp.width
        val height = bmp.height
        val cx = width / 2f
        val cy = height / 2f

        var bestX = -1f
        var bestY = -1f
        var bestDist = Float.MAX_VALUE
        
        // Step = 6 tối ưu cho chip Helio P35 của Oppo A5s
        val step = 6

        for (y in 0 until height step step) {
            for (x in 0 until width step step) {
                val pixel = bmp.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF

                // Nhận diện màu đỏ tươi của thanh máu (FF)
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
            // Offset ngắm xuống đầu địch (Tùy chỉnh 50-70 tùy độ phân giải)
            val targetY = bestY + 65f 
            val dx = (bestX - cx) * smooth
            val dy = (targetY - cy) * smooth
            
            if (dx * dx + dy * dy > 30) {
                AimService.instance?.swipe(cx, cy, cx + dx, cy + dy, 12)
            }
            return true
        }
        return false
    }
}
