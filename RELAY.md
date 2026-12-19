# CrPhone public-server relay
Relay is only needed when the Minecraft server lacks CrPhone server-side. It runs on a separate VPS or container with Java 21 and a publicly reachable TCP port. A DNS hostname and valid certificate for it are required. Do not expose the test certificate or use it in production. The mod checks certificate trust and hostname. Relay uses ordinary TLS over TCP, not HTTP or WebSocket.

## Setup (Linux)
1. Place CrPhone-Relay-1.1.0-beta.1.jar in an installation directory owned by an unprivileged service account. Create a data directory and account file with restricted permissions.
2. Obtain a TLS certificate for the hostname, e.g. a certificate from your normal ACME provider. Convert the PEM chain/key into a PKCS#12 keystore (password prompted). Keep private key and keystore restricted:
   ```bash
   openssl pkcs12 -export -in fullchain.pem -inkey privkey.pem -out relay.p12 -name crphone
   chmod 600 relay.p12
   ```
3. Provision each player, run from the install directory. This generates a random 256-bit token. Share each player's token privately; never post it in a public Discord channel. The server saves only its SHA-256 digest.
   ```bash
   umask 077
   java -jar CrPhone-Relay-1.1.0-beta.1.jar account accounts.properties Fahs
   java -jar CrPhone-Relay-1.1.0-beta.1.jar account accounts.properties Friend
   ```
4. Start relay as the service user, replacing the placeholder password with the PKCS#12 password, and restrict config permissions. Avoid putting a real secret in shell history; use a restricted Java argfile instead:
   ```
   -Djavax.net.ssl.keyStore=/opt/crphone/relay.p12
   -Djavax.net.ssl.keyStorePassword=YOUR_KEYSTORE_PASSWORD
   -jar
   /opt/crphone/CrPhone-Relay-1.1.0-beta.1.jar
   /opt/crphone/data
   /opt/crphone/accounts.properties
   24454
   ```
   Save as `/opt/crphone/relay.args` with chmod 600. Start: `java @/opt/crphone/relay.args`. Allow TCP 24454 on the firewall. Run under a supervisor such as systemd (example below). Restart when certificate renewed.
5. Both client players install the mod and Fabric API. Join a world once to generate config/crphone/relay.properties. Close Minecraft, modify that file:
   ```properties
   enabled=true
   host=phone.example.com
   port=24454
   username=Fahs
   token=PRIVATE_TOKEN_FROM_STEP_3
   ```
   Each player uses their own account. Launch Minecraft; open a server where client mods are allowed. Status in HP shows relay. Add each other in Contacts once connected. Text, photos, voice/video calls use the relay even across different Minecraft servers.
6. Delete the account's line from accounts.properties to revoke future login; restart relay to terminate existing sessions. Backup data.bin securely. There is no public relay bundled or preconfigured; it must be hosted.

## Example systemd service
```ini
[Unit]
Description=CrPhone TLS relay
After=network-online.target
Wants=network-online.target
[Service]
User=crphone
Group=crphone
WorkingDirectory=/opt/crphone
ExecStart=/usr/bin/java @/opt/crphone/relay.args
Restart=on-failure
RestartSec=5
NoNewPrivileges=true
PrivateTmp=true
ProtectSystem=strict
ProtectHome=true
ReadWritePaths=/opt/crphone/data
[Install]
WantedBy=multi-user.target
```
Create the service user and data folder with appropriate ownership before enabling. This service should only be deployed to a host the operator controls and has secured.
