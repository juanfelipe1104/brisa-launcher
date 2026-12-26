package io.github.juanfelipe1104.brisa.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Space
import android.widget.TextClock

internal class HomeScreen(
    context: Context,
    customize: () -> Unit,
    openSettings: () -> Unit,
    private val inputs: InputMenu
) {
    private val tiles = TileStyle(context)
    val root = FrameLayout(context)
    val wallpaper = ImageView(context).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
    val grid = FrameLayout(context)
    private val moveHint = TextView(context)
    private val inputsBar = tiles.row().apply {
        setPadding(tiles.unit(54), tiles.unit(9), tiles.unit(54), tiles.unit(23))
    }

    init {
        with(tiles) {
            root.setBackgroundColor(Color.rgb(5, 17, 35))
            root.addView(wallpaper, -1, -1)
            root.addView(View(context).apply {
                background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                    intArrayOf(0x55081830, 0x22081830, 0xcc06152a.toInt(), 0xff041022.toInt()))
            }, -1, -1)

            val header = row()
            header.setPadding(unit(36), 0, unit(32), 0)
            val brand = label("≋ Brisa", 27)
            style(brand, "Personalizar Brisa", Color.TRANSPARENT) { customize() }
            header.addView(brand, unit(122), unit(44))
            header.addView(Space(context), weight())
            header.addView(TextClock(context).apply {
                format24Hour = "HH:mm"
                format12Hour = "HH:mm"
                setTextColor(Color.WHITE)
                setTextSize(0, unit(20).toFloat())
                setPadding(0, 0, unit(12), 0)
            })
            val gear = label("⚙", 27)
            header.addView(gear, unit(48), unit(44))
            style(gear, "Ajustes del televisor", 0x22000000) { openSettings() }
            gear.setOnLongClickListener { customize(); true }
            root.addView(header, -1, unit(68))

            // AppGrid sizes this viewport to exactly two row strides.
            root.addView(grid, FrameLayout.LayoutParams(-1, 0, Gravity.BOTTOM).apply {
                bottomMargin = unit(106)
            })
            renderInputs()
            root.addView(inputsBar, FrameLayout.LayoutParams(-1, unit(78), Gravity.BOTTOM))
            moveHint.apply {
                visibility = View.GONE
                gravity = Gravity.CENTER
                setTextColor(Color.WHITE)
                setTextSize(0, unit(15).toFloat())
                background = GradientDrawable().apply {
                    cornerRadius = unit(14).toFloat()
                    setColor(0xee192e4b.toInt())
                }
            }
            root.addView(moveHint, FrameLayout.LayoutParams(-1, unit(48), Gravity.BOTTOM).apply {
                setMargins(unit(58), 0, unit(58), unit(22))
            })
        }
    }

    fun showMoveHint(hint: String?) {
        inputsBar.visibility = if (hint == null) View.VISIBLE else View.INVISIBLE
        moveHint.text = hint
        moveHint.visibility = if (hint == null) View.GONE else View.VISIBLE
    }

    fun renderInputs() = with(tiles) {
        val previous = inputsBar.indexOfChild(inputsBar.focusedChild)
        inputsBar.removeAllViews()
        inputs.visible().forEach { input ->
            val config = inputs.config(input)
            val item = label(config.label(input), 15).apply {
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                setPadding(unit(8), 0, unit(8), 0)
                setOnLongClickListener { inputs.show(input); true }
            }
            style(item, config.description(input), 0x36aacaff, action = input.open)
            inputsBar.addView(item, weight().apply { setMargins(unit(7), 0, unit(7), 0) })
        }
        if (previous >= 0) {
            val target = previous.coerceAtMost(inputsBar.childCount - 1)
            if (target >= 0) inputsBar.getChildAt(target).requestFocus() else grid.requestFocus()
        }
    }
}
