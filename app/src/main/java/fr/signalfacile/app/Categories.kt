package fr.signalfacile.app

import android.content.Context

enum class ActionType { URL, SMS, TEL }

/** Le libellé est lu dans les fichiers de traduction : a_<catégorie>_<numéro>. */
data class Action(val type: ActionType, val data: String)

data class Category(
    val id: String,
    val groupKey: String,
    val emoji: String,
    val allowForm: Boolean = true,
    val sensitive: Boolean = false,
    val actions: List<Action>
)

/** Lit une chaîne traduite d'après son nom. Renvoie null si elle n'existe pas. */
fun Context.textOrNull(name: String): String? {
    val id = resources.getIdentifier(name, "string", packageName)
    return if (id == 0) null else getString(id)
}

fun Context.title(c: Category) = textOrNull("c_${c.id}_t") ?: c.id
fun Context.subtitle(c: Category) = textOrNull("c_${c.id}_s") ?: ""
fun Context.explanation(c: Category) = textOrNull("c_${c.id}_e") ?: ""
fun Context.keyNumbers(c: Category) = textOrNull("c_${c.id}_n")
fun Context.afterwards(c: Category) = textOrNull("c_${c.id}_a") ?: ""
fun Context.actionLabel(c: Category, index: Int) =
    textOrNull("a_${c.id}_${index + 1}") ?: ""

object Categories {

    private const val URL_SOLIGUIDE = "https://soliguide.fr"
    private const val URL_PLAINTE = "https://www.masecurite.interieur.gouv.fr"
    private const val URL_17CYBER = "https://17cyber.gouv.fr"
    private const val URL_PHAROS = "https://www.internet-signalement.gouv.fr"
    private const val URL_DDD = "https://www.defenseurdesdroits.fr"

    val list = listOf(

        // ---------- DANGER ----------
        Category("violences", "group_danger", "💜", allowForm = false, sensitive = true, actions = listOf(
            Action(ActionType.TEL, "3919"),
            Action(ActionType.URL, "https://www.service-public.fr/cmi"),
            Action(ActionType.TEL, "17"),
            Action(ActionType.SMS, "114")
        )),
        Category("maltraitance", "group_danger", "🤝", actions = listOf(
            Action(ActionType.TEL, "3977"),
            Action(ActionType.URL, "https://3977.org"),
            Action(ActionType.TEL, "17")
        )),
        Category("harcelement", "group_danger", "🛑", actions = listOf(
            Action(ActionType.TEL, "3018"),
            Action(ActionType.URL, URL_PLAINTE)
        )),
        Category("enfance", "group_danger", "🧒", actions = listOf(
            Action(ActionType.TEL, "119"),
            Action(ActionType.TEL, "17")
        )),

        // ---------- DROITS ----------
        Category("racisme", "group_droits", "✊", actions = listOf(
            Action(ActionType.TEL, "3928"),
            Action(ActionType.URL, "https://www.antidiscriminations.fr"),
            Action(ActionType.URL, URL_PHAROS),
            Action(ActionType.URL, URL_PLAINTE)
        )),
        Category("police", "group_droits", "⚖️", actions = listOf(
            Action(ActionType.URL, URL_DDD),
            Action(ActionType.URL, "https://signalement-igpn.fsi.interieur.gouv.fr/signalement/"),
            Action(ActionType.URL, "https://www.masecurite.interieur.gouv.fr/fr/demarches-en-ligne/plateforme-administrative-signalement-inspection-generale-gendarmerie-nationale-iggn"),
            Action(ActionType.URL, URL_PLAINTE),
            Action(ActionType.TEL, "116006")
        )),

        // ---------- À LA RUE ----------
        Category("hebergement", "group_rue", "🏠", allowForm = false, actions = listOf(
            Action(ActionType.TEL, "115"),
            Action(ActionType.URL, URL_SOLIGUIDE)
        )),
        Category("soliguide", "group_rue", "🍽️", allowForm = false, actions = listOf(
            Action(ActionType.URL, URL_SOLIGUIDE),
            Action(ActionType.TEL, "115")
        )),
        Category("domiciliation", "group_rue", "✉️", allowForm = false, actions = listOf(
            Action(ActionType.URL, "https://www.service-public.fr/particuliers/vosdroits/F17317"),
            Action(ActionType.URL, URL_SOLIGUIDE)
        )),
        Category("soins", "group_rue", "🩺", allowForm = false, actions = listOf(
            Action(ActionType.URL, URL_SOLIGUIDE),
            Action(ActionType.TEL, "15")
        )),

        // ---------- FRAUDES ----------
        Category("sms", "group_fraude", "💬", allowForm = false, actions = listOf(
            Action(ActionType.SMS, "33700"),
            Action(ActionType.URL, "https://www.33700.fr")
        )),
        Category("email", "group_fraude", "📧", actions = listOf(
            Action(ActionType.URL, "https://www.signal-spam.fr"),
            Action(ActionType.URL, "https://phishing-initiative.eu/contrib/")
        )),
        Category("appel", "group_fraude", "📞", actions = listOf(
            Action(ActionType.URL, "https://www.33700.fr"),
            Action(ActionType.URL, "https://www.bloctel.gouv.fr")
        )),
        Category("arnaque", "group_fraude", "⚠️", actions = listOf(
            Action(ActionType.TEL, "0805805817"),
            Action(ActionType.URL, URL_PLAINTE)
        )),
        Category("carte", "group_fraude", "💳", actions = listOf(
            Action(ActionType.URL, "https://www.service-public.gouv.fr/particuliers/vosdroits/R46526"),
            Action(ActionType.URL, URL_17CYBER)
        )),
        Category("identite", "group_fraude", "🪪", actions = listOf(
            Action(ActionType.URL, URL_17CYBER),
            Action(ActionType.URL, URL_PLAINTE),
            Action(ActionType.TEL, "0805805817")
        )),
        Category("piratage", "group_fraude", "🔐", actions = listOf(
            Action(ActionType.URL, URL_17CYBER),
            Action(ActionType.URL, "https://www.cybermalveillance.gouv.fr")
        )),

        // ---------- AUTRES ----------
        Category("site", "group_autre", "🌐", actions = listOf(
            Action(ActionType.URL, URL_PHAROS)
        )),
        Category("conso", "group_autre", "🛒", actions = listOf(
            Action(ActionType.URL, "https://signal.conso.gouv.fr")
        )),
        Category("victimes", "group_autre", "💬", allowForm = false, actions = listOf(
            Action(ActionType.TEL, "116006"),
            Action(ActionType.URL, "https://www.france-victimes.fr")
        ))
    )

    val groups = listOf("group_danger", "group_droits", "group_rue", "group_fraude", "group_autre")

    fun byId(id: String): Category = list.first { it.id == id }
}
