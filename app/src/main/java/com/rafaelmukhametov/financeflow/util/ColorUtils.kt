package com.rafaelmukhametov.financeflow.util

import androidx.compose.ui.graphics.Color
import java.util.Locale

object ColorUtils {
    fun hexToColor(hex: String): Color {
        val hexColor = hex.replace("#", "")
        return when (hexColor.length) {
            6 -> {
                val r = hexColor.substring(0, 2).toInt(16) / 255f
                val g = hexColor.substring(2, 4).toInt(16) / 255f
                val b = hexColor.substring(4, 6).toInt(16) / 255f
                Color(r, g, b)
            }
            8 -> {
                val a = hexColor.substring(0, 2).toInt(16) / 255f
                val r = hexColor.substring(2, 4).toInt(16) / 255f
                val g = hexColor.substring(4, 6).toInt(16) / 255f
                val b = hexColor.substring(6, 8).toInt(16) / 255f
                Color(r, g, b, a)
            }
            else -> Color.Gray
        }
    }
    
    fun colorToHex(color: Color): String {
        val r = (color.red * 255).toInt()
        val g = (color.green * 255).toInt()
        val b = (color.blue * 255).toInt()
        return String.format(Locale.getDefault(), "#%02X%02X%02X", r, g, b)
    }
}

