# CrPhone • 1.0.0-beta.2
**Xiero** · Minecraft Java 1.21.11 · Fabric · Java 21

## Instalasi
1. Pasang Fabric Loader 0.18.4 dan Fabric API 0.141.4+1.21.11. Gunakan profil khusus uji dan buat cadangan dunia.
2. Masukkan JAR CrPhone bersama Fabric API ke folder mods pada klien setiap pemain serta server Fabric. Untuk singleplayer cukup di klien.
3. Jalankan Minecraft dan buka dunia. Tekan Z. Tombol bisa diganti melalui Controls. Tidak memerlukan item, perintah, HandyPhone, atau resource pack tambahan.

## Kontrol
- Scroll atau panah atas/bawah untuk memilih. Klik kiri atau Enter untuk menjalankan. Klik kanan atau Esc kembali. Klik tengah memperbesar.
- Kamera mengambil sudut pandang game. Tekan Spasi untuk berjalan dengan layar HP terbuka, Z untuk kembali ke kontrol, lalu klik kiri untuk mengambil gambar. Tab membuka galeri.
- Galeri memakai foto terbaru lebih dulu. Klik kiri membuka draf publik. Untuk kiriman pribadi tekan Tab dari galeri, lalu Tab lagi untuk beralih pemain. Pastikan tombol kirim menyebut nama penerima. Scroll pada draf foto mengubah tujuan antara publik dan pribadi. Enter mengirim.
- Pesan menampilkan pemain lain yang online. Pilih nama lalu ketik. Tab dari daftar pemain membuka riwayat gabungan. Scroll untuk melihat pesan lain, klik kiri untuk membalas, Tab pada foto untuk menyimpan ke galeri sesi.
- Feed menampilkan 16 foto publik terakhir di server. Klik kiri untuk membalas secara pribadi. Video tidak didukung di feed.
- Panggil membuka daftar pemain. Klik nama untuk meminta video call. Penerima membuka HP lalu klik kiri untuk menerima atau klik kanan untuk menolak. Setelah diterima kedua pemain berbagi sudut pandang Minecraft. Klik kiri untuk mengaktifkan atau mematikan mikrofon. Gunakan headset. Spasi untuk berjalan, Z untuk kembali ke kontrol. Klik kanan mengakhiri. Panggilan yang tidak dijawab kedaluwarsa setelah 30 detik.
- Tema mengubah aksen warna. Pilih warna lalu klik kiri.

## Batas beta
- Tampilan orang pertama memakai HUD dengan proyeksi bodi HP, animasi muncul dan mode tengah. Tidak ada item di inventaris atau model pihak ketiga. Panel kontrol menahan gerakan seperti menu. Gunakan mode berjalan saat memotret atau menelepon.
- Foto dan video memakai RGB565 160 × 90. Target video sekitar 4 fps. Audio PCM mono 16 kHz melalui perangkat default Java Sound, mikrofon mati saat mulai. Tidak mengakses webcam. Privasi bergantung pada server yang meneruskan data. Tidak ada enkripsi ujung ke ujung. Gunakan server terpercaya dan persetujuan peserta.
- Hanya pemain online di server yang sama. Di dunia solo kamera, galeri, tema dan feed lokal tersedia. Chat dan panggilan perlu lawan bicara.
- Riwayat 64 pesan dan galeri 32 foto disimpan di RAM hingga keluar dari dunia. Feed hilang saat server berhenti. Tidak ada pengiriman offline. Aksen kembali ke default saat aplikasi ditutup.
- Uji dengan dua klien sebelum dipakai di server produksi. Periksa suara, pemutusan, shader, rasio layar, kontrol dan penggunaan bandwidth. Perkiraan data per arah sekitar 160 KB/detik per pemain saat video dan mikrofon aktif tanpa memperhitungkan kompresi.
- Referensi fungsi dari brief dan HandyPhone oleh Migzu (https://github.com/MigzuLCS/handyphone). Implementasi CrPhone independen tanpa kode atau aset HandyPhone.

## Pengembangan
Dari folder sumber jalankan ./gradlew clean build (Windows menggunakan gradlew.bat clean build). JDK 21 dan akses internet diperlukan. Lihat build/libs untuk hasil. Versi bersumber dari resources/fabric.mod.json. Catat perubahan di CHANGELOG.md. Untuk uji logika terpisah jalankan ./gradlew testCalls.

## Pembaruan otomatis
- Satu pemeriksaan ketika Minecraft atau server dijalankan. Hanya rilis stabil yang lebih baru dari xieryzen/CrPhone dengan ID dan versi Minecraft yang cocok. Rilis beta pertama harus dipasang manual.
- Kunci Ed25519 pertama dipercaya dari aset release.der tag v1.0.0-beta.2 melalui HTTPS GitHub, lalu disimpan di config/crphone/release.der. Ini mengandalkan keamanan akun penerbit pada kontak pertama. Admin dapat memasang kunci publik yang sudah diverifikasi melalui kanal independen terlebih dahulu. Jangan pernah mengirimkan owner.pem.
- Manifest bertanda tangan mengikat ID, Minecraft, versi dan SHA-256 JAR. Unduhan maksimal 8 MiB. Tanda tangan dan hash memverifikasi asal serta integritas, bukan jaminan bebas bug.
- JAR terverifikasi disimpan sementara. Saat proses berhenti normal, updater memeriksa ulang hash, menyalin JAR lama ke config/crphone/backups dan mengganti file secara atomik. Nama file tetap, lihat versi dalam daftar Fabric. Versi baru aktif saat peluncuran berikutnya. Force kill, file terkunci, folder read-only atau filesystem tanpa atomic move dapat menunda instalasi. Tidak ada penggantian saat permainan aktif.
- Untuk menonaktifkan, buat file kosong config/crphone/disable-updates. Untuk rollback, hentikan game atau server, nonaktifkan updater dan salin satu backup untuk menggantikan JAR aktif. Backup hanya mencakup JAR.
- Selama repo, kunci publik awal atau rilis stabil bertanda tangan belum tersedia, pengecekan tidak memasang apa pun.

## Rilis oleh pemilik
Siapkan GitHub CLI terautentikasi, OpenSSL 3, Python 3 dan sha256sum. Jalankan build, commit dan push versi yang tepat. Jalankan bash release.sh untuk menyiapkan aset, lalu bash release.sh --publish untuk menerbitkan dari commit tersebut. Skrip membuat kunci di ~/.config/crphone-sign/owner.pem saat beta.2 (atau sesuai XDG_CONFIG_HOME). Cadangkan kunci privat secara aman di luar repo dan gunakan kunci yang sama untuk semua rilis. Publikasikan beta.2 terlebih dahulu agar release.der tersedia. Hanya versi stabil x.y.z masuk jalur otomatis.
