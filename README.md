<img src="docs/icon.png" alt="CardKeep icon" width="80">

# CardKeep

[![Release](https://img.shields.io/github/v/release/santdas36/CardKeep)](https://github.com/santdas36/CardKeep/releases)
[![CI](https://github.com/santdas36/CardKeep/actions/workflows/ci.yml/badge.svg)](https://github.com/santdas36/CardKeep/actions/workflows/ci.yml)
[![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84)](#)
[![License](https://img.shields.io/badge/license-GPL--3.0-lightgrey)](LICENSE)

A card wallet for Android that keeps everything on your phone. Store your credit, debit and prepaid cards, get reminded before bills are due, and import statements from your email. No account, no cloud, no analytics.

Built for Indian banks and cards first.

<table>
  <tr>
    <td><img src="docs/screenshots/1-home.webp" alt="Home: total to pay, due dates and credit used" width="250"></td>
    <td><img src="docs/screenshots/2-spends.webp" alt="A card's spends this cycle" width="250"></td>
    <td><img src="docs/screenshots/3-activity.webp" alt="Activity: every card's spends by category" width="250"></td>
  </tr>
</table>

<details>
<summary>More screenshots</summary>

<table>
  <tr>
    <td><img src="docs/screenshots/4-due-dates.webp" alt="Cards due on a tapped date" width="250"></td>
    <td><img src="docs/screenshots/5-credit-used.webp" alt="Credit used, card by card" width="250"></td>
    <td><img src="docs/screenshots/6-milestones.webp" alt="Milestones: fee waiver and bonus targets" width="250"></td>
  </tr>
  <tr>
    <td><img src="docs/screenshots/7-subscriptions.webp" alt="Subscriptions found on a card" width="250"></td>
    <td><img src="docs/screenshots/8-all-paid.webp" alt="All paid: spends building up for the next bills" width="250"></td>
    <td><img src="docs/screenshots/9-search.webp" alt="Search by the tab bar" width="250"></td>
  </tr>
</table>

</details>

▶ [Watch the demo](docs/demo.mp4)

## Install

[![Download APK](https://img.shields.io/badge/Download-APK-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/santdas36/CardKeep/releases/latest)

Download `Cards_<version>.apk` from the latest release and open it on your phone (Android 8.0 or newer). Older versions are on the [Releases](https://github.com/santdas36/CardKeep/releases) page.

## What it does

- Add a card by scanning it, tapping it on the back of the phone (NFC), or typing the number. Bank, network and type are filled in offline.
- Card number, expiry, CVV and name are encrypted. Viewing, copying or autofilling them needs your fingerprint or PIN.
- Autofill card details at checkout in other apps.
- Due date reminders for credit cards, as many days ahead as you like.
- Import statements from Gmail (optional, uses an app password). PDFs are unlocked and read on the phone.
- Spending from imported statements, by category.
- Encrypted backup to a file you keep.
- App lock, no screenshots, and Android cloud backup turned off.

The only network access is reading statement emails from your own mailbox, and only if you set it up.

## Building

You need JDK 17, the Android SDK (platform 36) and Gradle 8.14.3. There's no Gradle wrapper in the repo yet.

```sh
gradle :app:assembleDebug        # debug build (app.cardkeep.debug, installs next to release)
gradle :app:assembleRelease      # release build
gradle :app:testDebugUnitTest    # tests
```

Release builds are signed if a `keystore.properties` file (git-ignored) exists at the repo root:

```properties
storeFile=release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Versions: `versionCode` is the git commit count, `versionName` is set by hand in `app/build.gradle.kts`.

To release, bump `versionName` and push to main: the "Build and release APK" action builds the signed APK and publishes it. You can also run it by hand from the Actions tab. It needs the signing secrets listed at the top of [`release.yml`](.github/workflows/release.yml).

### Code layout

```
app/src/main/java/app/cardkeep/
  autofill/    autofill service
  capture/     NFC reader, camera text parsing
  data/        Room database, migrations, backup
  domain/      billing cycles, banks, BIN lookup
  ingest/      Gmail sync, PDF unlock, statement parsers
  reminders/   alarms and notifications
  security/    Keystore keys, vault, biometric prompt
  ui/          Compose screens, card art
```

Kotlin, Jetpack Compose (Material 3), Room + SQLCipher, WorkManager, CameraX + ML Kit, PDFBox-Android, JavaMail.

## Contributing

Issues and PRs are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) first: it covers setup, the rules on real data and network access, statement parsers and card art. CI runs the unit tests and a debug build on every pull request.

Please report security problems privately, as described in [SECURITY.md](SECURITY.md). Everyone taking part follows the [Code of Conduct](CODE_OF_CONDUCT.md).

## Credits

- BIN data from [binlist-data](https://github.com/iannuttall/binlist-data) (Ian Nuttall) and [bin-list-data](https://github.com/venelinkochev/bin-list-data) (Venelin Kochev), CC BY 4.0. See [`third_party/`](third_party/).
- Inter typeface, SIL Open Font License.
- Bank and card names belong to their owners. CardKeep isn't affiliated with any bank or card network.

## License

[GPL-3.0](LICENSE)
