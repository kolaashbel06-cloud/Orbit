# Élan — dépôt Android à racine plate

Tous les fichiers du projet sont à la racine, sauf `.github/workflows/build.yml`. Gradle génère les répertoires Android nécessaires pendant la compilation.

## Compilation
1. Décompresser ce ZIP.
2. Importer tous les fichiers et le dossier `.github` à la racine du dépôt GitHub.
3. Pousser sur `main` ou `master`.
4. Ouvrir Actions et lancer `Build Élan Android APK`.
5. Télécharger l'artifact `elan-debug-apk`.

## Secrets GitHub facultatifs
- `SUPABASE_URL`
- `SUPABASE_ANON_KEY`
- `ADMOB_BANNER_ID`
- `ADMOB_APP_ID`

Sans secrets AdMob, les identifiants de test Google sont utilisés.

## État
La routine, le suivi local, les rappels périodiques, l'interface et les emplacements de bannière sont inclus. Le démarrage OAuth Google/Discord via Supabase est préparé, mais la gestion complète des sessions, PKCE, renouvellement, déconnexion et synchronisation cloud n'est pas finalisée. Vérifier la compilation et compléter ces éléments avant toute publication commerciale.

Le logo est fourni à la racine sous `elan-logo.png` et `elan-launcher.png`. Gradle génère les ressources launcher nécessaires pendant le build.
