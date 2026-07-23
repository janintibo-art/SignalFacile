# Ajouter une langue à Signal Facile

Tous les textes de l'application sont dans un seul fichier par langue.
Aucun code à modifier.

## Étapes

1. Copier `app/src/main/res/values/strings.xml` (le français, qui sert de référence)
   vers un nouveau dossier `app/src/main/res/values-XX/strings.xml`,
   où `XX` est le code de la langue :

   | Langue     | Code |
   |------------|------|
   | Anglais    | en   |
   | Arabe      | ar   |
   | Espagnol   | es   |
   | Portugais  | pt   |
   | Roumain    | ro   |
   | Russe      | ru   |
   | Ukrainien  | uk   |
   | Turc       | tr   |
   | Dari       | fa   |
   | Bambara    | bm   |

2. Traduire uniquement le texte entre `<string ...>` et `</string>`.
   Ne jamais changer les `name="..."`.

3. Supprimer la ligne `app_name` : le nom de l'application ne se traduit pas.

4. Ajouter la langue dans deux endroits :
   - `app/src/main/res/xml/locales_config.xml` : `<locale android:name="XX" />`
   - `app/src/main/java/fr/signalfacile/app/LanguageActivity.kt` : une ligne
     `"XX" to "Nom de la langue dans cette langue"`

## Règles d'écriture des fichiers

- Les apostrophes s'écrivent `\'` (sinon le fichier ne compile pas).
- Un retour à la ligne s'écrit `\n`.
- Le caractère `&` s'écrit `&amp;`.
- Une chaîne absente n'est pas un problème : l'application affiche
  automatiquement le français à la place.

## Avertissement important

Les textes sur les violences, l'enfance en danger et l'hébergement d'urgence
peuvent être lus par une personne en situation de crise. Une traduction
approximative peut la mettre en danger.

Faire relire chaque nouvelle langue par une personne dont c'est la langue
maternelle, et si possible par une association d'aide aux victimes ou
d'accompagnement des personnes migrantes, avant de publier.
