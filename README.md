# Ochre

**Adjust a photo on your phone and save it — without uploading it anywhere.**

![Ochre](screenshot.png)

Ochre is a small Android photo editor: open a picture, turn it, flip it, crop it to a standard shape, push brightness/contrast/saturation, pick a look, save as JPEG. It has no `INTERNET` permission, no account, no analytics and no ads.

## Who it is for

- You need to straighten, brighten or crop a photo before sending it, and you are not at a computer.
- You would rather not upload a photo of a document, a room, a person or a product to a website to do three seconds of editing.
- You want one screen with the controls on it, not a subscription.

## Install

1. Download `ochre-1.0.0.apk` from the [Releases page](../../releases).
2. Open the file on the phone and allow installing from that source when Android asks.
3. Install, open, tap **Open** and pick a photo.

Requires Android 7.0 (API 24) or newer. The APK is signed, so later versions from this repository install over it.

## What it does

- **Open:** the system file picker (`ACTION_OPEN_DOCUMENT`), JPEG or PNG. Large photos are downsampled on decode so the phone does not run out of memory (2400 px on the long edge).
- **Rotate** (90° steps) and **flip** horizontally.
- **Crop** to a centre crop: original, square, 4:5, 16:9, 9:16.
- **Brightness / contrast / saturation**, each −100 to +100, applied in that order with a luma-preserving saturation mix.
- **Filters:** none, mono, warm, cool, fade.
- **Save** through the system save dialog (`ACTION_CREATE_DOCUMENT`) as a JPEG at quality 92.

The preview is a downscaled copy so dragging a slider stays responsive; the saved file is processed from the full-size image with the same code.

## Privacy

- No `INTERNET` permission in the manifest, so the app cannot upload anything.
- No analytics, no crash reporting, no third-party libraries. Only the Android framework.
- `android:allowBackup="false"`.
- The photo is read into memory, edited there, and written only to the file you choose in the save dialog.

## Not in 1.0.0 (honestly)

- No free-form crop (drag the corners yourself) — only the centre presets above.
- No curves, no text, no stickers, no healing brush.
- No undo history beyond toggling rotate and flip again.
- Saving is JPEG only; the original file is never modified.

## Build it yourself

Requirements: JDK 17, Android SDK with `build-tools;34.0.0` and `platforms;android-34`.

```bash
./build.sh                                   # unsigned: build/aligned.apk
KS=/path/to/key.jks ALIAS=alias KS_PASS_FILE=/path/to/password ./build.sh   # signed
```

No Gradle, no AndroidX, no dependency downloads: `aapt2` → `javac` → `d8` → `zipalign` → `apksigner`.

### Tests

The whole edit pipeline is plain Java (`src/app/ochre/ImageOps.java`), so it is tested on a desktop JVM — 25 checks covering rotation, flipping, the neutral case, clamping, saturation to grey, each filter, centre crops and the combined pipeline:

```bash
javac -d out src/app/ochre/ImageOps.java tests/ImageOpsTest.java
java -cp out ImageOpsTest
```

The screen is tested with Robolectric, which starts the real `MainActivity`, loads a synthetic photo and renders the view tree with Android's graphics stack:

```bash
cd uitest && gradle test
```

## What was and was not tested

- **Tested:** 25 JVM checks on the image pipeline; Robolectric starts the activity, loads an image and renders the screen (the screenshot above is that render, not a mockup).
- **Checked statically:** manifest (`app.ochre`, versionCode 1, minSdk 24, targetSdk 34, no permissions), launcher activity, signature (v2 + v3 via `apksigner verify`).
- **Not tested:** installation and editing on a physical device — the build machine has no emulator. If something misbehaves on your phone, open an issue.

## License

MIT — see [LICENSE](LICENSE).
