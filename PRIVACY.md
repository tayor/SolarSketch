# Privacy Policy — SolarSketch

**SolarSketch** (`app.solarsketch.android`) is built to be **100% offline-first and zero-network**.

## Data Collection

- **Zero data collected**: SolarSketch does not collect, transmit, sell, or share any personal data, usage analytics, crash reports, advertising identifiers, or telemetry.
- **Zero network access**: `android.permission.INTERNET` and `android.permission.ACCESS_NETWORK_STATE` are explicitly stripped from the merged Android manifest at build time (`tools:node="remove"`), verified automatically in CI/release checks.
- **Zero proprietary SDKs**: The app contains no Google Play Services, Firebase, analytics, or ad SDKs. Google Play's encrypted `DEPENDENCY_INFO_BLOCK` is disabled in Gradle (`dependenciesInfo { includeInApk = false; includeInBundle = false }`).

## Local Storage & Backups

Android Cloud Auto Backup is disabled (`allowBackup="false"` and `<cloud-backup>` excluded). All solar sizing projects, custom equipment catalogs, and PDF reports are stored and generated 100% locally on-device.

## Android Permissions Used

- **None**: This app requests zero runtime Android permissions.

## Verification

Because SolarSketch is free and open-source software (`Apache-2.0`), anyone can audit the source code and inspect the built APK manifest with `aapt2 dump badging` to confirm that no network permissions or trackers are present.
