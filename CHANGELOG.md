# Changelog

## 1.1.0-beta.4 — 20 Desember 2026

- Memperbaiki klik kiri/kanan/tengah pada HUD phone di sebagian setup Fabric/Prism dengan fallback pembacaan tombol mouse langsung.
- Mempertahankan kompatibilitas dengan kontrol mouse dan mixin input yang sudah ada.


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
