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
public class Pemasukan extends Transaksi {
    private Mahasiswa mahasiswa;
    private String metodeBayar;

    public Pemasukan(String idTransaksi, LocalDate tanggal, double nominal, String keterangan,
                     KategoriTransaksi kategori, Mahasiswa mahasiswa, String metodeBayar)
            throws NominalTidakValidException {
        super(idTransaksi, tanggal, nominal, keterangan, kategori);
        this.mahasiswa = mahasiswa;
        this.metodeBayar = metodeBayar;
    }

    @Override
    public double hitungDampakSaldo() {
        return getNominal();
    }

    public Mahasiswa getMahasiswa() {
        return mahasiswa;
    }

    public String getMetodeBayar() {
        return metodeBayar;
    }
}