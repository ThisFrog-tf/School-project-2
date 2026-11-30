# FocusForge

A simple bilingual (Russian / English) Android app for a school project.

## Features
- Daily task list (tasks are saved locally on the device)
- Focus timer (25 minutes, start / pause / reset)
- Basic workout checklist
- Russian / English language switch
- Dark interface; works offline

## Build APK using GitHub Actions (phone-friendly)
1. Create a repository on GitHub named `FocusForge`.
2. Upload the contents of this folder to the repository (keep `.github/workflows/build.yml`).
3. Open the **Actions** tab and run **Build FocusForge APK** (or push to `main`).
4. Open the completed workflow run, find **Artifacts**, and download `FocusForge-debug-apk`.
5. Extract the downloaded ZIP; the APK inside is `app-debug.apk`.

This is a debug APK for school/demo use, not a Play Store release.


Updated UI: black-first dark theme and white light theme (toggle in the top bar), Russian/English language toggle, and five supplied meme photos embedded across the planner, focus, and workout screens. Photos are slightly darkened for visual balance.
