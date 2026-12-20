# CrPhone 1.1.0-beta.9

**CrPhone** adalah mod smartphone untuk **Minecraft Java 1.21.11 + Fabric**. Mod ini menyediakan chat, foto, feed sosial, grup, berbagi lokasi, dan Video Call langsung dari dalam game tanpa item tambahan.

![Preview tampilan CrPhone](CrPhone-preview.png)

*Preview tampilan HUD CrPhone di dalam Minecraft.*

> Ini adalah versi **beta**. Instalasi dilakukan secara manual dari halaman Release.

## Fitur

- Chat pribadi dan pesan offline.
- Kontak online/offline dengan sistem simpan kontak dua arah.
- Chat grup dengan undangan dan opsi keluar grup.
- Feed foto: publik, kontak, atau pribadi.
- Like, komentar, indikator sedang mengetik, dan blokir kontak.
- Kamera POV belakang/selfie, galeri lokal, tanggal foto, koordinat XYZ, dan avatar.
- Berbagi lokasi Minecraft dan peta pin di dalam game.
- **Video Call** dengan dering, terima/tolak, POV game, audio, timer, riwayat panggilan, dan integrasi opsional Simple Voice Chat.
- Empat tema tampilan dan pengaturan volume speaker.

## Pemasangan

Paket Complete.zip: ekstrak dan impor file .mrpack dalam Modrinth App atau Prism Launcher; Fabric API dan Simple Voice Chat 2.6.27 diunduh dari Modrinth dan diverifikasi dengan hash. Paket juga berisi JAR CrPhone dan panduan instalasi manual. Server tetap perlu memasang mod yang sama serta membuka UDP Simple Voice Chat (default 24454).

### Client dan server Fabric

1. Install **Java 21**.
2. Install **Fabric Loader 0.18.4 atau lebih baru** untuk Minecraft 1.21.11.
3. Install **Fabric API 0.141.4+1.21.11 atau lebih baru**.
4. Download `CrPhone-1.1.0-beta.9+mc1.21.11.jar` dari [GitHub Release](https://github.com/xieryzen/CrPhone/releases/tag/v1.1.0-beta.9).
5. Masukkan JAR ke folder `mods` semua client dan server Fabric.
6. Jalankan ulang Minecraft dan server.

Semua pemain yang ingin berkomunikasi harus memakai versi CrPhone yang sama. Jangan mencampur versi beta lama dengan `beta.9`.

### Relay eksternal, opsional

Gunakan relay jika server Minecraft tidak memasang CrPhone atau pemain berasal dari server yang berbeda.

1. Download `CrPhone-Relay-1.1.0-beta.9.jar` dari halaman Release.
2. Jalankan sebagai service Java 21 terpisah.
3. Atur TLS, akun, dan kredensial sesuai [`RELAY.md`](RELAY.md).

Jika CrPhone terpasang di server Fabric, transport server native akan dipakai lebih dulu.

### Simple Voice Chat, opsional

CrPhone dapat memakai audio **Simple Voice Chat** agar mic, Opus, jitter buffer, UDP, dan playback ditangani oleh SVC. Pasang Simple Voice Chat pada semua client dan server, lalu buka port UDP voice chat sesuai konfigurasi server (umumnya `24454`).

Saat SVC tersambung, tombol mic CrPhone mengikuti mute atau push-to-talk Simple Voice Chat. Jika SVC tidak tersedia atau UDP tidak tersambung, CrPhone otomatis memakai audio fallback bawaannya.

## Kamera HD
Foto lokal JPEG hingga 1920×1080 (dibatasi resolusi framebuffer asli), disimpan di galeri dan diekspor ke config/crphone/photos saat memilih Simpan. Foto yang dikirim melalui server dikompresi adaptif karena batas wire2 128 KiB. Video call menangkap hingga 1080p, target hingga 20 FPS dengan JPEG adaptif dan decode resolusi asli; detail dan FPS nyata bergantung perangkat, shader, dan jaringan. Preview kamera lokal ringan. Tidak ada rekaman video. Gunakan semua client/server beta.9, jangan downgrade galeri baru.

## Kontrol

| Tombol | Fungsi |
| --- | --- |
| `Z` | Buka/tutup CrPhone |
| Scroll / roda mouse | Pilih aplikasi atau item |
| Klik kiri | Buka atau konfirmasi |
| Klik kanan | Kembali; mengakhiri panggilan dari layar call |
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

Untuk **Video Call**, buka **Panggil** dan pilih kontak online. Penerima akan melihat layar berdering dan dapat memilih **Terima video**. Jika Simple Voice Chat aktif, gunakan mute atau push-to-talk SVC untuk mic. Tanpa SVC, panggilan dimulai dengan mikrofon mute dan klik kiri mengaktifkan atau mematikannya. `R` mengganti POV, sedangkan klik kanan atau `Delete` mengakhiri panggilan.

CrPhone memakai POV game, bukan webcam. Headset disarankan.

## Data dan privasi

- Data server native: `world/crphone/data.bin`.
- Data relay: folder data relay yang dikonfigurasi.
- Galeri client: folder `config/crphone/`.
- Batas utama: 128 identitas, 64 pesan per pemain, 64 postingan, 64 grup, 32 komentar per postingan, dan 32 foto galeri per akun.
- Komunikasi tidak menggunakan enkripsi end-to-end. Operator server/relay dapat membaca data yang tersimpan.

## Release dan development

Download terbaru: [CrPhone v1.1.0-beta.9](https://github.com/xieryzen/CrPhone/releases/tag/v1.1.0-beta.9).

Asset release:

- `CrPhone-1.1.0-beta.9+mc1.21.11.jar` — mod client/server.
- `CrPhone-Relay-1.1.0-beta.9.jar` — relay eksternal opsional.
- `SHA256SUMS` — checksum file.

Untuk development, gunakan Java 21:

```bash
bash gradlew assemble
bash gradlew testCalls testUpdates testHub testFeatures testAudio testMedia relayJar
```

Output berada di `build/libs/`. Lihat [`CHANGELOG.md`](CHANGELOG.md) dan [`RELAY.md`](RELAY.md) untuk detail tambahan.

## Lisensi

CrPhone menggunakan lisensi MIT dan tidak memakai kode atau aset HandyPhone.
