package io.github.juanfelipe1104.brisa.tv

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Intent
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import android.net.Uri
import android.provider.Settings
import android.widget.Toast

internal class TvInput(val id: String, val name: String, val open: () -> Unit)

internal class TvActions(private val activity: Activity) {
    private val packageManager get() = activity.packageManager

    fun openApp(component: ComponentName) = launch(Intent.makeMainActivity(component))

    fun openSettings() = launch(Intent(Settings.ACTION_SETTINGS))

    fun appDetails(pkg: String) {
        launch(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", pkg, null)))
    }

    // Android owns the confirmation and the actual removal.
    fun requestUninstall(pkg: String) {
        launch(Intent(Intent.ACTION_DELETE, Uri.fromParts("package", pkg, null)))
    }

    private fun launch(intent: Intent?) {
        if (intent == null || runCatching { activity.startActivity(intent) }.isFailure)
            Toast.makeText(activity, "Acceso no disponible en este dispositivo", Toast.LENGTH_SHORT).show()
    }

    fun inputs(): List<TvInput> {
        val inputs = mutableListOf<TvInput>()
        fun add(id: String, name: String, open: () -> Unit) {
            inputs.add(TvInput(id, name, open))
        }
        add("tdt", "TDT") {
            // Xiaomi Live TV resumes the last HDMI source when launched by package.
            // Match the tested ADB channel intent, without binding to a vendor tuner ID.
            val channels = Intent(Intent.ACTION_VIEW, TvContract.Channels.CONTENT_URI)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                activity.startActivity(channels)
            } catch (_: ActivityNotFoundException) {
                val pkg = "com.mitv.livetv"
                launch(packageManager.getLeanbackLaunchIntentForPackage(pkg)
                    ?: packageManager.getLaunchIntentForPackage(pkg))
            } catch (_: SecurityException) {
                Toast.makeText(activity, "El sistema ha bloqueado el acceso a la TDT",
                    Toast.LENGTH_SHORT).show()
            }
        }
        val hdmi = runCatching { activity.getSystemService(TvInputManager::class.java).tvInputList
            .filter { it.type == TvInputInfo.TYPE_HDMI && it.parentId == null }
            .sortedBy { it.id } }.getOrDefault(emptyList())
        hdmi.take(4).forEachIndexed { index, input ->
            val title = runCatching { input.loadLabel(activity)?.toString() }.getOrNull()
            add("hdmi:${input.id}", title?.takeIf { it.contains("HDMI", true) && it.any(Char::isDigit) }
                ?: "HDMI · ${index + 1}") {
                launch(Intent(Intent.ACTION_VIEW, TvContract.buildChannelUriForPassthroughInput(input.id)))
            }
        }
        add("usb", "USB") {
            val pkg = "com.xiaomi.mitv.mediaexplorer"
            launch(packageManager.getLeanbackLaunchIntentForPackage(pkg)
                ?: packageManager.getLaunchIntentForPackage(pkg)
                ?: Intent(Intent.ACTION_VIEW).setType("resource/folder"))
        }
        return inputs
    }
}
