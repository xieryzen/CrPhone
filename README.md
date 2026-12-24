# CrPhone — Smartphone untuk Minecraft

**Minecraft Java 1.21.11 · Fabric · v1.1.0-beta.16 · oleh Xiero**

Chat, foto, feed sosial, kontak, peta, dan video call langsung dari dalam game. Gunakan HP sambil berjalan; suara percakapan ditangani oleh Simple Voice Chat.

![Ringkasan CrPhone](docs/previews/beta16/01-overview.png)

**[Unduh Complete ZIP](https://github.com/xieryzen/CrPhone/releases/download/v1.1.0-beta.16/CrPhone-1.1.0-beta.16-Complete.zip) · [Impor Modpack](https://github.com/xieryzen/CrPhone/releases/download/v1.1.0-beta.16/CrPhone-1.1.0-beta.16.mrpack) · [Semua Rilis](https://github.com/xieryzen/CrPhone/releases)**

## Pemasangan

**Syarat:** Minecraft Java 1.21.11, Java 21, Fabric Loader 0.18.4+, Fabric API 0.141.4+1.21.11. Simple Voice Chat Fabric 1.21.11 (paket referensi 2.6.27) diperlukan untuk suara panggilan.

### Client — Modrinth / Prism

1. Unduh file **.mrpack** dan impor ke Modrinth App atau Prism Launcher.
2. Launcher mengunduh dependensi resmi secara otomatis.
3. Jalankan instance, masuk server, tekan **Z**. Tekan **V** untuk pengaturan mic.

### Client — manual / launcher lain

1. Gunakan profil Minecraft **Fabric 1.21.11**.
2. Ekstrak Complete ZIP. Salin JAR CrPhone ke folder `mods` instance.
3. Jalankan `install-dependencies.ps1` (Windows PowerShell) atau `python3 install-dependencies.py` (lintas platform), lalu pilih folder `mods` yang sama. Atau unduh Fabric API dan Simple Voice Chat dari Modrinth secara manual.
4. Hapus versi JAR lama dari folder mods setelah backup, lalu jalankan Minecraft.

### Server — Fabric / Pterodactyl

1. Stop server, backup world/config/mods. Pastikan Java 21 dan Fabric 1.21.11.
2. Upload **CrPhone, Fabric API, Simple Voice Chat** (ketiga JAR) ke `mods/`. Jangan upload ZIP, mrpack, atau JAR relay.
3. Start server. Atur UDP voice chat sesuai `config/voicechat/voicechat-server.properties` (default **24454**); pastikan port tersebut dialokasikan dan terbuka. Restart jika konfigurasi diubah.
4. Semua pemain memakai CrPhone dan versi SVC client/server yang kompatibel (disarankan sama). Uji pesan dan panggilan dua pemain.

> Server tanpa CrPhone membutuhkan relay mandiri untuk komunikasi teks/video; dua client saja tidak cukup. Relay tidak menyediakan audio SVC. Panduan [Relay TLS](RELAY.md). Paper, Forge, NeoForge, Spigot, dan Bedrock tidak didukung.

## Tombol

| Tombol | Fungsi |
|---|---|
| Z | Buka/sembunyikan HP |
| Scroll | Pilih aplikasi / item |
| Klik kiri / kanan | Buka atau konfirmasi / kembali |
| Klik tengah | Ubah ukuran HP |
| G | Aksi tambahan; ganti kualitas saat video call |
| R | Ganti kamera depan/belakang |
| V | Setelan Simple Voice Chat |
| Delete | Akhiri panggilan, hapus postingan atau keluar grup |
| Enter / Tab / Esc | Kirim / ganti tujuan / kembali dari panel teks |

Keybind CrPhone dapat diubah melalui Options → Controls → Key Binds.

## Cara pakai

| Fitur | Langkah cepat |
|---|---|
| Kontak & chat | Buka **Kontak** → saling simpan kontak → **Pesan** → pilih kontak → ketik dan Enter. |
| Video call | **Panggil** → kontak online → teman menerima. R untuk kamera, Delete untuk tutup. Z menyembunyikan HP dan menjeda video tanpa memutus panggilan. |
| Kamera & foto | **Kamera** → R jika ingin selfie → klik kiri → simpan, kirim, posting, ambil ulang, atau jadikan avatar. G membuka galeri. |
| Feed | Klik untuk like, G untuk komentar, Delete untuk hapus postingan sendiri. Privasi: publik, kontak, atau pribadi. |
| Grup | **Grup** → G buat grup → pilih grup dan G undang anggota. |
| Lokasi | **Peta** → pilih kontak → klik untuk kirim koordinat. |
| Notifikasi | Banner HUD muncul saat pesan/foto/panggilan masuk, termasuk ketika HP tertutup. Nama kontak, grup, atau penelepon ditampilkan. |

![Kamera dan notifikasi](docs/previews/beta16/03-camera-notifications.png)

## Kualitas video call

Buka **Tema → G → Video** untuk memilih preset. Saat panggilan berlangsung, tekan **G** untuk mengganti preset; klik tengah untuk mengubah ukuran HP.

| Resolusi | Target FPS |
|---|---:|
| Auto | 360p–1080p / 15–60 |
| 360p | 15 / 30 |
| 480p | 15 / 30 |
| 720p HD | 30 / 60 |
| 1080p Full HD | 30 / 60 |

![Preset dan statistik video](docs/previews/beta16/02-video-quality.png)

- **Auto** menyesuaikan target dengan FPS yang dilaporkan penerima; manual menetapkan batas target pengiriman.
- **RX** = resolusi dan FPS frame yang diterima/didekode; Mbps = bitrate payload masuk; Ping = latensi ke server Minecraft (bukan latensi video). **TX** = profil pengiriman.
- Kamera dan panggilan memenuhi layar HP. FOV target depan 30°, belakang 65° melalui crop digital; foto lokal hingga 1080p landscape (bergantung framebuffer). Tidak ada perekaman video.
- Video memakai Motion JPEG software, crop/resize native dan encoding asinkron. 1080p/60 adalah **target maksimum, bukan jaminan**. Frame dapat diturunkan resolusi atau dilewati. Batas payload hingga 96 KiB/frame (~47 Mbps pada 60 FPS, per arah, belum overhead); Auto disarankan bila jaringan/perangkat terbatas. Belum menggunakan H.264 atau hardware encoder.
- Audio panggilan eksklusif melalui SVC; tanpa SVC/UDP tersambung, video tanpa suara tetap berfungsi.

Ilustrasi di README berdasarkan UI beta.16, bukan screenshot pengujian multiplayer. Angka FPS/ping dan nama dalam ilustrasi adalah contoh.

## File rilis

| File | Kegunaan |
|---|---|
| Complete ZIP | Paket JAR, mrpack, panduan, manifest dan installer dependensi resmi (butuh internet). |
| .mrpack | Impor langsung ke Modrinth atau Prism. |
| CrPhone JAR | Mod client dan server. |
| CrPhone-Relay JAR | Service Java opsional; bukan mod. |
| SHA256SUMS | Verifikasi integritas aset rilis (cocokkan nama file). |
| Source code | Arsip kode sumber, bukan paket siap main. |

## Kendala umum

- **HP tidak terbuka:** pastikan Fabric dan keybind Z tidak konflik.
- **Panggilan tidak muncul:** saling simpan kontak, periksa versi dan server.
- **Voice chat not connected:** cek V, perangkat mic, mute/PTT, dan akses UDP SVC; tes `/voicechat test NAMA_PLAYER`.
- **Video patah:** pilih Auto/360p/30, kurangi shader dan render distance, cek CPU serta bandwidth.
- **Crash setelah update:** jangan gunakan dua versi mod; periksa `logs/latest.log`.

**Update:** backup data server `world/crphone/` dan client `config/crphone/`, stop, ganti JAR, start lagi. Beta dipasang manual; updater stabil membutuhkan manifest Ed25519 yang terverifikasi. SVC dan Fabric API dikelola launcher/installer.

**Privasi:** operator server/relay dapat mengakses data tersimpan; komunikasi bukan end-to-end encrypted. Foto galeri disimpan lokal. CrPhone menggunakan POV Minecraft, bukan webcam.

**Developer:** Java 21, `bash gradlew build`; hasil di `build/libs/`. [Changelog](CHANGELOG.md) · [Lisensi MIT](LICENSE).
