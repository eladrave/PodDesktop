# Changes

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
