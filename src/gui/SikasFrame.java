package gui;

import controller.SikasController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import model.Mahasiswa;
import model.Pemasukan;
import model.Pengeluaran;
import model.Transaksi;

// Dibantu AI: antarmuka utama Java Swing SIKAS yang terhubung ke database MySQL melalui SikasController
public class SikasFrame extends JFrame {
    private final SikasController controller;

    // Komponen Header
    private JLabel labelSaldo;

    // Komponen Tab Mahasiswa
    private JTextField txtNim;
    private JTextField txtNama;
    private JTextField txtTunggakan;
    private DefaultTableModel modelTabelMahasiswa;
    private JTable tabelMahasiswa;

    // Komponen Tab Transaksi
    private JTextField txtIdTransaksi;
    private JComboBox<String> cmbJenis;
    private JComboBox<String> cmbKategori;
    private JTextField txtNimAtauPenerima;
    private JTextField txtMetodeAtauNota;
    private JTextField txtNominal;
    private JTextField txtKeterangan;
    private DefaultTableModel modelTabelTransaksi;
    private JTable tabelTransaksi;

    public SikasFrame() {
        this.controller = new SikasController();
        setTitle("SIKAS - Sistem Informasi Kas Kelas (Checkpoint 3)");
        setSize(920, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        add(buatPanelHeader(), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("1. Data Mahasiswa & Tunggakan", buatPanelMahasiswa());
        tabs.addTab("2. Pencatatan Transaksi Kas", buatPanelTransaksi());
        add(tabs, BorderLayout.CENTER);

        muatSemuaData();
    }

    private JPanel buatPanelHeader() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 15));

        JLabel judul = new JLabel("SIKAS - Manajemen Kas Mahasiswa");
        judul.setFont(new Font("SansSerif", Font.BOLD, 18));

        JPanel panelKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        labelSaldo = new JLabel("Total Saldo Kas: Rp0");
        labelSaldo.setFont(new Font("SansSerif", Font.BOLD, 15));

        JButton btnMuatUlang = new JButton("Muat Ulang Data");
        btnMuatUlang.addActionListener(e -> muatSemuaData());

        panelKanan.add(labelSaldo);
        panelKanan.add(btnMuatUlang);

        panel.add(judul, BorderLayout.WEST);
        panel.add(panelKanan, BorderLayout.EAST);
        return panel;
    }

    private JPanel buatPanelMahasiswa() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form Input Mahasiswa
        JPanel form = new JPanel(new GridLayout(2, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Tambah Data Mahasiswa"));

        txtNim = new JTextField();
        txtNama = new JTextField();
        txtTunggakan = new JTextField("50000");

        JButton btnTambahMhs = new JButton("Simpan Mahasiswa");
        btnTambahMhs.addActionListener(e -> aksiTambahMahasiswa());

        JButton btnHapusMhs = new JButton("Hapus Baris Terpilih");
        btnHapusMhs.addActionListener(e -> aksiHapusMahasiswa());

        form.add(new JLabel("NIM:"));
        form.add(txtNim);
        form.add(new JLabel("Nama Mahasiswa:"));
        form.add(txtNama);
        form.add(new JLabel("Tunggakan Awal (Rp):"));
        form.add(txtTunggakan);
        form.add(btnTambahMhs);
        form.add(btnHapusMhs);

        // Tabel Mahasiswa
        modelTabelMahasiswa = new DefaultTableModel(
            new String[]{"NIM", "Nama Mahasiswa", "Sisa Tunggakan (Rp)"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelMahasiswa = new JTable(modelTabelMahasiswa);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelMahasiswa), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatPanelTransaksi() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Form Input Transaksi
        JPanel form = new JPanel(new GridLayout(4, 4, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Input Transaksi Pemasukan / Pengeluaran"));

        txtIdTransaksi = new JTextField();
        cmbJenis = new JComboBox<>(new String[]{"PEMASUKAN", "PENGELUARAN"});
        cmbKategori = new JComboBox<>(new String[]{"K01 - Iuran Kas Rutin", "K02 - Perlengkapan Kelas"});
        txtNimAtauPenerima = new JTextField();
        txtMetodeAtauNota = new JTextField("Transfer");
        txtNominal = new JTextField();
        txtKeterangan = new JTextField();

        JButton btnSimpanTrx = new JButton("Simpan Transaksi");
        btnSimpanTrx.addActionListener(e -> aksiSimpanTransaksi());

        JButton btnHapusTrx = new JButton("Hapus Transaksi Terpilih");
        btnHapusTrx.addActionListener(e -> aksiHapusTransaksi());

        form.add(new JLabel("ID Transaksi (mis. TRX-03):"));
        form.add(txtIdTransaksi);
        form.add(new JLabel("Jenis Transaksi:"));
        form.add(cmbJenis);

        form.add(new JLabel("Kategori Kas:"));
        form.add(cmbKategori);
        form.add(new JLabel("NIM (Masuk) / Penerima (Keluar):"));
        form.add(txtNimAtauPenerima);

        form.add(new JLabel("Metode Bayar / No. Nota:"));
        form.add(txtMetodeAtauNota);
        form.add(new JLabel("Nominal (Rp):"));
        form.add(txtNominal);

        form.add(new JLabel("Keterangan:"));
        form.add(txtKeterangan);
        form.add(btnSimpanTrx);
        form.add(btnHapusTrx);

        // Tabel Transaksi
        modelTabelTransaksi = new DefaultTableModel(
            new String[]{"ID", "Tanggal", "Jenis", "Kategori", "Nominal (Rp)", "Detail (NIM/Penerima)", "Keterangan"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelTransaksi = new JTable(modelTabelTransaksi);

        panel.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabelTransaksi), BorderLayout.CENTER);
        return panel;
    }

    private void muatSemuaData() {
        try {
            // Muat Tabel Mahasiswa
            modelTabelMahasiswa.setRowCount(0);
            List<Mahasiswa> daftarMhs = controller.getSemuaMahasiswa();
            for (Mahasiswa m : daftarMhs) {
                modelTabelMahasiswa.addRow(new Object[]{
                    m.getNim(),
                    m.getNama(),
                    String.format("%,.0f", m.getTotalTunggakan())
                });
            }

            // Muat Tabel Transaksi
            modelTabelTransaksi.setRowCount(0);
            List<Transaksi> daftarTrx = controller.getSemuaTransaksi();
            for (Transaksi t : daftarTrx) {
                String jenis;
                String detail;
                if (t instanceof Pemasukan p) {
                    jenis = "PEMASUKAN";
                    String nim = p.getMahasiswa() != null ? p.getMahasiswa().getNim() : "-";
                    detail = "NIM: " + nim + " (" + p.getMetodeBayar() + ")";
                } else if (t instanceof Pengeluaran k) {
                    jenis = "PENGELUARAN";
                    detail = "Penerima: " + k.getPenerima() + " [Nota: " + k.getNomorNota() + "]";
                } else {
                    jenis = "-";
                    detail = "-";
                }

                modelTabelTransaksi.addRow(new Object[]{
                    t.getIdTransaksi(),
                    t.getTanggal(),
                    jenis,
                    t.getKategori().getNamaKategori(),
                    String.format("%,.0f", t.getNominal()),
                    detail,
                    t.getKeterangan()
                });
            }

            // Perbarui Total Saldo
            double saldo = controller.hitungTotalSaldo();
            labelSaldo.setText(String.format("Total Saldo Kas: Rp%,.0f", saldo));

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data dari MySQL: " + ex.getMessage(),
                    "Kesalahan Basis Data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiTambahMahasiswa() {
        try {
            double tunggakan = Double.parseDouble(txtTunggakan.getText().trim());
            controller.tambahMahasiswa(txtNim.getText(), txtNama.getText(), tunggakan);
            txtNim.setText("");
            txtNama.setText("");
            muatSemuaData();
            JOptionPane.showMessageDialog(this, "Data mahasiswa berhasil disimpan ke MySQL.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Tunggakan harus berupa angka valid.",
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Gagal Menyimpan", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapusMahasiswa() {
        int baris = tabelMahasiswa.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris mahasiswa di tabel terlebih dahulu.");
            return;
        }
        String nim = modelTabelMahasiswa.getValueAt(baris, 0).toString();
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus mahasiswa dengan NIM " + nim + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.hapusMahasiswa(nim);
            muatSemuaData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiSimpanTransaksi() {
        try {
            String id = txtIdTransaksi.getText();
            String jenis = (String) cmbJenis.getSelectedItem();
            String katFull = (String) cmbKategori.getSelectedItem();
            String[] katParts = katFull.split(" - ");
            String idKat = katParts[0];
            String namaKat = katParts[1];
            double nominal = Double.parseDouble(txtNominal.getText().trim());

            if ("PEMASUKAN".equals(jenis)) {
                controller.catatPemasukan(
                    id, txtNimAtauPenerima.getText(), idKat, namaKat,
                    nominal, txtMetodeAtauNota.getText(), txtKeterangan.getText()
                );
            } else {
                controller.catatPengeluaran(
                    id, idKat, namaKat, nominal,
                    txtNimAtauPenerima.getText(), txtMetodeAtauNota.getText(), txtKeterangan.getText()
                );
            }

            txtIdTransaksi.setText("");
            txtNominal.setText("");
            txtKeterangan.setText("");
            muatSemuaData();
            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan ke MySQL.");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nominal transaksi harus berupa angka.",
                    "Input Tidak Valid", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Gagal Menyimpan Transaksi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapusTransaksi() {
        int baris = tabelTransaksi.getSelectedRow();
        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris transaksi di tabel terlebih dahulu.");
            return;
        }
        String idTrx = modelTabelTransaksi.getValueAt(baris, 0).toString();
        int konfirmasi = JOptionPane.showConfirmDialog(this,
                "Hapus transaksi " + idTrx + "?", "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION);
        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.hapusTransaksi(idTrx);
            muatSemuaData();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Menghapus", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SikasFrame().setVisible(true));
    }
}