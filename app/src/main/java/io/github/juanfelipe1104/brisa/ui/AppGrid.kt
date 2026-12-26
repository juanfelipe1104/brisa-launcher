package io.github.juanfelipe1104.brisa.ui

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.ComponentName
import android.content.pm.ResolveInfo
import android.view.KeyEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.Toast
import io.github.juanfelipe1104.brisa.apps.Direction
import io.github.juanfelipe1104.brisa.apps.GridOrder
import java.util.concurrent.ExecutorService

internal class AppGrid(
    private val grid: FrameLayout,
    private val worker: ExecutorService,
    private val openApp: (ComponentName) -> Unit,
    private val showMenu: (ResolveInfo) -> Unit,
    private val showHidden: () -> Unit,
    private val showHint: (String?) -> Unit,
    private val saveMove: (String, Int) -> Unit
) {
    private val context = grid.context
    private val tiles = TileStyle(context)
    private val packageManager = context.packageManager
    private val cards = mutableMapOf<String, FrameLayout>()
    private var order = GridOrder(emptyList(), 5)
    private var selected = ""
    private var generation = 0
    private var columnWidth = 0
    private var rowHeight = 0
    private var wobble: ObjectAnimator? = null

    fun render(apps: List<ResolveInfo>, columns: Int): Unit = with(tiles) {
        val packages = apps.map { it.activityInfo.packageName }
        if (generation > 0 && order.columns == columns && order.items == packages) return
        cancelMove()
        val version = ++generation
        order = GridOrder(packages, columns)
        cards.clear()
        grid.removeAllViews()
        columnWidth = (context.resources.displayMetrics.widthPixels - unit(64)) / columns
        val cardWidth = columnWidth - unit(14)
        val cardHeight = cardWidth * 9 / 16
        rowHeight = cardHeight + unit(16)
        val rows = ((apps.size + columns - 1) / columns).coerceIn(1, 2)
        grid.layoutParams = grid.layoutParams.apply { height = rows * rowHeight }

        if (apps.isEmpty()) {
            val restore = label("Sin aplicaciones visibles · Ver aplicaciones ocultas", 18)
            style(restore, "Ver aplicaciones ocultas", 0x36aacaff, action = showHidden)
            grid.addView(restore, -1, unit(54))
            restore.requestFocus()
            return
        }
        val preferred = selected.takeIf { it in packages } ?: packages.first()
        for (app in apps) {
            val info = app.activityInfo
            val pkg = info.packageName
            val name = app.loadLabel(packageManager).toString()
            val tile = FrameLayout(context)
            tile.addView(label(name, 14), -1, -1)
            style(tile, name, 0xff193356.toInt(), onFocused = { selected = pkg }) {
                if (order.moving == null) openApp(ComponentName(pkg, info.name))
            }
            tile.setOnLongClickListener {
                if (order.moving == null) showMenu(app)
                true
            }
            grid.addView(tile, cardWidth, cardHeight)
            cards[pkg] = tile
            loadBanner(app, tile, version)
        }
        order.reveal(packages.indexOf(preferred))
        position(preferred, animate = false)
    }

    // Reuse the loaded banners. Clip the viewport at row boundaries, including during moves.
    private fun position(focus: String, animate: Boolean) {
        val target = cards.getValue(focus)
        target.isFocusable = true
        target.requestFocus()
        order.items.forEachIndexed { index, pkg ->
            val card = cards.getValue(pkg)
            val row = index / order.columns - order.firstRow
            val x = (tiles.unit(39) + index % order.columns * columnWidth).toFloat()
            val y = (tiles.unit(8) + row * rowHeight).toFloat()
            card.isFocusable = row in 0..1
            if (animate) {
                card.animate().translationX(x).translationY(y).setDuration(165).start()
            } else {
                card.translationX = x
                card.translationY = y
            }
        }
        if (order.moving != null) {
            val slot = order.items.indexOf(focus) + 1
            showHint("Posición $slot de ${order.items.size}     ·     Flechas para mover     ·     OK guardar     ·     Atrás cancelar")
        }
    }

    fun beginMove(pkg: String) {
        if (!order.begin(pkg)) {
            Toast.makeText(context, "No hay otra posición disponible", Toast.LENGTH_SHORT).show()
            return
        }
        val card = cards.getValue(pkg)
        position(pkg, animate = false)
        card.elevation = tiles.unit(8).toFloat()
        card.animate().scaleX(1.075f).scaleY(1.075f).setDuration(140).start()
        if (ValueAnimator.areAnimatorsEnabled()) {
            wobble = ObjectAnimator.ofFloat(card, View.ROTATION, 0f, -1f, 1f, 0f).apply {
                duration = 520
                repeatCount = ValueAnimator.INFINITE
                start()
            }
        }
    }

    fun cancelMove() = finishMove(false)

    private fun finishMove(save: Boolean) {
        val pkg = order.moving ?: return
        val destination = order.finish(save)
        val card = cards.getValue(pkg)
        wobble?.cancel()
        wobble = null
        card.rotation = 0f
        card.elevation = 0f
        card.animate().scaleX(1.055f).scaleY(1.055f).setDuration(140).start()
        showHint(null)
        position(pkg, animate = true)
        if (destination != null) saveMove(pkg, destination)
    }

    fun handleKey(event: KeyEvent): Boolean {
        val direction = when (event.keyCode) {
            KeyEvent.KEYCODE_DPAD_LEFT -> Direction.LEFT
            KeyEvent.KEYCODE_DPAD_RIGHT -> Direction.RIGHT
            KeyEvent.KEYCODE_DPAD_UP -> Direction.UP
            KeyEvent.KEYCODE_DPAD_DOWN -> Direction.DOWN
            else -> null
        }
        val moving = order.moving
        if (moving != null) {
            // Consume both halves of OK so its release cannot open the app.
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER,
                KeyEvent.KEYCODE_BUTTON_A -> if (event.action == KeyEvent.ACTION_UP) finishMove(!event.isCanceled)
                KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_ESCAPE, KeyEvent.KEYCODE_BUTTON_B ->
                    if (event.action == KeyEvent.ACTION_UP) cancelMove()
                else -> {
                    if (direction == null) return false
                    if (event.action == KeyEvent.ACTION_DOWN) {
                        order.step(direction)
                        position(moving, animate = true)
                    }
                }
            }
            return true
        }
        if (direction == null || !grid.hasFocus() || event.action != KeyEvent.ACTION_DOWN) return false
        val from = order.items.indexOf(selected)
        val to = order.neighbor(from, direction)
        if (from == to) return false // Let Android reach the header and inputs.
        val first = order.firstRow
        order.reveal(to)
        if (first != order.firstRow) position(order.items[to], animate = true)
        else cards.getValue(order.items[to]).requestFocus()
        return true
    }

    private fun loadBanner(app: ResolveInfo, tile: FrameLayout, version: Int) {
        val info = app.activityInfo
        worker.execute {
            val banner = runCatching {
                info.loadBanner(packageManager) ?: info.applicationInfo.loadBanner(packageManager)
            }.getOrNull() ?: return@execute
            grid.post {
                // A column change or a new catalog can replace all tiles during loading.
                if (version != generation || worker.isShutdown) return@post
                tile.removeAllViews()
                tile.addView(ImageView(context).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    setImageDrawable(banner)
                }, -1, -1)
            }
        }
    }
}
