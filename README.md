<p align="center">
  <img src="assets/images/app-icon.png" width="96" alt="LiquidBoard App Icon" />
</p>

<h1 align="center">LiquidBoard</h1>

<p align="center">
  A modern, frosted-glass, privacy-first offline Android keyboard built on top of <a href="https://github.com/futo-org/android-keyboard">FUTO Keyboard</a>.
</p>

<p align="center">
  <a href="https://liquidboard.makibul.com">Website</a> ·
  <a href="https://t.me/liquidboard">Discussions (Telegram)</a>
</p>

<p align="center">
  <img src="assets/images/preview.jpg" width="480" alt="LiquidBoard Light Mode and Dark Mode Preview" />
</p>

> LiquidBoard is a **modified version of FUTO Keyboard**. It is not
> made, endorsed or supported by FUTO. Free, non-commercial project.
> License: [FUTO Source First License 1.1-kb](LICENSE.md)

## Overview

- **Package ID:** `com.makibul.liquidboard`
- **Version:** `1.0.0` (ABI split APKs: universal `1000`, `armeabi-v7a` `1001`, `arm64-v8a` `1002`, `x86` `1003`, `x86_64` `1004`)

## Features

- **Frosted Glass Themes & Customization:** Includes **Frosted Glass (Auto)**, **Frosted Glass Light**, and **Frosted Glass Dark** with live controls for background opacity, key opacity, hint opacity, blur intensity, font weight (Regular / Semi-Bold / Bold), and font size (Small / Regular / Large).
- **Spacebar Trackpad Mode:** Hold the spacebar to fade key labels and glide a free-floating cursor smoothly across text lines.
- **Offline Privacy-First Typing:** On-device autocorrect, swipe typing, offline voice input, clipboard history, emoji search, and multilingual layouts.
- **Backup & Restore:** Export and import settings along with all theme and layout customizations.

## Downloads

Pre-built APKs are available on the [Releases](../../releases) page:

| APK | Architecture | Notes |
| --- | --- | --- |
| `LiquidBoard-v1.0.0-arm64-v8a.apk` | 64-bit ARM (`1002`) | Recommended for most modern Android phones |
| `LiquidBoard-v1.0.0-armeabi-v7a.apk` | 32-bit ARM (`1001`) | Older 32-bit ARM devices |
| `LiquidBoard-v1.0.0-x86_64.apk` | 64-bit x86 (`1004`) | 64-bit x86 devices / emulators |
| `LiquidBoard-v1.0.0-x86.apk` | 32-bit x86 (`1003`) | 32-bit x86 devices / emulators |
| `LiquidBoard-v1.0.0-universal.apk` | All ABIs (`1000`) | Works on any architecture (larger download) |

## Building from Source

Gradle builds live inside `android-keyboard/`:

```bash
cd android-keyboard

# Debug build
./gradlew assembleUnstableDebug

# Stable release builds (produces per-ABI split APKs + universal APK)
./gradlew assembleStableRelease
```

Generated `stableRelease` APKs are output to `android-keyboard/build/outputs/apk/stable/release/`.

## License & Attribution

LiquidBoard is a personal fork based on **FUTO Keyboard** (`org.futo.inputmethod.latin`), originally forked from Android's **LatinIME**.

The underlying FUTO Keyboard codebase is licensed under the **[FUTO Source First License 1.1-kb](LICENSE.md)**. Upstream license, notices ([NOTICE](android-keyboard/NOTICE)), and upstream attribution screens (Credits, Help & Feedback, and Payment under Settings > Others) are preserved in accordance with the license terms.
