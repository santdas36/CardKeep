# Contributing to CardKeep

Thanks for helping. Bug reports, fixes, new statement parsers and card designs are all welcome.

By taking part you agree to the [Code of Conduct](CODE_OF_CONDUCT.md). Found a security problem? Don't open an issue: see [SECURITY.md](SECURITY.md).

## Ground rules

CardKeep holds card details and reads bank statements, so a few rules are strict:

- **No real data, ever.** Never commit or attach real card numbers, statements, PDFs, emails, SMS, screenshots of real cards, or passwords. Tests use made-up data (use `example.invalid` addresses and test card numbers).
- **No new network access.** The only network access is reading statement emails from the user's own mailbox, and only if they set it up. No analytics, tracking, crash reporting or ads, and no libraries that bring them in.
- **Keep secrets encrypted.** Card secrets and mail passwords go through the Keystore-backed vault (`security/`) and `MailCrypt`. Don't log them, don't put them in plain preferences, and don't widen who can read them.

## Setting up

You need JDK 17, the Android SDK (platform 36) and Gradle 8.14.3. There's no Gradle wrapper in the repo yet.

```sh
gradle :app:assembleDebug        # debug build (app.cardkeep.debug, installs next to the release app)
gradle :app:testDebugUnitTest    # unit tests
```

The debug build doesn't need a signing key.

## Making a change

1. For anything bigger than a small fix, open an issue first so we can agree on the approach.
2. Fork the repo and branch from `main`.
3. Keep the PR to one change. Add or update tests for what you changed.
4. Run the unit tests before pushing. CI runs them, plus a debug build, on every pull request, and a PR needs CI to pass before it's merged.
5. Fill in the pull request template, including how you tested it.

Don't change `versionName`, signing or the release workflow in a PR: releases are cut by the maintainer.

### Code

- Kotlin, Jetpack Compose (Material 3). Follow the style of the code around your change.
- Comments say why, not what.
- User-facing text is short, plain English.
- Database changes need a migration in `data/AppDatabase.kt` and the generated schema from `app/schemas/`.
- Backup format changes must still restore older backups.

### Statement parsers

New statement parsers go in `ingest/`, with a test in `ParserTest` built from made-up statement text in the bank's layout. Never paste text from a real statement, even with numbers changed.

### Card art

Card designs live in [`ui/CardArt.kt`](app/src/main/java/app/cardkeep/ui/CardArt.kt), one entry per card:

```kotlin
CardArt(
    "hdfc_millennia",                 // id: bank_card
    HDFC,                             // bank, as named in domain/Issuers.kt
    "Millennia",                      // display name
    listOf(0xFF1A3A8C, 0xFF2D66D4),   // background gradient
    Motif.SHEEN,                      // pattern
    listOf(0xFF9CC0FF),               // pattern colours
    listOf("millennia"),              // nickname words that pick this design
    // optional: light = true for light cards, x/y to move the pattern, horizontal = true
),
```

See the `Motif` enum for the available patterns. Match the card's colours and pattern, but leave out logos, names and network marks. In the PR, say which card it's based on; please don't attach card images.

## License

CardKeep is licensed under [GPL-3.0](LICENSE). By opening a pull request you agree that your contribution is licensed under the same terms.
