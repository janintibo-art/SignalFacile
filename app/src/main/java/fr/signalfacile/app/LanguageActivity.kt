package fr.signalfacile.app

import android.os.Bundle
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.google.android.material.button.MaterialButton

class LanguageActivity : AppCompatActivity() {

    /** Chaque langue est écrite dans sa propre langue, pour être reconnue sans lire le français. */
    private fun languages() = listOf(
        "" to getString(R.string.language_system),
        "fr" to "Français",
        "en" to "English",
        "ar" to "العربية",
        "es" to "Español"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Disguise.protect(this)
        setContentView(R.layout.activity_language)

        val container = findViewById<LinearLayout>(R.id.languageContainer)
        languages().forEach { (tag, label) ->
            val button = MaterialButton(this).apply {
                text = label
                textSize = 22f
                isAllCaps = false
                minHeight = (76 * resources.displayMetrics.density).toInt()
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.topMargin = (12 * resources.displayMetrics.density).toInt()
                layoutParams = params
                setOnClickListener { apply(tag) }
            }
            container.addView(button)
        }

        findViewById<MaterialButton>(R.id.backButton).setOnClickListener { finish() }
    }

    private fun apply(tag: String) {
        val locales = if (tag.isEmpty()) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(tag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
        finish()
    }
}
