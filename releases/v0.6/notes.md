## Pod Desktop Plus v0.6

Fixes a blank desktop with a visible toolbar. Version 0.5 created the zoom viewport before the server supplied its dimensions. The viewer now receives a validated viewport during the RFB handshake.

**This is a separate app.** The original signing key is unavailable. The new Android package com.eladrave.poddesktop uses a new certificate. It installs beside Pod Desktop v0.5 and sets up its own Ubuntu filesystem. It cannot read or migrate the old app's data. Keep the previous app installed and do not clear its storage if it contains files you need.

Download PodDesktop06.zip, extract it, install PodDesktop06.apk and open **Pod Desktop Plus**. Use Wi-Fi and allow about 5 GB free for the fresh installation. The standalone APK is identical.

Tests include a simulated Android first frame and 2× zoom, touch geometry, a live Linux display restart and terminal reconnection. The full ARM64 Ubuntu installation still needs physical device testing.
