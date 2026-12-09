/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import dao.MahasiswaDAO;
import dao.TransaksiDAO;
import exception.NominalTidakValidException;
import exception.SikasException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import model.KategoriTransaksi;
import model.Mahasiswa;
import model.Pemasukan;
import model.Pengeluaran;
import model.Transaksi;

/**
 *
 * @author acka
 */
// Dibantu AI: SikasController dengan dokumentasi JavaDoc aturan bisnis untuk Checkpoint 4
public class SikasController {
    private final MahasiswaDAO mahasiswaDAO;
    private final TransaksiDAO transaksiDAO;

    public SikasController() {
        this.mahasiswaDAO = new MahasiswaDAO();
        this.transaksiDAO = new TransaksiDAO();
    }

    public List<Mahasiswa> getSemuaMahasiswa() throws SQLException {
        return mahasiswaDAO.semua();
    }

    /**
     * Mendaftarkan data mahasiswa baru beserta target tunggakan kas awal ke basis data.
     * Menolak penyimpanan apabila NIM sudah terdaftar agar tidak terjadi duplikasi kunci utama.
     *
     * @param nim           nomor induk mahasiswa yang bersifat unik
     * @param nama          nama lengkap mahasiswa
     * @param tunggakanAwal jumlah kewajiban iuran awal dalam rupiah (minimal 0)
     * @throws SQLException   jika terjadi gangguan koneksi atau kueri pada MySQL
     * @throws SikasException jika NIM/nama kosong, tunggakan negatif, atau NIM sudah ada
     */
    public void tambahMahasiswa(String nim, String nama, double tunggakanAwal)
            throws SQLException, SikasException {
        if (nim == null || nim.isBlank() || nama == null || nama.isBlank()) {
            throw new SikasException("NIM dan Nama mahasiswa tidak boleh kosong.");
        }
        if (tunggakanAwal < 0) {
            throw new NominalTidakValidException("Tunggakan awal tidak boleh negatif.");
        }
        if (mahasiswaDAO.cariByNim(nim.trim()) != null) {
            throw new SikasException("NIM " + nim.trim() + " sudah terdaftar di database.");
        }
        mahasiswaDAO.simpan(new Mahasiswa(nim.trim(), nama.trim(), tunggakanAwal));
    }

    public void hapusMahasiswa(String nim) throws SQLException, SikasException {
        if (nim == null || nim.isBlank()) {
            throw new SikasException("Pilih data mahasiswa yang ingin dihapus.");
        }
        mahasiswaDAO.hapus(nim.trim());
    }

    public List<Transaksi> getSemuaTransaksi() throws SQLException, NominalTidakValidException {
        return transaksiDAO.semua();
    }

    /**
     * Menghitung saldo bersih kas kelas saat ini berdasarkan seluruh riwayat transaksi.
     * Setiap transaksi pemasukan bernilai positif dan pengeluaran bernilai negatif
     * sesuai polimorfisme method hitungDampakSaldo pada turunan kelas Transaksi.
     *
     * @return total saldo kas bersih dalam satuan rupiah; bernilai 0 jika belum ada transaksi
     * @throws SQLException               jika gagal membaca tabel transaksi dari MySQL
     * @throws NominalTidakValidException jika ditemukan data nominal tidak valid di basis data
     */
    public double hitungTotalSaldo() throws SQLException, NominalTidakValidException {
        double total = 0;
        for (Transaksi t : transaksiDAO.semua()) {
            total += t.hitungDampakSaldo();
        }
        return total;
    }

    /**
     * Mencatat transaksi pemasukan iuran kas dari mahasiswa sekaligus memotong tunggakannya.
     * Setelah transaksi tersimpan ke tabel transaksi, sisa tunggakan mahasiswa pada tabel
     * mahasiswa otomatis berkurang sebesar nominal bayar (dan berhenti di nol jika berlebih).
     *
     * @param idTransaksi  kode unik transaksi pemasukan
     * @param nim          NIM mahasiswa pembayar yang harus sudah terdaftar di sistem
     * @param idKategori   kode kategori kas (misalnya K01)
     * @param namaKategori nama deskriptif kategori kas
     * @param nominal      jumlah uang yang dibayarkan (wajib lebih besar dari 0)
     * @param metodeBayar  metode pembayaran seperti Tunai atau Transfer
     * @param keterangan   catatan tambahan transaksi
     * @throws SQLException   jika operasi simpan atau pembaruan tunggakan di MySQL gagal
     * @throws SikasException jika ID kosong, NIM tidak ditemukan, atau nominal tidak valid
     */
    public void catatPemasukan(String idTransaksi, String nim, String idKategori, String namaKategori,
                               double nominal, String metodeBayar, String keterangan)
            throws SQLException, SikasException {
        if (idTransaksi == null || idTransaksi.isBlank()) {
            throw new SikasException("ID Transaksi tidak boleh kosong.");
        }
        if (nim == null || nim.isBlank()) {
            throw new SikasException("NIM pembayar wajib diisi untuk transaksi pemasukan.");
        }

        Mahasiswa mhs = mahasiswaDAO.cariByNim(nim.trim());
        if (mhs == null) {
            throw new SikasException("Mahasiswa dengan NIM " + nim.trim() + " tidak ditemukan.");
        }

        KategoriTransaksi kategori = new KategoriTransaksi(idKategori, namaKategori);
        Pemasukan pemasukan = new Pemasukan(
            idTransaksi.trim(),
            LocalDate.now(),
            nominal,
            keterangan == null ? "" : keterangan.trim(),
            kategori,
            mhs,
            metodeBayar
        );

        transaksiDAO.simpan(pemasukan);

        // Otomatis kurangi sisa tunggakan mahasiswa di MySQL
        mhs.kurangiTunggakan(nominal);
        mahasiswaDAO.perbarui(mhs);
    }

    /**
     * Mencatat transaksi pengeluaran kas kelas setelah memverifikasi kecukupan saldo.
     * Transaksi ditolak sebelum menyentuh basis data apabila nominal pengeluaran
     * melebihi total saldo kas bersih yang tersedia saat itu.
     *
     * @param idTransaksi  kode unik transaksi pengeluaran
     * @param idKategori   kode kategori pengeluaran (misalnya K02)
     * @param namaKategori nama deskriptif kategori pengeluaran
     * @param nominal      jumlah dana yang dikeluarkan (wajib lebih besar dari 0)
     * @param penerima     nama toko atau pihak penerima dana
     * @param nomorNota    nomor bukti nota/kuitansi pembayaran
     * @param keterangan   rincian keperluan pengeluaran
     * @throws SQLException   jika gagal menyimpan data pengeluaran ke MySQL
     * @throws SikasException jika saldo kas tidak mencukupi, penerima kosong, atau nominal tidak valid
     */
    public void catatPengeluaran(String idTransaksi, String idKategori, String namaKategori,
                                 double nominal, String penerima, String nomorNota, String keterangan)
            throws SQLException, SikasException {
        if (idTransaksi == null || idTransaksi.isBlank()) {
            throw new SikasException("ID Transaksi tidak boleh kosong.");
        }
        if (penerima == null || penerima.isBlank()) {
            throw new SikasException("Nama penerima dana wajib diisi untuk pengeluaran.");
        }

        double saldoSaatIni = hitungTotalSaldo();
        if (nominal > saldoSaatIni) {
            throw new SikasException("Saldo kas tidak mencukupi (Saldo saat ini: Rp" + (long) saldoSaatIni + ").");
        }

        KategoriTransaksi kategori = new KategoriTransaksi(idKategori, namaKategori);
        Pengeluaran pengeluaran = new Pengeluaran(
            idTransaksi.trim(),
            LocalDate.now(),
            nominal,
            keterangan == null ? "" : keterangan.trim(),
            kategori,
            penerima.trim(),
            nomorNota == null ? "-" : nomorNota.trim()
        );

        transaksiDAO.simpan(pengeluaran);
    }

    /**
     * Menghapus satu catatan transaksi dari basis data berdasarkan kode transaksinya.
     * Penghapusan ini memengaruhi perhitungan total saldo kas berikutnya secara langsung.
     *
     * @param idTransaksi kode unik transaksi yang akan dihapus
     * @throws SQLException   jika terjadi kesalahan penghapusan pada MySQL
     * @throws SikasException jika parameter idTransaksi kosong atau null
     */
    public void hapusTransaksi(String idTransaksi) throws SQLException, SikasException {
        if (idTransaksi == null || idTransaksi.isBlank()) {
            throw new SikasException("Pilih baris transaksi yang ingin dihapus.");
        }
        transaksiDAO.hapus(idTransaksi.trim());
    }
}