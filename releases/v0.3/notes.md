## Reopening the desktop

Install **PodDesktop-0.3.apk** over v0.2. If tapping the APK does nothing, download **PodDesktop03.zip**, extract it in Files and tap PodDesktop03.apk. Save work and close the old session first. If the old display is stuck, force stop Pod Desktop. Keep the existing app data to preserve Ubuntu.

- Selects an available X display instead of always using display 73.
- Isolates each session's socket, runtime directory and X authentication file.
- Checks for a live v0.3 session before starting another one.
- Requests shutdown and waits for the display process when exiting.

The Linux regression test covers a busy display, reconnecting, shutdown and reopening. Android and INAIR Pod relaunch behavior still needs device testing.
