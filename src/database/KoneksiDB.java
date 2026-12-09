/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 *
 * @author acka
 */
// Dibantu AI: implementasi design pattern Singleton beserta dokumentasi alasan pemilihannya
/**
 * Mengelola satu instance koneksi tunggal ke basis data MySQL db_sikas.
 * Pattern Singleton dipilih untuk mencegah pemborosan memori dan bentrokan
 * sesi transaksi akibat membuka banyak koneksi baru setiap kali DAO dipanggil.
 * Dua kemungkinan nyata yang mendasari pola ini adalah kebutuhan akses bersama
 * oleh MahasiswaDAO dan TransaksiDAO secara bersamaan serta pemulihan otomatis
 * apabila koneksi terputus di tengah sesi.
 */
public class KoneksiDB {
    private static final String URL = "jdbc:mysql://localhost:3306/db_sikas";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static KoneksiDB instance;
    private Connection koneksi;

    private KoneksiDB() throws SQLException {
        this.koneksi = DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static synchronized KoneksiDB getInstance() throws SQLException {
        if (instance == null || instance.koneksi == null || instance.koneksi.isClosed()) {
            instance = new KoneksiDB();
        }
        return instance;
    }

    public Connection getConnection() {
        return koneksi;
    }
}
