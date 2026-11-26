/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import exception.DataTidakDitemukanException;
import exception.NominalTidakValidException;
import exception.SaldoTidakCukupException;
import exception.SikasException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.KategoriTransaksi;
import model.Mahasiswa;
import model.Transaksi;
import model.TransaksiFactory;

/**
 *
 * @author acka
 */
public class KasService {
    // Syarat 3: Menggunakan List dan Map dengan parameter tipe yang tepat
    private final List<Transaksi> daftarTransaksi = new ArrayList<>();
    private final Map<String, Mahasiswa> dataMahasiswa = new HashMap<>();

    public void tambahMahasiswa(Mahasiswa mahasiswa) {
        dataMahasiswa.put(mahasiswa.getNim(), mahasiswa);
    }

    public Mahasiswa cariMahasiswa(String nim) throws DataTidakDitemukanException {
        Mahasiswa mhs = dataMahasiswa.get(nim);
        if (mhs == null) {
            throw new DataTidakDitemukanException("Mahasiswa dengan NIM " + nim + " tidak ditemukan di kelas.");
        }
        return mhs;
    }

    public void catatPemasukan(String idTransaksi, LocalDate tanggal, double nominal,
                               String keterangan, KategoriTransaksi kategori,
                               String nimMahasiswa, String metodeBayar) throws SikasException {
        Mahasiswa mhs = cariMahasiswa(nimMahasiswa);
        Transaksi pemasukan = TransaksiFactory.buatPemasukan(
                idTransaksi, tanggal, nominal, keterangan, kategori, mhs, metodeBayar);

        daftarTransaksi.add(pemasukan);
        mhs.kurangiTunggakan(nominal); // Otomatis mengurangi tunggakan mahasiswa
    }

    public void catatPengeluaran(String idTransaksi, LocalDate tanggal, double nominal,
                                 String keterangan, KategoriTransaksi kategori,
                                 String penerima, String nomorNota) throws SikasException {
        Transaksi pengeluaran = TransaksiFactory.buatPengeluaran(
                idTransaksi, tanggal, nominal, keterangan, kategori, penerima, nomorNota);

        if (nominal > hitungSaldoKas()) {
            throw new SaldoTidakCukupException(
                    String.format("Saldo kas tidak mencukupi (Saldo saat ini: Rp%.0f, Pengeluaran: Rp%.0f).",
                            hitungSaldoKas(), nominal));
        }

        daftarTransaksi.add(pengeluaran);
    }

    // Syarat 2: Polimorfisme murni tanpa pengecekan instanceof
    public double hitungSaldoKas() {
        double totalSaldo = 0;
        for (Transaksi t : daftarTransaksi) {
            totalSaldo += t.hitungDampakSaldo();
        }
        return totalSaldo;
    }

    // Syarat 3: Pengurutan data memakai lambda expression (Comparator)
    public List<Transaksi> getTransaksiUrutNominalTerbesar() {
        List<Transaksi> hasilUrut = new ArrayList<>(daftarTransaksi);
        hasilUrut.sort((t1, t2) -> Double.compare(t2.getNominal(), t1.getNominal()));
        return hasilUrut;
    }

    public List<Transaksi> getDaftarTransaksi() {
        return daftarTransaksi;
    }
}