# CrPhone 1.1.0-beta.3
**Xiero** • Minecraft Java 1.21.11 • Fabric • Java 21 • MIT

CrPhone adds a smartphone, messaging, photo sharing and in-game POV video calls. It opens without an inventory item. This revision adds the HandyPhone-inspired social layer: group chats, profile avatars, feed reactions, blocking, typing status, map pins and dated local gallery entries.

## Installation
Install Fabric Loader 0.18.4 and Fabric API 0.141.4+1.21.11. Put the mod JAR in every player's mods folder. For a Fabric server, also place it in the server's mods folder. All players who use communication must use this version (wire2). Singleplayer supports camera and gallery. Previous beta protocol is incompatible.

## Controls
- **Z**: open/close the phone. WASD, jump, sprint, and mouse look remain available when holding the phone.
- Scroll or mouse wheel: select an app or entry. Left click opens/selects; right click returns; middle click changes phone size. While the phone is active, these clicks operate the phone instead of attacking, placing blocks or changing hotbar slots.
- **G**: extra action (history from Messages; gallery from Camera; send photo from Gallery; message a saved contact).
- **R**: switch rear / selfie camera in Camera or an accepted video call. The previous Minecraft perspective is restored on exit.
- **Delete**: remove your own selected feed post; in a group, leave the selected group.
- **Group**: open Grup, use G to create a group, select a group and use G to invite a saved player. Click a group to chat; invitations appear in Riwayat and Grup.
- **Peta**: select a saved contact and click to share your current XYZ position. Received pins are kept in Riwayat and shown on the map. Location is server-side data, not a web map.
- **Feed**: click a post to like it; G opens a comment editor. The feed shows reaction and comment counts. G on Kontak toggles block/unblock for a saved contact.
- **Profil dan setelan**: after taking a photo, choose Jadikan avatar. Tema changes the accent; G opens Setelan for volume and status controls.
- The caption/messages text panel pauses movement while typing. Scroll selects posting privacy; Tab cycles saved contacts; Enter sends; Esc returns to HUD. All phone keybinds can be changed in Minecraft Controls.
- Select Camera, take photo, then select Save, Post, Send or Retake. Gallery persists on the local client. A public/contacts/selected-contact post can include a caption. Feed is photo-only.
- Contacts lists previously registered CrPhone users, including offline users. Click toggles save/remove; messaging and calling require both users to have saved each other. Offline messages appear on next login. Feed privacy is enforced by the server, including after a contact is removed.
- **Video Call**: choose an online saved contact in Panggil; the recipient sees a ringing screen and selects Terima video. The call streams a 160x90 game POV and optional microphone audio, shows a duration timer, rings incoming calls, starts muted, and can be ended with Delete/right click. R switches rear/selfie game POV; no webcam. Prefer a headset and keep mic muted when not needed.

## Native server and public servers
Native Fabric uses the Minecraft server as transport. For servers without CrPhone server-side, both clients must have the same TLS relay and credentials. Relay also works between different Minecraft servers. A relay is a separate Java service, not a Minecraft plugin: use CrPhone-Relay-1.1.0-beta.3.jar and the instructions in RELAY.md. Relay is not hosted by the mod and is opt-in, disabled until configured. On a server with CrPhone installed, the native transport takes precedence.

## Data and limits
Server stores contacts, 64 latest messages per player and 64 latest posts in world/crphone/data.bin, relay in its configured data directory. Gallery holds 32 dated photos per local account in config/crphone; each photo also records the local XYZ at capture time. Protect data directory and back it up. Data older than retention is removed; legacy beta.2 RAM data cannot be migrated. At most 128 registered identities per server/relay. Native deployments should use authenticated Minecraft accounts and a trustworthy operator. Relay accounts use individually provisioned random tokens, server TLS encryption, and verified hostnames. Neither native nor relay communication uses end-to-end encryption. Only accepted callers receive frames/audio. Camera uses game POV RGB565 160x90 at ~4 fps; voice PCM mono 16-bit/16 kHz. No webcam or continuous recording.
 
## Updates
Mod checks signed stable releases from xieryzen/CrPhone on startup. Stable-only channel avoids automatically installing test releases; 1.1.0-beta.1 must be installed manually. Ed25519 public key is embedded, release signature and SHA-256 are checked, wrong mod/game version or downgrades are rejected. After regular shutdown, old JAR is backed up in config/crphone/backups and new JAR replaces it atomically. Force kill, file locks or read-only storage can prevent installation. Disable via config/crphone/disable-updates; restore a backup while stopped. Relay is a standalone service and must be upgraded manually.
 
## Development
`./gradlew clean build` (Windows: gradlew.bat clean build; Linux if needed `bash gradlew clean build`). Java 21, internet access. `./gradlew testCalls testUpdates testHub testFeatures relayJar`. Mod and relay output in build/libs. Release signing requires the original private key in ~/.config/crphone-sign/owner.pem (never commit or share it). See CHANGELOG.md. Original implementation inspired by the customer brief and HandyPhone's feature concept. No HandyPhone code/assets used.
