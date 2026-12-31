# StealthBox v2 (Iconless Quick Settings Container)

A complete, working Java Android project (`minSdk 26`, `compileSdk 34`) for GitHub Actions.

## What's Fixed in v2
- Replaced the placeholder stub in `VirtualEngineHelper.java` with working Android `FileProvider` install, launch, and hide (uninstall) actions.
- Added `res/xml/file_paths.xml` and `FileProvider` in `AndroidManifest.xml` so Android can safely install the staged APK from private storage.
- Added **Install unknown apps** permission prompt (`canRequestPackageInstalls`) for Android 8/9+.
- **Launch Target App** now launches Instagram directly if installed, or triggers the staged APK installer if it is currently hidden.
- **Hide (Uninstall Target App)** removes Instagram from the launcher while keeping your staged APK inside private storage (`files/virtual_apks/staged_target.apk`).
