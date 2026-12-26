package io.github.juanfelipe1104.brisa.settings

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import io.github.juanfelipe1104.brisa.R

internal object Compatibility {
    val active get() = GoogleHomeService.active
    val option: String get() = "Modo de compatibilidad · " + if (active) "Activo" else "Inactivo"

    fun show(activity: Activity) {
        val dialog = AlertDialog.Builder(activity)
            .setTitle("Inicio de Google TV")
            .setNegativeButton("Cancelar", null)
        if (active) {
            dialog.setMessage("¿Dejar de abrir Brisa cuando aparezca el inicio de Google TV?")
                .setPositiveButton("Desactivar") { _, _ -> GoogleHomeService.turnOff() }
        } else {
            val name = activity.getString(R.string.home_service_name)
            dialog.setMessage(activity.getString(R.string.home_service_description) +
                "\n\nEn Ajustes, busca Accesibilidad (puede estar en Sistema). " +
                "En Servicios, selecciona «$name» y confirma el permiso. " +
                "Puedes desactivarlo aquí o en los ajustes del televisor.")
                .setPositiveButton("Abrir ajustes del televisor") { _, _ ->
                    // Some TV builds accept the accessibility intent but display an error.
                    runCatching { activity.startActivity(Intent(Settings.ACTION_SETTINGS)) }
                        .onFailure {
                            Toast.makeText(activity, "Abre Accesibilidad desde los ajustes del televisor",
                                Toast.LENGTH_LONG).show()
                        }
                }
        }
        dialog.show()
    }
}
