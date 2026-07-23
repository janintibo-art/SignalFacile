package fr.signalfacile.app

import android.app.AlertDialog
import android.content.Intent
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
        findViewById<MaterialButton>(R.id.eraseButton).setOnClickListener { confirmErase() }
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
