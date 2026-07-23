package fr.signalfacile.app

enum class ActionType { URL, SMS, TEL }

data class Action(val label: String, val type: ActionType, val data: String)

data class Category(
    val id: String,
    val emoji: String,
    val title: String,
    val subtitle: String,
    val explanation: String,
    val actions: List<Action>
)

object Categories {

    val list = listOf(
        Category(
            id = "sms",
            emoji = "💬",
            title = "SMS frauduleux",
            subtitle = "Faux colis, fausse amende, faux conseiller…",
            explanation = "Vous avez reçu un SMS suspect ?\n\n" +
                "1. Ne cliquez sur aucun lien.\n" +
                "2. Ne répondez pas à l'expéditeur.\n" +
                "3. Transférez le SMS au numéro 33 700 (service officiel et gratuit).\n\n" +
                "Appuyez sur le bouton vert : votre application de messages s'ouvrira déjà prête. " +
                "Collez ou recopiez le message reçu, puis envoyez.",
            actions = listOf(
                Action("Transférer le SMS au 33 700", ActionType.SMS, "33700"),
                Action("En savoir plus (33700.fr)", ActionType.URL, "https://www.33700.fr")
            )
        ),
        Category(
            id = "email",
            emoji = "📧",
            title = "E-mail frauduleux",
            subtitle = "Faux impôts, fausse banque, hameçonnage…",
            explanation = "Vous avez reçu un e-mail suspect ?\n\n" +
                "1. Ne cliquez sur aucun lien et n'ouvrez pas les pièces jointes.\n" +
                "2. Ne donnez jamais vos mots de passe ni vos coordonnées bancaires.\n" +
                "3. Signalez cet e-mail sur Signal Spam, le service officiel.\n\n" +
                "Le bouton ci-dessous vous amène directement au bon endroit.",
            actions = listOf(
                Action("Signaler sur Signal Spam", ActionType.URL, "https://www.signal-spam.fr"),
                Action("Vérifier / signaler un site piégé", ActionType.URL, "https://phishing-initiative.eu/contrib/")
            )
        ),
        Category(
            id = "appel",
            emoji = "📞",
            title = "Appel indésirable",
            subtitle = "Démarchage abusif, numéro surtaxé, arnaque au téléphone…",
            explanation = "Vous recevez des appels gênants ou suspects ?\n\n" +
                "1. Raccrochez, ne rappelez jamais un numéro inconnu qui insiste.\n" +
                "2. Signalez le numéro sur 33700.fr (service officiel).\n" +
                "3. Pour bloquer le démarchage commercial, inscrivez-vous gratuitement sur Bloctel.",
            actions = listOf(
                Action("Signaler le numéro (33700.fr)", ActionType.URL, "https://www.33700.fr"),
                Action("Bloquer le démarchage (Bloctel)", ActionType.URL, "https://www.bloctel.gouv.fr")
            )
        ),
        Category(
            id = "arnaque",
            emoji = "⚠️",
            title = "Escroquerie ou arnaque",
            subtitle = "Courrier frauduleux, faux conseiller bancaire, arnaque en ligne…",
            explanation = "Vous êtes victime ou témoin d'une escroquerie ? (courrier frauduleux, " +
                "faux conseiller, fausse loterie, arnaque sur internet…)\n\n" +
                "1. Ne payez rien et ne donnez aucune information.\n" +
                "2. Gardez tous les documents (courriers, messages, preuves).\n" +
                "3. Appelez Info Escroqueries : des policiers et gendarmes vous conseillent " +
                "gratuitement du lundi au vendredi.\n" +
                "4. Vous pouvez aussi déposer plainte en ligne, sans vous déplacer.",
            actions = listOf(
                Action("Appeler Info Escroqueries (gratuit)", ActionType.TEL, "0805805817"),
                Action("Déposer plainte en ligne", ActionType.URL, "https://www.masecurite.interieur.gouv.fr")
            )
        ),
        Category(
            id = "site",
            emoji = "🌐",
            title = "Site ou contenu illégal",
            subtitle = "Site frauduleux, contenu choquant sur internet…",
            explanation = "Vous avez vu sur internet un site frauduleux ou un contenu illégal ?\n\n" +
                "Signalez-le sur PHAROS, la plateforme officielle du ministère de l'Intérieur. " +
                "Votre signalement est examiné par des policiers et des gendarmes.\n\n" +
                "C'est anonyme si vous le souhaitez, et cela peut protéger d'autres personnes.",
            actions = listOf(
                Action("Signaler sur PHAROS", ActionType.URL, "https://www.internet-signalement.gouv.fr")
            )
        ),
        Category(
            id = "conso",
            emoji = "🛒",
            title = "Problème avec une entreprise",
            subtitle = "Abonnement caché, vente forcée, publicité trompeuse…",
            explanation = "Une entreprise vous a facturé quelque chose d'anormal ? Abonnement caché, " +
                "vente forcée, publicité mensongère ?\n\n" +
                "Signalez-la sur SignalConso, le site officiel de la répression des fraudes. " +
                "L'entreprise est prévenue et l'État peut la contrôler.",
            actions = listOf(
                Action("Signaler sur SignalConso", ActionType.URL, "https://signal.conso.gouv.fr")
            )
        )
    )

    fun byId(id: String): Category = list.first { it.id == id }
}
