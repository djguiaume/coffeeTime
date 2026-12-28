# CoffeeTime for Android (test app)

The same page as the website, inside an app, with two things a web page can't have: a home screen widget and coffee reminders. It is not on the Play Store.

- **One page.** The build copies `../index.html` into the app and takes the version from it. Change the page in `../src/index.html` as before.
- **One copy of the coffees.** The app keeps them (`Store.kt`) in the same JSON as the website, and the page, the widget and the reminder all use that copy. They are separate from the coffees in a browser. The app has no internet permission.
- **The same words.** The widget and the reminder work while the page is closed, so `Day.kt` repeats the page's rules in Kotlin. `PageParityTest` runs the real page on 1,500 made-up days and fails when the two differ.
- **Widget** (`CoffeeWidget.kt`): the sentence and the cup with its mood. Tap the cup to log a coffee, "oops, undo" for ten minutes, tap elsewhere to open the app.
- **Reminder** (`Outside.kt`): one notification when the next planned coffee is due, with "I drank it". Switch it off in the settings.

## Build

`./gradlew assembleDebug` with the Android SDK and Node installed, or take `CoffeeTime-test` from the "Android test app" run on GitHub. `tools/emulator-test.sh` plays a coffee break on a rooted emulator.

After changing a cup or the font: `node tools/pictures.mjs && python3 tools/pictures.py`, `python3 tools/fonts.py`.

## Before a store release

- `app/test-only.keystore` is a public test key. A release needs its own key, kept out of this repository.
- Google Play allows `USE_EXACT_ALARM` only for alarm and calendar apps. Ask for `SCHEDULE_EXACT_ALARM` instead, or accept late reminders.
