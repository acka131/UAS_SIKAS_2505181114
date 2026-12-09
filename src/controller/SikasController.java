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
// Dibantu AI: pembuatan SikasController sebagai penghubung lapisan GUI dengan MahasiswaDAO dan TransaksiDAO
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

    public double hitungTotalSaldo() throws SQLException, NominalTidakValidException {
        double total = 0;
        for (Transaksi t : transaksiDAO.semua()) {
            total += t.hitungDampakSaldo();
        }
        return total;
    }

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

    public void hapusTransaksi(String idTransaksi) throws SQLException, SikasException {
        if (idTransaksi == null || idTransaksi.isBlank()) {
            throw new SikasException("Pilih baris transaksi yang ingin dihapus.");
        }
        transaksiDAO.hapus(idTransaksi.trim());
    }
}
