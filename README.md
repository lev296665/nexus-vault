# Nexus Vault (Android)

A personal library app: Main Category -> Genre -> Collection Item hierarchy
(manhwa/games/anime/movies etc.), plus a Keep-style Notes section. Kotlin +
Jetpack Compose + Room, fully offline.

## What's included in this first build
- Library: add/rename/delete categories and genres, add/edit/delete/favorite
  collection items (title, description, status, chapter progress, rating, tier)
- Notes: add/edit/delete/pin
- Dark theme
- Local Room database (data stays on the device)

## Not yet built (ask and these can be added next)
- Updates / History / Browse tabs
- Chapter reader (CBZ/ZIP import)
- Cover image picker (upload) - currently no cover images at all, just
  colored initials
- JSON backup export/import
- Drag-to-reorder categories/genres

## How to build the APK with no PC (GitHub Actions)

1. Create a free account at github.com if you don't have one, on your phone's
   browser.
2. Create a new, empty repository (name it e.g. `nexus-vault`). Do NOT
   initialize it with a README (this project already has one).
3. Upload every file in this project, preserving the folder structure
   (the `.github/workflows/build-apk.yml` path matters). On github.com use
   "Add file" -> "Upload files", then pick the whole extracted project
   folder. If your phone's file picker won't let you select a whole folder,
   see the Termux fallback below.
4. Once uploaded, go to the repository's "Actions" tab. A workflow called
   "Build APK" should start automatically (it runs on every push to `main`).
   If it doesn't start, open the workflow and tap "Run workflow".
5. Wait for the green check (a few minutes). Open the finished run, scroll to
   "Artifacts", and download `nexusvault-debug-apk` - it's a zip containing
   `app-debug.apk`.
6. On your phone, extract the zip, tap the `.apk` file, and allow
   "install unknown apps" for your browser/files app when prompted. Install
   and open it.

### If the build fails
Open the failed run in the Actions tab, open the red step, and copy the
error text back to Claude - most first-build issues are a one-line fix
(a version mismatch or a typo).

### Fallback: uploading without a folder-select picker (Termux)
If GitHub's web uploader won't take the whole folder on your phone:
1. Install **Termux** from F-Droid (not the outdated Play Store version).
2. In Termux: `pkg install git` then `termux-setup-storage`.
3. Unzip the project you downloaded from Claude into your phone's Downloads,
   then in Termux: `cd ~/storage/downloads/NexusVault`
4. `git init && git add . && git commit -m "Initial commit"`
5. On GitHub, create a Personal Access Token (Settings -> Developer settings
   -> Personal access tokens -> generate one with "repo" scope) and copy it.
6. `git remote add origin https://github.com/<you>/nexus-vault.git`
7. `git push -u origin main` and when asked for a password, paste the token.
