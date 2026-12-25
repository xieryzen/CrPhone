<div align="center">

# CrPhone
**Smartphone dalam Minecraft Java**

Chat · Kamera · Video Call · Feed · Kontak · Grup · Peta

Minecraft **1.21.11** · Fabric · **v1.1.0** · Dibuat oleh **Xiero**

<a href="https://github.com/xieryzen/CrPhone/releases/download/v1.1.0/CrPhone-1.1.0-Complete.zip"><img src="docs/tutorials/buttons/complete.png" alt="Unduh Complete ZIP" height="38"></a>
<a href="https://github.com/xieryzen/CrPhone/releases/download/v1.1.0/CrPhone-1.1.0.mrpack"><img src="docs/tutorials/buttons/modpack.png" alt="Unduh Modpack" height="38"></a>
<a href="https://github.com/xieryzen/CrPhone/releases"><img src="docs/tutorials/buttons/releases.png" alt="Semua rilis" height="38"></a>

<a href="#pemasangan"><img src="docs/tutorials/buttons/install.png" alt="Pemasangan" height="30"></a>
<a href="#tutorial-hp"><img src="docs/tutorials/buttons/usage.png" alt="Tutorial HP" height="30"></a>
<a href="#video-dan-mikrofon"><img src="docs/tutorials/buttons/quality.png" alt="Video dan mikrofon" height="30"></a>
<a href="#bantuan"><img src="docs/tutorials/buttons/troubleshoot.png" alt="Bantuan" height="30"></a>

</div>

> **Cara membaca tutorial:** GIF diputar otomatis dan berulang. Ikuti tombol yang disorot, lalu lihat perubahan menu. GIF merupakan simulasi UI berdasarkan kode beta.16, bukan rekaman gameplay; nama pemain, statistik dan contoh koordinat hanya ilustrasi.

## Pemasangan

**Syarat:** Minecraft Java 1.21.11 · Java 21 · Fabric Loader 0.18.4+ · Fabric API 0.141.4+1.21.11. Simple Voice Chat Fabric 1.21.11 (referensi 2.6.27) diperlukan untuk suara.

### 01 · Client via Modrinth / Prism (paling mudah)

Unduh **.mrpack**, impor ke launcher, tunggu dependensi selesai, lalu Play.

![GIF impor modpack dan menjalankan instance](docs/tutorials/01-import.gif)

### 02 · Client manual / launcher lain

Gunakan profil Fabric 1.21.11. Ekstrak Complete ZIP, salin CrPhone JAR ke folder `mods` instance. Jalankan `install-dependencies.ps1` di PowerShell atau `python3 install-dependencies.py`; pilih folder mods yang sama. Hapus JAR versi lama setelah backup. Alternatif: unduh Fabric API dan SVC dari Modrinth secara manual.

![GIF memasang mod dan dependensi secara manual](docs/tutorials/02-manual.gif)

### 03 · Server Fabric / Pterodactyl

Stop dan backup server → upload **CrPhone, Fabric API, Simple Voice Chat** JAR ke `mods/` → start. Cocokkan UDP (default **24454**) di `config/voicechat/voicechat-server.properties` dengan alokasi/firewall server; restart bila diubah. Semua pemain harus memasang versi kompatibel, disarankan sama.

![GIF stop, backup, upload tiga JAR, start, dan konfigurasi port](docs/tutorials/03-server.gif)

> Jangan upload ZIP, mrpack atau relay JAR ke mods. Server vanilla tanpa CrPhone membutuhkan [relay mandiri](RELAY.md) untuk teks/video; dua client saja tidak cukup. Relay tidak menyediakan audio SVC. Paper, Forge, NeoForge, Spigot dan Bedrock tidak didukung.

## Tutorial HP

### 04 · Buka HP, pilih aplikasi, dan bergerak

**Z** membuka/menyembunyikan HP. Gulir mouse untuk memilih, klik kiri untuk konfirmasi, klik kanan untuk kembali. Klik tengah mengubah ukuran HP. WASD tetap bisa digunakan ketika HUD HP terbuka (kecuali saat mengetik).

![GIF buka HP, scroll, klik, ubah ukuran, sembunyikan](docs/tutorials/04-controls.gif)

### 05 · Tambah kontak

Buka Kontak → pilih pemain → klik kiri untuk simpan. Agar dapat chat dan panggilan, kedua pemain saling menyimpan kontak. Klik lagi untuk menghapus; G pada kontak tersimpan mengubah status blokir.

![GIF menyimpan kontak](docs/tutorials/05-contacts.gif)

### 06 · Kirim pesan dan lihat riwayat

Pesan → pilih kontak → ketik → Enter. Tekan G di aplikasi Pesan untuk Riwayat; G pada foto diterima untuk menyimpan.

![GIF membuat pesan dan membuka riwayat](docs/tutorials/06-messages.gif)

### 07 · Panggilan video

Panggil → pilih kontak online → penerima memilih **Terima video**. R mengganti kamera, G mengganti kualitas, Delete mengakhiri. Z menyembunyikan HP dan menjeda video tanpa memutus panggilan.

![GIF memanggil, menerima, membalik kamera, mengganti kualitas dan mengakhiri](docs/tutorials/07-call.gif)

### 08 · Kamera, selfie, dan galeri

Kamera → R untuk berganti depan/belakang → klik kiri untuk memotret. Pilih Simpan galeri, Posting foto, Kirim ke kontak, Ambil ulang, atau Jadikan avatar. Tekan G dari Kamera untuk Galeri.

![GIF mengambil selfie, menyimpan dan membuka galeri](docs/tutorials/08-camera.gif)

### 09 · Bagikan foto dan atur privasi

Galeri → pilih foto → klik kiri untuk posting atau G untuk kirim pribadi. Gulir untuk privasi (publik, kontak, pribadi); Tab mengganti tujuan bila diperlukan. Ketik caption lalu Enter.

![GIF posting foto, memilih privasi, dan mengirim ke kontak](docs/tutorials/09-share.gif)

### 10 · Like, komentar, dan hapus postingan

Feed → gulir antar postingan. Klik kiri untuk like postingan orang lain, G untuk komentar lalu Enter. Delete hanya menghapus postingan sendiri.

![GIF interaksi feed](docs/tutorials/10-feed.gif)

### 11 · Buat grup dan undang teman

Grup → G saat belum ada grup → ketik nama → Enter. Pilih grup → G untuk mengundang → ketik nama pemain → Enter. Penerima memilih undangan untuk bergabung; klik grup untuk chat. Delete untuk keluar.

![GIF membuat grup, undangan, dan chat](docs/tutorials/11-groups.gif)

### 12 · Kirim lokasi

Peta → pilih kontak → klik kiri untuk mengirim koordinat XYZ. Penerima membuka Pesan → G (Riwayat) → pilih lokasi → klik kiri.

![GIF berbagi dan membuka koordinat](docs/tutorials/12-map.gif)

### 13 · Notifikasi dan keybind

Banner pesan/foto/panggilan muncul di layar Minecraft, termasuk ketika HP tertutup. Ubah tombol di **Options → Controls → Key Binds → CrPhone**.

![GIF notifikasi dan mengganti keybind](docs/tutorials/15-notifications.gif)

## Video dan mikrofon

### 14 · Tema, setelan, dan kualitas video

Buka Tema → pilih warna dengan scroll dan klik. Tekan G dari Tema untuk Setelan → Video → scroll dan klik preset. Saat panggilan, G langsung mengganti preset.

![GIF mengubah tema, membuka setelan, dan memilih 1080p 60 FPS](docs/tutorials/13-settings.gif)

| Resolusi | Target FPS |
|---|---|
| Auto | 360p–1080p / 15–60 |
| 360p / 480p | 15 / 30 |
| 720p / 1080p | 30 / 60 |

**1080p/60 adalah target maksimum, bukan jaminan.** Auto menyesuaikan target menurut FPS yang dilaporkan penerima. RX menunjukkan resolusi/FPS hasil decode, Mbps bitrate masuk, Ping latensi server Minecraft, TX profil pengiriman. Kamera memenuhi layar HP; FOV target depan 30°, belakang 65° melalui crop digital; foto lokal hingga 1080p landscape (tergantung framebuffer). Tidak ada perekaman video. Motion JPEG software, crop/resize native, encoding asinkron; batas 96 KiB/frame (~47 Mbps pada 60 FPS per arah, belum overhead). Belum memakai H.264/hardware encoder. Gunakan Auto jika perangkat/jaringan terbatas.

### 15 · Mikrofon dan suara

Tekan **V** → atur input mic, output, volume serta mode aktivasi/PTT di Simple Voice Chat. Audio panggilan eksklusif melalui SVC; tanpa SVC terhubung, video tanpa suara tetap berfungsi.

![GIF pengaturan mikrofon Simple Voice Chat](docs/tutorials/14-mic.gif)

### 16 · Volume dering, blokir, avatar, dan keluar grup

Tema → G → Setelan → pilih Volume dering dan klik (atau G langsung). Kontak → pilih kontak tersimpan → G untuk blokir/buka blokir. Ambil foto → Jadikan avatar untuk memperbarui profil. Grup → pilih grup → Delete untuk keluar.

![GIF volume dering, blokir kontak, avatar, keluar grup](docs/tutorials/16-extra.gif)

## Tombol cepat

| Tombol | Fungsi |
|---|---|
| Z | Buka/sembunyikan HP |
| Scroll | Pilih aplikasi atau item |
| Klik kiri / kanan | Konfirmasi / kembali |
| Klik tengah | Ubah ukuran HP |
| G | Aksi tambahan / kualitas video call |
| R | Ganti kamera |
| V | Setelan Simple Voice Chat |
| Delete | Akhiri panggilan / hapus post sendiri / keluar grup |
| Enter / Tab / Esc | Kirim / ganti tujuan / kembali dari panel teks |

## File rilis

| File | Kegunaan |
|---|---|
| Complete ZIP | JAR, mrpack, manifest, panduan dan installer dependensi resmi (internet diperlukan). |
| .mrpack | Impor melalui Modrinth/Prism. |
| CrPhone JAR | Mod client dan server. |
| CrPhone-Relay JAR | Service Java mandiri opsional; bukan mod. |
| SHA256SUMS | Verifikasi integritas aset berdasarkan nama file. |
| Source code | Kode sumber, bukan paket siap main. |

## Bantuan

| Kendala | Solusi |
|---|---|
| HP tidak terbuka | Cek Fabric, keybind Z dan konflik mod. |
| Panggilan tidak muncul | Saling simpan kontak, cek versi dan koneksi server. |
| Voice chat not connected | Cek V, mic, mute/PTT, UDP; tes `/voicechat test NAMA_PLAYER`. |
| Video patah | Pilih Auto/360p/30, kurangi shader/render distance, cek CPU dan bandwidth. |
| Crash setelah update | Hapus duplikat JAR; cek `logs/latest.log`. |

**Update:** backup `world/crphone/` server dan `config/crphone/` client; stop, ganti JAR, start. Rilis stabil mendukung unduh pembaruan dari GitHub dan verifikasi Ed25519 + SHA-256, backup JAR, lalu instal saat shutdown normal agar aktif pada startup berikutnya. Untuk mematikan updater, buat file `config/crphone/disable-updates`. Jika pembaruan gagal, lakukan penggantian JAR manual. Fabric API dan SVC dikelola launcher/installer.

**Privasi:** operator server/relay dapat mengakses data tersimpan; komunikasi bukan end-to-end encrypted. Foto galeri disimpan lokal. CrPhone memakai POV Minecraft, bukan webcam.

**Developer:** Java 21 · `bash gradlew build` → `build/libs/` · [Changelog](CHANGELOG.md) · [Lisensi MIT](LICENSE).
