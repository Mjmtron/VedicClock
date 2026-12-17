# Build APK / AAB Instructions

## Option A — Android Studio (easiest)

### Debug APK
1. **Build → Build App Bundle(s) / APK(s) → Build APK(s)**.
2. Once finished, click the "locate" link in the notification, or find it
   at `app/build/outputs/apk/debug/app-debug.apk`.
3. Debug APKs are signed with the auto-generated debug keystore and can
   be installed directly on a device/emulator with USB debugging enabled
   (`adb install app-debug.apk`), but are **not** suitable for Play Store
   distribution.

### Signed release APK / AAB
1. **Build → Generate Signed Bundle / APK…**
2. Choose **Android App Bundle** (recommended for Play Store) or **APK**.
3. Click **Create new…** under Key store path to generate a new keystore
   (or **Choose existing** if you already have one):
   - Key store path: pick a safe, backed-up location — **losing this file
     means you can never update the app under the same package name on
     Play Store again**.
   - Set a key store password, key alias, and key password.
   - Fill in the certificate fields (name/org/etc. — not verified by
     Google, but shown to some tooling).
4. Select the **release** build variant, click **Next**, then **Finish**.
5. Find the output at:
   - AAB: `app/release/app-release.aab`
   - APK: `app/release/app-release.apk`

## Option B — Command line (Gradle wrapper)

From the project root (`VedicClock/`):

```bash
# Debug APK
./gradlew assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk

# Release APK (unsigned unless you configure signing in build.gradle.kts)
./gradlew assembleRelease
# → app/build/outputs/apk/release/app-release-unsigned.apk

# Release AAB for Play Store
./gradlew bundleRelease
# → app/build/outputs/bundle/release/app-release.aab
```

On Windows, use `gradlew.bat` instead of `./gradlew`.

### Signing a release build from the command line

Add a `signingConfigs` block to `app/build.gradle.kts` (do **not** commit
real keystore passwords to source control — use environment variables or
a local, git-ignored `keystore.properties` file instead):

```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("VEDIC_CLOCK_KEYSTORE") ?: "release.keystore")
            storePassword = System.getenv("VEDIC_CLOCK_KEYSTORE_PASSWORD")
            keyAlias = System.getenv("VEDIC_CLOCK_KEY_ALIAS")
            keyPassword = System.getenv("VEDIC_CLOCK_KEY_PASSWORD")
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            // ...existing isMinifyEnabled / proguardFiles lines...
        }
    }
}
```

Then generate a keystore once (if you don't have one):

```bash
keytool -genkey -v -keystore release.keystore -alias vedicclock \
  -keyalg RSA -keysize 2048 -validity 10000
```

## Verification note

This environment had a JDK but no Android SDK / no network access to
Google's or Maven Central's dependency repositories, so `./gradlew
assembleDebug` was **not** run here to produce an actual APK — run it
yourself as the first step after opening the project in Android Studio
(a Gradle sync will pull down everything needed). See
`FINAL_SUMMARY.md` for full details.
