/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import database.KoneksiDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Mahasiswa;

/**
 *
 * @author acka
 */
// Dibantu AI: implementasi lapisan DAO untuk operasi CRUD entitas Mahasiswa ke MySQL
public class MahasiswaDAO {
    public void simpan(Mahasiswa m) throws SQLException {
        String sql = "INSERT INTO mahasiswa (nim, nama, total_tunggakan) VALUES (?, ?, ?)";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNim());
            ps.setString(2, m.getNama());
            ps.setDouble(3, m.getTotalTunggakan());
            ps.executeUpdate();
        }
    }

    public List<Mahasiswa> semua() throws SQLException {
        List<Mahasiswa> daftar = new ArrayList<>();
        String sql = "SELECT nim, nama, total_tunggakan FROM mahasiswa ORDER BY nim ASC";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                daftar.add(new Mahasiswa(
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getDouble("total_tunggakan")
                ));
            }
        }
        return daftar;
    }

    public void perbarui(Mahasiswa m) throws SQLException {
        String sql = "UPDATE mahasiswa SET nama = ?, total_tunggakan = ? WHERE nim = ?";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNama());
            ps.setDouble(2, m.getTotalTunggakan());
            ps.setString(3, m.getNim());
            ps.executeUpdate();
        }
    }

    public void hapus(String nim) throws SQLException {
        String sql = "DELETE FROM mahasiswa WHERE nim = ?";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            ps.executeUpdate();
        }
    }

    public Mahasiswa cariByNim(String nim) throws SQLException {
        String sql = "SELECT nim, nama, total_tunggakan FROM mahasiswa WHERE nim = ?";
        Connection conn = KoneksiDB.getInstance().getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Mahasiswa(
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getDouble("total_tunggakan")
                    );
                }
            }
        }
        return null;
    }
}
