package io.github.juanfelipe1104.brisa

import android.app.*
import android.content.*
import android.graphics.*
import android.graphics.drawable.*
import android.media.tv.*
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.*
import android.widget.*
import java.util.concurrent.Executors

@Suppress("DEPRECATION")
class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("brisa", MODE_PRIVATE) }
    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var screen: FrameLayout
    private lateinit var wallpaper: ImageView
    private lateinit var grid: LinearLayout
    private val width get() = resources.displayMetrics.widthPixels
    private val height get() = resources.displayMetrics.heightPixels
    private fun unit(value: Int) = (value * width / 960f).toInt()
    private val columns get() = prefs.getInt("columns", 5).coerceIn(4, 6)
    private var generation = 0
    private var backgroundId = 0
    private var signature: List<String>? = null
    private var selected = ""
    private val favorites = listOf("com.netflix.ninja", "com.amazon.amazonvideo.livingroom",
        "com.disney.disneyplus", "com.wbd.stream", "com.google.android.youtube.tv",
        "com.apple.atve.androidtv.appletv", "com.skyshowtime.skyshowtime.google",
        "com.rtve.androidtv", "com.antena3.atresplayer.tv", "com.phlox.tvwebbrowser")

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        screen = FrameLayout(this)
        screen.setBackgroundColor(Color.rgb(5, 17, 35))
        setContentView(screen)
        wallpaper = ImageView(this).apply { scaleType = ImageView.ScaleType.CENTER_CROP }
        screen.addView(wallpaper, -1, -1)
        changeBackground()
        screen.addView(View(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0x55081830, 0x22081830, 0xcc06152a.toInt(), 0xff041022.toInt()))
        }, -1, -1)

        val header = row()
        header.setPadding(unit(36), 0, unit(32), 0)
        header.addView(label("≋ Brisa", 27), weight())
        header.addView(TextClock(this).apply {
            format24Hour = "HH:mm"
            format12Hour = "HH:mm"
            setTextColor(Color.WHITE)
            setTextSize(0, unit(20).toFloat())
            setPadding(0, 0, unit(12), 0)
        })
        val gear = label("⚙", 27)
        header.addView(gear, unit(48), unit(44))
        style(gear, "Ajustes del televisor", 0x22000000) { launch(Intent(Settings.ACTION_SETTINGS)) }
        gear.setOnLongClickListener { preferences(); true }
        val brand = header.getChildAt(0)
        style(brand, "Personalizar Brisa", Color.TRANSPARENT) { preferences() }
        // Keep the focus target the size of the logo.
        brand.layoutParams = LinearLayout.LayoutParams(unit(122), unit(44))
        header.addView(Space(this), 1, weight())
        screen.addView(header, -1, unit(68))

        val scroll = ScrollView(this).apply {
            isVerticalScrollBarEnabled = false
            isFocusable = false
            clipToPadding = false
        }
        grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            clipChildren = false
            clipToPadding = false
        }
        scroll.addView(grid, -1, -2)
        screen.addView(scroll, FrameLayout.LayoutParams(-1, -1).apply {
            topMargin = unit(68)
            bottomMargin = unit(86)
        })
        screen.addView(inputs(), FrameLayout.LayoutParams(-1, unit(78), Gravity.BOTTOM))
    }

    private fun row() = LinearLayout(this).apply {
        gravity = Gravity.CENTER_VERTICAL
        clipChildren = false
        clipToPadding = false
    }

    private fun weight() = LinearLayout.LayoutParams(0, -1, 1f)

    private fun label(value: String, size: Int) = TextView(this).apply {
        text = value
        gravity = Gravity.CENTER
        setTextSize(0, unit(size).toFloat())
        setTextColor(Color.WHITE)
        typeface = Typeface.DEFAULT_BOLD
        maxLines = 2
    }

    private fun style(view: View, name: String, color: Int, action: () -> Unit) {
        view.contentDescription = name
        view.isFocusable = true
        view.background = GradientDrawable().apply {
            setColor(color)
            cornerRadius = unit(12).toFloat()
        }
        view.clipToOutline = true
        view.setOnClickListener { action() }
        view.setOnFocusChangeListener { v, focused ->
            if (focused && v.tag is String) selected = v.tag.toString()
            val scale = if (focused) 1.055f else 1f
            v.animate().scaleX(scale).scaleY(scale).setDuration(145).start()
            v.foreground = if (!focused) null else GradientDrawable().apply {
                cornerRadius = unit(12).toFloat()
                setStroke(unit(3), Color.WHITE)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val apps = packageManager.queryIntentActivities(query, 0)
            .filter { it.activityInfo.packageName != packageName &&
                it.activityInfo.packageName != "io.github.juanfelipe1104.brisa" }
            .distinctBy { it.activityInfo.packageName }
            .sortedWith(compareBy({ favorites.indexOf(it.activityInfo.packageName).let { i ->
                if (i < 0) 100 else i } }, { it.activityInfo.packageName }))
        val ids = apps.map { it.activityInfo.packageName }
        if (signature == ids) return
        signature = ids
        val version = ++generation
        grid.removeAllViews()
        val n = columns
        val cardWidth = (width - unit(64)) / n - unit(14)
        val cardHeight = cardWidth * 9 / 16
        val firstRows = minOf(2, (apps.size + n - 1) / n)
        val pad = maxOf(unit(10), height - unit(174) - firstRows * (cardHeight + unit(16)))
        grid.setPadding(unit(32), pad, unit(32), unit(10))
        if (apps.isEmpty()) grid.addView(label("No se encontraron aplicaciones de TV", 18))
        var preferred: View? = null
        apps.chunked(n).forEach { group ->
            val line = row()
            grid.addView(line, -1, cardHeight + unit(16))
            group.forEach { app ->
                val info = app.activityInfo
                val name = app.loadLabel(packageManager).toString()
                val tile = FrameLayout(this).apply { tag = info.packageName }
                val fallback = label(name, 14)
                tile.addView(fallback, -1, -1)
                style(tile, name, 0xff193356.toInt()) {
                    launch(Intent.makeMainActivity(ComponentName(info.packageName, info.name)))
                }
                line.addView(tile, LinearLayout.LayoutParams(cardWidth, cardHeight).apply {
                    setMargins(unit(7), 0, unit(7), 0)
                })
                if (preferred == null || selected == info.packageName) preferred = tile
                worker.execute {
                    val banner = runCatching { info.loadBanner(packageManager)
                        ?: info.applicationInfo.loadBanner(packageManager) }.getOrNull()
                    if (banner != null) runOnUiThread {
                        if (version == generation && !isDestroyed) {
                            tile.removeAllViews()
                            tile.addView(ImageView(this).apply {
                                scaleType = ImageView.ScaleType.CENTER_CROP
                                setImageDrawable(banner)
                            }, -1, -1)
                        }
                    }
                }
            }
        }
        preferred?.requestFocus()
    }

    private fun launch(intent: Intent?) {
        if (intent == null || runCatching { startActivity(intent) }.isFailure)
            Toast.makeText(this, "Acceso no disponible en este dispositivo", Toast.LENGTH_SHORT).show()
    }

    private fun inputs(): LinearLayout {
        val bar = row()
        bar.setPadding(unit(54), unit(9), unit(54), unit(23))
        fun add(name: String, open: () -> Unit) {
            val item = label(name, 15)
            style(item, name, 0x36aacaff, open)
            bar.addView(item, weight().apply { setMargins(unit(7), 0, unit(7), 0) })
        }
        add("TDT") {
            // Xiaomi Live TV resumes the last HDMI source when launched by package.
            // Match the tested ADB channel intent, without binding to a vendor tuner ID.
            val channels = Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                startActivity(channels)
            } catch (_: ActivityNotFoundException) {
                val pkg = "com.mitv.livetv"
                launch(packageManager.getLeanbackLaunchIntentForPackage(pkg)
                    ?: packageManager.getLaunchIntentForPackage(pkg))
            } catch (_: SecurityException) {
                Toast.makeText(this, "El sistema ha bloqueado el acceso a la TDT",
                    Toast.LENGTH_SHORT).show()
            }
        }
        val hdmi = runCatching { getSystemService(TvInputManager::class.java).tvInputList
            .filter { it.type == TvInputInfo.TYPE_HDMI && it.parentId == null }
            .sortedBy { it.id } }.getOrDefault(emptyList())
        hdmi.take(4).forEachIndexed { index, input ->
            val title = runCatching { input.loadLabel(this)?.toString() }.getOrNull()
            add(title?.takeIf { it.contains("HDMI", true) && it.any(Char::isDigit) }
                ?: "HDMI · ${index+1}") {
                launch(Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(input.id)))
            }
        }
        add("USB") {
            val pkg = "com.xiaomi.mitv.mediaexplorer"
            launch(packageManager.getLeanbackLaunchIntentForPackage(pkg)
                ?: packageManager.getLaunchIntentForPackage(pkg)
                ?: Intent(Intent.ACTION_VIEW).setType("resource/folder"))
        }
        return bar
    }

    private fun preferences() {
        val themes = arrayOf("Alpes", "Aurora", "Ocaso", "Elegir foto…")
        AlertDialog.Builder(this).setTitle("Personalizar Brisa")
            .setItems(arrayOf("Aplicaciones por fila · $columns", "Fondo de pantalla",
                "Ajustes del televisor")) { _, choice ->
                when (choice) {
                    0 -> AlertDialog.Builder(this).setTitle("Aplicaciones por fila")
                        .setSingleChoiceItems(arrayOf("4", "5", "6"), columns - 4) { dialog, i ->
                            prefs.edit().putInt("columns", i + 4).apply()
                            signature = null
                            refresh()
                            dialog.dismiss()
                        }.show()
                    1 -> AlertDialog.Builder(this).setTitle("Fondo de pantalla")
                        .setItems(themes) { _, i ->
                            if (i == 3) {
                                val pick = Intent(Intent.ACTION_OPEN_DOCUMENT)
                                    .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*")
                                runCatching { startActivityForResult(pick, 7) }.onFailure {
                                    Toast.makeText(this, "Falta un selector de archivos compatible", Toast.LENGTH_LONG).show()
                                }
                            } else {
                                prefs.edit().putInt("theme", i).apply()
                                changeBackground()
                            }
                        }.show()
                    else -> launch(Intent(Settings.ACTION_SETTINGS))
                }
            }.show()
    }

    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        super.onActivityResult(request, result, data)
        if (request != 7 || result != RESULT_OK) return
        val uri = data?.data ?: return
        runCatching { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        prefs.edit().putString("photo", uri.toString()).putInt("theme", 3).apply()
        changeBackground()
    }

    private fun changeBackground() {
        val id = ++backgroundId
        val theme = prefs.getInt("theme", 0)
        if (theme == 1 || theme == 2) {
            val colors = if (theme == 1) intArrayOf(0xff47cdc7.toInt(), 0xff6547bc.toInt())
                else intArrayOf(0xffffb362.toInt(), 0xffb13577.toInt(), 0xff372574.toInt())
            wallpaper.setImageDrawable(GradientDrawable(GradientDrawable.Orientation.TL_BR, colors))
            return
        }
        val uri = prefs.getString("photo", null)?.let(Uri::parse)
        worker.execute {
            fun stream() = if (theme == 3 && uri != null) contentResolver.openInputStream(uri)
                else resources.openRawResource(resources.getIdentifier("alpes", "drawable", packageName))
            val image = runCatching {
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true; inSampleSize = 1 }
                stream()?.use { BitmapFactory.decodeStream(it, null, opts) }
                opts.inJustDecodeBounds = false
                while (maxOf(opts.outWidth, opts.outHeight) / opts.inSampleSize > 2048) opts.inSampleSize *= 2
                stream()?.use { BitmapFactory.decodeStream(it, null, opts) }
            }.getOrNull()
            runOnUiThread {
                if (id == backgroundId && !isDestroyed) {
                    if (image != null) wallpaper.setImageBitmap(image)
                    else if (theme == 3) {
                        Toast.makeText(this, "No se pudo leer la foto", Toast.LENGTH_SHORT).show()
                        prefs.edit().putInt("theme", 0).apply()
                        changeBackground()
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }
}
