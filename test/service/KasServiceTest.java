package service;

import exception.DataTidakDitemukanException;
import exception.NominalTidakValidException;
import exception.SaldoTidakCukupException;
import exception.SikasException;
import java.time.LocalDate;
import java.util.List;
import model.KategoriTransaksi;
import model.Mahasiswa;
import model.Transaksi;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Dibantu AI: unit test JUnit 5 (kasus normal, nilai batas, dan keadaan gagal) sesuai JB 12
public class KasServiceTest {

    private KasService kasService;
    private Mahasiswa mhsAcka;
    private KategoriTransaksi katIuran;
    private KategoriTransaksi katPerlengkapan;

    @BeforeEach
    void setUp() {
        kasService = new KasService();
        mhsAcka = new Mahasiswa("2505181114", "Acka", 50000);
        kasService.tambahMahasiswa(mhsAcka);
        katIuran = new KategoriTransaksi("K01", "Iuran Kas Rutin");
        katPerlengkapan = new KategoriTransaksi("K02", "Perlengkapan Kelas");
    }

    // 1. Kasus Normal
    @Test
    @DisplayName("Pemasukan valid menambah total saldo kas")
    void pemasukanValidMenambahSaldo() throws SikasException {
        // GIVEN & WHEN
        kasService.catatPemasukan("TRX-01", LocalDate.now(), 30000,
                "Bayar kas", katIuran, "2505181114", "Tunai");

        // THEN
        assertEquals(30000.0, kasService.hitungSaldoKas(), 0.001);
    }

    // 2. Kasus Normal
    @Test
    @DisplayName("Pemasukan valid mengurangi sisa tunggakan mahasiswa")
    void pemasukanValidMengurangiTunggakan() throws SikasException {
        // GIVEN & WHEN
        kasService.catatPemasukan("TRX-01", LocalDate.now(), 30000,
                "Bayar kas", katIuran, "2505181114", "Tunai");

        // THEN
        assertEquals(20000.0, mhsAcka.getTotalTunggakan(), 0.001);
    }

    // 3. Nilai Batas 1 (tepat di batas 0)
    @Test
    @DisplayName("Nilai batas bawah: nominal tepat 0 ditolak dengan NominalTidakValidException")
    void nominalTepatNolDitolak() {
        // GIVEN, WHEN & THEN
        assertThrows(NominalTidakValidException.class, () ->
                kasService.catatPemasukan("TRX-02", LocalDate.now(), 0,
                        "Tes batas nol", katIuran, "2505181114", "Tunai"));
    }

    // 4. Nilai Batas 2 (tepat sama dengan saldo)
    @Test
    @DisplayName("Nilai batas atas: pengeluaran tepat sama dengan saldo membuat sisa saldo 0")
    void pengeluaranTepatSamaDenganSaldoBerhasil() throws SikasException {
        // GIVEN
        kasService.catatPemasukan("TRX-03", LocalDate.now(), 50000,
                "Setor kas penuh", katIuran, "2505181114", "Transfer");

        // WHEN
        kasService.catatPengeluaran("TRX-04", LocalDate.now(), 50000,
                "Beli papan tulis", katPerlengkapan, "Toko ATK", "NOTA-01");

        // THEN
        assertEquals(0.0, kasService.hitungSaldoKas(), 0.001);
    }

    // 5. Keadaan Gagal 1 (melebihi saldo 1 rupiah)
    @Test
    @DisplayName("Keadaan gagal: pengeluaran melebihi saldo ditolak dengan SaldoTidakCukupException")
    void pengeluaranMelebihiSaldoDitolak() throws SikasException {
        // GIVEN
        kasService.catatPemasukan("TRX-05", LocalDate.now(), 20000,
                "Setor kas awal", katIuran, "2505181114", "Tunai");

        // WHEN & THEN
        assertThrows(SaldoTidakCukupException.class, () ->
                kasService.catatPengeluaran("TRX-06", LocalDate.now(), 20001,
                        "Lewat batas 1 rupiah", katPerlengkapan, "Toko Elektronik", "NOTA-02"));
    }

    // 6. Keadaan Gagal 2 (NIM tidak ditemukan)
    @Test
    @DisplayName("Keadaan gagal: NIM mahasiswa tidak terdaftar ditolak dengan DataTidakDitemukanException")
    void nimTidakTerdaftarDitolak() {
        // GIVEN, WHEN & THEN
        assertThrows(DataTidakDitemukanException.class, () ->
                kasService.catatPemasukan("TRX-07", LocalDate.now(), 10000,
                        "NIM tidak ada", katIuran, "9999999999", "Tunai"));
    }

    // 7. Kasus Normal (Pengurutan)
    @Test
    @DisplayName("Pengurutan transaksi mengurutkan dari nominal terbesar ke terkecil")
    void pengurutanTransaksiDariNominalTerbesar() throws SikasException {
        // GIVEN
        Mahasiswa mhsBudi = new Mahasiswa("2505181115", "Budi", 50000);
        kasService.tambahMahasiswa(mhsBudi);
        kasService.catatPemasukan("TRX-08", LocalDate.now(), 15000,
                "Cicil kas", katIuran, "2505181114", "Tunai");
        kasService.catatPemasukan("TRX-09", LocalDate.now(), 45000,
                "Lunas kas", katIuran, "2505181115", "Transfer");

        // WHEN
        List<Transaksi> urut = kasService.getTransaksiUrutNominalTerbesar();

        // THEN
        assertEquals("TRX-09", urut.get(0).getIdTransaksi());
        assertEquals("TRX-08", urut.get(1).getIdTransaksi());
    }
}