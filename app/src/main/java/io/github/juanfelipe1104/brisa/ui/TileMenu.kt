package io.github.juanfelipe1104.brisa.ui

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.KeyEvent
import android.view.Window
import android.view.WindowManager
import android.widget.LinearLayout

internal class TileMenu(activity: Activity, title: String) {
    private val tiles = TileStyle(activity)
    private val dialog = Dialog(activity)
    private val panel = LinearLayout(activity)

    init {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        panel.apply {
            orientation = LinearLayout.VERTICAL
            val inset = tiles.unit(20)
            setPadding(inset, inset, inset, inset)
            background = GradientDrawable().apply {
                cornerRadius = tiles.unit(19).toFloat()
                setColor(0xf5122038.toInt())
                setStroke(tiles.unit(1), 0x40ffffff)
            }
        }
        panel.addView(tiles.label(title, 21).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }, -1, tiles.unit(42))

    }

    fun option(text: String, destructive: Boolean = false, action: () -> Unit) {
        val item = tiles.label(text, 15).apply {
            gravity = Gravity.CENTER_VERTICAL or Gravity.START
            setPaddingRelative(tiles.unit(16), 0, tiles.unit(16), 0)
            if (destructive) setTextColor(0xffffb3ae.toInt())
        }
        tiles.style(item, text, if (destructive) 0x35df3844 else 0x254d86c8) {
            dialog.dismiss()
            action()
        }
        panel.addView(item, LinearLayout.LayoutParams(-1, tiles.unit(43)).apply {
            topMargin = tiles.unit(9)
        })
    }

    fun show() {
        dialog.setContentView(panel)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setDimAmount(.58f)
            setLayout(tiles.unit(315), WindowManager.LayoutParams.WRAP_CONTENT)
        }
        // Some TV remotes keep repeating OK while the dialog takes focus.
        dialog.setOnKeyListener { _, key, event ->
            (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER ||
                key == KeyEvent.KEYCODE_NUMPAD_ENTER) && event.repeatCount > 0
        }
        dialog.show()
        panel.getChildAt(1).requestFocus()
    }
}
