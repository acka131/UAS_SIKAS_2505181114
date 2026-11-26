/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import exception.NominalTidakValidException;
import java.time.LocalDate;

/**
 *
 * @author acka
 */
public abstract class Transaksi implements Exportable {
    private String idTransaksi;
    private LocalDate tanggal;
    private double nominal;
    private String keterangan;
    private KategoriTransaksi kategori;

    public Transaksi(String idTransaksi, LocalDate tanggal, double nominal, String keterangan, KategoriTransaksi kategori)
            throws NominalTidakValidException {
        if (nominal <= 0) {
            throw new NominalTidakValidException("Nominal transaksi tidak boleh nol atau negatif.");
        }
        this.idTransaksi = idTransaksi;
        this.tanggal = tanggal;
        this.nominal = nominal;
        this.keterangan = keterangan;
        this.kategori = kategori;
    }

    public abstract double hitungDampakSaldo();

    public String getIdTransaksi() {
        return idTransaksi;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public double getNominal() {
        return nominal;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public KategoriTransaksi getKategori() {
        return kategori;
    }

    @Override
    public String toCsvRow() {
        return String.format("%s,%s,%s,%.2f,%s",
                idTransaksi,
                tanggal.toString(),
                kategori != null ? kategori.getNamaKategori() : "-",
                hitungDampakSaldo(),
                keterangan);
    }
}