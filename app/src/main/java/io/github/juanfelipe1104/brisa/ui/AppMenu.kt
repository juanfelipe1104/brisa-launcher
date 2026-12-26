package io.github.juanfelipe1104.brisa.ui

import android.app.Activity
import android.app.AlertDialog
import android.content.ComponentName
import android.content.pm.ApplicationInfo
import android.content.pm.ResolveInfo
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
    private val refresh: () -> Unit,
    private val move: (String) -> Unit
) {
    private fun ResolveInfo.title() = loadLabel(activity.packageManager).toString()

    fun show(app: ResolveInfo) {
        val info = app.activityInfo
        val pkg = info.packageName
        with(TileMenu(activity, app.title())) {
            option("Abrir") { actions.openApp(ComponentName(pkg, info.name)) }
            option("Mover") { move(pkg) }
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
            show()
        }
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
