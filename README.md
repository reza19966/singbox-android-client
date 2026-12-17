# SingBox Client

An Android client prototype for managing sing-box profiles. The current build
can save pasted VLESS, VMess, Trojan, Shadowsocks, Hysteria2, and sing-box JSON
profiles locally.

## Current status

This is an early scaffold, not yet a working VPN client: the sing-box `libbox`
engine, Android `VpnService`, subscription fetching, and connection testing
have not been integrated. The app deliberately does not claim that a saved
profile can connect.

## Build

Open this project in Android Studio or run `gradle :app:assembleDebug` with
Android SDK Platform 35 installed. GitHub Actions builds a debug APK on pushes
to `main`, pull requests, or manual dispatch; download it from the workflow run's
artifacts.

## Trust and privacy

Public proxy endpoints are operated by third parties and can observe traffic
that is not protected by end-to-end encryption. The current prototype stores
profiles only in app preferences and does not fetch or contact them.
