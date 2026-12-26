package io.github.juanfelipe1104.brisa

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.KeyEvent
import android.widget.Toast
import io.github.juanfelipe1104.brisa.apps.AppCatalog
import io.github.juanfelipe1104.brisa.settings.Compatibility
import io.github.juanfelipe1104.brisa.settings.LauncherPreferences
import io.github.juanfelipe1104.brisa.settings.SettingsDialog
import io.github.juanfelipe1104.brisa.tv.TvActions
import io.github.juanfelipe1104.brisa.ui.AppGrid
import io.github.juanfelipe1104.brisa.ui.AppMenu
import io.github.juanfelipe1104.brisa.ui.HomeScreen
import io.github.juanfelipe1104.brisa.ui.InputMenu
import io.github.juanfelipe1104.brisa.ui.Wallpaper
import java.util.concurrent.Executors

@Suppress("DEPRECATION")
class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private val preferences by lazy { LauncherPreferences(this) }
    private val catalog by lazy { AppCatalog(this) }
    private lateinit var apps: AppGrid
    private lateinit var wallpaper: Wallpaper

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val actions = TvActions(this)
        val menu = AppMenu(this, catalog, preferences, actions, ::refreshApps) { apps.beginMove(it) }
        lateinit var home: HomeScreen
        val inputs = InputMenu(this, actions.inputs(), preferences) { home.renderInputs() }
        val settings = SettingsDialog(this, preferences, ::refreshApps,
            { wallpaper.render() }, ::pickPhoto, menu::showHidden, inputs::showHidden, actions::openSettings)
        home = HomeScreen(this, settings::show, actions::openSettings, inputs)
        setContentView(home.root)
        apps = AppGrid(home.grid, worker, actions::openApp, menu::show, menu::showHidden,
            home::showMoveHint, ::saveMove)
        wallpaper = Wallpaper(home.wallpaper, preferences, worker)
        wallpaper.render()
    }

    override fun onResume() {
        super.onResume()
        refreshApps()
    }

    private fun refreshApps() {
        val visible = preferences.layout.visible(catalog.installed()) { it.activityInfo.packageName }
        apps.render(visible, preferences.columns)
    }

    private fun saveMove(pkg: String, destination: Int) {
        val installed = catalog.installed().map { it.activityInfo.packageName }
        preferences.layout = preferences.layout.move(installed, pkg, destination)
        refreshApps()
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (::apps.isInitialized && apps.handleKey(event)) return true
        // Keep Back from bouncing between the two home screens. Move mode handles Back first.
        if (event.keyCode == KeyEvent.KEYCODE_BACK && Compatibility.active) return true
        return super.dispatchKeyEvent(event)
    }

    override fun onPause() {
        apps.cancelMove()
        super.onPause()
    }

    private fun pickPhoto() {
        val pick = Intent(Intent.ACTION_OPEN_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE).setType("image/*")
        runCatching { startActivityForResult(pick, PHOTO_REQUEST) }.onFailure {
            Toast.makeText(this, "Falta un selector de archivos compatible", Toast.LENGTH_LONG).show()
        }
    }

    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        super.onActivityResult(request, result, data)
        if (request != PHOTO_REQUEST || result != RESULT_OK) return
        val uri = data?.data ?: return
        runCatching { contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
        preferences.selectPhoto(uri)
        wallpaper.render()
    }

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }

    private companion object {
        const val PHOTO_REQUEST = 7
    }
}
