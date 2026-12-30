# Ramji Live Stream — Android Studio Project

- **Package Name:** `com.anuragvisuals.ramjilivestream`
- **Version:** `v1.0.0`
- **Developer:** Anurag Visuals
- **Stack:** Kotlin, Jetpack Compose, Material 3, RootEncoder (`2.8.2`), MediaProjection Foreground Service, DataStore, Retrofit2, Google Sign-In OAuth 2.0.

## Quick Start in Android Studio
1. Unzip `RamjiLiveStream-AndroidProject.zip` and open the `RamjiLiveStream` folder in **Android Studio (Ladybug / Meerkat or newer)**.
2. Ensure **JDK 17** is selected under `Settings > Build, Execution, Deployment > Build Tools > Gradle`.
3. Let Gradle sync (JitPack is pre-configured in `settings.gradle.kts` for RootEncoder `2.8.2`).
4. Configure Google Cloud OAuth 2.0 (see `RamjiLiveStream_Setup_Guide.md` for exact steps).
5. Run on a physical Android device (Android 10+ recommended for Internal Audio capture).
