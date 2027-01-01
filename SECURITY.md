# Security

[Deutsche Version ↓](#sicherheit)

To report a security issue privately, open the **Security** tab of this repository and choose **Report a vulnerability**. Do not use public issues for security problems.

Only the latest release receives fixes.

## Verifying releases

You need GnuPG to verify the OpenPGP signature. Use "Download raw file" on the [key page](signing-key.asc). Save the APK, its `.sig` file and `signing-key.asc` in the same folder. Run the commands in that folder. Replace `VERSION` with the version number in the APK file name.

Check the OpenPGP key before you import it. The expected fingerprint is `32FF C32C 8C06 FD08 4DF2  79EE 5298 917E FAF8 3A05`.

```
gpg --show-keys --fingerprint signing-key.asc
```

Compare the full fingerprint with the one above and the one on the [signature page](https://boll.digital/signatures/). If all three match, import the key and verify the APK signature. Otherwise, stop.

```
gpg --import signing-key.asc
gpg --verify rechner-VERSION.apk.sig rechner-VERSION.apk
```

Install the APK only if GnuPG confirms a valid signature from this key. GnuPG may still warn that the key owner's identity is unverified.

Android also checks the signing certificates when updating an app. To compare the certificate fingerprints, use `apksigner` from the Android SDK Build Tools 37 or later.

```
apksigner verify --print-certs rechner-VERSION.apk
```

The certificates are issued to `CN=digital.boll.rechner`.

| Certificate | SHA-256 |
| --- | --- |
| RSA | `a49be36ebef9d146704e280030131f6eb9411716dc9556b78490e28a4e948f0d` |
| ECDSA P-521 | `11ba51db01310f714b9af8d39ba489a5c16ae46a18ac9f1c438301170192301b` |
| ML-DSA-87 | `e858626f50083fab060095102593bceea9c94b51a4586c07160cea62f680f07d` |

<table><tr></tr><tr><td width="10000"></td></tr></table>

# Sicherheit

Bitte melden Sie Sicherheitslücken vertraulich über **Security** → **Report a vulnerability**. Verwenden Sie dafür keine öffentlichen Issues. Nur die aktuelle Version erhält Korrekturen.

Für die Prüfung der OpenPGP-Signatur benötigen Sie GnuPG. Laden Sie den [Schlüssel](signing-key.asc) über "Download raw file" herunter. Speichern Sie die APK, die zugehörige `.sig`-Datei und `signing-key.asc` im selben Ordner. Führen Sie dort die [oben aufgeführten Befehle](#verifying-releases) aus. Ersetzen Sie `VERSION` durch die Versionsnummer aus dem Dateinamen.

Vergleichen Sie den vollständigen Fingerabdruck vor dem Import mit der Angabe oben und der [Signaturseite](https://boll.digital/signatures/). Importieren Sie den Schlüssel nur, wenn alle drei Werte übereinstimmen.

Installieren Sie die APK nur, wenn `gpg` eine gültige Signatur dieses Schlüssels bestätigt. Auch bei gültiger Signatur kann GnuPG melden, dass die Identität des Schlüsselinhabers unbestätigt ist. Brechen Sie bei fehlgeschlagener Signaturprüfung ab.

Mit `apksigner` aus den Android SDK Build Tools ab Version 37 können Sie die SHA-256-Werte der Signaturzertifikate mit der Tabelle oben vergleichen.
