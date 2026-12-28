<div align="center">

<img src="banner.png" alt="Ochre: an offline photo editor for Android" width="1200">

<h1>Edit a photo on your phone. Nothing leaves it.</h1>

<p>
  <a href="https://github.com/mkprimestudio/ochre"><img src="https://img.shields.io/badge/source-GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="Source on GitHub"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-22C55E?style=for-the-badge" alt="License: MIT"></a>
  <a href="https://github.com/mkprimestudio/ochre/releases/latest"><img src="https://img.shields.io/badge/APK-v1%2E1%2E0%20%C2%B7%206.2%20MB-0F172A?style=for-the-badge&logo=android&logoColor=3DDC84" alt="Android APK, v1.1.0, 6.2 MB"></a>
</p>

</div>

Ochre is an offline photo editor for Android: brightness, contrast and saturation, five looks, five frames, rotate and flip, saved as a JPEG at full resolution.
The app has no `INTERNET` permission, no analytics and no account, so a photo you open here stays on the phone.

![Ochre editor screen](docs/screenshot-1.png)

## Who it's for

- Someone who wants to brighten a photo, square it off and save it, without a free app that wants an account and four permissions first.
- Anyone editing a picture they would rather not hand to a stranger's server: a document, a face, a screenshot with something private in it.
- A phone with no data connection, or a locked-down work phone where nothing else can be installed.

## What it does

- Opens any photo the phone can decode and edits a fast preview while you move the sliders.
- Brightness, contrast and saturation from -100 to +100, with the value on screen.
- Five looks (None, Mono, Warm, Cool, Fade) and five frames (Original, Square, 4:5, 16:9, 9:16).
- Rotate and flip, then save: the same pipeline runs on the full-resolution photo and writes a JPEG at quality 92.

## Install

1. Download `ochre-1.1.0.apk` (6.2 MB) from [Releases](https://github.com/mkprimestudio/ochre/releases/latest).
2. Open it on the phone (Android 7.0 / API 24 or newer) and allow installing from this source when Android asks.
3. Pick a photo, edit, save.

The APK is signed with the MK Prime Studio release key, so it installs over the previous version.

## Build from source

```bash
git clone https://github.com/mkprimestudio/ochre.git
cd ochre
gradle assembleDebug   # Gradle 8.7 + JDK 17
```

Kotlin + Jetpack Compose (Material 3). The pixel pipeline is plain Java in `app/src/main/java/app/ochre/ImageOps.java` and is covered by JVM tests (`gradle test`).

## Privacy

No `INTERNET` permission, so the app cannot send a photo anywhere even if it wanted to. No analytics, no ads, no account.

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## License

MIT, see [`LICENSE`](LICENSE).

---

<div dir="rtl">

## العربية

محرر صور على الموبايل: سطوع وتباين وتشبّع، وخمس لوكات، وخمس إطارات، وتدوير وقلب، والحفظ JPEG بالدقة الكاملة. التطبيق مالوش صلاحية `INTERNET`، فالصورة بتفضل على الجهاز.

**المميزات**

- بيفتح أي صورة الموبايل يقدر يقراها، وبيعدّل معاينة سريعة وانت بتحرّك السلايدر.
- سطوع وتباين وتشبّع من -100 لـ+100، والقيمة مكتوبة جانب كل سلايدر.
- خمس لوكات: بدون، أبيض وأسود، دافي، بارد، باهت. وخمس إطارات: الأصل، مربع، 4:5، 16:9، 9:16.
- تدوير وقلب، وبعدين حفظ: نفس الخطوات بتتنفّذ على الصورة بالدقة الكاملة وتتحفظ JPEG بجودة 92.

**التثبيت:** نزّل `ochre-1.1.0.apk` (6.2 ميجا) من [آخر إصدار](https://github.com/mkprimestudio/ochre/releases/latest)، وافتحه على أندرويد 7.0 (API 24) أو أحدث.

**البناء من المصدر:** `gradle assembleDebug` (Gradle 8.7 + JDK 17). معالجة البكسل في `ImageOps.java` ومغطاة باختبارات.

**الترخيص:** MIT، انظر `LICENSE`.

</div>
