package fr.signalfacile.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Disguise.protect(this)
        setContentView(R.layout.activity_detail)

        val id = intent.getStringExtra("category_id") ?: return finish()
        val category = Categories.byId(id)

        findViewById<TextView>(R.id.detailEmoji).text = category.emoji
        findViewById<TextView>(R.id.detailTitle).text = title(category)
        findViewById<TextView>(R.id.detailExplanation).text = explanation(category)
        findViewById<TextView>(R.id.afterwardsText).text = afterwards(category)

        // Sortie rapide, uniquement sur les sujets sensibles
        val quickExit = findViewById<MaterialButton>(R.id.quickExitButton)
        if (category.sensitive) {
            quickExit.visibility = View.VISIBLE
            quickExit.setOnClickListener { leaveNow() }
        }

        // Numéros en clair, lisibles même sans connexion internet
        val numbers = keyNumbers(category)
        if (numbers != null) {
            findViewById<View>(R.id.numbersCard).visibility = View.VISIBLE
            findViewById<TextView>(R.id.numbersText).text = numbers
        }

        val actionsContainer = findViewById<LinearLayout>(R.id.actionsContainer)

        if (category.allowForm) {
            actionsContainer.addView(bigButton(getString(R.string.prepare), R.color.accent) {
                val i = Intent(this, FormActivity::class.java)
                i.putExtra("category_id", category.id)
                startActivity(i)
            })
        }

        category.actions.forEachIndexed { index, action ->
            val color = if (index == 0) R.color.primary else R.color.secondary_button
            actionsContainer.addView(bigButton(actionLabel(category, index), color) { launch(action) })
        }

        findViewById<MaterialButton>(R.id.backButton).setOnClickListener { finish() }
    }

    private fun bigButton(label: String, colorRes: Int, onClick: () -> Unit): MaterialButton {
        return MaterialButton(this).apply {
            text = label
            textSize = 20f
            isAllCaps = false
            minHeight = (72 * resources.displayMetrics.density).toInt()
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.topMargin = (12 * resources.displayMetrics.density).toInt()
            layoutParams = params
            setBackgroundColor(ContextCompat.getColor(context, colorRes))
            setOnClickListener { onClick() }
        }
    }

    /** Ferme l'application immédiatement et revient à l'écran d'accueil du téléphone. */
    private fun leaveNow() {
        val home = Intent(Intent.ACTION_MAIN)
        home.addCategory(Intent.CATEGORY_HOME)
        home.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(home)
        finishAffinity()
    }

    private fun launch(action: Action) {
        val intent = when (action.type) {
            ActionType.URL -> Intent(Intent.ACTION_VIEW, Uri.parse(action.data))
            ActionType.SMS -> Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + action.data))
            ActionType.TEL -> Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + action.data))
        }
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.no_app), Toast.LENGTH_LONG).show()
        }
    }
}
