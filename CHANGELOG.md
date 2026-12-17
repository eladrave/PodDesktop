# Changes

## Pod Desktop Plus v0.6

Fixes a blank desktop with a visible toolbar. Version 0.5 created the zoom viewport before the server supplied its dimensions. The viewer now receives a validated viewport during the RFB handshake.

**This is a separate app.** The original signing key is unavailable. The new Android package com.eladrave.poddesktop uses a new certificate. It installs beside Pod Desktop v0.5 and sets up its own Ubuntu filesystem. It cannot read or migrate the old app's data. Keep the previous app installed and do not clear its storage if it contains files you need.

Download PodDesktop06.zip, extract it, install PodDesktop06.apk and open **Pod Desktop Plus**. Use Wi-Fi and allow about 5 GB free for the fresh installation. The standalone APK is identical.

Tests include a simulated Android first frame and 2× zoom, touch geometry, a live Linux display restart and terminal reconnection. The full ARM64 Ubuntu installation still needs physical device testing.

## v0.5 (prerelease)

- Spread two fingers to zoom in up to 8×. Pinch inward to zoom out. Slide both fingers together to pan.
- While zoomed, swipe with one finger to pan. Tap to click. To move an Ubuntu window or select text, hold briefly and then drag.
- Tap **2×** for quick magnification or **Fit** to see the full desktop. At Fit, a one-finger drag works normally in Ubuntu.

Zoom applies to the Ubuntu view. The toolbar stays accessible, and the viewer keeps the center of the desktop in view where possible when the keyboard appears or the phone rotates.

## v0.4 (prerelease)

Save work before updating. Install PodDesktop-0.4.apk over the existing app. If necessary, extract PodDesktop04.zip in Files and tap PodDesktop04.apk. Uninstalling erases your Ubuntu data.

- Tap inside the terminal, then tap **Keyboard**. The desktop resizes above the Android keyboard. Use Android Back to dismiss it. Swipe across the shortcut row for more keys. Tap Ctrl once and then C for Ctrl+C.
- Use **Session → Keep running** or Home to leave the desktop open. Return through the launcher or the running notification if enabled. The notification permission is optional.
- Use **Session → Shut down** to end programs. Saved files and installed packages remain. Back with the keyboard hidden opens the session menu.

Keep running uses an Android foreground service and can consume battery. It keeps the current session in memory. Android process termination, removing the task, Force Stop, app updates, XFCE logout and reboot can close all windows. Save important work.

Keyboard events and terminal reconnection are tested on Linux. Android keyboard, background behavior and INAIR Pod compatibility need device testing.

## v0.3 (prerelease)

Install **PodDesktop-0.3.apk** over v0.2. If tapping the APK does nothing, download **PodDesktop03.zip**, extract it in Files and tap PodDesktop03.apk. Save work and close the old session first. If the old display is stuck, force stop Pod Desktop. Keep the existing app data to preserve Ubuntu.

- Selects an available X display instead of always using display 73.
- Isolates each session's socket, runtime directory and X authentication file.
- Checks for a live v0.3 session before starting another one.
- Requests shutdown and waits for the display process when exiting.

The Linux regression test covers a busy display, reconnecting, shutdown and reopening. Android and INAIR Pod relaunch behavior still needs device testing.

## v0.2 (prerelease)

- Tests the working directory, folder creation, temporary file access and package architecture before running apt.
- Tries six PRoot configurations across the UserLAnd and Termux builds. The last passing mode runs first on later launches.
- Reports failed tests on screen to help diagnose Android compatibility.
- Adds a ZIP download for devices where opening the standalone APK does nothing.

### Testing status

Installation from the ZIP and the beginning of Linux setup were reported on a Pixel 10 Pro XL with Android 17. The complete XFCE session and physical INAIR Pod have not yet been verified. Keep the app open during setup. Uninstalling deletes the guest filesystem.

## v0.1 (prototype)

Initial Ubuntu Base installer and built-in RFB viewer. On the Pixel, Ubuntu extraction succeeded but the working directory and directory creation calls failed under PRoot.
