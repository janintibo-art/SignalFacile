package fr.signalfacile.app

import android.content.Intent
import android.os.Bundle
import android.widget.GridLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import java.text.DecimalFormat

/**
 * Calculatrice réellement fonctionnelle, qui sert de façade.
 * Taper le code choisi puis « = » ouvre l'application.
 */
class CalculatorActivity : AppCompatActivity() {

    private var current = "0"
    private var stored: Double? = null
    private var pendingOp: String? = null
    private var freshEntry = true

    private lateinit var display: TextView
    private val format = DecimalFormat("#.##########")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Disguise.protect(this)
        setContentView(R.layout.activity_calculator)

        display = findViewById(R.id.display)
        val grid = findViewById<GridLayout>(R.id.keypad)

        val keys = listOf(
            "C", "( )", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "−",
            "1", "2", "3", "+",
            "0", ".", "⌫", "="
        )
        keys.forEach { key ->
            val button = MaterialButton(this).apply {
                text = key
                textSize = 26f
                isAllCaps = false
                setTextColor(
                    ContextCompat.getColor(
                        context,
                        if (key in listOf("÷", "×", "−", "+", "=")) R.color.calc_accent
                        else R.color.calc_text
                    )
                )
                setBackgroundColor(ContextCompat.getColor(context, R.color.calc_key))
                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = (74 * resources.displayMetrics.density).toInt()
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(6, 6, 6, 6)
                }
                layoutParams = params
                setOnClickListener { press(key) }
            }
            grid.addView(button)
        }
        show()
    }

    private fun press(key: String) {
        when (key) {
            in "0123456789" -> {
                if (freshEntry || current == "0") current = key else current += key
                freshEntry = false
            }
            "." -> {
                if (freshEntry) { current = "0."; freshEntry = false }
                else if (!current.contains(".")) current += "."
            }
            "⌫" -> {
                current = if (current.length > 1) current.dropLast(1) else "0"
            }
            "C" -> { current = "0"; stored = null; pendingOp = null; freshEntry = true }
            "( )", "%" -> {
                val v = current.toDoubleOrNull() ?: 0.0
                if (key == "%") { current = format.format(v / 100); freshEntry = true }
            }
            "+", "−", "×", "÷" -> {
                applyPending()
                pendingOp = key
                freshEntry = true
            }
            "=" -> {
                if (unlock()) return
                applyPending()
                pendingOp = null
                freshEntry = true
            }
        }
        show()
    }

    /** Le code saisi ouvre l'application réelle. */
    private fun unlock(): Boolean {
        val code = Disguise.code(this)
        if (code.isNotEmpty() && current == code) {
            current = "0"; stored = null; pendingOp = null; freshEntry = true
            show()
            startActivity(Intent(this, MainActivity::class.java))
            return true
        }
        return false
    }

    private fun applyPending() {
        val value = current.toDoubleOrNull() ?: 0.0
        val previous = stored
        val result = when {
            previous == null || pendingOp == null -> value
            pendingOp == "+" -> previous + value
            pendingOp == "−" -> previous - value
            pendingOp == "×" -> previous * value
            pendingOp == "÷" -> if (value == 0.0) Double.NaN else previous / value
            else -> value
        }
        stored = result
        current = if (result.isNaN()) "0" else format.format(result)
    }

    private fun show() {
        display.text = current
    }
}
