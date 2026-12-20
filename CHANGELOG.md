# Changelog

## 1.1.0-beta.3 — 20 December 2026

- Added HandyPhone-inspired social features: group chats, invitations, feed reactions, comments, typing indicators, blocking, avatars, location sharing, map pins, settings, and dated gallery metadata.
- Improved Video Call with incoming ringtone, accept/reject flow, duration timer, microphone mute, speaker volume, POV camera switching, and call history.
- Added server-side persistence for the new social data and `FeatureTest` coverage for groups, reactions, comments, locations, avatars, and persistence.
- Published the Fabric mod JAR, standalone relay JAR, and `SHA256SUMS` in the GitHub release.

## 1.1.0-beta.2 — 20 December 2026

- Fixed RGB565/RGB888 extraction and conversion in the camera preview.
- Rejected empty or all-white framebuffers during camera capture.
- Registered players when they join so the Contacts app can show online and offline players.
- Preserved the mutual-contact requirement for messages and calls.

## 1.1.0-beta.1 — 18 December 2026

- Kept the phone HUD active while walking, jumping, sprinting, and looking around; added a separate text panel.
- Added rear/selfie camera preview, photo review, and camera switching during calls.
- Added contacts, online/offline status, offline messages, public/contact/private feed posts, post deletion, and atomic persistence.
- Added an optional TLS relay for public servers and cross-server communication with token-based accounts.
- Added the embedded updater public key, stable-release filtering, and the `wire2` protocol.

## 1.0.0-beta.2 — 18 December 2026

- Added stable-release checks, Ed25519 and SHA-256 verification, backups, and shutdown-time installation.

## 1.0.0-beta.1 — 18 December 2026

- First Fabric 1.21.11 test release with keybind access, themes, a centered phone view, and walk mode.
- Added direct messages, photo attachments, camera, gallery, and a session feed.
- Added two-player calls with game POV frames and optional microphone audio, including recipient checks, packet limits, disconnect handling, and call timeouts.
