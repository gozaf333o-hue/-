package com.example.util

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

class QrMatrix(
    val size: Int,
    private val modules: BooleanArray
) {
    init {
        require(size > 0) { "QR matrix size must be positive" }
        require(modules.size == size * size) { "QR module count must equal size * size" }
    }

    fun isDark(x: Int, y: Int): Boolean {
        if (x !in 0 until size || y !in 0 until size) return false
        return modules[y * size + x]
    }

    val darkModuleCount: Int
        get() = modules.count { it }
}

object QrCodeGenerator {

    fun encode(
        content: String,
        marginModules: Int = 2
    ): QrMatrix? {
        val trimmed = content.trim()
        if (trimmed.isEmpty()) return null

        return runCatching {
            val hints = mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
                EncodeHintType.MARGIN to marginModules.coerceIn(0, 8)
            )
            val bitMatrix = QRCodeWriter().encode(
                trimmed,
                BarcodeFormat.QR_CODE,
                0,
                0,
                hints
            )
            val width = bitMatrix.width
            val height = bitMatrix.height
            val size = minOf(width, height)
            val modules = BooleanArray(size * size)
            for (y in 0 until size) {
                val rowOffset = y * size
                for (x in 0 until size) {
                    modules[rowOffset + x] = bitMatrix.get(x, y)
                }
            }
            QrMatrix(size = size, modules = modules)
        }.getOrNull()
    }
}
