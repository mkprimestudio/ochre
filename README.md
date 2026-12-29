<div align="center">

<img src="banner.png" alt="Ochre: an offline photo editor for Android" width="1200">

<h1>Edit a photo on your phone. The app cannot upload it.</h1>

<p>
  <a href="https://github.com/mkprimestudio/ochre"><img src="https://img.shields.io/badge/source-GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="Source on GitHub"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-22C55E?style=for-the-badge" alt="License: MIT"></a>
  <a href="app/src/main/AndroidManifest.xml"><img src="https://img.shields.io/badge/no%20internet%20permission-B45309?style=for-the-badge" alt="No internet permission"></a>
  <a href="https://github.com/mkprimestudio/ochre/releases/latest"><img src="https://img.shields.io/badge/APK-v1%2E1%2E0%20%C2%B7%206.2%20MB-0F172A?style=for-the-badge&logo=android&logoColor=3DDC84" alt="Android APK, v1.1.0, 6.2 MB"></a>
</p>

</div>

Ochre is an offline photo editor for Android: crop to a frame, rotate and flip, brightness, contrast and saturation, five looks, saved as a JPEG at full resolution.
The manifest has no `INTERNET` permission, so the app has no way to send a photo anywhere — not a promise of restraint, an absence of capability. No analytics, no account.

Why this over the editor already in the gallery app: that one usually wants an account, photo-library and network access, or all three. Ochre asks for nothing, is one screen, and the whole thing — UI and pixel pipeline — is MIT and readable in an afternoon.

| Start | Editing |
| --- | --- |
| ![The opening screen: one button to choose a photo](docs/screenshot-2.png) | ![The editor: photo preview, sliders and the look and frame buttons](docs/screenshot-1.png) |

## Who it's for

- Someone who wants to brighten a photo, square it off and save it, without a free app that wants an account and four permissions first.
- Anyone editing a picture they would rather not hand to a stranger's server: a document, a face, a screenshot with something private in it.
- A phone with no data connection, or a locked-down work phone where nothing else can be installed.

## What it does

- Opens the photo you pick and edits a fast preview while you move the sliders.
- Rotate and flip, and crop to one of five frames: Original, Square, 4:5, 16:9, 9:16. The preview redraws as you change them.
- Brightness, contrast and saturation from -100 to +100, with the value on screen.
- Five looks: None, Mono, Warm, Cool, Fade.
- Save: the same pipeline runs on the full-resolution photo and writes a JPEG at quality 92.

The saved file is re-encoded from pixels, so the camera's EXIF block — GPS coordinates, device model, timestamps — does not survive the edit. What you see is what is in the file.

## What it doesn't do

- One photo at a time: no batch, no library, no cloud backup, no sync.
- No layers, text, stickers or brushes. It adjusts and crops; it does not compose.
- Cropping is by aspect frame, not freehand: you pick a ratio, you do not drag a crop box.
- No undo history: a slider changes the preview directly, and what you save is what is on screen.
- It opens what Android itself can decode. A camera RAW file may not open, and a very large photo can hit memory limits on an old phone.
- The interface is English only. The Arabic section at the bottom of this page is documentation, not a UI language.

## Install

1. Download `ochre-1.1.0.apk` (6.2 MB) from [Releases](https://github.com/mkprimestudio/ochre/releases/latest).
2. Open it on the phone (Android 7.0 / API 24 or newer) and allow installing from this source when Android asks.
3. Pick a photo, edit, save.

SHA-256 of `ochre-1.1.0.apk`: `ba20a1499a218f218705328b42dbcf204758a78fa16cea3cb67efcb1b856c371`. The APK is signed with the MK Prime Studio release key, the same key for every release, so a newer version installs over the old one.

## Build from source

```bash
git clone https://github.com/mkprimestudio/ochre.git
cd ochre
gradle assembleDebug   # Gradle 8.7 + JDK 17, installed locally
```

The Gradle wrapper is not committed yet, so use `gradle`, not `./gradlew`.

Kotlin + Jetpack Compose (Material 3). The pixel pipeline is plain Java in `app/src/main/java/app/ochre/ImageOps.java`. `gradle test` runs nine JVM tests on it — rotation swapping dimensions, rotate and flip geometry, a zero adjustment changing nothing, brightness lifting channels, the mono look equalising channels, the centre crop keeping the target aspect, every crop ratio matching its name, and the full pipeline applying everything in order. A Robolectric test renders the screen and writes the two PNGs above, so the screenshots come from the build rather than a manual capture.

## Privacy

No `INTERNET` permission, so the app cannot send a photo anywhere even if it wanted to. No analytics, no ads, no account. The manifest is the proof and it is three lines long: [`app/src/main/AndroidManifest.xml`](app/src/main/AndroidManifest.xml).

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## License

MIT, see [`LICENSE`](LICENSE).

---

<div dir="rtl">

## العربية

محرر صور على الموبايل: قص على إطار وتدوير وقلب، وسطوع وتباين وتشبّع، وخمس لوكات، والحفظ JPEG بالدقة الكاملة. التطبيق مالوش صلاحية `INTERNET` خالص، يعني مفيش طريقة يبعت بيها الصورة لأي مكان.

**المميزات**

- بيفتح الصورة اللي تختارها، وبيعدّل معاينة سريعة وانت بتحرّك السلايدر.
- تدوير وقلب، وقص على واحد من خمس إطارات: الأصل، مربع، 4:5، 16:9، 9:16.
- سطوع وتباين وتشبّع من -100 لـ+100، والقيمة مكتوبة جانب كل سلايدر.
- خمس لوكات: بدون، أبيض وأسود، دافي، بارد، باهت.
- حفظ: نفس الخطوات بتتنفّذ على الصورة بالدقة الكاملة وتتحفظ JPEG بجودة 92. الملف بيتعيد ترميزه من البكسلات، فبيانات EXIF (مكان التصوير، الموبايل، التاريخ) مش بتتحفظ.

**اللي مش موجود:** صورة واحدة في المرة (مفيش دفعات ولا مكتبة ولا نسخ احتياطي)، ومفيش طبقات أو نصوص أو فرش، والقص بنسبة إطار مش حر، ومفيش تراجع. واجهة التطبيق إنجليزي بس.

**التثبيت:** نزّل `ochre-1.1.0.apk` (6.2 ميجا) من [آخر إصدار](https://github.com/mkprimestudio/ochre/releases/latest)، وافتحه على أندرويد 7.0 (API 24) أو أحدث.

**البناء من المصدر:** `gradle assembleDebug` (Gradle 8.7 + JDK 17). مفيش wrapper في الريبو، فاستخدم `gradle` مش `./gradlew`. الاختبارات: `gradle test` — 9 اختبارات على خط معالجة البكسلات، واختبار Robolectric بيرسم الشاشة ويكتب الصورتين اللي فوق.

**الترخيص:** MIT، انظر `LICENSE`.

</div>
