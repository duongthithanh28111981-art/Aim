package com.freddy.aimbot

import android.graphics.Bitmap
import kotlin.math.sqrt

object AimEngine {
    const val TARGET_PACKAGE = "com.garena.ffvn"
    
    var enabled = false
    
    // 1. TỐC ĐỘ KÉO: 1.0f (Max - Kéo 1 phát dính thẳng mặt địch luôn)
    var smooth = 1.0f 
    
    // 2. BÁN KÍNH QUÉT: 1000f (Quét toàn bộ màn hình, hễ thấy địch ở đâu là bắn tới đó)
    var fovRadius = 1000f 
    
    fun processFrame(bmp: Bitmap): Boolean {
        if (!enabled || AimService.instance == null) return false

        val width = bmp.width
        val height = bmp.height
        val cx = width / 2f
        val cy = height / 2f

        var bestX = -1f
        var bestY = -1f
        var bestDist = Float.MAX_VALUE
        
        // 3. QUÉT DÀY ĐẶC: step = 2 (Quét từng 2 pixel một, siêu nhạy, không bỏ sót bất kỳ thanh máu nào)
        val step = 2 

        for (y in 0 until height step step) {
            for (x in 0 until width step step) {
                val pixel = bmp.getPixel(x, y)
                val r = (pixel shr 16) and 0xFF
                val g = (pixel shr 8) and 0xFF
                val b = pixel and 0xFF

                // 4. BẮT MÀU ĐỎ DIỆN RỘNG: Nhận diện mọi thể loại màu đỏ (từ đỏ tươi đến đỏ sẫm)
                if (r > 150 && g < 100 && b < 100) {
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
            
            // Deadzone siêu nhỏ (chỉ 5 pixel) để nó bám dính chặt không buông
            if (dx * dx + dy * dy > 5) {
                // Thời gian vuốt siêu ngắn (5ms) để phản hồi tức thì
                AimService.instance?.swipe(cx, cy, cx + dx, cy + dy, 5)
            }
            return true
        }
        return false
    }
}
