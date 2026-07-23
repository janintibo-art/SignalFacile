package fr.signalfacile.app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val container = findViewById<LinearLayout>(R.id.categoryContainer)
        val inflater = LayoutInflater.from(this)

        Categories.list.forEach { category ->
            val card = inflater.inflate(R.layout.item_category, container, false)
            card.findViewById<TextView>(R.id.categoryEmoji).text = category.emoji
            card.findViewById<TextView>(R.id.categoryTitle).text = category.title
            card.findViewById<TextView>(R.id.categorySubtitle).text = category.subtitle
            card.setOnClickListener {
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("category_id", category.id)
                startActivity(intent)
            }
            container.addView(card)
        }
    }
}
