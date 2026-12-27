# Courrier

Courrier is a mail app for Android. It is a fork of [K-9 Mail](https://github.com/thunderbird/thunderbird-android),
made to look and work as one with [Escale](https://github.com/CommanderSouza/escale), a launcher.

<p>
  <img src="app-k9mail/src/test/screenshots/drawer_light_r24.png" width="24%" alt="Folders">
  <img src="app-k9mail/src/test/screenshots/list_light_r24.png" width="24%" alt="Message list">
  <img src="app-k9mail/src/test/screenshots/settings_light_r24.png" width="24%" alt="Settings">
  <img src="app-k9mail/src/test/screenshots/list_dark_r0.png" width="24%" alt="Message list, dark">
</p>

## Install

With [Obtainium](https://github.com/ImranR98/Obtainium): add
`https://github.com/CommanderSouza/courrier-android` as an app. It takes the APK from the
[releases](https://github.com/CommanderSouza/courrier-android/releases) and keeps it up to date.
Android 12 or newer.

## Features

- **K-9 Mail's mail**: IMAP, POP3 and SMTP, many accounts, a unified inbox, folders, search, push and
  notifications per account.
- **OpenPGP through Escale**: Courrier signs, encrypts and decrypts with the keys kept in Escale, and hands
  Autocrypt keys to it. Turn it on in Escale (Settings > Integrations > OpenPGP), then pick it per account.
- **Colours and corners** from Escale when it is the launcher, else the phone's dynamic colours. They change at
  once; notifications take the same colour.
- **Called Mail** under its icon (E-mail in Portuguese), so the launcher shows what it is.
- **In Escale**: mail in the search, and a widget with the newest mail and the unread count. A tap opens the
  mail in Courrier.
- **Settings from K-9 Mail**: export them in K-9 Mail (Settings > Export settings) and import the file in
  Courrier. OpenPGP is not in the file: turn it on again per account.

What differs from K-9 Mail: the look above, Material Symbols icons, a new icon and name, Escale in place of
OpenKeychain, and no donation pages, telemetry or Thunderbird app. The rest follows its releases.

### Push

Push keeps an IMAP connection open, so new mail shows up at once. Android asks to show a lasting notification
for it; hide that notification in Android's settings if you like. Push needs a server that supports IMAP IDLE.

### Gmail and other big providers

Signing in to Gmail, Outlook, Yahoo, AOL and Fastmail with their own sign-in page needs a client id registered
for the app; the ones Courrier has belong to K-9 Mail and may be refused. Use an app password instead, with the
normal password sign-in.

## Build

```sh
git clone https://github.com/CommanderSouza/courrier-android.git
cd courrier-android
mise exec -- gradle --max-workers=2 :app-k9mail:assembleDebug
```

[mise](https://mise.jdx.dev) brings Java and Gradle (`mise.toml`); the Android SDK is found through
`ANDROID_HOME` or `local.properties`. `fish tools/release.fish` publishes the version in `gradle.properties`,
signed with the key in `~/.secrets/`.

## License

GPL-3.0-or-later as a whole (see [COPYING](COPYING)). The files that come from K-9 Mail keep their Apache-2.0
license (see [LICENSE](LICENSE) and [NOTICE](NOTICE)); the files Courrier adds are GPL-3.0-or-later.

## Credits

- [K-9 Mail and Thunderbird for Android](https://github.com/thunderbird/thunderbird-android) (Apache-2.0) by
  the K-9 Dog Walkers, the Thunderbird team and everyone who helps: nearly all of this app.
- [OpenKeychain's OpenPGP API](https://github.com/open-keychain/openpgp-api) (Apache-2.0): the interface Escale
  answers.
- [Material Symbols](https://github.com/google/material-design-icons) (Apache-2.0): the icons.
- The libraries it uses are listed in the app, under About.
