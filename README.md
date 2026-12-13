# WAmoledBlack 🌙

A minimalist, ultra-lightweight (~20KB) LSPosed module that forces a pure AMOLED deep dark mode on the official **WhatsApp** and **WhatsApp Business** clients. No bloated features, no heavy UI injection, just true black pixels to save battery and reduce eye strain.

[![Build Status](https://github.com/IaemTary/WAmoledBlack/actions/workflows/dev-build.yml/badge.svg)](https://github.com/IaemTary/WAmoledBlack/actions)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

> Fork of [Dhangofa/WaDeepDark](https://github.com/Dhangofa/WaDeepDark), with added WhatsApp Business support.

## 📱 Supported Apps

| App | Package |
| --- | --- |
| WhatsApp | `com.whatsapp` |
| WhatsApp Business | `com.whatsapp.w4b` |

## ✨ Features

* **Pure AMOLED Black:** Replaces the default greenish-dark backgrounds (`#111b21`, `#0b141a`) with true pitch black (`#000000`).
* **Optimized Contrast:** UI elements like the top app bar, bottom nav, and chat bubbles are mapped to a premium dark gray (`#151515`), preserving visual depth without blinding you.
* **Outgoing Bubble Neutralization:** Automatically detects and darkens the dark teal outgoing chat bubbles.
* **Update-Proof Engine:** Instead of parsing highly obfuscated UI classes, the module intercepts Android's lowest-level rendering engine (`Canvas`, `Paint`, and `Activity` creation), so it survives most app updates without needing a module update.
* **Anti-Ban Safe:** It hooks the Android OS drawing framework rather than modifying internal security or network logic, so you are using the untouched, official client.
* **Zero Battery Drain:** Built entirely in pure Java. At roughly 20KB, it has zero background services or overhead.

## ⚙️ Requirements

1. **Rooted device** (Magisk, KernelSU, or APatch)
2. **LSPosed Framework** installed and active
3. Official **WhatsApp** or **WhatsApp Business** (Android 9.0+)

## 🚀 Installation

1. Open the [Actions](https://github.com/IaemTary/WAmoledBlack/actions) tab, tap the latest successful run, and download the **WAmoledBlack** artifact. Extract the zip to get `WAmoledBlack.apk`.
2. Install the APK on your device.
3. Open **LSPosed Manager**, go to Modules, and enable **WAmoledBlack**.
4. In the module scope, tick **WhatsApp** (`com.whatsapp`) and/or **WhatsApp Business** (`com.whatsapp.w4b`).
5. **Force stop** the app from Android settings, then reopen it (or restart your phone) to clear the UI cache.

> Every CI build is signed with a freshly generated key. To update, uninstall the old version first.

## 🛠️ How it Works (For Developers)

Heavy WhatsApp mods often inject CSS, hook specific obfuscated `View` classes, or rely on `Resources.getColor()`. Those methods break constantly because modern WhatsApp uses Jetpack Compose, dynamic Material You theming, and heavily cached `ColorStateLists`.

WAmoledBlack takes a system-level approach. It hooks directly into `android.graphics.Canvas`, `android.graphics.Paint`, and `android.app.Activity`.

Using targeted color formulas, the module monitors the exact hex codes the app tries to push to the screen. Just before the greenish-gray pixels are drawn, it intercepts the `Paint` object, preserves the original alpha (transparency) channel, and injects pure `#000000` or `#151515` into the drawing pipeline.

## 🏗️ Building from Source

This project uses GitHub Actions. Every push to the `main` or `dev` branch compiles a signed APK automatically, and you can also start a build by hand from the Actions tab (**Run workflow**).

To build locally:

1. Clone the repository: `git clone https://github.com/IaemTary/WAmoledBlack.git`
2. Open the project folder in a terminal or Android Studio.
3. Run the Gradle build:

```bash
gradle assembleRelease
```

## 🙏 Credits

Original module by [Dhangofa](https://github.com/Dhangofa/WaDeepDark), released under the MIT License. WhatsApp Business support added in this fork.
