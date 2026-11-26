/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

import exception.NominalTidakValidException;

/**
 *
 * @author acka
 */
public class Mahasiswa implements Exportable {
    private String nim;
    private String nama;
    private double totalTunggakan;

    public Mahasiswa(String nim, String nama, double totalTunggakan) {
        this.nim = nim;
        this.nama = nama;
        this.totalTunggakan = Math.max(0, totalTunggakan);
    }

    public void kurangiTunggakan(double nominal) throws NominalTidakValidException {
        if (nominal <= 0) {
            throw new NominalTidakValidException("Nominal pembayaran kas harus lebih dari Rp0.");
        }
        this.totalTunggakan = Math.max(0, this.totalTunggakan - nominal);
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public double getTotalTunggakan() {
        return totalTunggakan;
    }

    public void setTotalTunggakan(double totalTunggakan) {
        this.totalTunggakan = totalTunggakan;
    }

    @Override
    public String toCsvRow() {
        return String.format("%s,%s,%.2f", nim, nama, totalTunggakan);
    }
}