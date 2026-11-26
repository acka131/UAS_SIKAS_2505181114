/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import exception.NominalTidakValidException;
import java.time.LocalDate;

/*
 * DESIGN PATTERN: Factory Method Pattern (TransaksiFactory)
 *
 * Alasan Pemilihan Pattern:
 * Pattern Factory Method dipilih untuk memusatkan proses pembuatan objek turunan Transaksi,
 * yaitu Pemasukan dan Pengeluaran, ke dalam satu kelas khusus. Dengan adanya kelas factory ini,
 * lapisan controller dan view tidak perlu mengetahui detail konstruktor maupun melakukan
 * percabangan if-else secara berulang saat membuat objek transaksi baru. Hal ini membuat
 * struktur kode pada aplikasi SIKAS menjadi lebih bersih, mengurangi ketergantungan antarkelas
 * (loose coupling), serta memudahkan pengujian unit. Selain itu, validasi awal jenis transaksi
 * dapat dikendalikan dari satu pintu sebelum objek dikembalikan ke pemanggilnya.
 *
 * Dua Kemungkinan Nyata yang Membuat Pattern Ini Diperlukan:
 * 1. Penambahan jenis transaksi baru di masa depan, misalnya jenis DanaDarurat atau
 *    PengembalianDana (refund) yang memiliki atribut dan aturan perhitungan saldo berbeda,
 *    sehingga cukup memperbarui TransaksiFactory tanpa mengubah kode pada form Swing maupun controller.
 * 2. Penambahan jalur input transaksi selain pengisian manual lewat form GUI, misalnya fitur impor
 *    data mutasi kas dari berkas CSV atau pencatatan iuran otomatis bulanan, yang tetap membutuhkan
 *    pembuatan objek Transaksi dengan standar validasi yang seragam.
 *
 * Atribusi AI: Kerangka metode factory dan dokumentasi komentar dibantu oleh AI untuk
 * memisahkan logika instansiasi objek turunan Transaksi pada proyek SIKAS.
 */

/**
 *
 * @author acka
 */
public class TransaksiFactory {
    public static Transaksi buatPemasukan(String idTransaksi, LocalDate tanggal, double nominal,
                                          String keterangan, KategoriTransaksi kategori,
                                          Mahasiswa mahasiswa, String metodeBayar)
            throws NominalTidakValidException {
        if (mahasiswa == null) {
            throw new IllegalArgumentException("Data mahasiswa pembayar kas wajib dipilih.");
        }
        return new Pemasukan(idTransaksi, tanggal, nominal, keterangan, kategori, mahasiswa, metodeBayar);
    }

    public static Transaksi buatPengeluaran(String idTransaksi, LocalDate tanggal, double nominal,
                                            String keterangan, KategoriTransaksi kategori,
                                            String penerima, String nomorNota)
            throws NominalTidakValidException {
        if (penerima == null || penerima.isBlank()) {
            throw new IllegalArgumentException("Nama penerima dana pengeluaran tidak boleh kosong.");
        }
        return new Pengeluaran(idTransaksi, tanggal, nominal, keterangan, kategori, penerima, nomorNota);
    }
}
