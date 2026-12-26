package io.github.juanfelipe1104.brisa.ui

import android.content.ComponentName
import android.content.pm.ResolveInfo
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import java.util.concurrent.ExecutorService

internal class AppGrid(
    private val grid: LinearLayout,
    private val worker: ExecutorService,
    private val openApp: (ComponentName) -> Unit,
    private val showMenu: (ResolveInfo) -> Unit,
    private val showHidden: () -> Unit
) {
    private val context = grid.context
    private val tiles = TileStyle(context)
    private val packageManager = context.packageManager
    private val width get() = context.resources.displayMetrics.widthPixels
    private val height get() = context.resources.displayMetrics.heightPixels
    private var selected = ""
    private var generation = 0
    private var signature: Pair<Int, List<String>>? = null

    fun render(apps: List<ResolveInfo>, columns: Int): Unit = with(tiles) {
        val next = columns to apps.map { it.activityInfo.packageName }
        if (signature == next) return
        signature = next
        val version = ++generation
        grid.removeAllViews()
        val n = columns
        val cardWidth = (width - unit(64)) / n - unit(14)
        val cardHeight = cardWidth * 9 / 16
        val firstRows = minOf(2, (apps.size + n - 1) / n)
        val pad = maxOf(unit(10), height - unit(174) - firstRows * (cardHeight + unit(16)))
        grid.setPadding(unit(32), pad, unit(32), unit(10))
        if (apps.isEmpty()) {
            val restore = label("Sin aplicaciones visibles · Ver aplicaciones ocultas", 18)
            style(restore, "Ver aplicaciones ocultas", 0x36aacaff, action = showHidden)
            grid.addView(restore, -1, unit(54))
            restore.requestFocus()
            return
        }
        var preferred: View? = null
        apps.chunked(n).forEach { group ->
            val line = row()
            grid.addView(line, -1, cardHeight + unit(16))
            group.forEach { app ->
                val info = app.activityInfo
                val name = app.loadLabel(packageManager).toString()
                val tile = FrameLayout(context)
                val fallback = label(name, 14)
                tile.addView(fallback, -1, -1)
                style(tile, name, 0xff193356.toInt(), onFocused = { selected = info.packageName }) {
                    openApp(ComponentName(info.packageName, info.name))
                }
                tile.setOnLongClickListener {
                    showMenu(app)
                    true
                }
                line.addView(tile, LinearLayout.LayoutParams(cardWidth, cardHeight).apply {
                    setMargins(unit(7), 0, unit(7), 0)
                })
                if (preferred == null || selected == info.packageName) preferred = tile
                loadBanner(app, tile, version)
            }
        }
        preferred?.requestFocus()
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
