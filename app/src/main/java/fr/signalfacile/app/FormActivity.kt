package fr.signalfacile.app

import android.app.Activity
import android.content.ActivityNotFoundException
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form)

        val id = intent.getStringExtra("category_id") ?: return finish()
        category = Categories.byId(id)

        findViewById<TextView>(R.id.formTitle).text = category.emoji + "  " + category.title

        // Adresse enregistrée la fois précédente
        val prefs = getSharedPreferences("signalfacile", MODE_PRIVATE)
        findViewById<EditText>(R.id.recipientInput)
            .setText(prefs.getString("recipient", ""))

        findViewById<MaterialButton>(R.id.addPhotoButton).setOnClickListener { pickPhotos() }
        findViewById<MaterialButton>(R.id.sendButton).setOnClickListener { send() }
        findViewById<MaterialButton>(R.id.backButton).setOnClickListener { finish() }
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
            Toast.makeText(this, "Impossible d'ouvrir la galerie de photos", Toast.LENGTH_LONG).show()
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
            0 -> "Aucune photo ajoutée"
            1 -> "✓ 1 photo ajoutée"
            else -> "✓ " + photos.size + " photos ajoutées"
        }
    }

    private fun send() {
        val recipient = findViewById<EditText>(R.id.recipientInput).text.toString().trim()
        val explanation = findViewById<EditText>(R.id.explanationInput).text.toString().trim()

        if (recipient.isEmpty()) {
            Toast.makeText(this, "Indiquez une adresse e-mail de destination", Toast.LENGTH_LONG).show()
            return
        }
        if (explanation.isEmpty()) {
            Toast.makeText(this, "Expliquez en quelques mots ce qui s'est passé", Toast.LENGTH_LONG).show()
            return
        }

        // On mémorise l'adresse pour la prochaine fois
        getSharedPreferences("signalfacile", MODE_PRIVATE)
            .edit().putString("recipient", recipient).apply()

        val date = SimpleDateFormat("dd/MM/yyyy 'à' HH:mm", Locale.FRANCE).format(Date())
        val officialLinks = category.actions
            .filter { it.type == ActionType.URL }
            .joinToString("\n") { "- " + it.label + " : " + it.data }

        val body = StringBuilder()
            .append("SIGNALEMENT PRÉPARÉ AVEC SIGNAL FACILE\n")
            .append("=======================================\n\n")
            .append("Type : ").append(category.title).append("\n")
            .append("Date : ").append(date).append("\n")
            .append("Photos jointes : ").append(photos.size).append("\n\n")
            .append("EXPLICATION :\n").append(explanation).append("\n\n")
            .append("OÙ FAIRE LE SIGNALEMENT OFFICIEL :\n")
            .append(officialLinks).append("\n\n")
            .append("Ce dossier contient tout le nécessaire (explication + photos) ")
            .append("pour remplir le formulaire officiel en quelques minutes.")
            .toString()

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
        intent.putExtra(Intent.EXTRA_SUBJECT, "Signalement : " + category.title + " (" + date + ")")
        intent.putExtra(Intent.EXTRA_TEXT, body)

        try {
            startActivity(Intent.createChooser(intent, "Envoyer le signalement avec…"))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Aucune application e-mail trouvée sur ce téléphone", Toast.LENGTH_LONG).show()
        }
    }
}
