package io.github.juanfelipe1104.brisa.ui

import android.app.Activity
import android.app.AlertDialog
import android.text.InputFilter
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import io.github.juanfelipe1104.brisa.settings.LauncherPreferences
import io.github.juanfelipe1104.brisa.tv.InputConfig
import io.github.juanfelipe1104.brisa.tv.TvInput

internal class InputMenu(
    private val activity: Activity,
    private val inputs: List<TvInput>,
    private val preferences: LauncherPreferences,
    private val refresh: () -> Unit
) {
    fun config(input: TvInput) = preferences.input(input.id)
    fun visible() = inputs.filterNot { config(it).hidden }

    private fun save(input: TvInput, value: InputConfig) {
        preferences.saveInput(input.id, value)
        refresh()
    }

    fun show(input: TvInput) {
        val current = config(input)
        with(TileMenu(activity, current.description(input))) {
            option("Abrir", action = input.open)
            option("Renombrar") { rename(input, current) }
            option("Ocultar") {
                save(input, current.copy(hidden = true))
                message("Recupérala en Personalizar Brisa · Entradas ocultas")
            }
            if (current.alias != null) {
                option("Restablecer nombre") { save(input, current.copy(alias = null)) }
            }
            option("Cancelar") {}
            show()
        }
    }

    private fun rename(input: TvInput, current: InputConfig) {
        val field = EditText(activity).apply {
            setSingleLine()
            imeOptions = EditorInfo.IME_ACTION_DONE
            filters = arrayOf(InputFilter.LengthFilter(32))
            setText(current.label(input))
            selectAll()
        }
        val dialog = AlertDialog.Builder(activity)
            .setTitle("Renombrar · ${input.name}")
            .setView(field)
            .setPositiveButton("Guardar", null)
            .setNegativeButton("Cancelar", null)
            .create()
        fun submit() {
            if (field.text.isBlank()) {
                field.error = "Escribe un nombre"
                field.requestFocus()
                return
            }
            dialog.dismiss()
            save(input, current.rename(input, field.text.toString()))
        }
        dialog.show()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener { submit() }
        field.setOnEditorActionListener { _, action, _ ->
            if (action == EditorInfo.IME_ACTION_DONE) {
                submit()
                true
            } else false
        }
        field.requestFocus()
    }

    fun showHidden() {
        val hidden = inputs.filter { config(it).hidden }
        if (hidden.isEmpty()) {
            message("No hay entradas ocultas")
            return
        }
        val names = hidden.map { config(it).description(it) }.toTypedArray()
        AlertDialog.Builder(activity).setTitle("Volver a mostrar")
            .setItems(names) { _, index ->
                val input = hidden[index]
                save(input, config(input).copy(hidden = false))
            }.show()
    }

    private fun message(text: String) = Toast.makeText(activity, text, Toast.LENGTH_SHORT).show()
}
