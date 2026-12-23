# Activa Fan IR Remote (Ad-Free)

A lightweight, ad-free Android IR remote app built for OnePlus (and any Android phone with a built-in IR blaster).

- **Zero ads**
- **No internet permission**
- **Tiny native app** (works offline on Android 6.0+)

## 1. Activa BLDC Codes Included

All 16 Activa BLDC button codes (from open-source [`selvakk2k/ha-bldc-fan-ir`](https://github.com/selvakk2k/ha-bldc-fan-ir)) are already configured in [`app/src/main/java/com/local/activafan/FanCodes.java`](app/src/main/java/com/local/activafan/FanCodes.java) using 38 kHz NEC (`0x5AA5`):

- **Power, Boost, Speed 1–6**
- **Nature, Smart, LED, Reverse**
- **Timer Off, 2H, 4H, 8H**

If you ever need to tweak a code, open `FanCodes.java` and edit the `Signal.activa(0x...)` value (or use `Signal.raw(38000, new int[]{...})`).

## 2. Build the `.apk` Without Android Studio (Free via GitHub)

1. Create a free account on [GitHub](https://github.com) and make a new repository.
2. Upload this entire project folder to that repository.
3. Click the **Actions** tab at the top of your repo.
4. Open the **Build Android APK** run (it starts automatically on upload).
5. When it finishes (about 1–2 minutes), download **`ActivaFanRemote-debug-apk`**, unzip it, copy `app-debug.apk` to your OnePlus phone, and tap it to install!
