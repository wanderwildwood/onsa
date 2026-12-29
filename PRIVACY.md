# Privacy

Last updated 29 December 2026.

Tuner listens to your instrument and has no way to tell anyone what it heard.

## Permissions

`app/src/main/AndroidManifest.xml` declares one that touches anything of yours:

```
android.permission.RECORD_AUDIO
```

and four that only let the metronome keep playing with the screen off and say so:

```
android.permission.FOREGROUND_SERVICE
android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK
android.permission.WAKE_LOCK
android.permission.POST_NOTIFICATIONS
```

While the metronome plays, a notification says so and has a Stop button; the phone is kept
awake only for as long as it plays. On Android 13 and later that notification needs
notifications allowed, which the app asks for once, the first time the metronome is started; the
metronome plays whatever the answer. The clicks stop when a call comes in or another app starts
playing sound.

A tuner has to hear the note. The audio is analyzed for pitch as it arrives and is not
written anywhere by default. The one exception is the optional recording in Settings: when
you switch it on, the last few seconds are held in memory while the tuner is open, and a file
is written only when you press the record button and choose where to save it.

There is **no `INTERNET` permission**. Without it Android will not let the app open a
network connection, so nothing it hears could leave the phone even by accident.

The microphone is open only while the tuner, the instrument editor or the reference-pitch
"Detect" button is in front, and stops when you leave. The metronome never opens it.

## What is stored

Your settings, your instruments, your temperaments and your saved tempos — reference frequency, temperament,
tolerance, notation, and any custom scales you enter. All local, all yours, and all
exportable and deletable from within the app.

Exports, saved recordings and Load from file go through the phone's own file picker, or through
Cabinet when it is installed, and only when you ask. When Home is installed, the app asks it
only whether its dark mode switch is on, and sends it nothing. The app can also see which browsers the phone has, so a link in About opens in a real one. It sends them nothing.

## No analytics

No crash reporting, no telemetry, no advertising identifier, no third-party analytics SDK.

## Checking for yourself

```
aapt2 dump badging app-release.apk | grep uses-permission
```

That prints every permission the built app actually carries. `RECORD_AUDIO` should be the
only one that touches anything of yours, beside the four the metronome needs to keep playing
and to show its Stop notification, and there should be no `INTERNET` in the list.

## Terms

This app is free software under the GNU General Public License v3 or later. It comes with no
warranty: use it at your own risk. The same text is under About in the app, with a list of
the libraries it uses and their licenses.

<!-- shared-about privacy section -->
## Who we are

Tuner is made by wander wildwood, an independent developer: one person, not a company. wander wildwood is the data controller for anything the app itself handles, and that is very little. Tuner keeps what you put in it on your phone and sends nothing to the developer, so the developer holds no data about you.

## How to contact us

Write to email@wanderthe.dev about your data, this policy or anything else. The same address is in the app, under About.

## Your rights

If you are in the EU, the EEA or the UK, the GDPR gives you the right to:

- see the personal data held about you (access)
- have it corrected (rectification) or deleted (erasure)
- limit how it is used (restriction)
- object to its use (objection)
- get a copy to take elsewhere (portability)
- withdraw your consent at any time, where something rests on it
- complain to a data protection supervisory authority, for example the one where you live

Similar laws elsewhere, such as the CCPA in California, give you the right to know, delete and correct, and to opt out of the sale or sharing of your data. Nothing from Tuner is sold or shared.

Since Tuner keeps what it stores only on your phone, you can exercise most of these rights yourself: delete or share your instruments and temperaments in the app, put every setting back with Reset all settings, clear the app's data in Android's settings, or uninstall the app, which deletes all of it. For anything you cannot do yourself, write to the address above.
<!-- /shared-about privacy section -->

<!-- shared-about legal section -->
## Legal basis (EU / EEA and UK)

The app gives the developer no personal data, so the developer needs no legal basis for it under the GDPR. What the app does on this phone, it does for you and for your own use.

## How long data is kept

What the app keeps on this phone stays until you delete it, clear the app's data in Android's settings or uninstall the app. Anything saved, shared or synced outside the app stays there until it is removed there.
<!-- /shared-about legal section -->
