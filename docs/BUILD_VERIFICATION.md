# Verify the actual signed APK before installation

This ZIP contains the Transit Explorer source project, not a compiled APK.
The current version is **0.71.66**, version code **338**. The Journey
header and Diagnostics read the version from the running Android package.

The previous source archive was checked: its Gradle settings correctly
specified 0.71.64 (code 336) and the single-panel controls were present.
However, the old archive included stale Android Studio release-export
metadata. This generated metadata did not set the application version,
but could add confusion when reusing an export folder. It has been
removed, and generated export folders are now ignored.

## Android Studio — Generate Signed APK

1. Extract this new ZIP into its own fresh directory. Open that directory
   in Android Studio instead of reusing an older project window. Open
   app/build.gradle and confirm versionName 0.71.66 and versionCode 338.
2. Use your existing Generate Signed APK workflow with the app module,
   release variant, and your existing signing key. Choose a **new, empty
   APK output directory** distinct from every previous signed APK export.
   Wait for the successful build notification. Find the newly generated
   signed APK in that destination (possibly in its release subfolder).
3. In a terminal at the new project root, run the verification helper with
   the exact absolute path of the signed APK:

   ```bash
   python3 tools/verify_apk.py "/actual/path/to/app-release.apk" \
       --copy-to "$HOME/Downloads/TransitExplorer-verified"
   ```

   Substitute the actual file location. The helper uses the installed SDK's
   aapt or aapt2 to read the APK manifest, independently of export metadata.
   It reports both the source version and actual APK version. It refuses
   to copy an APK if its package ID, version name or version code differs.
   A successful run produces a byte-identical, version-numbered APK such
   as TransitExplorer_v0.71.66_app-release.apk in the specified directory.

   If it cannot find aapt, supply its path with --aapt or set ANDROID_HOME.
4. Install that specific version-numbered file as an in-place update.
   Keep the same signing key as the currently installed app. If signing
   fails, investigate the error rather than uninstalling the app; clearing
   or uninstalling can discard imported feeds and saved journeys.

## Optional command-line debug build

If your existing phone installation uses the same debug signing key:

```bash
./gradlew --no-build-cache clean :app:assembleDebug
python3 tools/verify_apk.py app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Only proceed to install when the build succeeds and verification reports
MATCH. For a release-signed app, keep the usual release signing setup.

## Confirm the installed version

Check Android App info, the Journey header, or Diagnostics. They should
show 0.71.66. With an ADB-connected device, the following command
independently checks Android's installed package metadata:

```bash
adb shell dumpsys package org.transitexplorer.veilocity | grep -E 'versionName=|versionCode='
```

If the verifier reports an old version (for example 0.71.60), do not
install it: the selected APK is an older build. If it reports a correct
version but Android still reports an old one after installing, capture the
actual installation result/error. Do not clear app data to fix a version
mismatch.

The verifier checks manifest identity/version and the copy's SHA-256.
It does not check the signing certificate or install the APK. Tests of the
helper use mocked SDK output and synthetic archives. No Android SDK is
available in the current workspace, so Android compilation and actual
installation verification remain outstanding.
