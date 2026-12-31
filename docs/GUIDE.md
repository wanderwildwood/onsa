# 音叉 onsa — Tuner

A chromatic and instrument tuner for an E Ink phone. Black and white, no color anywhere,
and the screen stays awake while you play.

Built for the [Mudita Kompakt](https://mudita.com/products/kompakt/), whose 4.3" panel has
sixteen grays, a slow redraw, and is read at arm's length on a music stand.

## Screenshots

| | | | |
|---|---|---|---|
| ![The tuner, chromatic](../screenshots/1-chromatic.png) | ![Tuning a guitar](../screenshots/2-guitar.png) | ![Instruments and their tunings](../screenshots/3-instruments.png) | ![The metronome](../screenshots/4-metronome.png) |

## What it is

Michael Moessner's [Tuner](https://codeberg.org/thetwom/Tuner), re-clothed for E Ink. It is
a serious instrument: chromatic and per-instrument tuning, a pitch history plot, a cents
readout, stretch tuning, and a temperament editor that goes well past equal temperament —
just intonation, meantone, Werckmeister, Kirnberger, and any custom scale you care to
enter.

None of that is mine. What is mine is what it looks like and how it behaves on this screen.

**A metronome, too.** The icon beside the cog opens it: a tempo from 30 to 250 bpm, set by
steps of one or five, typed in, or tapped; one to twelve beats in a bar with the first one
accented; eighths, triplets or sixteenths between beats; five clicks to choose from; and saved
tempos you name yourself. It keeps playing with the screen off, with a notification to stop it,
and it never opens the microphone. A ring for each beat fills as the beat is heard, up to
120 bpm. Faster than that the rings keep still, because the panel would only smear.

## What changed for E Ink

**One Dark mode switch.** Light, dark, black-night and dynamic color are gone, and the
Appearance row with them. Black on white is the default; one Dark mode switch in Settings turns
the whole app white on black. It follows Home's switch when Home is installed, and the phone's
own dark setting where it has one.

**In tune is not green.** Upstream says in-tune and out-of-tune in green and red. On sixteen
grays those arrive as two near-identical mid-tones, so an app leaning on them says nothing
and says it confidently. Both are black here, and the reading is carried by where the
needle sits against the center line — which is how a mechanical tuner did it before anyone
had a color display.

**A quiet page to tune by.** The title is the instrument; a tap on it opens the list, with the
tuning's name small beneath. Then the note in very large type, which way to turn and how many
cents flat or sharp it is, and a line from −50 to +50 cents with a dot where the pitch sits and
two marks for in tune. It shows the middle of each half second's readings and redraws only when
that moves three cents or more, so a held note holds still instead of flickering. When the
string dies away the last reading stays, marked as last heard. A tap swaps it for upstream's
pitch graph, and a tap on the graph brings it back.

**The strings in a row.** Each is a circle at the foot of the page: black for the one being
heard, with a check under those last heard in tune. Tap one to listen for it alone, and again to
listen for all of them; hold one to hear its note. An instrument with more strings than fit gets
a list that scrolls. The chromatic tuner shows the note between its two neighbors; tap one to
listen for it alone, and the same note an octave down and up appears at the ends.

**A chime, if you want one.** Chime when in tune, in Settings, rings a soft bell in the
string's own note once it has settled in tune, so you can look at the string and not the phone.
It is off until you switch it on. Low strings ring an octave or two up, where a small speaker can
be heard, and the tuner does not listen while the bell sounds.

**The pitch and the temperament are in Settings.** So is the choice between sharps and flats.
When the pitch is not A4 = 440 Hz, or the temperament not the equal one, that is shown under
the strings, and a tap on it opens it. Scientific mode keeps upstream's bar for all three.

**The screen stays on by default.** Upstream makes this a setting and defaults it off; it is
still a setting, and it now starts on. A tuner sits on a music stand and is glanced at
between phrases, and you cannot put down a bow to wake a phone.

**No icons on settings rows.** On this panel a small glyph beside every row costs a column
of width and renders as a smudge. The label is the thing.

**MMD lists.** The scrolling lists use MMD's, which step rather than glide — a fling on
E Ink is a smear.

**Larger plot type.** Upstream's 14sp is sized for a phone in the hand. This is read from a
music stand.

**Names that fit.** The temperament list gave every row the same circled letter and then had
no width left for its title, so six rows read "Equal temperame…" and were told apart only by
the line beneath. The badge column is gone there and the titles have two lines. The
instrument list keeps its drawings, because a guitar and a violin are told apart by them.

## Building

```
./gradlew assembleRelease
```

A release is signed by a keystore in `signing/`, which is not in this repository. Without
it the release APK builds **unsigned** and will not install anywhere — there is no fallback
key by design.

## Credit

After [Tuner](https://codeberg.org/thetwom/Tuner) by Michael Moessner. The pitch detection,
the temperaments, the note naming and the instrument definitions (all but the banjo) are his,
unchanged — that is the substance of the app, and roughly ten thousand lines of it.

The metronome's five click sounds come from Michael Moessner's
[Metronome](https://codeberg.org/thetwom/Metronome) (GPL-3.0). The metronome itself is
written for this app.

The 5-string banjo and its eleven tunings come from **carefulcarpenter** on the Mudita
forum ([heavencanthandle](https://github.com/heavencanthandle) on GitHub), who added them in
[a fork of this app](https://github.com/heavencanthandle/onsa). They sit in the instrument list
beside the guitar and the basses, one row a tuning, short fifth string first.

The interface was already Jetpack Compose, so this is a re-clothing rather than a rebuild:
the theme is [MMD](https://github.com/mudita/MMD), Mudita's E Ink component library.

## Getting it, and keeping it

Download <https://github.com/wanderwildwood/onsa/releases/latest/download/onsa.apk>
and sideload it. That address always points at the newest release, and every release
publishes a `.sha256` beside the APK if you would rather check than trust.

For updates without doing this by hand, add this repository to
[Obtainium](https://github.com/ImranR98/Obtainium):

    https://github.com/wanderwildwood/onsa

Questions, ideas, or just saying hello: the wander the dev Discord, <https://discord.gg/UMW8yJg7dQ>

## License

**GNU General Public License v3.0 or later.** See [LICENSE](../LICENSE).

Note that this is *or later*, not the GPL-3.0-only these apps otherwise use. The work it
derives from was published under "version 3 of the License, or (at your option) any later
version", and that option was granted to everyone downstream. It is not mine to take away.

Copyright © wander wildwood, and © 2024 Michael Moessner for the parts that are his.
