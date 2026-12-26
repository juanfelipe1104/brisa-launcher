package io.github.juanfelipe1104.brisa.settings

import android.app.Activity
import android.app.AlertDialog

internal class SettingsDialog(
    private val activity: Activity,
    private val preferences: LauncherPreferences,
    private val refreshApps: () -> Unit,
    private val refreshWallpaper: () -> Unit,
    private val pickPhoto: () -> Unit,
    private val showHidden: () -> Unit,
    private val showHiddenInputs: () -> Unit,
    private val openSettings: () -> Unit
) {
    fun show() {
        val entries = listOfNotNull("Aplicaciones por fila · ${preferences.columns}",
            "Fondo de pantalla", "Aplicaciones ocultas", "Entradas ocultas",
            "Ajustes del televisor", Compatibility.option).toTypedArray()
        AlertDialog.Builder(activity).setTitle("Personalizar Brisa")
            .setItems(entries) { _, choice ->
                when (choice) {
                    0 -> chooseColumns()
                    1 -> chooseWallpaper()
                    2 -> showHidden()
                    3 -> showHiddenInputs()
                    4 -> openSettings()
                    5 -> Compatibility.show(activity)
                }
            }.show()
    }

    private fun chooseColumns() {
        AlertDialog.Builder(activity).setTitle("Aplicaciones por fila")
            .setSingleChoiceItems(arrayOf("4", "5", "6"), preferences.columns - 4) { dialog, index ->
                preferences.columns = index + 4
                refreshApps()
                dialog.dismiss()
            }.show()
    }

    private fun chooseWallpaper() {
        val themes = arrayOf("Alpes", "Aurora", "Ocaso", "Elegir foto…")
        AlertDialog.Builder(activity).setTitle("Fondo de pantalla")
            .setItems(themes) { _, index ->
                if (index == LauncherPreferences.PHOTO) pickPhoto()
                else {
                    preferences.theme = index
                    refreshWallpaper()
                }
            }.show()
    }
}
