# NodeRED Android

A small Android WebView wrapper for a Node-RED classic Dashboard running on your local network.

## Default URL

`http://node-red.fritz.box:1880/ui`

Change it in `app/src/main/java/de/ghdeson/nodered/MainActivity.kt`.

## Version 1.1

- Automatically retries the dashboard connection every 5 seconds after a main-frame connection error.
- Offers immediate manual reload by tapping the connection message.
- Requests launch after device boot. Android manufacturer settings may still need to allow background/auto start.
- Targets Android API 35 to avoid the legacy-target warning. Play Protect can still display other warnings for sideloaded or unsigned debug builds.

## Build an APK

Every push to `main` starts the GitHub Actions workflow **Build Android APK**. When it completes, download the debug APK from the workflow run's **Artifacts** section.

The app needs local network access and uses cleartext HTTP for typical local Node-RED installations. Do not expose the dashboard publicly without suitable authentication and network protections.

## Local build

Requires JDK 17, Gradle 8.9 and Android SDK platform 35. Run `gradle assembleDebug`.
