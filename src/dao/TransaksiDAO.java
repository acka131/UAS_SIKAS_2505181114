/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.KoneksiDB;
import exception.NominalTidakValidException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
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
// Dibantu AI: implementasi lapisan DAO untuk operasi CRUD Pemasukan dan Pengeluaran ke MySQL
public class TransaksiDAO {
    public void simpan(Transaksi t) throws SQLException {
        String sql = "INSERT INTO transaksi (id_transaksi, tanggal, jenis, nominal, keterangan, "
                   + "id_kategori, nim, metode_bayar, penerima, nomor_nota) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getIdTransaksi());
            ps.setDate(2, Date.valueOf(t.getTanggal()));
            ps.setDouble(4, t.getNominal());
            ps.setString(5, t.getKeterangan());
            ps.setString(6, t.getKategori().getIdKategori());

            if (t instanceof Pemasukan p) {
                ps.setString(3, "PEMASUKAN");
                ps.setString(7, p.getMahasiswa() != null ? p.getMahasiswa().getNim() : null);
                ps.setString(8, p.getMetodeBayar());
                ps.setNull(9, Types.VARCHAR);
                ps.setNull(10, Types.VARCHAR);
            } else if (t instanceof Pengeluaran k) {
                ps.setString(3, "PENGELUARAN");
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
                ps.setString(9, k.getPenerima());
                ps.setString(10, k.getNomorNota());
            }
            ps.executeUpdate();
        }
    }

    public List<Transaksi> semua() throws SQLException {
        List<Transaksi> daftar = new ArrayList<>();
        String sql = "SELECT t.*, k.nama_kategori, m.nama AS nama_mhs, m.total_tunggakan "
                   + "FROM transaksi t "
                   + "LEFT JOIN kategori_transaksi k ON t.id_kategori = k.id_kategori "
                   + "LEFT JOIN mahasiswa m ON t.nim = m.nim "
                   + "ORDER BY t.tanggal ASC, t.id_transaksi ASC";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                KategoriTransaksi kat = new KategoriTransaksi(
                        rs.getString("id_kategori"),
                        rs.getString("nama_kategori")
                );
                String jenis = rs.getString("jenis");
                if ("PEMASUKAN".equals(jenis)) {
                    Mahasiswa mhs = null;
                    String nim = rs.getString("nim");
                    if (nim != null) {
                        mhs = new Mahasiswa(nim, rs.getString("nama_mhs"), rs.getDouble("total_tunggakan"));
                    }
                    daftar.add(new Pemasukan(
                            rs.getString("id_transaksi"),
                            rs.getDate("tanggal").toLocalDate(),
                            rs.getDouble("nominal"),
                            rs.getString("keterangan"),
                            kat,
                            mhs,
                            rs.getString("metode_bayar")
                    ));
                } else {
                    daftar.add(new Pengeluaran(
                            rs.getString("id_transaksi"),
                            rs.getDate("tanggal").toLocalDate(),
                            rs.getDouble("nominal"),
                            rs.getString("keterangan"),
                            kat,
                            rs.getString("penerima"),
                            rs.getString("nomor_nota")
                    ));
                }
            }
        } catch (NominalTidakValidException e) {
            throw new SQLException("Data nominal di database tidak valid: " + e.getMessage(), e);
        }
        return daftar;
    }

    public void perbaruiKeterangan(String idTransaksi, String keteranganBaru) throws SQLException {
        String sql = "UPDATE transaksi SET keterangan = ? WHERE id_transaksi = ?";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, keteranganBaru);
            ps.setString(2, idTransaksi);
            ps.executeUpdate();
        }
    }

    public void hapus(String idTransaksi) throws SQLException {
        String sql = "DELETE FROM transaksi WHERE id_transaksi = ?";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idTransaksi);
            ps.executeUpdate();
        }
    }
    
}
