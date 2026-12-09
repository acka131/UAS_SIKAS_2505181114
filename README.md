<!-- Dibantu AI: penyusunan dokumentasi README.md proyek mandiri SIKAS untuk Checkpoint 4 -->
# SIKAS — Sistem Informasi Kas Kelas

## 1. Nama dan Ringkasan
SIKAS (Sistem Informasi Kas Kelas) adalah aplikasi desktop berbasis Java Swing dan MySQL untuk membantu bendahara kelas mengelola iuran kas mahasiswa, mencatat pemasukan dan pengeluaran, serta memantau tunggakan anggota.

## 2. Masalah yang Diselesaikan
Sebelumnya pencatatan kas kelas dilakukan secara manual pada buku catatan yang rentan salah hitung dan menyulitkan pelacakan tunggakan mahasiswa. SIKAS mengotomatiskan pemotongan tunggakan saat pembayaran dicatat serta memvalidasi saldo sebelum pengeluaran disimpan.

## 3. Teknologi yang Dipakai
- Bahasa: Java (JDK 25)
- Antarmuka: Java Swing (Arsitektur MVC)
- Basis Data: MySQL & JDBC (mysql-connector-j)
- Design Pattern: Singleton (KoneksiDB), Factory Method (TransaksiFactory), DAO (MahasiswaDAO, TransaksiDAO)
- Pengujian & Versioning: JUnit 5 dan Git/GitHub

## 4. Cara Memasang
1. Aktifkan layanan MySQL/MariaDB dan buat basis data db_sikas beserta tabel mahasiswa, kategori_transaksi, dan transaksi di phpMyAdmin.
2. Buka proyek UAS_SIKAS_2505181114 di Apache NetBeans dan pastikan mysql-connector-j terpasang di Libraries.

## 5. Cara Menjalankan
- Lewat NetBeans: klik kanan proyek UAS_SIKAS_2505181114 lalu pilih Run.
- Lewat Terminal: jalankan perintah java -jar dist/UAS_SIKAS_2505181114.jar
