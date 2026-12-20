# CrPhone
## 1.1.0-beta.3 • 20 Desember 2026
- Release revisi sosial dan Video Call: chat grup, undangan, reaksi, komentar, indikator mengetik, blokir, avatar, berbagi lokasi, peta pin, setelan, galeri bertanggal, dering panggilan, timer durasi, dan riwayat panggilan.
- Menambahkan regression test `FeatureTest` untuk grup, reaksi, komentar, lokasi, avatar, dan persistence.

## 1.1.0-beta.2 • 20 Desember 2026
- Menambah fitur sosial ala HandyPhone: chat grup dengan undangan, avatar foto, reaksi suka dan komentar feed, blokir kontak, indikator sedang mengetik, berbagi pin XYZ, dan setelan volume.
- Menyimpan metadata tanggal serta posisi XYZ pada galeri lokal dan mendukung foto profil dari hasil kamera.
- Memoles Video Call: layar dering, nada dering, penerimaan panggilan, timer durasi, kontrol mute mikrofon, volume speaker, POV RGB565, dan riwayat panggilan.
- Memperbaiki ekstraksi dan konversi warna RGB565/RGB888 pada preview kamera serta menolak framebuffer kosong/putih.
- Mendaftarkan semua pemain server saat join agar menu Kontak menampilkan pemain online dan offline yang pernah bergabung.
- Mempertahankan aturan komunikasi: pesan dan panggilan tetap membutuhkan kontak yang disimpan dua arah.

## 1.1.0-beta.1 • 18 Desember 2026
- HUD aktif sambil berjalan, lompat, sprint dan mouse look; panel ketik terpisah.
- Kamera depan/belakang dengan review foto dan ganti kamera saat panggilan.
- Kontak manual, online/offline, pesan offline, feed publik/kontak/terpilih, penghapusan posting, penyimpanan atomik.
- Relay TLS opsional untuk server publik dan lintas server; akun ber-token.
- Kunci publik updater tertanam, filter versi stabil. Protokol wire2 memerlukan pembaruan bersama.

## 1.0.0-beta.2 • 18 Desember 2026
- Pemeriksaan rilis stabil, verifikasi Ed25519 dan SHA-256, backup serta instalasi saat keluar normal.

## 1.0.0-beta.1 • 18 Desember 2026
- Rilis uji perdana untuk Fabric 1.21.11. Akses lewat tombol, enam aplikasi, tema, tampilan tengah dan mode berjalan.
- Pesan langsung, lampiran foto, kamera, galeri dan feed sesi.
- Panggilan dua pemain dengan gambar game dan mikrofon opsional. Pemeriksaan penerima, batas paket, penghentian saat keluar dan batas waktu undangan.
