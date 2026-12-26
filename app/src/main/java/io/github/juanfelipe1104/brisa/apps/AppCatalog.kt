package io.github.juanfelipe1104.brisa.apps

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo

internal class AppCatalog(private val context: Context) {
    fun installed(): List<ResolveInfo> {
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val apps = context.packageManager.queryIntentActivities(query, 0)
        return AppOrder.arrange(apps, context.packageName) { it.activityInfo.packageName }
    }
}
