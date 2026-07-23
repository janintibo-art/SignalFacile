package fr.signalfacile.app

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton

class DisguiseActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Disguise.protect(this)
        setContentView(R.layout.activity_disguise)

        findViewById<MaterialButton>(R.id.backButton).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.enableButton).setOnClickListener { enable() }
        findViewById<MaterialButton>(R.id.disableButton).setOnClickListener { disable() }
        refresh()
    }

    private fun refresh() {
        val on = Disguise.isOn(this)
        findViewById<View>(R.id.activeCard).visibility = if (on) View.VISIBLE else View.GONE
        findViewById<View>(R.id.disableButton).visibility = if (on) View.VISIBLE else View.GONE
        findViewById<View>(R.id.setupBlock).visibility = if (on) View.GONE else View.VISIBLE
    }

    private fun enable() {
        val code = findViewById<EditText>(R.id.codeInput).text.toString().trim()
        if (code.length < 4 || code.length > 8 || !code.all { it.isDigit() }) {
            Toast.makeText(this, getString(R.string.disguise_code_short), Toast.LENGTH_LONG).show()
            return
        }
        Disguise.enable(this, code)
        findViewById<TextView>(R.id.activeText).text = getString(R.string.disguise_active, code)
        refresh()
        Toast.makeText(this, getString(R.string.disguise_saved), Toast.LENGTH_LONG).show()
    }

    private fun disable() {
        Disguise.disable(this)
        findViewById<EditText>(R.id.codeInput).setText("")
        refresh()
        Toast.makeText(this, getString(R.string.disguise_removed), Toast.LENGTH_LONG).show()
    }
}
