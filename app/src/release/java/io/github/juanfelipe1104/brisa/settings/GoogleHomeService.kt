package io.github.juanfelipe1104.brisa.settings

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Intent
import android.os.UserManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast
import io.github.juanfelipe1104.brisa.MainActivity
import java.lang.ref.WeakReference

class GoogleHomeService : AccessibilityService() {
    private val redirect = HomeRedirect()

    override fun onServiceConnected() {
        super.onServiceConnected()
        current = WeakReference(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        if (current?.get() !== this || !getSystemService(UserManager::class.java).isUserUnlocked) return
        if (!redirect.accept(event.packageName?.toString(), event.className?.toString(),
                event.eventTime, event.windowId)) return

        val home = Intent.makeMainActivity(ComponentName(this, MainActivity::class.java))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        runCatching { startActivity(home) }.onFailure {
            turnOff()
            Toast.makeText(this, "No se pudo abrir Brisa. Modo desactivado.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        if (current?.get() === this) current = null
        return super.onUnbind(intent)
    }

    companion object {
        private var current: WeakReference<GoogleHomeService>? = null
        val active: Boolean get() = current?.get() != null

        fun turnOff() {
            val service = current?.get() ?: return
            current = null
            service.disableSelf()
        }
    }
}
