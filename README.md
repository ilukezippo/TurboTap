<p align="center">
  <img src="assets/TurboTap.png" width="96" alt="TurboTap icon">
</p>

<h1 align="center">TurboTap</h1>

<p align="center">
  <b>Hold a button. TurboTap taps it for you.</b><br>
  Rapid-fire for your keyboard, mouse and game controller on Windows,<br>
  and an auto-tapper for your phone on Android.
</p>

<p align="center">
  <a href="../../releases/latest"><img src="https://img.shields.io/github/downloads/ilukezippo/TurboTap/total?label=downloads&color=6a6aff" alt="Downloads"></a>
  <a href="../../releases/latest"><img src="https://img.shields.io/github/v/release/ilukezippo/TurboTap?color=2b2c30" alt="Latest release"></a>
  <img src="https://img.shields.io/badge/Windows-10%20%7C%2011-2b2c30" alt="Windows 10 and 11">
  <img src="https://img.shields.io/badge/Android-8%2B-2b2c30" alt="Android 8 and newer">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-2b2c30" alt="MIT License"></a>
  <a href="../../stargazers"><img src="https://img.shields.io/github/stars/ilukezippo/TurboTap?style=flat&color=6a6aff" alt="GitHub stars"></a>
</p>

<p align="center">
  <a href="https://github.com/ilukezippo/TurboTap/releases/latest/download/TurboTap.exe"><img src="assets/download-button.svg" width="340" alt="Download TurboTap for Windows"></a>
  &nbsp;
  <a href="https://github.com/ilukezippo/TurboTap/releases/download/android-v1.0/TurboTap-Android.apk"><img src="assets/download-button-android.svg" width="340" alt="Download TurboTap for Android"></a>
</p>

<p align="center">
  <sub>Windows: <code>TurboTap.exe</code>, just run it, nothing to install. Android: <code>TurboTap-Android.apk</code>, see <a href="#android">Android</a>.</sub>
</p>

<p align="center">
  <a href="../../releases/latest">All downloads</a> ·
  <a href="#how-to-use">How to use</a> ·
  <a href="#controller-turbo">Controller turbo</a> ·
  <a href="#android">Android</a> ·
  <a href="#questions">Questions</a> ·
  <a href="CHANGELOG.md">What's new</a> ·
  <a href="#build-from-source">Build</a>
</p>

<p align="center">
  <img src="shots/main.png" width="440" alt="TurboTap speed and options">
  <img src="shots/tester_keyboard.png" width="440" alt="TurboTap tester showing turbo running on the E key">
</p>

<p align="center"><sub>If TurboTap saves your fingers, a ⭐ star on this page helps other people find it.</sub></p>

---

## Why

Some games want you to hammer the same button over and over: mashing to fill a bar, auto-firing, button-spam combos. TurboTap does the tapping for you. Hold the key (or mouse button, or controller button) and it taps it up to 50 times a second, or press it once to start auto-tapping and again to stop.

## Features

- **Keyboard, mouse and game controller.** Turn each on separately and pick exactly which buttons get turbo, or use **All buttons**.
- **Speed you control.** 1–50 taps per second, how long each tap stays down, and an optional **Randomize** that makes the timing look more human.
- **Hold or Toggle mode.** Hold to rapid-fire, or press once to auto-tap until you press again (Toggle + left click = auto-clicker).
- **Every controller.** PS5 DualSense, PS4, Xbox, Switch Pro and generic controllers, over USB or Bluetooth.
- **Built-in Tester.** Live views of your keyboard, mouse and controller. Turbo runs inside the Tester, so you can watch it working and see the real taps per second.
- **Only in your game.** Optionally limit turbo to one game's window, and it stops when you alt-tab.
- **On/off hotkey** (F8 by default) with a sound, plus **profiles** to save settings per game.
- **Never gets in the way.** TurboTap's own window is never affected, Windows and lock keys are never touched, and it checks GitHub for updates.

## How to use

1. [Download `TurboTap.exe`](https://github.com/ilukezippo/TurboTap/releases/latest/download/TurboTap.exe) and run it.
2. In the **Keyboard** tab, click **+ Add key** and press the key your game needs. (Mouse and Controller work the same way.)
3. Set the speed in **Speed & Options**.
4. Switch to your game and **hold the key**. Press **F8** to turn TurboTap on or off at any time.

> If your game runs as Administrator, click **Restart as admin** at the bottom of TurboTap, otherwise Windows blocks the taps.

<p align="center">
  <img src="shots/keyboard.png" width="440" alt="Keyboard tab">
  <img src="shots/tester_gamepad.png" width="440" alt="Tester showing a PS5 controller">
</p>

## Controller turbo

Windows doesn't let one app press buttons on a real controller, so TurboTap reads your controller and creates a **virtual Xbox 360 controller** that copies it, with turbo added to the buttons you pick. The **Controller** tab sets this up for you:

1. **ViGEmBus driver** – click **Download & install** (creates the virtual controller).
2. **HidHide** – click **Download & install**, then **restart your PC**. HidHide hides your real controller from games so they only see the virtual one; without it the game sees both and the real, held button cancels the turbo.
3. Click **Open HidHide settings**: on *Applications* add `TurboTap.exe`, on *Devices* tick your real controller and turn on *Enable device hiding*.
4. In your game or emulator, pick the **Xbox 360 Controller** as player 1.

In **Tester → Gamepad**, choose *TurboTap virtual* in the list to see exactly what your game receives.

<p align="center">
  <img src="shots/controller.png" width="440" alt="Controller tab with one-time setup">
  <img src="shots/about.png" width="440" alt="About tab">
</p>

## Android

**TurboTap for Android** taps the screen for you, perfect for spamming likes on a live stream or any game that wants rapid taps. Put a target where you want the taps, press ▶ and it keeps tapping until you press ■.

<p align="center">
  <img src="shots/android_overlay.png" width="300" alt="TurboTap floating controls tapping over a live stream">
  &nbsp;&nbsp;
  <img src="shots/android_main.png" width="300" alt="TurboTap for Android settings">
</p>

- **Floating controls** over any app: start/stop, add or remove targets, and a tap counter. Drag them anywhere by the lightning bolt.
- **Up to 9 targets** that take turns, remembered for next time.
- **1–25 taps per second**, with a **random spot** around the target and **random timing** so it looks human.
- **Stops by itself** after a number of taps or minutes, or instantly with **Volume Down**.
- **No root.** It taps through Android's Accessibility service, doesn't read your screen, and nothing leaves your phone.

**Set up (once):**

Android protects you from apps installed outside the Play Store, and an app that can tap the screen for you is exactly what it watches for. Follow these steps in order:

1. **Turn off Play Protect for now.** Open the **Play Store** → tap your **profile picture** (top right) → **Play Protect** → **⚙** (top right) → turn off **Scan apps with Play Protect**. Otherwise it shows *"App blocked to protect your device"* and refuses to install TurboTap.
2. **Install TurboTap.** [Download `TurboTap-Android.apk`](https://github.com/ilukezippo/TurboTap/releases/download/android-v1.0/TurboTap-Android.apk) on your phone, open it, allow installing from your browser if asked, and tap **Install**.
3. **Allow restricted settings.** Open **Settings** → **Apps** → **TurboTap** → tap **⋮** (top right) → **Allow restricted settings** and confirm. Without this, Android shows *"App was denied access"* when you try the next step.
4. **Turn on the accessibility service.** Open **Settings** → **Accessibility** → **Installed apps** → **TurboTap auto-tapper** → switch it **on** and tap **Allow**. (TurboTap's own **Open Accessibility settings** button takes you there too.)
5. **Start tapping.** Open TurboTap → **Show floating controls**, open your app, drag the target into place and press **▶**.

You can turn Play Protect back on afterwards. If it later warns about TurboTap, choose to keep the app.

> Some apps stop counting taps that come in very fast. A medium speed with both random options on works well.

## Questions

**Windows says "Windows protected your PC".** TurboTap isn't code-signed yet. Click *More info → Run anyway*. If Edge holds the download, choose *… → Keep → Show more → Keep anyway*.

**My antivirus complains.** Apps that send key presses, like TurboTap, can trigger a false positive. The full source code is in this repository and the `.exe` is built by GitHub Actions from it.

**Turbo works in the Tester but not in my game.** Run TurboTap as admin if the game runs as admin, check the *Only work in* setting, and for controllers make sure HidHide is set up and the game uses the Xbox 360 controller.

**Can I get banned?** Online games with anti-cheat may treat turbo as a macro. Use it in single-player and offline games.

**Where are my settings?** `%APPDATA%\TurboTap` (settings and profiles).

**Android: "App blocked to protect your device".** That's Google Play Protect. Turn it off before installing (step 1 in [Android](#android)), then install again.

**Android: "App was denied access" or the Accessibility switch is greyed out.** Allow restricted settings first: **Settings → Apps → TurboTap → ⋮ → Allow restricted settings** (step 3 in [Android](#android)), then turn the switch on.

## Build from source

Requires Windows and Python 3.10+.

```bat
pip install -r requirements.txt
python TurboTap.pyw
```

Build the single-file `TurboTap.exe` (same as the release workflow):

```bat
build.bat
```

Every push to `main` builds the app on GitHub Actions; bumping `APP_VERSION` in `TurboTap.pyw` and adding a `CHANGELOG.md` entry publishes a new release.

**Android:** the app is in [`android/`](android). Open it in Android Studio, or run `gradlew assembleRelease` there. See [android/BUILDING.md](android/BUILDING.md) for signing.

## Thanks

[SDL2](https://www.libsdl.org/) via [PySDL2](https://github.com/py-sdl/py-sdl2) for reading controllers · [ViGEmBus](https://github.com/nefarius/ViGEmBus) and [HidHide](https://github.com/nefarius/HidHide) by Nefarius · [vgamepad](https://github.com/yannbouteiller/vgamepad) · [pynput](https://github.com/moses-palmer/pynput) · [Sun Valley theme](https://github.com/rdbende/Sun-Valley-ttk-theme)

## License

[MIT](LICENSE) © ilukezippo (BoYaqoub)

<p align="center"><a href="https://buymeacoffee.com/ilukezippo">☕ Buy me a coffee</a></p>
