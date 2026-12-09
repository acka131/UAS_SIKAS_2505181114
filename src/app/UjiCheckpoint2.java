/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

import dao.MahasiswaDAO;
import dao.TransaksiDAO;
import java.time.LocalDate;
import model.KategoriTransaksi;
import model.Mahasiswa;
import model.Pemasukan;
import model.Pengeluaran;
import model.Transaksi;

/**
 *
 * @author acka
 */
// Dibantu AI: pengujian CRUD DAO dan persistensi data MySQL untuk Checkpoint 2
public class UjiCheckpoint2 {
    public static void main(String[] args) {
        try {
            MahasiswaDAO mhsDao = new MahasiswaDAO();
            TransaksiDAO trxDao = new TransaksiDAO();

            KategoriTransaksi katIuran = new KategoriTransaksi("K01", "Iuran Kas Rutin");
            KategoriTransaksi katAlat = new KategoriTransaksi("K02", "Perlengkapan Kelas");

            // 1. CREATE (Simpan data ke MySQL - jalankan sekali, lalu boleh di-comment untuk bukti data tetap ada)
            if (mhsDao.semua().isEmpty()) {
                Mahasiswa m1 = new Mahasiswa("2505181114", "Acka", 50000);
                Mahasiswa m2 = new Mahasiswa("2505181115", "Budi", 50000);
                mhsDao.simpan(m1);
                mhsDao.simpan(m2);

                trxDao.simpan(new Pemasukan("TRX-01", LocalDate.now(), 30000,
                        "Bayar kas minggu 1-3", katIuran, m1, "Tunai"));
                trxDao.simpan(new Pengeluaran("TRX-02", LocalDate.now(), 15000,
                        "Beli spidol dan penghapus", katAlat, "Toko ATK", "NOTA-001"));

                // 2. UPDATE (Perbarui sisa tunggakan mahasiswa di MySQL)
                m1.kurangiTunggakan(30000);
                mhsDao.perbarui(m1);
                System.out.println("[OK] Data awal berhasil disimpan dan diperbarui ke MySQL.");
            } else {
                System.out.println("[OK] Data ditemukan di MySQL (tetap tersimpan setelah aplikasi ditutup).");
            }

            // 3. READ (Baca kembali seluruh data dari MySQL)
            System.out.println("\n--- DAFTAR MAHASISWA DARI DATABASE ---");
            for (Mahasiswa m : mhsDao.semua()) {
                System.out.printf("%s - %s | Sisa Tunggakan: Rp%.0f%n",
                        m.getNim(), m.getNama(), m.getTotalTunggakan());
            }

            System.out.println("\n--- DAFTAR TRANSAKSI DARI DATABASE ---");
            for (Transaksi t : trxDao.semua()) {
                System.out.printf("%s | %s | Rp%.0f | %s%n",
                        t.getIdTransaksi(), t.getTanggal(), t.getNominal(), t.getKeterangan());
            }

        } catch (Exception e) {
            System.err.println("Gagal terhubung/operasi database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
