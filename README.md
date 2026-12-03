# Focus Tracker (Android)

Focus on one thing at a time: a target-style focus timer, next-step checklist, Later / In progress / On hold / Done board, weekly review, monthly heatmap and a daily reminder notification.

## Get the app

Every push to `main` builds a new APK with GitHub Actions and publishes it on the **Releases** page as `FocusTracker-N.apk`.

1. Open **Releases** on your phone and download the newest `FocusTracker-N.apk`.
2. Open it and allow "Install unknown apps" for your browser if Android asks.
3. Open Focus Tracker → Settings → **Turn on phone notifications**.

New builds install as updates and keep your data (they share a fixed test signing key).

## How it works

- `app/src/main/assets/index.html` is the whole app UI. It saves data on the phone.
- `Bridge.java` lets the page set the daily reminder; `Reminder.java` shows a notification a few minutes before your focus slot, even when the app is closed, and re-arms it after a restart.

## Play Store

The test key in `app/debug.keystore` is only for sideloading. A Play Store release needs a private release key, a Play Console account and store assets.
