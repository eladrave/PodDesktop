# Changes

## v0.2 (prerelease)

- Tests the working directory, folder creation, temporary file access and package architecture before running apt.
- Tries six PRoot configurations across the UserLAnd and Termux builds. The last passing mode runs first on later launches.
- Reports failed tests on screen to help diagnose Android compatibility.
- Adds a ZIP download for devices where opening the standalone APK does nothing.

### Testing status

Installation from the ZIP and the beginning of Linux setup were reported on a Pixel 10 Pro XL with Android 17. The complete XFCE session and physical INAIR Pod have not yet been verified. Keep the app open during setup. Uninstalling deletes the guest filesystem.

## v0.1 (prototype)

Initial Ubuntu Base installer and built-in RFB viewer. On the Pixel, Ubuntu extraction succeeded but the working directory and directory creation calls failed under PRoot.
