package fr.signalfacile.app

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.view.WindowManager

/**
 * Mode discrétion : l'application prend l'apparence d'une calculatrice.
 * Les réglages sont stockés à part, pour que « Effacer mes données »
 * ne remette pas l'icône réelle en évidence sans prévenir.
 */
object Disguise {

    private const val PREFS = "signalfacile_cfg"
    private const val KEY_ON = "disguise_on"
    private const val KEY_CODE = "disguise_code"

    private const val ALIAS_NORMAL = "fr.signalfacile.app.IconNormal"
    private const val ALIAS_CALC = "fr.signalfacile.app.IconCalculator"

    fun isOn(c: Context) =
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ON, false)

    fun code(c: Context) =
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_CODE, "") ?: ""

    fun enable(c: Context, code: String) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ON, true).putString(KEY_CODE, code).apply()
        switchIcon(c, calculator = true)
    }

    fun disable(c: Context) {
        c.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ON, false).remove(KEY_CODE).apply()
        switchIcon(c, calculator = false)
    }

    private fun switchIcon(c: Context, calculator: Boolean) {
        val pm = c.packageManager
        setAlias(pm, c, ALIAS_CALC, calculator)
        setAlias(pm, c, ALIAS_NORMAL, !calculator)
    }

    private fun setAlias(pm: PackageManager, c: Context, alias: String, enabled: Boolean) {
        val state = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        pm.setComponentEnabledSetting(
            ComponentName(c, alias), state, PackageManager.DONT_KILL_APP
        )
    }

    /**
     * Empêche les captures d'écran et masque le contenu dans les applications
     * récentes. Appelé par tous les écrans de l'application.
     */
    fun protect(a: Activity) {
        a.window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
    }
}
