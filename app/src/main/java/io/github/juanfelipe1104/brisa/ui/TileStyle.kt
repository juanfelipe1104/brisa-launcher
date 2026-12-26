package io.github.juanfelipe1104.brisa.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView

internal class TileStyle(private val context: Context) {
    fun unit(value: Int) = (value * context.resources.displayMetrics.widthPixels / 960f).toInt()

    fun row() = LinearLayout(context).apply {
        gravity = Gravity.CENTER_VERTICAL
        clipChildren = false
        clipToPadding = false
    }

    fun weight() = LinearLayout.LayoutParams(0, -1, 1f)

    fun label(value: String, size: Int) = TextView(context).apply {
        text = value
        gravity = Gravity.CENTER
        setTextSize(0, unit(size).toFloat())
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
        maxLines = 2
    }

    fun style(view: View, name: String, color: Int, onFocused: () -> Unit = {}, action: () -> Unit) {
        view.contentDescription = name
        view.isFocusable = true
        view.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = unit(12).toFloat()
        }
        view.clipToOutline = true
        view.setOnClickListener { action() }
        view.setOnFocusChangeListener { v, focused ->
            if (focused) onFocused()
            val scale = if (focused) 1.055f else 1f
            v.animate().scaleX(scale).scaleY(scale).setDuration(145).start()
            v.foreground = if (!focused) null else GradientDrawable().apply {
                cornerRadius = unit(12).toFloat()
                setStroke(unit(3), Color.WHITE)
            }
        }
    }
}
