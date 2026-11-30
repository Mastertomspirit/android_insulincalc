[![Latest Release](https://img.shields.io/github/v/tag/mastertomspirit/android_insulincalc?color=blue&label=Tag)](https://github.com/mastertomspirit/android_insulincalc)
[![Build Status](https://img.shields.io/github/actions/workflow/status/mastertomspirit/android_insulincalc/test.yaml?branch=main&label=Build)](https://github.com/mastertomspirit/android_insulincalc/actions)
[![Min SDK](https://img.shields.io/badge/Android-11%2B%20%28API%2030%2B%29-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Java Version](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org)
[![UI Framework](https://img.shields.io/badge/UI-Jetpack%20Compose%20%28M3%29-4285F4?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![License](https://img.shields.io/github/license/mastertomspirit/android_insulincalc?color=informational)](LICENSE)


# 💉 Insulin-Rechner & Mahlzeiten-Assistent

Eine moderne, datenschutzorientierte und intuitive Android-App zur schnellen und präzisen Berechnung von Mahlzeiten- und Korrekturinsulin für Menschen mit Diabetes (Typ 1 & Typ 3). Entwickelt mit **Kotlin**, **Jetpack Compose (Material 3)**, militärischer **SQLCipher AES-256 Datenbankverschlüsselung**, robuster Offline-Speicherung via **Room** und intelligenter Mahlzeitenerkennung via **Gemini AI**.

---

## ⚠️ Wichtiger medizinischer Hinweis

> **Haftungsausschluss**: Diese App dient als digitaler Rechenhelfer und Orientierungshilfe. Sie ersetzt **nicht** die ärztliche Beratung, Diagnostik oder Therapieempfehlung durch Fachpersonal (Diabetologe/Diabetologin). Alle Insulindosierungen und Faktoren sollten stets in Absprache mit medizinischem Fachpersonal festgelegt und eigenverantwortlich überprüft werden.

---

## 🌟 Hauptfunktionen

### 1. 🧮 Präzise Bolus-Berechnung
* **Flexible Einheiten**: Standardmäßig auf **Broteinheiten (BE, 12 g KH)** eingestellt – nahtlos umschaltbar auf **Kohlenhydrateinheiten (KE / KHE, 10 g KH)** oder reine **Gramm Kohlenhydrate (g KH)**.
* **Echtzeit-Umrechnung**: Alle drei Einheiten (BE, KE, g KH) werden parallel und transparent angezeigt.
* **Feinjustierung in 0,05er-Schritten**: Individuelle Insulin-Faktoren können exakt in 0,05 IE-Schritten angepasst werden (z. B. `0,45`, `0,50`, `0,55`, `1,25` IE).

### 2. ⏰ Tageszeitabhängige Faktoren & Blutzuckerkorrektur
* **Automatische Tageszeiterkennung**: Erkennt Morgens, Mittags, Abends und Nachts und wählt automatisch den passenden Faktor.
* **Korrektur-Bolus**: Berechnet anhand des aktuellen Blutzuckerwertes, des individuellen Zielwerts und des Korrekturfaktors die benötigte Korrektur-Dosis.
* **Hypoglykämie-Schutz**: Sicherheitswarnungen bei niedrigen Blutzuckerwerten (< 70 mg/dl) mit Hinweisen zur Kohlenhydrataufnahme (z. B. Traubenzucker).

### 3. 🔒 Zero-Knowledge & SQLCipher AES-256 Verschlüsselung
* **Hardware-gestützte Sicherheit**: Vollständige 256-Bit-AES-Verschlüsselung aller lokalen Datenbankdaten (`SQLCipher`) mit Schlüsseln, die direkt im hardware-gesicherten **Android KeyStore** (AES-256 GCM Master-Key im Hardware-Sicherheitsmodul / TEE / StrongBox) verschlüsselt und verwaltet werden.
* **Vollständige Datensouveränität**: Keine Weitergabe von Patientendaten an Drittanbieter; alle Berechnungen und Tagebucheinträge bleiben geschützt auf dem Gerät.

### 4. 🤖 KI-Mahlzeitenschätzer (Gemini AI)
* Mahlzeiten und Zutaten in natürlicher Sprache beschreiben (z. B. *"2 Scheiben Vollkornbrot mit Käse und ein kleiner Apfel"*).
* Die integrierte KI schätzt die Kohlenhydrate, Broteinheiten und Portionsgrößen zuverlässig und überträgt die Werte mit einem Klick direkt in den Rechner.
* **Offline-Fallback**: Robuste Notfall-Schätzung und klare Fehlerbehandlung bei fehlender Internetverbindung.

### 5. 📖 Digitales Tagebuch & Backup-Manager
* Protokollierung aller Berechnungen mit Zeitstempel, Mahlzeit, BE/KE, Blutzucker und berechneten Insulineinheiten.
* Filterung nach Zeiträumen (Alle, Heute, 7 Tage, 30 Tage).
* **Backup & Restore**: Vollständige Datensicherung (JSON / CSV) zur sicheren Mitnahme bei Gerätewechsel oder für Arztberichte.

### 6. 🎨 Modernes Material 3 Design
* **6 harmonische Farbschemata**:
  * 🩺 *Medizinisch Türkis* (Standard)
  * 🌊 *Ozean Blau*
  * 🍃 *Smaragd Grün*
  * 🌅 *Sonnenuntergang Bernstein*
  * 🍇 *Beere & Violett*
  * 🌌 *Mitternacht AMOLED* (Tiefschwarz & stromsparend)
* **Darstellungsmodi**: System, Hell und Dunkel (Dark Mode).

---

## 🛠️ Technische Details & Architektur

* **Version**: `1.3.9` (VersionCode: `1030900`)
* **Programmiersprachen**: Kotlin (UI / Compose & Async) & Java 25 (Core Domain & Backend-Logik)
* **Java-Laufzeit / Toolchain**: Java 25 (LTS)
* **Android Gradle Plugin (AGP)**: `9.5.1` (optimiert für Gradle 9.8.2)
* **UI-Framework**: Jetpack Compose mit Material Design 3 (M3)
* **Architektur**: Clean MVVM (Model-View-ViewModel) mit unidirektionalem Datenfluss
* **Lokale Persistenz & Sicherheit**: Android Room Database mit SQLCipher (`net.zetetic:sqlcipher-android:4.20.0`) und AndroidX Security Crypto (`1.1.0`)
* **Netzwerk & Serialisierung**: Retrofit 3, OkHttp 5 & Moshi
* **Release-Optimierung**: R8 / ProGuard vorkonfiguriert (`app/proguard-rules.pro`)
* **Continuous Integration**: Automatische Dependabot-Dependency-Updates (`.github/dependabot.yaml`)
* **Kompatibilität**:
  * `minSdk = 30` (Android 11+)
  * `targetSdk = 37` & `compileSdk = 37`

---

## 📱 Installation & Bauen

Ausführliche Anleitungen für Debug-Builds, Release-Builds, das Erstellen eines Keystores, die Installation eines App Bundles sowie Tests und Sicherheitsprüfungen findest du in der separaten Datei:

👉 **[Hier geht's zur Build-Anleitung (BUILDING.md)](BUILDING.md)**

### Schnellstart per Terminal (Gradle CLI):

### Release-Build
* **Release-APK:** Kompiliert und optimiert (R8) nur die Release-Variante.
  ```bash
  gradle assembleRelease
  ```
  *(Ausgabe unter: `app/build/outputs/apk/release/app-release-unsigned.apk`)*

* **Release-Variante auf dem Gerät installieren:** Funktioniert nur mit signierter Release-APK.
  ```bash
  gradle installRelease
  ```

---

## 🧪 Tests & Qualitätssicherung

**Unit-Tests (JVM):** Schnelle Verifikation der isolierten Berechnungslogik, KI-JSON-Parser-Resilienz und Kryptografie auf dem Entwickler-PC.

  ```bash
  gradle testDebugUnitTest
  ```

**Integration- & UI-Tests (Instrumentiert):** Verifikation von Tagebuch-DAOs, UI, Datenbank-Migrationen und Android-Komponenten auf einem echten Gerät oder Emulator.

  ```bash
  gradle connectedDebugAndroidTest
  ```

**Vollständige Prüfung (Build, Lint, Unit- und instrumentierte Tests):**

```bash
gradle clean build connectedCheck
```

---

## 🛡️ Sicherheits- & Schwachstellenprüfung (Audit)

Zur Überprüfung aller direkten und transitiven Abhängigkeiten auf bekannte Sicherheitslücken (CVEs) ist das Sonatype Scan Plugin integriert:

```bash
# Lokalen Vulnerability-Scan ausführen:
gradle ossIndexAudit --info
```
*(Voraussetzung: Kostenloser Sonatype OSS Index Account mit `SONATYPE_USERNAME` und `SONATYPE_API_KEY` in den `local.properties`).*

---

## 🔒 Gradle Dependency Locking

Das Projekt verwendet Dependency Locking, um deterministische und reproduzierbare Builds zu gewährleisten:

```bash
# Lockfiles erstmalig erstellen oder bei Abhängigkeitsupdates aktualisieren:
gradle build connectedDebugAndroidTest --dry-run --write-locks
```
*(Speichert die exakten Versionen in `app/gradle.lockfile`).*

---

## 📄 Automatisierte Dokumentation & Versionierung

Das Projekt enthält einen Gradle-Task, der Versionsnummern (App-Version, AGP, Gradle Wrapper, SQLCipher etc.) direkt aus den Konfigurationsdateien ausliest und synchron in der README.md aktualisiert:

```bash
gradle updateReadme
```
