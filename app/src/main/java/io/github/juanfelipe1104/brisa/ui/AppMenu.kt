package io.github.juanfelipe1104.brisa.ui

import android.app.Activity
import android.app.AlertDialog
import android.app.Dialog
import android.content.ComponentName
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.text.TextUtils
import android.view.Gravity
import android.view.KeyEvent
import android.view.Window
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.Toast
import io.github.juanfelipe1104.brisa.apps.AppCatalog
import io.github.juanfelipe1104.brisa.apps.AppLayout
import io.github.juanfelipe1104.brisa.settings.LauncherPreferences
import io.github.juanfelipe1104.brisa.tv.TvActions

internal class AppMenu(
    private val activity: Activity,
    private val catalog: AppCatalog,
    private val preferences: LauncherPreferences,
    private val actions: TvActions,
    private val refresh: () -> Unit
) {
    private val tiles = TileStyle(activity)
    private fun ResolveInfo.title() = loadLabel(activity.packageManager).toString()

    fun show(app: ResolveInfo) {
        val info = app.activityInfo
        val pkg = info.packageName
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val panel = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            val inset = tiles.unit(20)
            setPadding(inset, inset, inset, inset)
            background = GradientDrawable().apply {
                cornerRadius = tiles.unit(19).toFloat()
                setColor(0xf5122038.toInt())
                setStroke(tiles.unit(1), 0x40ffffff)
            }
        }
        panel.addView(tiles.label(app.title(), 21).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }, -1, tiles.unit(42))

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

        option("Abrir") { actions.openApp(ComponentName(pkg, info.name)) }
        option("Mover") { chooseSlot(app) }
        option("Ocultar") {
            save(preferences.layout.hide(pkg))
            message("Oculta en Brisa · Recupérala en Aplicaciones ocultas")
        }
        option("Información de la aplicación") { actions.appDetails(pkg) }
        val systemFlags = ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP
        if (info.applicationInfo.flags and systemFlags == 0) {
            option("Desinstalar", destructive = true) { actions.requestUninstall(pkg) }
        }
        option("Cancelar") {}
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

    private fun chooseSlot(app: ResolveInfo) {
        val all = catalog.installed()
        val layout = preferences.layout
        val visible = layout.visible(all) { it.activityInfo.packageName }
        val pkg = app.activityInfo.packageName
        val current = visible.indexOfFirst { it.activityInfo.packageName == pkg }
        if (current < 0 || visible.size < 2) {
            message("No hay otra posición disponible")
            return
        }
        val names = visible.mapIndexed { i, item -> "${i + 1} · ${item.title()}" }
        AlertDialog.Builder(activity).setTitle("Mover ${app.title()} a la posición")
            .setSingleChoiceItems(names.toTypedArray(), current) { dialog, index ->
                dialog.dismiss()
                if (index != current) save(layout.move(all.map { it.activityInfo.packageName }, pkg, index))
            }.show()
    }

    fun showHidden() {
        val layout = preferences.layout
        val hidden = catalog.installed().filter { it.activityInfo.packageName in layout.hidden }
        if (hidden.isEmpty()) {
            message("No hay aplicaciones ocultas")
            return
        }
        AlertDialog.Builder(activity).setTitle("Volver a mostrar")
            .setItems(hidden.map { it.title() }.toTypedArray()) { _, index ->
                save(layout.restore(hidden[index].activityInfo.packageName))
            }.show()
    }

    private fun save(layout: AppLayout) {
        preferences.layout = layout
        refresh()
    }

    private fun message(text: String) = Toast.makeText(activity, text, Toast.LENGTH_SHORT).show()
}
