# Changelog

## v1.1.0 — 2026-12-25

- Rebuilt the UI in Jetpack Compose, in the MK Prime Studio family look (paper background, burnt amber accent).
- Photo preview, look, frame and fine-tune live in separate cards so nothing crowds the picture.
- Brightness, contrast and saturation are sliders with the value written next to the label.
- Filters, crops, rotate and flip are one tap each, and the preview redraws as you change them.
- Saving applies everything at full resolution and writes a JPEG (quality 92).
- 9 JVM tests on the pixel pipeline; a Robolectric test renders the screen for the screenshots below.

## v1.0.0 — 2026-12-16

- First release: open a photo, adjust it, crop it, save it. No internet permission.
