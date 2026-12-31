<img src="screenshots/icon-512.png" width="96" alt="">

# Tuner

A chromatic and instrument tuner with a metronome, in black and white, with a screen that stays awake while you play. For the [Mudita Kompakt](https://mudita.com/products/kompakt/) and other E Ink devices with Android 6 or later.

| | | | |
|---|---|---|---|
| ![The tuner, chromatic](screenshots/1-chromatic.png) | ![Tuning a guitar](screenshots/2-guitar.png) | ![Instruments and their tunings](screenshots/3-instruments.png) | ![The metronome](screenshots/4-metronome.png) |

## Features

- **Tuning:** chromatic or by instrument, with cents flat or sharp and which way to turn.
- **Large readout:** a note you can read from a music stand, held still while the pitch holds.
- **Strings at a glance:** all of them in a row, with a check under each one that is done.
- **Chime:** a soft bell when a string comes in tune, off until you switch it on.
- **Pitch history:** tap the readout for a graph of the pitch over time.
- **Temperaments:** just intonation, meantone, Werckmeister, Kirnberger, stretch tuning or your own scale.
- **Instruments:** guitar, bass, violin, five-string banjo and more.
- **Metronome:** tap or type a tempo, accent the first beat, and keep it playing with the screen off.
- **Dark mode:** one switch turns the whole app white on black.

Everything it does, in detail: [the guide](docs/GUIDE.md).

## Install

Download [onsa.apk](https://github.com/wanderwildwood/onsa/releases/latest/download/onsa.apk) and open it on the phone. For updates, use [InkWell](https://github.com/kongeskog/inkwell) or [Obtainium](https://github.com/ImranR98/Obtainium).

## Privacy

No internet permission, so nothing it hears can leave the phone. No account, no ads and no tracking. Audio is saved only if you switch on recording and press record. The full list is in the [privacy policy](PRIVACY.md).

## Building

```
./gradlew assembleRelease
```

Without a signing key of your own in `signing/`, the APK comes out unsigned.

## Credits and license

A fork of [Tuner](https://codeberg.org/thetwom/Tuner) by Michael Moessner, whose pitch detection, temperaments, note naming and instrument definitions (all but the banjo) these are. Metronome click sounds from his [Metronome](https://codeberg.org/thetwom/Metronome) (GPL-3.0). Five-string banjo tunings by carefulcarpenter on the Mudita forum ([heavencanthandle](https://github.com/heavencanthandle) on GitHub), from [a fork of this app](https://github.com/heavencanthandle/onsa). Interface with Mudita's [MMD](https://github.com/mudita/MMD).

[GPL-3.0-or-later](LICENSE). Questions and ideas: [Discord](https://discord.gg/UMW8yJg7dQ).
