# Ochre

Edit a photo on the phone and save a JPEG — brightness, contrast, saturation, five looks, five frames, rotate and flip. No account, no upload: the app has no `INTERNET` permission.

**[العربية ↓](#العربية)**

![Ochre editor screen](docs/screenshot-1.png)

## What it does

- Opens any photo your phone can decode and edits a fast preview while you move the sliders.
- Brightness, contrast and saturation as sliders from −100 to +100, with the value on screen.
- Five looks: None, Mono, Warm, Cool, Fade. Five frames: Original, Square, 4:5, 16:9, 9:16.
- Rotate and flip, then save: the same pipeline runs on the full-resolution photo and writes a JPEG at quality 92.
- Nothing leaves the device — no `INTERNET` permission, no analytics, no account.

## Install

1. Download `ochre-1.1.0.apk` from the [latest release](https://github.com/mkprimestudio/ochre/releases/latest).
2. Open it on the phone (Android 7.0 / API 24 or newer) and allow installing from this source when Android asks.
3. Pick a photo, edit, save.

The APK is signed with the MK Prime Studio release key, so it installs over the previous version.

## Build from source

```bash
git clone https://github.com/mkprimestudio/ochre.git
cd ochre
gradle assembleDebug   # Gradle 8.7 + JDK 17
```

Kotlin + Jetpack Compose (Material 3). The pixel pipeline is plain Java in `app/src/main/java/app/ochre/ImageOps.java`, covered by JVM tests (`gradle test`).

## Changelog

See [CHANGELOG.md](CHANGELOG.md).

## License

MIT © Mohamed Kamal

---

## العربية

# Ochre — محرر صور على الموبايل

عدّل صورة على موبايلك واحفظها JPEG — سطوع وتباين وتشبّع، وخمس لوكات، وخمس إطارات، وتدوير وقلب. من غير حساب ومن غير رفع: التطبيق مالوش صلاحية `INTERNET`.

**المميزات**

- بيفتح أي صورة الموبايل يقدر يقراها، وبيعدّل معاينة سريعة وانت بتحرّك السلايدر.
- سطوع وتباين وتشبّع من −100 لـ+100، والقيمة مكتوبة جانب كل سلايدر.
- خمس لوكات: بدون، أبيض وأسود، دافي، بارد، باهت. وخمس إطارات: الأصل، مربع، 4:5، 16:9، 9:16.
- تدوير وقلب، وبعدين حفظ: نفس الخطوات بتتنفّذ على الصورة بالدقة الكاملة وتتحفظ JPEG بجودة 92.
- مفيش رفع ولا تتبع ولا حساب.

**التثبيت**

1. نزّل `ochre-1.1.0.apk` من [آخر إصدار](https://github.com/mkprimestudio/ochre/releases/latest).
2. افتحه على أندرويد 7.0 (API 24) أو أحدث، واسمح بالتثبيت من المصدر.
3. اختار صورة، عدّلها، واحفظ.

**البناء من المصدر:** `gradle assembleDebug` (Gradle 8.7 + JDK 17). معالجة البكسل في `ImageOps.java` ومغطاة باختبارات.

**الترخيص:** MIT © محمد كمال
