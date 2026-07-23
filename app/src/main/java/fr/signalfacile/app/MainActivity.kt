package fr.signalfacile.app

import android.app.AlertDialog
import android.content.Intent
import android.app.ActivityManager
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Disguise.protect(this)
        hideNameInRecents()
        setContentView(R.layout.activity_main)

        val container = findViewById<LinearLayout>(R.id.categoryContainer)
        val inflater = LayoutInflater.from(this)

        Categories.groups.forEach { groupKey ->
            val header = inflater.inflate(R.layout.item_group_header, container, false)
            header.findViewById<TextView>(R.id.groupTitle).text = textOrNull(groupKey) ?: ""
            container.addView(header)

            Categories.list.filter { it.groupKey == groupKey }.forEach { category ->
                val card = inflater.inflate(R.layout.item_category, container, false)
                card.findViewById<TextView>(R.id.categoryEmoji).text = category.emoji
                card.findViewById<TextView>(R.id.categoryTitle).text = title(category)
                card.findViewById<TextView>(R.id.categorySubtitle).text = subtitle(category)
                card.setOnClickListener {
                    val intent = Intent(this, DetailActivity::class.java)
                    intent.putExtra("category_id", category.id)
                    startActivity(intent)
                }
                container.addView(card)
            }
        }

        findViewById<MaterialButton>(R.id.languageButton).setOnClickListener {
            startActivity(Intent(this, LanguageActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.disguiseButton).setOnClickListener {
            startActivity(Intent(this, DisguiseActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.eraseButton).setOnClickListener { confirmErase() }
    }

    /** En mode discrétion, la liste des applications récentes affiche « Calculatrice ». */
    private fun hideNameInRecents() {
        if (!Disguise.isOn(this)) return
        try {
            val icon = BitmapFactory.decodeResource(resources, R.drawable.ic_calc_recents)
            setTaskDescription(
                ActivityManager.TaskDescription(getString(R.string.calc_label), icon)
            )
        } catch (e: Exception) {
            setTaskDescription(ActivityManager.TaskDescription(getString(R.string.calc_label)))
        }
    }

    private fun confirmErase() {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.erase_title))
            .setMessage(getString(R.string.erase_msg))
            .setPositiveButton(getString(R.string.erase_ok)) { _, _ ->
                getSharedPreferences("signalfacile", MODE_PRIVATE).edit().clear().apply()
                Toast.makeText(this, getString(R.string.erased), Toast.LENGTH_LONG).show()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }
}
