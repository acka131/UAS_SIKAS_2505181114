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
public class Pengeluaran extends Transaksi {
    private String penerima;
    private String nomorNota;

    public Pengeluaran(String idTransaksi, LocalDate tanggal, double nominal, String keterangan,
                       KategoriTransaksi kategori, String penerima, String nomorNota)
            throws NominalTidakValidException {
        super(idTransaksi, tanggal, nominal, keterangan, kategori);
        this.penerima = penerima;
        this.nomorNota = nomorNota;
    }

    @Override
    public double hitungDampakSaldo() {
        return -getNominal();
    }

    public String getPenerima() {
        return penerima;
    }

    public String getNomorNota() {
        return nomorNota;
    }
}
