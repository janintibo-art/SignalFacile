# Soumettre Signal Facile à F-Droid

## 1. Vérifications (déjà OK dans ce projet)
- [x] Code source public sur GitHub
- [x] Fichier LICENSE présent (MIT)
- [x] Aucune dépendance non libre (pas de Firebase, pas de Google Play Services)
- [x] Construction avec Gradle (accepté par le serveur de build F-Droid)
- [x] Aucune publicité, aucun traceur, aucun compte requis

## 2. Personnaliser
Dans `fr.signalfacile.app.yml`, remplacer `TON_PSEUDO` par ton pseudo GitHub.

## 3. Ajouter des captures d'écran
Les déposer dans :
`fastlane/metadata/android/fr-FR/images/phoneScreenshots/`
Nommées `1.png`, `2.png`, `3.png`… (2 à 4 suffisent)

## 4. Créer un tag de version (obligatoire)
F-Droid construit à partir d'un tag Git, pas de la branche.

    git tag v1.0
    git push origin v1.0

## 5. Déposer la demande
Ouvrir une demande sur le tracker « Requests For Packaging » :
https://gitlab.com/fdroid/rfp/-/issues

Indiquer : le nom de l'app, l'URL GitHub, la licence, une description courte,
et préciser que tu es l'auteur.

## 6. Après acceptation
- F-Droid compile et signe l'APK lui-même (signature différente de Google Play :
  un utilisateur ne peut pas passer d'une version à l'autre sans désinstaller).
- Pour publier une mise à jour : augmenter `versionCode` et `versionName` dans
  `app/build.gradle`, committer, puis créer un nouveau tag (`v1.1`).
  F-Droid la détecte automatiquement grâce à `UpdateCheckMode: Tags`.
