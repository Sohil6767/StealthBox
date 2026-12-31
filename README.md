# StealthBox (Iconless Quick Settings Container)

A clean, GitHub Actions-ready Java Android project (`minSdk 26`, `compileSdk 34`) with:
- **No launcher icon** (`category.LAUNCHER` removed from `AndroidManifest.xml`).
- **Control Center / Quick Settings Tile** (`StealthTileService`) labeled **Sync** to launch `VaultActivity`.
- **Internal APK Staging** (`VaultActivity`) that copies any selected `.apk` (e.g., Instagram) into private app storage (`/data/user/0/com.kapil.stealthbox/files/virtual_apks/`).
- **Virtualization Hook Adapter** (`VirtualEngineHelper.java`) pre-wired for dropping in a BlackBox / VirtualApp AAR or Gradle module.

## Build on GitHub Actions
1. Upload/extract this repository to GitHub.
2. Go to the **Actions** tab → **Build StealthBox APK** → **Run workflow** (manual `workflow_dispatch` trigger).
3. Download the compiled `StealthBox-debug` APK artifact.

## Using After Install
1. Pull down your phone's **Quick Settings / Control Center**, tap **Edit**, and drag the **Sync** tile into your active tiles.
2. Tap **Sync** to open the hidden container UI.
3. Optional ADB/Termux launch command if needed:
   `am start -n com.kapil.stealthbox/.VaultActivity`
