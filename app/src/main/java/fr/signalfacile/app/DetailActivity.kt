package fr.signalfacile.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class DetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        val id = intent.getStringExtra("category_id") ?: return finish()
        val category = Categories.byId(id)

        findViewById<TextView>(R.id.detailEmoji).text = category.emoji
        findViewById<TextView>(R.id.detailTitle).text = category.title
        findViewById<TextView>(R.id.detailExplanation).text = category.explanation

        val actionsContainer = findViewById<LinearLayout>(R.id.actionsContainer)

        // Formulaire guidé — désactivé pour les SMS (le 33 700 suffit) et pour les
        // violences conjugales (un e-mail laissé sur le téléphone peut mettre en danger)
        if (category.id != "sms" && category.id != "violences") {
            val formButton = MaterialButton(this).apply {
                text = "📝  Préparer mon signalement"
                textSize = 20f
                isAllCaps = false
                minHeight = (72 * resources.displayMetrics.density).toInt()
                setBackgroundColor(getColor(R.color.accent))
                setOnClickListener {
                    val i = Intent(this@DetailActivity, FormActivity::class.java)
                    i.putExtra("category_id", category.id)
                    startActivity(i)
                }
            }
            actionsContainer.addView(formButton)
        }

        category.actions.forEachIndexed { index, action ->
            val button = MaterialButton(this).apply {
                text = action.label
                textSize = 20f
                isAllCaps = false
                minHeight = (72 * resources.displayMetrics.density).toInt()
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                params.topMargin = (12 * resources.displayMetrics.density).toInt()
                layoutParams = params
                if (index > 0) {
                    setBackgroundColor(getColor(R.color.secondary_button))
                }
                setOnClickListener { launch(action) }
            }
            actionsContainer.addView(button)
        }

        findViewById<MaterialButton>(R.id.backButton).setOnClickListener { finish() }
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
            Toast.makeText(this, "Aucune application disponible pour cette action", Toast.LENGTH_LONG).show()
        }
    }
}
