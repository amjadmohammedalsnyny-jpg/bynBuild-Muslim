# Zikri Android App

This repository contains the Zikri Android application built with Kotlin and Jetpack Compose.

## Build with GitHub Actions

1. Create a new GitHub repository.
2. Upload the contents of this ZIP to the repository (the `.github/workflows/build.yml` file must be at the repository root).
3. Open the **Actions** tab.
4. Select **Build Android APK** and run it, or push a commit to trigger it automatically.
5. When the workflow succeeds, open its run and download the `zikri-debug-apk` artifact.

## Local build

Requires JDK 17, Android SDK (API 36), and Gradle 8.11.1:

```bash
gradle assembleDebug
```

The APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## Optional Supabase configuration

The app build accepts `ZIKRI_SUPABASE_URL` and `ZIKRI_SUPABASE_ANON_KEY` Gradle project properties. Do not commit private service-role keys or other secrets. Configure any required values as GitHub Actions secrets and pass them to Gradle only if the app's cloud features need them.
