# Pod Desktop

Run Ubuntu 24.04 LTS and XFCE locally on ARM64 Android without rooting the device. PRoot runs Ubuntu processes and an in-app viewer displays the desktop over a private Unix socket. The target device is the INAIR Pod.

## Pod Desktop Plus v0.6

Fixes a blank desktop with a visible toolbar. Version 0.5 created the zoom viewport before the server supplied its dimensions. The viewer now receives a validated viewport during the RFB handshake.

**This is a separate app.** The original signing key is unavailable. The new Android package com.eladrave.poddesktop uses a new certificate. It installs beside Pod Desktop v0.5 and sets up its own Ubuntu filesystem. It cannot read or migrate the old app's data. Keep the previous app installed and do not clear its storage if it contains files you need.

Download PodDesktop06.zip, extract it, install PodDesktop06.apk and open **Pod Desktop Plus**. Use Wi-Fi and allow about 5 GB free for the fresh installation. The standalone APK is identical.

Tests include a simulated Android first frame and 2× zoom, touch geometry, a live Linux display restart and terminal reconnection. The full ARM64 Ubuntu installation still needs physical device testing.

## Install

1. Open the [v0.6 downloads](https://github.com/eladrave/PodDesktop/releases/tag/v0.6).
2. On Android, download **PodDesktop06.zip** and extract it in Files. Tap **PodDesktop06.apk**. The standalone **PodDesktop-0.6.apk** is identical.
3. Follow Android's installation prompts, then open Pod Desktop. No separate Termux installation is needed.

Use Wi-Fi and allow at least 3.5 GB free (5 GB suggested). Keep the app in the foreground during installation. The first run downloads the runtime and Ubuntu, then apt installs XFCE. Later launches reuse the filesystem. Choose the default XFCE panel if prompted. App data is private. Clearing it or uninstalling deletes Linux files. There is no storage sharing or automatic backup.

If setup fails, capture the final on-screen lines and try Start again. Interrupted package setup attempts dpkg recovery. A damaged filesystem may require clearing app data, which destroys saved files. The Android process limit, restricted execution, DNS, background policies, memory pressure or unavailable package mirrors can prevent startup. Logs stay on screen. No analytics.

## Zoom and move around the desktop

- Spread two fingers to zoom in up to 8×. Pinch inward to zoom out. Slide both fingers together to pan.
- While zoomed, swipe with one finger to pan. Tap to click. To move an Ubuntu window or select text, hold briefly and then drag.
- Tap **2×** for quick magnification or **Fit** to see the full desktop. At Fit, a one-finger drag works normally in Ubuntu.

Zoom applies to the Ubuntu view. The toolbar stays accessible, and the viewer keeps the center of the desktop in view where possible when the keyboard appears or the phone rotates.

## On-screen typing and background sessions

Save work before updating. Only later builds signed with the Plus key can update this package.

- Tap inside the terminal, then tap **Keyboard**. The desktop resizes above the Android keyboard. Use Android Back to dismiss it. Swipe across the shortcut row for more keys. Tap Ctrl once and then C for Ctrl+C.
- Use **Session → Keep running** or Home to leave the desktop open. Return through the launcher or the running notification if enabled. The notification permission is optional.
- Use **Session → Shut down** to end programs. Saved files and installed packages remain. Back with the keyboard hidden opens the session menu.

Keep running uses an Android foreground service and can consume battery. It keeps the current session in memory. Android process termination, removing the task, Force Stop, app updates, XFCE logout and reboot can close all windows. Save important work.

Keyboard events and terminal reconnection are tested on Linux. Android keyboard, background behavior and INAIR Pod compatibility need device testing.

## Design and limits

The app intentionally targets API 28 for executable files in private storage. Android may warn about the old target. Intended only for personal experimentation. No network listening port is needed for VNC. TigerVNC uses an app-private Unix socket with no VNC password. X11 uses a generated cookie. Ubuntu runs as simulated root under PRoot and shares the Android kernel. PRoot is not a security boundary. Only run trusted software. No native boot, systemd, Docker guarantee, audio, 3D acceleration, clipboard bridge or independent spatial windows. Rendering is raw RGB565 at 1440x810.

The runtime downloads are SHA-256 checked before extraction. Ubuntu packages use Ubuntu archive signature verification with the default Ubuntu ports mirrors. DNS uses the active network's advertised servers. This can differ from Android Private DNS. The app does not auto-upgrade installed packages. Use apt update and apt upgrade inside the desktop. The APK includes XZ for Java 1.10 (public domain). No Linux runtime is bundled.

- https://github.com/CypherpunkArmory/UserLAnd-Assets-Support/releases/tag/v1.4.36 (arm64-v8a-assets.zip, PRoot, loader and libtalloc)
- https://cdimage.ubuntu.com/ubuntu-base/releases/24.04/release/ (ubuntu-base-24.04.5-base-arm64.tar.gz)
- https://developer.android.com/about/versions/10/behavior-changes-10

## Rebuild on Linux with Java 21, Python 3.11+, zip, unzip and curl

The signing key is excluded. For independent builds, back up your own keystore and password privately. Use a distinct application ID to preserve an existing installation.

```bash
curl -fLSs https://dl.google.com/android/repository/build-tools_r35_linux.zip -o bt.zip
curl -fLSs https://dl.google.com/android/repository/platform-35_r02.zip -o sdk.zip
curl -fLSs https://repo.maven.apache.org/maven2/org/eclipse/jdt/ecj/3.40.0/ecj-3.40.0.jar -o ecj.jar
unzip -q bt.zip
unzip -q sdk.zip
curl -fLSs https://repo.maven.apache.org/maven2/org/tukaani/xz/1.10/xz-1.10.jar -o xz.jar
echo "95c63c1a55b22dd6453890a419cc1a640f790bbf7d8ae82db1e30aefefb08888  xz.jar" | sha256sum -c -
read -rsp 'Signing password: ' PASS
export PASS
if [ ! -f private.p12 ]; then
 keytool -genkeypair -storetype PKCS12 -keystore private.p12 -storepass:env PASS -alias pod -dname "CN=Personal Development" -keyalg RSA -validity 10000
fi
bash build.sh
java -jar ecj.jar -17 -d checks app/{ProtocolTest,Rfb,Viewport}.java
java -cp checks com.eladrave.poddesk.ProtocolTest
curl -fLSs https://cdimage.ubuntu.com/ubuntu-base/releases/24.04/release/ubuntu-base-24.04.5-base-arm64.tar.gz -o base.tgz
curl -fLSs https://github.com/CypherpunkArmory/UserLAnd-Assets-Support/releases/download/v1.4.36/arm64-v8a-assets.zip -o ul.zip
sha256sum -c downloads.sha256
python3 app/index.py base.tgz | cmp - app/assets/index
java -jar ecj.jar -17 -d checks app/{Root,Test}.java
java -cp checks com.eladrave.poddesk.Test
```

Optional live test requires Linux with Unix sockets, xauth, xsetroot and a compatible Xtigervnc at v/usr/bin/Xtigervnc. Use bash display-test.sh in a private directory with display 73 free. This test could not run in the build sandbox. The simulated protocol test does not validate Android input or real server compatibility.

## Restart test

Run `timeout 55 bash restart-test.sh` on Linux with TigerVNC, xsetroot, xauth and Python 3. The test launches multiple X servers and verifies socket isolation and clean shutdown. Run `timeout 45 bash terminal-test.sh` with JDK 17+, xterm, xfonts-base and xdotool to exercise typing and reconnect to a live terminal. The v0.6 workflow runs both before publication.

## Update 0.2

Install over the signed 0.1 build. Existing Ubuntu data stays in place. No root required. Startup now checks physical working directory, mkdir, temporary file access, simulated UID and dpkg architecture before package installation. It tries the default PRoot tracing mode first. Odd modes use the Termux build, even modes use UserLAnd. Modes 2 to 5 disable PRoot's optional seccomp acceleration. Modes 4 and 5 omit optional IPC and link extensions. A passing profile is retested first next time. Android's own sandbox is unchanged. Successful startup checks cannot guarantee later apt or desktop operation.

The alternative runtime uses SHA-256 pinned Termux packages from https://packages.termux.dev/apt/termux-main/pool/main/ . See app/Compat.java for the paths. If those builds retire, the alternate runtime may be unavailable for new installs. To test the extraction against dpkg-deb on Linux:

```bash
mkdir -p term
for path in p/proot/proot_5.1.107.105_aarch64.deb liba/libandroid-shmem/libandroid-shmem_0.7_aarch64.deb libt/libtalloc/libtalloc_2.5.0_aarch64.deb; do
 curl -fsSL "https://packages.termux.dev/apt/termux-main/pool/main/$path" -o "term/${path##*/}"
done
sha256sum -c alternate.sha256
for f in term/*.deb; do dpkg-deb -x "$f" term; done
java -jar ecj.jar -17 -cp xz.jar -d checks app/{Compat,CompatTest,Root}.java
java -cp checks:xz.jar com.eladrave.poddesk.CompatTest
```
