## v0.2 (prerelease)

- Tests the working directory, folder creation, temporary file access and package architecture before running apt.
- Tries six PRoot configurations across the UserLAnd and Termux builds. The last passing mode runs first on later launches.
- Reports failed tests on screen to help diagnose Android compatibility.
- Adds a ZIP download for devices where opening the standalone APK does nothing.

### Testing status

Installation from the ZIP and the beginning of Linux setup were reported on a Pixel 10 Pro XL with Android 17. The complete XFCE session and physical INAIR Pod have not yet been verified. Keep the app open during setup. Uninstalling deletes the guest filesystem.


### Downloads

Choose **PodDesktop02.zip** on Android. Extract the archive and tap **PodDesktop02.apk**. The standalone APK contains the same signed app. SHA256SUMS covers both files. No root required.
