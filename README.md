> **Beta.15:** aplikasi Kamera dan video call fullscreen di layar HP, banner pesan/panggilan di HUD Minecraft, kontrol ringkas, framing otomatis (depan 30°, belakang 65° jika FOV sumber mencukupi). Audio tetap eksklusif melalui Simple Voice Chat. Instal manual dan uji dua pemain.

<p align="center">
  <img src="docs/previews/crphone-hero.png" alt="CrPhone — smartphone Minecraft, target 1080p 60 FPS" width="100%" />
</p>

# CrPhone 1.1.0-beta.15

**CrPhone** adalah mod smartphone untuk **Minecraft Java 1.21.11 + Fabric**. Mod ini menyediakan chat, foto, feed sosial, grup, berbagi lokasi, dan Video Call langsung dari dalam game tanpa item tambahan.

[Unduh Complete ZIP](https://github.com/xieryzen/CrPhone/releases/download/v1.1.0-beta.15/CrPhone-1.1.0-beta.15-Complete.zip) · [Semua rilis](https://github.com/xieryzen/CrPhone/releases) · [Panduan pemasangan](#pemasangan) · [Galeri preview](#galeri-preview)

> Versi beta oleh **Xiero**. Gunakan paket Complete untuk pemasangan pertama; semua pemain dan server harus memakai versi yang sama.

## Fitur

- Chat pribadi dan pesan offline.
- Banner di bagian atas HUD Minecraft untuk pesan/foto baru (nama kontak atau grup) dan panggilan masuk (nama penelepon), termasuk ketika HP ditutup. Riwayat chat tidak memicu banner. Panggilan masuk mendapat prioritas.
- Kontak online/offline dengan sistem simpan kontak dua arah.
- Chat grup dengan undangan dan opsi keluar grup.
- Feed foto: publik, kontak, atau pribadi.
- Like, komentar, indikator sedang mengetik, dan blokir kontak.
- Kamera POV belakang/selfie, galeri lokal, tanggal foto, koordinat XYZ, dan avatar.
- Berbagi lokasi Minecraft dan peta pin di dalam game.
- **Video Call** dengan dering, terima/tolak, POV game, audio, timer, riwayat panggilan, dan audio percakapan eksklusif melalui Simple Voice Chat.
- Empat tema tampilan, pengaturan volume speaker, dan mode kualitas video.

## Galeri preview

Berikut 14 contoh layar CrPhone dalam tujuh panel, dirender sebagai **ilustrasi UI berdasarkan kode beta.10**. Nama pemain, foto, lokasi, dan angka FPS adalah contoh. Bukan screenshot pengujian multiplayer; tampilan font dan hasil render dalam game dapat berbeda.

![HUD dan daftar kontak](docs/previews/01-hud-dan-kontak.png)

![Video call dan pengaturan kualitas](docs/previews/02-video-dan-kualitas.png)

![Kamera belakang dan selfie](docs/previews/03-kamera-dan-selfie.png)

![Hasil foto dan galeri lokal](docs/previews/04-foto-dan-galeri.png)

![Pesan pribadi dan feed sosial](docs/previews/05-pesan-dan-feed.png)

![Chat grup dan peta koordinat](docs/previews/06-grup-dan-peta.png)

![Tema dan riwayat pesan](docs/previews/07-tema-dan-riwayat.png)

<details>
<summary>Preview HUD versi awal</summary>

![Preview HUD versi awal CrPhone](CrPhone-preview.png)

</details>

## Pemasangan

### Persyaratan dan kompatibilitas

| Komponen | Versi |
|---|---|
| Minecraft | Java Edition 1.21.11 |
| Java | 21 |
| Fabric Loader | 0.18.4 atau lebih baru |
| Fabric API | 0.141.4+1.21.11 |
| Simple Voice Chat | 2.6.27 (referensi paket; wajib untuk suara panggilan) |

Tidak mendukung Bedrock, Forge, NeoForge, Paper atau Spigot sebagai mod server. Server publik tanpa CrPhone membutuhkan relay yang dikelola sendiri untuk fitur komunikasi; memasang mod di dua client saja tidak cukup.

### Client — pemasangan paling mudah

1. Download **CrPhone-1.1.0-beta.15-Complete.zip** dari [Releases](https://github.com/xieryzen/CrPhone/releases/tag/v1.1.0-beta.15).
2. Ekstrak ZIP. Di Modrinth App pilih tambah instance → impor file lokal, atau di Prism Launcher pilih Add Instance → Import.
3. Pilih file `CrPhone-1.1.0-beta.15.mrpack`. Launcher mengambil Fabric Loader, Fabric API, dan Simple Voice Chat dari sumber resmi melalui internet.
4. Jalankan instance, masuk ke server, tekan **Z** untuk membuka HP.
5. Jika memakai Simple Voice Chat, tekan **V** untuk membuka pengaturan mic, pilih perangkat input/output dan selesaikan pengaturan awal. Keybind dapat diubah di Options → Controls.

### Client — pemasangan manual

1. Pasang Java 21 dan Fabric Loader untuk 1.21.11 di launcher.
2. Ekstrak Complete.zip; salin JAR CrPhone ke folder `mods` instance (bukan folder ZIP).
3. Jalankan `install-dependencies.ps1` di PowerShell Windows, atau `python3 install-dependencies.py` pada Linux/macOS/Windows dengan Python. Masukkan lokasi folder mods yang sama. Script mengunduh Fabric API dan Simple Voice Chat serta memverifikasi SHA-512; tidak menghapus versi lama.
4. Jika terdapat JAR versi lama dari ketiga mod, backup lalu keluarkan dari folder mods sebelum startup. Jangan memasang dua versi mod sekaligus.
5. Jalankan Minecraft dengan profil Fabric. Jika tidak ingin menggunakan script, unduh dependensi versi di atas secara manual dari Modrinth.

### Server Fabric / Pterodactyl

1. Stop server dan backup folder world, config, serta mods.
2. Pastikan server menjalankan Fabric Loader 0.18.4+ untuk Minecraft Java 1.21.11 dan Java 21.
3. Masukkan JAR CrPhone, Fabric API dan Simple Voice Chat ke folder `mods/` server. Dependensi dapat diambil melalui installer ZIP di komputer lokal lalu diunggah, atau dijalankan dengan Python pada server yang memiliki akses internet.
4. Start server; Simple Voice Chat membuat konfigurasi di `config/voicechat/voicechat-server.properties`. Pastikan port UDP yang ditentukan di sana (default 24454) dapat dijangkau. Pada Pterodactyl, minta admin node menambahkan alokasi dan membuka port UDP tersebut; port Minecraft TCP tidak menggantikan UDP.
5. Restart jika konfigurasi diubah. Semua pemain menggunakan versi CrPhone dan SVC yang sesuai. Tidak perlu menginstal JAR relay bila CrPhone dipasang di server.
6. Tes dua pemain: saling tambah kontak, kirim pesan, foto, lalu video call dan uji mic. Jika suara tidak masuk, periksa pengaturan mic, izin aplikasi, dan konektivitas UDP.

### Upgrade dan rollback

Stop server/client, backup data, ganti JAR lama dengan versi baru, lalu start kembali. Backup data server berada di folder world/crphone dan data client di config/crphone. Jangan downgrade tanpa backup. Untuk beta.12, lakukan upgrade manual. Updater bawaan hanya menerima manifest Ed25519 versi stabil yang terverifikasi; dependensi Fabric API/SVC tetap dikelola melalui launcher atau installer. Jangan mengandalkan auto-update untuk menambah dependensi yang belum terpasang.

## Transport komunikasi

### Relay eksternal, opsional

Gunakan relay jika server Minecraft tidak memasang CrPhone atau pemain berasal dari server yang berbeda.

1. Download `CrPhone-Relay-1.1.0-beta.15.jar` dari halaman Release.
2. Jalankan sebagai service Java 21 terpisah.
3. Atur TLS, akun, dan kredensial sesuai [`RELAY.md`](RELAY.md).

Jika CrPhone terpasang di server Fabric, transport server native akan dipakai lebih dulu.

### Audio panggilan: Simple Voice Chat

CrPhone hanya memakai audio percakapan **Simple Voice Chat** agar mic, Opus, jitter buffer, UDP, dan playback ditangani oleh SVC. Pasang Simple Voice Chat pada semua client dan server, lalu buka port UDP voice chat sesuai konfigurasi server (umumnya `24454`).

Saat SVC tersambung, tombol mic CrPhone mengikuti mute atau push-to-talk Simple Voice Chat. Jika SVC tidak tersedia atau UDP tidak tersambung, suara percakapan dinonaktifkan; video, pesan, foto dan dering lokal tetap berfungsi. Relay eksternal tidak mendukung audio panggilan SVC. Gunakan rilis SVC Fabric yang dibuat khusus untuk Minecraft 1.21.11, dengan versi client dan server yang kompatibel (disarankan sama). Bridge dikompilasi terhadap API 2.6.0; tes simulasi routing lulus untuk API 2.6.0, 2.6.13, 2.6.19, 2.6.20, 2.6.24, 2.6.25, dan 2.6.27 serta API yang tertanam dalam 23 JAR Fabric 1.21.11 (mod 2.6.6–2.6.28). Ini bukan uji audio multiplayer langsung; versi client/server SVC harus kompatibel dan disarankan sama.

## Kamera HD dan kualitas Video Call

Aplikasi Kamera menampilkan preview langsung dari tepi ke tepi layar HP (portrait), dengan crop tengah tanpa distorsi. Kontrol foto, balik kamera dan galeri tetap berada di atas preview. Foto yang disimpan tetap berformat landscape 16:9; sisi yang terpotong di preview masih dapat terlihat pada hasil foto.

Kamera depan menargetkan FOV vertikal 30° dan belakang 65° melalui crop digital pada preview, foto dan video yang dikirim. Nilai FOV gameplay tidak diubah. Bila FOV Minecraft yang sedang dirender lebih sempit, CrPhone tidak bisa memperlebar gambar; crop juga tidak menambah detail asli. Peralihan perspektif depan/belakang Minecraft masih mengikuti mekanisme yang sudah ada dan dipulihkan saat kamera ditutup. Hint kontrol kamera/panggilan diperkecil dan tombol balik kamera mengikuti keybind.

Saat panggilan tersambung, video lawan memenuhi layar HP CrPhone. Gambar dipotong dari tengah (tanpa diregangkan) agar sesuai layar portrait, dengan preview kamera sendiri, indikator koneksi, timer, kualitas video, dan kontrol panggilan di atas video.

Foto lokal JPEG hingga 1920×1080 (dibatasi resolusi framebuffer asli), tersimpan di galeri dan diekspor ke `config/crphone/photos` ketika memilih Simpan. Foto yang dibagikan dikompresi adaptif sesuai batas paket 128 KiB. Tidak ada perekaman video.

| Mode video | Batas resolusi | Target FPS |
|---|---:|---:|
| Auto (default) | 480p–1080p | 30–60 |
| Performance | 480p | 30 |
| Balanced | 720p | 30 |
| High | 720p | 60 |
| Ultra | 1080p | 60 |

Buka HP → Tema → tekan **G** untuk Setelan → scroll ke Video → klik kiri untuk mengganti mode. Mode tersimpan di `config/crphone/video-mode.txt`. Layar panggilan menunjukkan resolusi dan perkiraan FPS video masuk yang benar-benar diterima dan didekode. Auto menyesuaikan profil dari umpan balik FPS penerima; setelah dua laporan buruk menurunkan profil, setelah empat laporan baik mencoba naik. Mode manual menetapkan target maksimum, tetapi frame yang tidak muat dalam anggaran paket dapat diperkecil atau dilewati. Pipeline Motion JPEG memakai encoder software asinkron dengan maksimal satu frame encoding dan decoding aktif, tanpa H.264/hardware encoding. Frame video dibatasi 48 KiB; pada 60 FPS batas teoritis sekitar 23,6 Mbps per arah di luar overhead. FPS aktual bergantung pada FPS game, CPU/GPU, shader, ping, dan kapasitas koneksi/server. 1080p/60 bukan jaminan berkelanjutan. Jika lag, pilih Balanced atau Performance, nonaktifkan shader berat atau turunkan render distance.

## Kontrol

| Tombol | Fungsi |
| --- | --- |
| `Z` | Buka/tutup CrPhone |
| Scroll / roda mouse | Pilih aplikasi atau item |
| Klik kiri | Buka atau konfirmasi |
| Klik kanan | Kembali; menyembunyikan HP dari layar call tanpa memutus panggilan |
| Klik tengah | Ubah ukuran phone |
| `G` | Aksi tambahan sesuai aplikasi |
| `R` | Ganti kamera belakang/selfie |
| `Delete` | Hapus postingan, keluar grup, atau akhiri Video Call |
| `Tab` | Ganti kontak saat menulis pesan/postingan |
| `Enter` | Kirim atau konfirmasi |
| `Esc` | Kembali dari panel teks/halaman |

HUD dapat digunakan sambil berjalan, melompat, sprint, dan melihat sekeliling. Saat panel teks dibuka, gerakan berhenti agar pengetikan lebih mudah.

## Cara memakai fitur utama

### Kontak dan chat

Buka **Kontak**, pilih pemain, lalu klik kiri untuk menyimpan atau menghapus kontak. Pesan dan panggilan hanya bisa dilakukan jika kedua pemain menyimpan satu sama lain. Buka **Pesan** untuk memulai chat; pesan offline akan diterima saat pemain kembali online.

### Grup

Buka **Grup**, tekan `G` untuk membuat grup, pilih grup, lalu tekan `G` lagi untuk mengundang pemain. Undangan dapat diterima dari **Riwayat** atau **Grup**. Klik kiri grup untuk membuka chat dan tekan `Delete` untuk keluar.

### Kamera, galeri, dan feed

Buka **Kamera**, tekan `R` untuk mengganti POV, lalu klik kiri untuk mengambil foto. Hasil foto dapat disimpan, dikirim, diposting, diulang, atau dijadikan avatar. Galeri menyimpan maksimal 32 foto di client.

Feed mendukung tiga privasi: **Publik**, **Kontak saja**, dan **Pribadi**. Klik postingan untuk like, tekan `G` untuk komentar, dan tekan `Delete` untuk menghapus postingan milik sendiri.

### Peta dan Video Call

Di **Peta**, pilih kontak tersimpan lalu klik kiri untuk membagikan posisi XYZ. Lokasi yang diterima muncul di **Riwayat** dan dapat dilihat sebagai pin di peta.

Untuk **Video Call**, buka **Panggil** dan pilih kontak online. Penerima akan melihat layar berdering dan dapat memilih **Terima video**. Jika Simple Voice Chat aktif, gunakan mute atau push-to-talk SVC untuk mic. Tanpa SVC, suara percakapan tidak tersedia. `R` mengganti POV, sedangkan `Delete` mengakhiri panggilan. `Z` atau klik kanan menyembunyikan HP tanpa memutus panggilan; video dijeda sampai HP dibuka lagi.

CrPhone memakai POV game, bukan webcam. Headset disarankan. Klik Panggil sekali; tunggu sampai teman menerima. Kamera baru aktif saat tersambung. Jika server tidak merespons, akan muncul pesan kesalahan. Untuk tes koneksi SVC jalankan `/voicechat test NAMA_PLAYER`.

## Data dan privasi

- Data server native: `world/crphone/data.bin`.
- Data relay: folder data relay yang dikonfigurasi.
- Galeri client: folder `config/crphone/`.
- Batas utama: 128 identitas, 64 pesan per pemain, 64 postingan, 64 grup, 32 komentar per postingan, dan 32 foto galeri per akun.
- Komunikasi tidak menggunakan enkripsi end-to-end. Operator server/relay dapat membaca data yang tersimpan.

## Release dan development

Download terbaru: [CrPhone v1.1.0-beta.15](https://github.com/xieryzen/CrPhone/releases/tag/v1.1.0-beta.15).

### Arti setiap file pada Releases

| File | Kegunaan |
|---|---|
| `CrPhone-1.1.0-beta.15-Complete.zip` | **Pilihan utama:** paket instalasi, JAR, modpack, manifest dependensi, panduan dan installer. Ekstrak dahulu; membutuhkan internet untuk dependensi. |
| `CrPhone-1.1.0-beta.15.mrpack` | Impor langsung melalui Modrinth App/Prism Launcher; tidak perlu diekstrak. |
| `CrPhone-1.1.0-beta.15+mc1.21.11.jar` | Mod inti untuk folder mods client dan server Fabric. |
| `CrPhone-Relay-1.1.0-beta.15.jar` | Service relay mandiri Java 21 opsional. Jangan masukkan ke mods. |
| `SHA256SUMS` | Daftar hash SHA-256 aset rilis; bukan mod. |
| Source code (zip / tar.gz) | Arsip kode sumber otomatis GitHub untuk developer; bukan paket siap main. |

Isi Complete.zip: JAR utama, .mrpack, `INSTALL.txt` (panduan), `dependencies.json` (URL resmi dan hash dependensi), `install-dependencies.ps1` (Windows) dan `install-dependencies.py` (lintas platform). File JAR dependensi tidak didistribusikan ulang; installer atau launcher mengunduhnya.

Verifikasi file rilis: di PowerShell jalankan `Get-FileHash .\CrPhone-1.1.0-beta.15-Complete.zip -Algorithm SHA256`; di Linux jalankan `sha256sum CrPhone-1.1.0-beta.15-Complete.zip`. Cocokkan nilai dengan SHA256SUMS. Hash mendeteksi perubahan file, bukan pengganti pemeriksaan sumber.

### Troubleshooting

- **HP tidak terbuka:** pastikan Fabric aktif dan tidak ada konflik tombol Z; cek Options → Controls → CrPhone.
- **Kontak/panggilan tidak muncul:** kedua pemain harus saling menyimpan kontak dan server harus memasang CrPhone, atau gunakan relay resmi yang dikonfigurasi sendiri.
- **Mic tidak bekerja:** cek V, input/output, mute/PTT, UDP server. Jika SVC tidak tersambung, suara percakapan dinonaktifkan.
- **Video patah-patah:** gunakan Auto/Balanced/Performance, kurangi shader; pastikan bandwidth dan FPS game mencukupi.
- **Crash saat startup:** periksa versi Java, Fabric, Minecraft, Fabric API dan duplikasi JAR; cek logs/latest.log.

Untuk development, gunakan Java 21:

```bash
bash gradlew assemble
bash gradlew testCalls testUpdates testHub testFeatures testAudio testMedia testVoicechatBridge relayJar
```

Output berada di `build/libs/`. Lihat [`CHANGELOG.md`](CHANGELOG.md) dan [`RELAY.md`](RELAY.md) untuk detail tambahan.

## Lisensi

CrPhone menggunakan lisensi MIT dan tidak memakai kode atau aset HandyPhone.


