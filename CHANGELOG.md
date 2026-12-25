# Changelog

## 1.1.0 — Rilis stabil

- Promosi fitur beta.16 menjadi rilis stabil; versi JAR, modpack, dan Complete ZIP diselaraskan.
- README bahasa Indonesia dengan 16 GIF tutorial dan tombol navigasi/unduh.
- Distribusi stabil menggunakan manifest Ed25519 dan SHA-256 untuk updater.

## 1.1.0-beta.16 — Video Quality & Quick Start
- Delapan preset video manual, 360p/15 sampai 1080p/60, dengan Auto adaptif.
- Menu kualitas langsung, G saat panggilan untuk mengganti preset; statistik RX FPS, bitrate payload dan ping server, serta profil TX.
- Crop/resize native STB, encoder JPEG dengan estimasi kualitas antar-frame dan validasi/dekode satu kali. Protokol tetap Motion JPEG; belum H.264 atau hardware encoder.
- README dan ilustrasi UI diperbarui.

## 1.1.0-beta.15 — Fullscreen Camera & Notifications
- Banner HUD bagian atas untuk pesan, foto, dan panggilan masuk, dengan nama kontak/grup/penelepon. Tetap berjalan tanpa membuka HP.
- Prioritas panggilan masuk, pesan dibatasi dan kedaluwarsa otomatis; sinkronisasi riwayat tidak memunculkan banner.
- Preview Kamera depan/belakang mengisi seluruh layar HP, dengan crop tengah tanpa distorsi.
- Tombol foto, balik kamera, galeri dan notifikasi menjadi overlay yang ringkas.
- Hasil foto tetap landscape 16:9; alur galeri, FOV kamera dan video call fullscreen tidak berubah.

## 1.1.0-beta.14 — Compact Camera Controls
- Ringkas hint kamera dan panggilan serta kecilkan teks bantuan.
- Framing kamera HP: target FOV vertikal depan 30°, belakang 65° melalui crop digital dari FOV world yang teramati.
- FOV gameplay tidak diubah; FOV sumber yang lebih sempit tidak bisa diperlebar tanpa render tambahan.
- Preview, foto dan video memakai crop yang sama; audio SVC dan protokol jaringan tidak diubah.

## 1.1.0-beta.13 — Fullscreen Video Call
- Video lawan memenuhi layar HP saat tersambung, dengan crop tengah yang mempertahankan rasio aspek.
- Preview diri, timer, kualitas video, indikator mic SVC dan kontrol tetap terlihat.
- Layar panggilan masuk/keluar dan kontrol yang sudah ada tetap berlaku.
- Tambah pengujian crop resolusi landscape/portrait; tidak mengubah pipeline audio SVC atau jaringan.

## 1.1.0-beta.12 — 24 Desember 2026
- Audio percakapan hanya lewat Simple Voice Chat; fallback PCM dan mikrofon CrPhone dihapus.
- Entrypoint Fabric SVC, routing privat dua arah, dan status koneksi diperbaiki.
- Bridge kompatibel dengan API 2.6.0–2.6.27; simulasi memakai API tertanam pada 23 rilis SVC Fabric 1.21.11 (2.6.6–2.6.28).
- Uji audio langsung dua pemain masih diperlukan.

## 1.1.0-beta.11 — 20 Desember 2026
- Menahan layar panggilan saat menunggu jawaban; klik kedua tidak membatalkan panggilan.
- Kamera POV baru aktif setelah panggilan diterima; menyembunyikan HP atau membuka menu lain tidak mengakhiri panggilan. Video dijeda saat HUD tersembunyi.
- Delete khusus mengakhiri panggilan; penanganan server tidak merespons, kontak offline dan audio belum siap.
- Perlu uji multiplayer langsung.

## 1.1.0-beta.10 — 20 Desember 2026
- Target streaming hingga 1080p/60 FPS dengan profil Auto, Performance, Balanced, High dan Ultra.
- Umpan balik FPS penerima, pembatasan paket, pengaturan kualitas tersimpan dan indikator resolusi/FPS masuk.
- README dan panduan Complete ZIP berbahasa Indonesia: pemasangan, pemakaian, arti aset rilis, upgrade dan troubleshooting.
- Motion JPEG software; pengujian langsung multiplayer diperlukan untuk memastikan FPS aktual.


## 1.1.0-beta.9 — 20 Desember 2026

- Foto JPEG sampai 1080p serta ekspor lokal, galeri kompatibel foto lama.
- Video call sampai 1080p, target 20 FPS, JPEG adaptif, decode RGB888 tanpa penurunan resolusi tetap.
- Paket instalasi terintegrasi dengan Simple Voice Chat melalui unduhan resmi.

## 1.1.0-beta.8 — 20 Desember 2026

- Mempertahankan capture Video Call pada **854×480 (480p)** dan menaikkan detail decode preview menjadi **480×270** sebelum ditampilkan di HUD.
- Menaikkan kualitas JPEG adaptif agar gambar lebih tajam tanpa melewati batas packet `wire2`.
- Menambahkan preview kamera lokal kecil selama panggilan video.

## 1.1.0-beta.7 — 20 Desember 2026

- Menambahkan integrasi opsional **Simple Voice Chat** untuk memakai Opus, jitter buffer, UDP, dan playback audio SVC.
- Saat SVC tersedia di client dan server, audio Video Call dirutekan privat ke lawan bicara melalui `StaticAudioChannel`; tanpa SVC, fallback audio CrPhone tetap digunakan.
- Menambahkan service plugin dan regression compile untuk API Simple Voice Chat.

## 1.1.0-beta.6 — 20 Desember 2026

- Menggunakan audio G.711 μ-law 16 kHz dengan packet 20 ms untuk mengurangi bandwidth dan gangguan saat berbagi koneksi dengan video.
- Menambahkan playback clock yang terus berjalan, silence concealment, dan buffer lebih panjang agar audio tidak berderak ketika packet terlambat.
- Menambahkan regression test codec audio.

## 1.1.0-beta.5 — 20 Desember 2026

- Menaikkan capture Video Call menjadi **854×480 (480p)** dengan kompresi JPEG adaptif dan tampilan remote 320×180.
- Membatasi ukuran packet video agar audio tetap mendapat ruang pada koneksi yang sama.
- Menambah buffer audio dan mempercepat polling playback untuk mengurangi suara kresek/putus-putus.
- Mempertahankan fallback ke kualitas JPEG lebih rendah saat frame 480p terlalu besar.

## 1.1.0-beta.4 — 20 Desember 2026

- Mengurangi patah-patah audio dengan potongan PCM 20 ms, antrean playback lebih besar, pre-buffer singkat, dan sequence packet.
- Menambahkan kompresi JPEG serta pengodean video di thread terpisah agar capture tidak membebani render Minecraft.
- Menaikkan target video menjadi sekitar 8 FPS dan membuang frame lama saat decoder tertinggal.
- Mempertahankan protokol `wire2` dan mendukung packet media versi lama saat transisi.

## 1.1.0-beta.3 — 20 Desember 2026

- Menambahkan fitur sosial: chat grup, undangan, like, komentar, indikator sedang mengetik, blokir, dan avatar.
- Menambahkan berbagi lokasi XYZ dan peta pin di dalam game.
- Menambahkan metadata tanggal serta koordinat pada galeri lokal.
- Memperbaiki Video Call dengan dering masuk, terima/tolak, timer durasi, mute mic, volume speaker, ganti POV, dan riwayat panggilan.
- Menambahkan persistence server dan regression test `FeatureTest`.
- Menerbitkan JAR mod, JAR relay, dan `SHA256SUMS` di GitHub Release.

## 1.1.0-beta.2 — 20 Desember 2026

- Memperbaiki ekstraksi dan konversi RGB565/RGB888 pada preview kamera.
- Menolak framebuffer kosong atau putih saat mengambil foto.
- Mendaftarkan pemain saat join agar menu Kontak menampilkan pemain online dan offline.
- Mempertahankan syarat kontak dua arah untuk pesan dan panggilan.

## 1.1.0-beta.1 — 18 Desember 2026

- Menjaga HUD phone tetap aktif saat berjalan, melompat, sprint, dan melihat sekeliling.
- Menambahkan kamera belakang/selfie, review foto, dan ganti kamera saat panggilan.
- Menambahkan kontak, status online/offline, pesan offline, feed publik/kontak/pribadi, hapus postingan, dan penyimpanan atomik.
- Menambahkan relay TLS opsional untuk server publik dan komunikasi lintas server dengan akun token.
- Menambahkan public key updater, filter release stabil, dan protokol `wire2`.

## 1.0.0-beta.2 — 18 Desember 2026

- Menambahkan pemeriksaan release stabil, verifikasi Ed25519 dan SHA-256, backup, serta instalasi saat shutdown.

## 1.0.0-beta.1 — 18 Desember 2026

- Rilis uji pertama untuk Fabric 1.21.11 dengan akses tombol, tema, tampilan phone terpusat, dan mode berjalan.
- Menambahkan pesan langsung, lampiran foto, kamera, galeri, dan feed sesi.
- Menambahkan panggilan dua pemain dengan POV game dan audio mic opsional.

