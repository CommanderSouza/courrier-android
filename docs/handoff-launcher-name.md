# Handoff: the name in the launcher

For Claude Code on Ricardo's machine. Branch `duet/launcher-name`, with `main` at `21c0456` (0.3.0) merged in. Written 2026-12-27 by a Duet session.

## What was asked

Courrier shows as "Mail" in the launcher. Carnet gets the same on its own `duet/launcher-name` ("Notes").

## What changed

- The launcher activity has its own label, `app_launcher_name`: Mail, and E-mail in pt-BR, as Contacts, Phone and Messages do it. It is set in
  `app-k9mail/src/main/AndroidManifest.xml`, which adds to the activity that `app-common` declares.
- `app_name` stays Courrier: Android's app settings, uninstalling, the name sent to mail servers and everything inside the app.
- One line in the README.

## Worth knowing

- Escale's search finds an app by the label under its icon, so typing "Courrier" no longer finds it; "Mail" does.
- Recent apps should still say Courrier: the launcher activity hands over to `MessageHomeActivity`, which clears the task and has no label of its
  own. That is read from the code, not seen on a phone. For Mail there too, give that activity the same label.
- pt-PT and the other languages show "Mail".

## Checked here

The release resources (`:app-k9mail:processReleaseResources`), read with `aapt2`: the launcher activity's label is "Mail", "E-mail" in pt-BR, and the
application's is "Courrier" in every language. It is still the only launcher activity. No APK was built, no tests were run, and nothing ran on a phone.

## To test on the phone

1. After the update the icon in Escale says Mail (E-mail in Portuguese), and one pinned or put in a folder before still opens.
2. A name given to it by hand in Escale stays as it was.
3. The mail widget and mail in Escale's search still open Courrier.

## Next step

Build the signed release, merge, and delete this file.
