<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/github/license/Bolle1987/rechner" alt="License" /></a>
  <a href="https://github.com/Bolle1987/rechner/releases/latest"><img src="https://img.shields.io/github/v/release/Bolle1987/rechner" alt="Latest release" /></a>
  <a href="https://github.com/Bolle1987/rechner/releases"><img src="https://img.shields.io/github/downloads/Bolle1987/rechner/total?label=downloads" alt="Downloads" /></a>
</p>

<p align="center"><img src="docs/images/banner.svg" alt="Calculator" /></p>

[Deutsche Version ↓](#deutsch)

Calculator (German "Rechner") is an Android calculator with history and widgets that also converts units and currencies and handles percentages, dates, time zones, networks, geometry and body mass index.

<p align="center">
<img src="docs/images/screenshot-en.png" width="270" alt="Calculator with keypad and result" />
<img src="docs/images/screenshot-converter-en.png" width="270" alt="Unit converter from Celsius to Fahrenheit" />
<img src="docs/images/screenshot-colors-en.png" width="270" alt="Settings with custom colors" />
</p>

## Download

Get the latest APK from [Releases](https://github.com/Bolle1987/rechner/releases/latest). Calculator runs on 64-bit devices with Android 13 or later. [Verify the APK](SECURITY.md#verifying-releases).

## Features

- Calculates while you type, with scientific functions, brackets and a history of the last 10,000 calculations.
- Converts units, number bases and currencies, including cryptocurrencies.
- Works out percentages, discounts, VAT and changes.
- Adds time to or subtracts time from a date, measures the time between two dates, converts Unix time and calculates ages.
- Compares time zones, also for a time you choose.
- Calculates IPv4 and IPv6 networks and splits them into subnets.
- Calculates area, perimeter, volume and surface area of twelve shapes.
- Shows, hides and sorts the tools; one of them opens at start.
- Rearranges the AC, bracket, backspace, decimal and 0 keys.
- Offers home screen widgets for the calculator and the unit converter.
- Lets you choose light or dark mode and your own colors.
- Backs up settings, history and more to a JSON file and restores the parts you select.

The app has no account and no ads. It goes online by itself only for exchange rates; it fetches tax rates and your public IP address only when you ask for them.

## Quick start

1. Install the APK and open Calculator.
2. Type a calculation; the result appears below the input.
3. Open the menu at the top left to switch to another tool.
4. Choose under "Tools" in the settings which tools the menu shows and which one opens at start.

## Languages

English, German, Spanish, French, Italian, Dutch, Polish, Portuguese, Russian, Hungarian, Turkish and Chinese (Simplified), each translated completely, plus British spelling. Calculator follows the system language; "Language" under "App & data" changes it for this app only.

## Build

Requires JDK 21 and the Android SDK with platform 37.1. Set `ANDROID_HOME` or put the SDK path into `local.properties` as `sdk.dir`. The Gradle wrapper downloads the matching Gradle version; on Windows, use `gradlew.bat`.

```
./gradlew :androidApp:assembleRelease
```

The result is `androidApp/build/outputs/apk/release/androidApp-release-unsigned.apk`. It is unsigned; `./gradlew :androidApp:assembleDebug` builds an APK signed with your local debug key that can be installed directly.

Gradle checks all dependencies against `gradle/verification-metadata.xml`. The file lists the Windows build of `aapt2` only; on Linux and macOS, add `--dependency-verification lenient`.

## Security

Please report security issues privately as described in [SECURITY.md](SECURITY.md).

## License

GPL-3.0, see [LICENSE](LICENSE).

Calculator is based on [Unitto 76](https://github.com/sadellie/unitto/tree/76) by Elshan Agaev (GPL-3.0). Bolle modified it in 2027; the main changes are listed in [CHANGELOG.md](CHANGELOG.md).

## Support

If Calculator is useful to you, you can [say thanks](https://chris-boll.de/donate).

<table><tr></tr><tr><td width="10000"></td></tr></table>

<a name="deutsch"></a>

<p align="center"><img src="docs/images/banner-de.svg" alt="Rechner" /></p>

Rechner (englisch "Calculator") ist ein Taschenrechner für Android mit Verlauf und Widgets, der auch Einheiten und Währungen umrechnet und Prozente, Datumsangaben, Zeitzonen, Netzwerke, Geometrie und den Body-Mass-Index berechnet.

<p align="center">
<img src="docs/images/screenshot-de.png" width="270" alt="Rechner mit Tastenfeld und Ergebnis" />
<img src="docs/images/screenshot-converter-de.png" width="270" alt="Einheitenumrechner von Celsius in Fahrenheit" />
<img src="docs/images/screenshot-colors-de.png" width="270" alt="Einstellungen mit eigenen Farben" />
</p>

## Download

Die neueste APK gibt es unter [Releases](https://github.com/Bolle1987/rechner/releases/latest). Rechner läuft auf 64-Bit-Geräten ab Android 13. [APK prüfen](SECURITY.md#sicherheit).

## Funktionen

- Rechnet schon während der Eingabe, mit wissenschaftlichen Funktionen, Klammern und einem Verlauf der letzten 10.000 Rechnungen.
- Rechnet Einheiten, Zahlensysteme und Währungen um, auch Kryptowährungen.
- Berechnet Prozente, Rabatte, Mehrwertsteuer und Veränderungen.
- Addiert und subtrahiert Zeiträume, misst den Abstand zweier Daten, rechnet Unix-Zeit um und berechnet das Alter.
- Vergleicht Zeitzonen, auch für eine gewählte Uhrzeit.
- Berechnet IPv4- und IPv6-Netze und teilt sie in Subnetze auf.
- Berechnet Fläche, Umfang, Volumen und Oberfläche von zwölf Formen.
- Blendet Werkzeuge ein und aus und sortiert sie; eines davon öffnet beim Start.
- Ordnet AC, Klammern, Löschtaste, Dezimaltaste und 0 neu an.
- Bringt Widgets für Taschenrechner und Einheitenumrechner mit.
- Bietet helles und dunkles Design und eigene Farben.
- Sichert Einstellungen, Verlauf und mehr in eine JSON-Datei und stellt die gewählten Teile wieder her.

Die App hat kein Konto und keine Werbung. Von selbst geht sie nur für Wechselkurse ins Internet; Steuersätze und Ihre öffentliche IP-Adresse ruft sie nur auf Anforderung ab.

## Schnellstart

1. Die APK installieren und Rechner öffnen.
2. Eine Rechnung eintippen; das Ergebnis erscheint unter der Eingabe.
3. Über das Menü oben links zu einem anderen Werkzeug wechseln.
4. In den Einstellungen unter "Werkzeuge" festlegen, welche Werkzeuge das Menü zeigt und welches beim Start öffnet.

## Sprachen

Deutsch, Englisch, Spanisch, Französisch, Italienisch, Niederländisch, Polnisch, Portugiesisch, Russisch, Ungarisch, Türkisch und Chinesisch (vereinfacht), jeweils vollständig übersetzt, dazu die britische Schreibweise. Rechner folgt der Systemsprache; "Sprache" unter "App & Daten" ändert sie nur für diese App.

## Bauen

Voraussetzungen: JDK 21 und das Android SDK mit Plattform 37.1. `ANDROID_HOME` setzen oder den SDK-Pfad als `sdk.dir` in `local.properties` eintragen. Der Gradle-Wrapper lädt die passende Gradle-Version; unter Windows `gradlew.bat` verwenden.

```
./gradlew :androidApp:assembleRelease
```

Das Ergebnis ist `androidApp/build/outputs/apk/release/androidApp-release-unsigned.apk`. Es ist unsigniert; `./gradlew :androidApp:assembleDebug` baut eine mit dem lokalen Debug-Schlüssel signierte APK, die sich direkt installieren lässt.

Gradle prüft alle Abhängigkeiten anhand von `gradle/verification-metadata.xml`. Die Datei enthält nur die Windows-Fassung von `aapt2`; unter Linux und macOS `--dependency-verification lenient` anhängen.

## Sicherheit

Sicherheitslücken bitte vertraulich melden, wie in [SECURITY.md](SECURITY.md#sicherheit) beschrieben.

## Lizenz

GPL-3.0, siehe [LICENSE](LICENSE).

Rechner beruht auf [Unitto 76](https://github.com/sadellie/unitto/tree/76) von Elshan Agaev (GPL-3.0). Bolle hat den Code 2027 geändert; die wichtigsten Änderungen stehen in [CHANGELOG.md](CHANGELOG.md).

## Danke sagen

Wenn Ihnen Rechner hilft, können Sie [Danke sagen](https://chris-boll.de/danke).
