# FridayPay SMS companion

This Android app connects a phone receiving payment SMS to the FridayPay payment server. It forwards permitted messages for **server-side** verification; an SMS appearing in the app does not by itself confirm that an order is paid. The current Android build is still labelled **PipraPay Companion** on the phone. This README describes its use with FridayPay without changing the app code or repository name.

## What the app does

- Pairs a device by scanning the server's QR code or entering its URL, one-time password (OTP), and a device name.
- Monitors incoming SMS on enabled SIM slots and forwards messages from the server-provided sender allowlist.
- Keeps unsent messages in a local queue and retries when a network connection is available. The dashboard shows stored, queued, and error details; **Live Logs** shows local records.
- Lets you select and send recent matching inbox messages from **Settings → Scan & Import Past SMS** (24 hours, 3 days, or 7 days), or send a simulated message from **Simulator**.
- Runs an SMS monitoring service with an ongoing notification. Sound and vibration can be changed in Settings.

## Install

The build configuration sets **Android 6.0 (API 23) as the minimum** and targets **Android 14 (API 34)**. This does not guarantee identical behavior on every phone or newer Android release.

1. Open [this repository's latest release](https://github.com/fridaydizital/PipraPay-V3-App/releases/latest) and download [`PipraPay-Companion.apk`](https://github.com/fridaydizital/PipraPay-V3-App/releases/latest/download/PipraPay-Companion.apk).
2. Download the APK and install it on the Android phone that receives the payment SMS. If an older debug-signed build is installed, Android may require you to uninstall it first; save your pairing details before doing so.
3. Keep a working internet connection and a reachable FridayPay/PipraPay server.

## Connect and grant permissions

1. In the payment server's admin panel, open **Devices** and get the device QR code or OTP.
2. Open the app and choose **Scan QR Code**. You can also enter the server URL, OTP, and device name manually, then tap **Connect Device**. The QR code supplies the URL and OTP; it is not a separate account login.
3. Allow **Receive SMS** and **Read SMS** so the app can process messages. Allow **Phone state** for SIM information and **Camera** if scanning a QR code. On Android 13+, allow **Notifications** to see the monitoring notification. The dashboard shows permission status; battery optimization can be adjusted in Settings if background monitoring stops.
4. On the dashboard, confirm monitoring is enabled, the intended SIM slot is enabled, and the server's allowed senders are configured. Use **Settings → Disconnect** to unpair.

## SMS sync and notifications

When paired and monitoring is on, the app records incoming SMS locally, filters by allowed sender, and sends eligible messages to the server. Failed sends remain queued for retry; use the dashboard's queue/retry controls to inspect or resend them. **Settings → Scan & Import Past SMS** can send selected older messages manually. The server decides whether a message matches a payment; check the server's payment record before treating it as paid.

The ongoing notification indicates that the monitoring service is running. Sound and vibration are optional feedback; neither proves payment approval.

## Troubleshooting and support

- **Pairing fails:** Check the server URL, a fresh OTP, internet access, and the server's **Devices** setup.
- **No SMS sync:** Check SMS permissions, monitoring switch, SIM selection, allowed sender, and network. Look at the queue, errors, and Live Logs; retry queued items when connected.
- **Monitoring stops in background:** Check the ongoing notification, app notification permission, and the phone's battery optimization settings.
- **APK will not update:** An old debug-signed installation may use a different signing certificate. Back up pairing details before reinstalling the release APK.

For bugs or setup questions, open an [issue in this repository](https://github.com/fridaydizital/PipraPay-V3-App/issues). Do not post OTPs, API credentials, or unredacted payment SMS.

## License and attribution

This project retains the original [GNU Affero General Public License v3.0](LICENSE) and is based on the [PipraPay V3 Android companion app by samsusiyam](https://github.com/samsusiyam/PipraPay-V3-App). FridayPay-specific documentation does not change that license or the original authorship.
