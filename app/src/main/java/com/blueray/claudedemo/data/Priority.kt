package com.blueray.claudedemo.data

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import com.blueray.claudedemo.R

enum class Priority(@param:StringRes val labelRes: Int, val color: Color) {
    LOW(R.string.priority_low, Color(0xFF2E7D32)),       // green 800
    MEDIUM(R.string.priority_medium, Color(0xFFF9A825)), // amber 800
    HIGH(R.string.priority_high, Color(0xFFC62828));     // red 800

    companion object {
        fun fromName(name: String?): Priority =
            entries.firstOrNull { it.name == name } ?: MEDIUM
    }
}
