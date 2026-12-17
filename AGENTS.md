# Pod Desktop Plus

Read README.md for build prerequisites and tests. Preserve rootless operation and the existing Ubuntu filesystem across updates. Report which tests ran and which behaviors still need an ARM64 device.

## Android release signing

Pod Desktop Plus v0.6 and later use application ID `com.eladrave.poddesktop` and signing alias `pod`. Preserve both for in-place updates. Versions through v0.5 used a different app ID and key.

For an authorized release, use **@codex drive as knowledge** to open the owner's private Google Drive folder **Codex → PodDesktop Plus - Android Signing**. Search for `PodDesktopPlus-Android-Signing.md` and read it first. It contains the restore and build commands. The same folder holds `PodDesktopPlus-signing.p12` and `PodDesktopPlus-key-password.txt`.

1. Use a trusted checkout. Restore the files outside the repository in a private temporary directory. Disable shell tracing. Follow the recovery note to verify the certificate before signing and temporarily link the keystore as `private.p12`. Supply `PASS` only to the build process.
2. If access fails, the key is missing, or the fingerprint differs, stop the release and tell the owner. Never generate a replacement release key or change the application ID to bypass a signing problem. Use a separate development key for local tests.
3. Before publishing, check that the application ID is unchanged and the version code has increased. Run `apksigner verify --verbose --print-certs` on the final APK. The signer certificate SHA-256 must match the v0.6 certificate below.

```text
4b376338d0eefe6b254c2c46639e5ac50b01af77f19a4506aad31d444182fd66
```

Remove temporary signing files and the symlink even if the build fails. Keep the Drive backup private and intact. Never include the keystore or password in Git, release assets, logs, or chat.
