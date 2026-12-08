# Security policy

CardKeep stores card details and mailbox app passwords, so security reports are taken seriously.

## Reporting a vulnerability

Please **don't open a public issue**. Report it privately through GitHub: go to the repository's **Security** tab and choose **Report a vulnerability**.

Include what you found, how to reproduce it, and what an attacker could do with it. Use made-up data only: never send real card numbers, statements or passwords.

You'll get a reply within a week. Once a fix is released, you'll be credited in the release notes unless you'd rather not be.

## Supported versions

Only the [latest release](https://github.com/santdas36/CardKeep/releases/latest) gets security fixes.

## Scope

In scope, for example:

- Reading card secrets or mail passwords without the user's fingerprint or PIN
- Data leaving the phone other than mail sync with the user's own mailbox
- Weaknesses in backup encryption or restore
- Autofill filling card details into the wrong app
- Getting past the app lock or the screenshot block

Out of scope: attacks that need a rooted or already compromised phone, or the user's unlocked phone and PIN.
