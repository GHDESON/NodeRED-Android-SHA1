# NodeRED Android

Ein schlanker Android-WebView-Wrapper für ein klassisches Node-RED Dashboard im lokalen Netzwerk.

Die App öffnet das Dashboard direkt auf dem Android-Gerät. Sie ist für den Einsatz im eigenen lokalen Netzwerk gedacht.

## Aktuelle Version

**Version 1.3** (versionCode 4)

- Android-WebView für das klassische Node-RED Dashboard
- Verbindungswiederholung nach einem Fehler beim Laden der Hauptseite
- Manuelles Neuladen durch Antippen der Verbindungsanzeige
- Start nach dem Geräte-Neustart (abhängig von den Autostart- und Akku-Einstellungen des Geräteherstellers)
- Mindestversion: Android 6.0 (API 23)
- Zielversion: Android 15 (API 35)

## Dashboard-Adresse

Standardmäßig wird folgende Adresse geöffnet:

```
http://node-red.fritz.box:1880/ui
```

Die Adresse kann in dieser Datei geändert werden:

`app/src/main/java/de/ghdeson/nodered/MainActivity.kt`

## APK mit GitHub Actions erstellen

Der Workflow **Build signed Android APK** befindet sich unter:

`.github/workflows/build-apk.yml`

Er wird bei jedem Push auf den Branch `main` sowie manuell über **Actions → Build signed Android APK → Run workflow** gestartet.

Nach erfolgreichem Build:

1. Öffnen Sie den entsprechenden Workflow-Lauf unter **Actions**.
2. Laden Sie im Bereich **Artifacts** das Artefakt `NodeRED-Android` herunter.
3. Entpacken Sie das heruntergeladene ZIP. Darin befindet sich die Release-APK.

Das Artefakt wird derzeit 14 Tage aufbewahrt. Danach lässt sich jederzeit ein neuer Build starten.

## Eigenen Build erstellen (Fork)

Dieses Repository lässt sich forken, um eine eigene APK zu erstellen.

Der vorhandene Workflow erstellt eine **signierte Release-APK**. Dafür wird ein eigener Android-Signaturschlüssel benötigt. Die Signatur-Secrets dieses Original-Repositories werden bei einem Fork nicht übernommen und dürfen auch nicht weitergegeben werden.

Für einen eigenen signierten Build muss daher im Fork ein eigener PKCS12-Keystore mit dem Alias `nodered-release` erstellt und die vom Workflow erwarteten GitHub-Actions-Secrets eingerichtet werden:

- `ANDROID_KEYSTORE_BASE64`: Base64-kodierte ZIP-Datei, die den Keystore unter dem Dateinamen `node-red-release.keystore` enthält.
- `ANDROID_KEYSTORE_PASSWORD`: Passwort des Keystores.

Alternativ lässt sich der Workflow im Fork so anpassen, dass er ohne Signaturschlüssel eine Debug-APK erstellt. Eine mit einem eigenen Schlüssel signierte APK kann eine bereits installierte App mit einer anderen Signatur nicht als reguläres Update ersetzen.

## Hinweise zum Netzwerk und zur Sicherheit

Die App verwendet für typische lokale Node-RED-Installationen unverschlüsseltes HTTP (Cleartext HTTP). Das ist für ein vertrauenswürdiges lokales Netzwerk vorgesehen.

Das Dashboard sollte nicht ohne geeignete Authentifizierung und Netzwerkschutz öffentlich aus dem Internet erreichbar gemacht werden.

## Technische Voraussetzungen

Der GitHub-Actions-Workflow richtet die Build-Umgebung automatisch ein (JDK 17 und Gradle 9.9.4). Ein lokales Android-Studio-Setup ist für den regulären Build über GitHub Actions nicht erforderlich.
