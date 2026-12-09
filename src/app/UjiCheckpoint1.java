/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package app;

import exception.SikasException;
import java.time.LocalDate;
import model.KategoriTransaksi;
import model.Mahasiswa;
import model.Transaksi;
import service.KasService;
/**
 *
 * @author acka
 */
public class UjiCheckpoint1 {
    public static void main(String[] args) {
        KasService kasService = new KasService();

        // 1. Siapkan data awal Mahasiswa dan Kategori
        Mahasiswa mhs1 = new Mahasiswa("2505181114", "Acka", 50000);
        Mahasiswa mhs2 = new Mahasiswa("2505181115", "Budi", 50000);
        kasService.tambahMahasiswa(mhs1);
        kasService.tambahMahasiswa(mhs2);

        KategoriTransaksi katIuran = new KategoriTransaksi("K01", "Iuran Kas Rutin");
        KategoriTransaksi katPerlengkapan = new KategoriTransaksi("K02", "Perlengkapan Kelas");

        System.out.println("=== SIMULASI SIKAS (CHECKPOINT 1) ===");

        // 2. Uji transaksi normal (Pemasukan & Pengeluaran)
        try {
            kasService.catatPemasukan("TRX-01", LocalDate.now(), 30000,
                    "Bayar kas minggu 1-3", katIuran, "2505181114", "Tunai");
            kasService.catatPemasukan("TRX-02", LocalDate.now(), 50000,
                    "Lunas kas bulan ini", katIuran, "2505181115", "Transfer");
            kasService.catatPengeluaran("TRX-03", LocalDate.now(), 25000,
                    "Beli spidol dan penghapus papan", katPerlengkapan, "Toko ATK Kampus", "NOTA-001");

            System.out.println("Transaksi berhasil dicatat.");
            System.out.printf("Sisa tunggakan %s: Rp%.0f%n", mhs1.getNama(), mhs1.getTotalTunggakan());
            System.out.printf("Total Saldo Kas Saat Ini: Rp%.0f%n%n", kasService.hitungSaldoKas());
        } catch (SikasException e) {
            System.out.println("Gagal memproses transaksi: " + e.getMessage());
        }

        // 3. Uji Pengurutan dengan Lambda & Interface Exportable (CSV)
        System.out.println("--- Daftar Transaksi (Urut Nominal Terbesar) ---");
        for (Transaksi t : kasService.getTransaksiUrutNominalTerbesar()) {
            System.out.println(t.toCsvRow());
        }
        System.out.println();

        // 4. Uji Penanganan 3 Custom Exception (Aplikasi tetap berjalan meski input salah)
        System.out.println("--- Uji Validasi & Custom Exception ---");

        // Uji A: Nominal <= 0 (NominalTidakValidException)
        try {
            kasService.catatPemasukan("TRX-04", LocalDate.now(), -10000,
                    "Tes nominal minus", katIuran, "2505181114", "Tunai");
        } catch (SikasException e) {
            System.out.println("[Tertangkap] " + e.getMessage());
        }

        // Uji B: NIM tidak terdaftar (DataTidakDitemukanException)
        try {
            kasService.catatPemasukan("TRX-05", LocalDate.now(), 20000,
                    "Tes NIM salah", katIuran, "9999999999", "Tunai");
        } catch (SikasException e) {
            System.out.println("[Tertangkap] " + e.getMessage());
        }

        // Uji C: Pengeluaran melebihi saldo (SaldoTidakCukupException)
        try {
            kasService.catatPengeluaran("TRX-06", LocalDate.now(), 500000,
                    "Beli proyektor baru", katPerlengkapan, "Toko Elektronik", "NOTA-002");
        } catch (SikasException e) {
            System.out.println("[Tertangkap] " + e.getMessage());
        }

        System.out.println("\nAplikasi selesai dijalankan dengan aman tanpa crash.");
    }
}
