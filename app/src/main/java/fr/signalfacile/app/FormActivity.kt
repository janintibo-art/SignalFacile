package fr.signalfacile.app

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FormActivity : AppCompatActivity() {

    private val photos = mutableListOf<Uri>()
    private lateinit var category: Category
    private lateinit var draftKey: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Disguise.protect(this)
        setContentView(R.layout.activity_form)

        val id = intent.getStringExtra("category_id") ?: return finish()
        category = Categories.byId(id)
        draftKey = "draft_" + category.id

        findViewById<TextView>(R.id.formTitle).text = category.emoji + "  " + title(category)

        val prefs = getSharedPreferences("signalfacile", MODE_PRIVATE)
        findViewById<EditText>(R.id.recipientInput).setText(prefs.getString("recipient", ""))

        // Brouillon repris automatiquement
        val draft = prefs.getString(draftKey, "")
        if (!draft.isNullOrEmpty()) {
            findViewById<EditText>(R.id.explanationInput).setText(draft)
            findViewById<TextView>(R.id.draftNotice).text = getString(R.string.draft_found)
        }

        findViewById<MaterialButton>(R.id.addPhotoButton).setOnClickListener { pickPhotos() }
        findViewById<MaterialButton>(R.id.sendButton).setOnClickListener { send() }
        findViewById<MaterialButton>(R.id.copyButton).setOnClickListener { copyToClipboard() }
        findViewById<MaterialButton>(R.id.backButton).setOnClickListener { finish() }
    }

    /** Le texte est conservé dès que l'écran est quitté, même par erreur. */
    override fun onPause() {
        super.onPause()
        val text = findViewById<EditText>(R.id.explanationInput).text.toString()
        getSharedPreferences("signalfacile", MODE_PRIVATE).edit()
            .putString(draftKey, text).apply()
    }

    private fun pickPhotos() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            type = "image/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            addCategory(Intent.CATEGORY_OPENABLE)
        }
        try {
            startActivityForResult(intent, 42)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.no_gallery), Toast.LENGTH_LONG).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != 42 || resultCode != Activity.RESULT_OK || data == null) return

        val clip = data.clipData
        if (clip != null) {
            for (i in 0 until clip.itemCount) photos.add(clip.getItemAt(i).uri)
        } else {
            data.data?.let { photos.add(it) }
        }
        findViewById<TextView>(R.id.photoCount).text = when (photos.size) {
            0 -> getString(R.string.no_photo)
            1 -> getString(R.string.photo_one)
            else -> getString(R.string.photo_many, photos.size)
        }
    }

    private fun buildReport(): String {
        val explanation = findViewById<EditText>(R.id.explanationInput).text.toString().trim()
        val date = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        val links = category.actions.mapIndexedNotNull { i, a ->
            if (a.type == ActionType.URL) "- " + actionLabel(category, i) + " : " + a.data else null
        }.joinToString("\n")
        val phones = category.actions.mapIndexedNotNull { i, a ->
            if (a.type == ActionType.TEL) "- " + actionLabel(category, i) + " : " + a.data else null
        }.joinToString("\n")

        return StringBuilder()
            .append(getString(R.string.report_header)).append("\n")
            .append("=======================================\n\n")
            .append(getString(R.string.report_type)).append(" : ").append(title(category)).append("\n")
            .append(getString(R.string.report_date)).append(" : ").append(date).append("\n")
            .append(getString(R.string.report_photos)).append(" : ").append(photos.size).append("\n\n")
            .append(getString(R.string.report_expl)).append(" :\n").append(explanation).append("\n\n")
            .append(if (links.isEmpty()) "" else getString(R.string.report_where) + " :\n" + links + "\n\n")
            .append(if (phones.isEmpty()) "" else getString(R.string.report_who) + " :\n" + phones + "\n\n")
            .append(getString(R.string.report_next)).append(" :\n").append(afterwards(category)).append("\n\n")
            .append(getString(R.string.disclaimer))
            .toString()
    }

    private fun checkFields(): Boolean {
        val recipient = findViewById<EditText>(R.id.recipientInput).text.toString().trim()
        val explanation = findViewById<EditText>(R.id.explanationInput).text.toString().trim()
        if (explanation.isEmpty()) {
            Toast.makeText(this, getString(R.string.need_text), Toast.LENGTH_LONG).show()
            return false
        }
        if (recipient.isEmpty()) {
            Toast.makeText(this, getString(R.string.need_email), Toast.LENGTH_LONG).show()
            return false
        }
        getSharedPreferences("signalfacile", MODE_PRIVATE).edit()
            .putString("recipient", recipient).apply()
        return true
    }

    /** Solution de secours quand aucune application e-mail n'est installée. */
    private fun copyToClipboard() {
        val explanation = findViewById<EditText>(R.id.explanationInput).text.toString().trim()
        if (explanation.isEmpty()) {
            Toast.makeText(this, getString(R.string.need_text), Toast.LENGTH_LONG).show()
            return
        }
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Signalement", buildReport()))
        Toast.makeText(this, getString(R.string.copied), Toast.LENGTH_LONG).show()
    }

    private fun send() {
        if (!checkFields()) return

        val recipient = findViewById<EditText>(R.id.recipientInput).text.toString().trim()
        val date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())

        val intent = if (photos.isEmpty()) {
            Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:")
                putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
            }
        } else {
            Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                type = "image/*"
                putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(photos))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }
        intent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.report_subject) + " : " + title(category) + " (" + date + ")")
        intent.putExtra(Intent.EXTRA_TEXT, buildReport())

        try {
            startActivity(Intent.createChooser(intent, getString(R.string.chooser)))
            // Le brouillon a servi, on le retire
            getSharedPreferences("signalfacile", MODE_PRIVATE).edit().remove(draftKey).apply()
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.no_mail_app), Toast.LENGTH_LONG).show()
        }
    }
}
