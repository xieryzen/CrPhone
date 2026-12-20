# CrPhone 1.1.0-beta.3

**CrPhone** is a smartphone-style Minecraft mod for **Minecraft Java 1.21.11**, **Fabric**, and **Java 21**. It provides direct messages, photo sharing, social feeds, group chats, in-game location pins, and POV video calls without requiring a phone item.

> This is a pre-release. The `v1.1.0-beta.3` release is installed manually; it does not include the signed updater metadata used by stable releases.

## Highlights

| Feature | Included |
| --- | --- |
| Direct messages | Online and offline delivery, photo attachments, typing indicator |
| Contacts | Online/offline directory with mutual-save protection |
| Group chats | Create groups, invite players, accept invitations, leave groups |
| Social feed | Public, contacts-only, and private photo posts with likes and comments |
| Camera and gallery | Rear/selfie POV, local gallery, capture date, capture coordinates, avatar photo |
| Location | Share Minecraft XYZ coordinates and view saved pins on the in-game map |
| Video Call | Incoming ringtone, accept/reject screen, POV video, optional microphone, timer, mute, and camera switching |
| Phone customization | Four themes, phone-size control, and speaker-volume control |

## Installation

### Client and native Fabric server

1. Install **Java 21**.
2. Install **Fabric Loader 0.18.4 or newer** for Minecraft 1.21.11.
3. Install **Fabric API 0.141.4+1.21.11 or newer**.
4. Download `CrPhone-1.1.0-beta.3+mc1.21.11.jar` from the [v1.1.0-beta.3 release](https://github.com/xieryzen/CrPhone/releases/tag/v1.1.0-beta.3).
5. Put the CrPhone JAR in the `mods` folder of every client and in the native Fabric server's `mods` folder.
6. Restart Minecraft and the server.

Every player who communicates through the native server must use the same CrPhone wire protocol. Do not mix this beta with older incompatible beta builds.

### Optional external relay

Use the relay only when the Minecraft server does not have CrPhone installed, or when players need to communicate across separate Minecraft servers.

- Download `CrPhone-Relay-1.1.0-beta.3.jar` from the release page.
- Run it as a standalone Java 21 service.
- Configure TLS, accounts, and client credentials using [`RELAY.md`](RELAY.md).
- Relay users must use matching CrPhone versions and valid relay credentials.

The native Minecraft transport takes priority when the server has CrPhone installed.

## Controls

| Control | Action |
| --- | --- |
| `Z` | Open or close CrPhone |
| Scroll / mouse wheel | Select an app, contact, post, or gallery entry |
| Left click | Open or confirm the selected item |
| Right click | Go back; ends an active call from the call screen |
| Middle click | Toggle phone size |
| `G` | Context action for the current app |
| `R` | Switch rear/selfie POV in Camera or Video Call |
| `Delete` | Delete your feed post, leave a selected group, or end a Video Call |
| `Tab` | Cycle saved contacts while composing a message or photo post |
| `Enter` | Send or confirm text-panel actions |
| `Esc` | Return from a text panel or page |

WASD, jump, sprint, and mouse look remain available while the phone HUD is open. Mouse clicks are captured by the phone while the HUD or text panel is active.

## Using the main apps

### Messages and Contacts

Open **Kontak**, select a player, and left-click to save or remove them. Messages and calls require both players to save each other. The directory includes players who are offline after they have joined the server once. Offline messages appear when the recipient next connects.

Open **Pesan** to message a saved contact. `G` opens message history. The text panel supports normal typing, photo attachments, privacy selection, and contact cycling.

### Groups

Open **Grup** and press `G` to create a group. Select a group and press `G` again to invite a player. The invited player can accept the invitation from **Riwayat** or **Grup**. Left-click a group to open its chat; `Delete` leaves the selected group.

### Camera, gallery, avatar, and feed

Open **Kamera**, press `R` to switch POV, and left-click to capture a photo. The review screen lets you save the photo, post it, send it, retake it, or set it as your avatar.

The local gallery keeps up to 32 photos and records each photo's capture date and Minecraft XYZ coordinates. The gallery is stored on the client, not on the server.

**Feed** supports three privacy modes:

- **Public** — visible to everyone who is not blocked.
- **Kontak saja** — visible to contacts allowed by the server.
- **Private** — visible to the selected contact.

Left-click a feed post to like it. Press `G` to write a comment. You can delete your own selected post with `Delete`.

### Location and Video Call

Open **Peta**, select a saved contact, and left-click to share your current Minecraft XYZ position. Received location messages appear in **Riwayat** and can be viewed on the map. The map is an in-game coordinate view; it is not a web map integration.

To start a **Video Call**, open **Panggil** and select an online saved contact. The recipient receives a ringing screen and can choose **Terima video**. An accepted call sends the in-game POV at 160×90 RGB565 resolution and can send optional mono microphone audio at 16 kHz. Calls start with the microphone muted.

During a call:

- Left-click toggles the microphone.
- `R` switches the rear/selfie game POV.
- The call screen shows the duration timer.
- `Delete` or right-click ends the call.

CrPhone does not use a webcam. A headset is recommended.

## Server data, limits, and privacy

Native server data is stored in `world/crphone/data.bin`. Relay data is stored in the relay service's configured data directory. The client gallery is stored in `config/crphone/`.

Current limits include:

- 128 registered identities per server or relay.
- 64 retained messages per player.
- 64 retained feed posts.
- 64 groups per server.
- 32 comments per post.
- 32 local gallery photos per client account.

Communication is not end-to-end encrypted. A server or relay operator can read stored messages and inspect stored media. Only an accepted caller receives call frames and audio. Do not use CrPhone for sensitive information.

## Development

Requirements: Java 21 and internet access for Fabric/Minecraft dependencies.

```bash
# Build the mod and standalone relay JARs
bash gradlew assemble

# Run the standalone regression tasks
bash gradlew testCalls testUpdates testHub testFeatures relayJar
```

Build outputs are written to `build/libs/`. The release workflow builds with `assemble`, then uploads the mod JAR, relay JAR, and `SHA256SUMS` to GitHub Releases.

Release signing requires the original private key in `~/.config/crphone-sign/owner.pem`; never commit or share that key. See [`CHANGELOG.md`](CHANGELOG.md) and [`RELAY.md`](RELAY.md) for additional details.

## License

CrPhone is released under the MIT license. It is an independent implementation and includes no HandyPhone code or assets.
