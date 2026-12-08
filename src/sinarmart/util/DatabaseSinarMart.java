package sinarmart.util;

import sinarmart.model.Barang;
import sinarmart.model.DetailTransaksi;
import sinarmart.model.Pengguna;
import sinarmart.model.Peran;
import sinarmart.model.Retur;
import sinarmart.model.Shift;
import sinarmart.model.Struk;
import sinarmart.model.Transaksi;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Jembatan JDBC ke database MySQL/MariaDB XAMPP: <b>sinar_mart</b>.
 *
 * <p>Koneksi bersifat opsional. Jika MySQL mati atau driver tidak ada,
 * aplikasi tetap berjalan dengan penyimpanan lokal (offline-first) dan
 * antrean pengiriman seperti sebelumnya.</p>
 *
 * <p>Konfigurasi dibaca dari {@code db.properties} di folder project,
 * atau dapat ditimpa lewat system property:
 * {@code -Dsinarmart.db.url=... -Dsinarmart.db.user=... -Dsinarmart.db.password=...}</p>
 */
public class DatabaseSinarMart {

    private static final String URL_BAWAAN =
            "jdbc:mysql://127.0.0.1:3306/sinar_mart"
            + "?useSSL=false&allowPublicKeyRetrieval=true"
            + "&serverTimezone=Asia/Jakarta&connectTimeout=3000&socketTimeout=5000";

    private final String url;
    private final String user;
    private final String password;
    private boolean tersedia;
    private String pesan = "belum dicek";

    public DatabaseSinarMart() {
        Properties p = new Properties();
        Path file = cariKonfigurasi();
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                p.load(r);
            } catch (IOException e) {
                pesan = "db.properties tidak terbaca: " + e.getMessage();
            }
        }
        this.url = System.getProperty("sinarmart.db.url", p.getProperty("db.url", URL_BAWAAN));
        this.user = System.getProperty("sinarmart.db.user", p.getProperty("db.user", "root"));
        this.password = System.getProperty("sinarmart.db.password", p.getProperty("db.password", ""));
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            pesan = "driver MySQL belum ada di folder lib";
        }
    }

    /**
     * Mencari {@code db.properties} di folder kerja, lalu satu tingkat di atasnya.
     * Fallback kedua berguna saat JAR dijalankan langsung dari folder {@code dist}.
     */
    private static Path cariKonfigurasi() {
        String khusus = System.getProperty("sinarmart.db.config");
        if (khusus != null && !khusus.isBlank()) {
            return Paths.get(khusus);
        }
        Path utama = Paths.get("db.properties");
        if (Files.exists(utama)) {
            return utama;
        }
        Path induk = Paths.get("..", "db.properties");
        return Files.exists(induk) ? induk : utama;
    }

    // ------------------------------------------------------------ koneksi

    /** Membuka koneksi baru. Pemanggil wajib menutupnya (try-with-resources). */
    private Connection buka() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    /** Mengecek koneksi sekali; hasilnya disimpan untuk indikator GUI. */
    public boolean cekKoneksi() {
        try (Connection c = buka()) {
            tersedia = c.isValid(2);
            pesan = tersedia ? "terhubung" : "koneksi tidak valid";
        } catch (SQLException e) {
            tersedia = false;
            pesan = ringkas(e);
        }
        return tersedia;
    }

    public boolean isTersedia() {
        return tersedia;
    }

    public String getPesan() {
        return pesan;
    }

    public String statusRingkas() {
        return tersedia ? "DB sinar_mart: terhubung" : "DB sinar_mart: offline";
    }

    /**
     * Kesalahan validasi dari trigger/prosedur (mis. stok kurang) bukan berarti
     * koneksi mati. Hanya SQLState kelas 08 yang menandai database offline.
     */
    private void gagal(SQLException e) {
        String state = e.getSQLState();
        if (state == null || state.startsWith("08")) {
            tersedia = false;
        }
        pesan = ringkas(e);
    }

    private static String ringkas(SQLException e) {
        String m = e.getMessage();
        if (m == null) {
            return e.getClass().getSimpleName();
        }
        int baris = m.indexOf('\n');
        return baris > 0 ? m.substring(0, baris) : m;
    }

    // ------------------------------------------------------------ pengguna

    /**
     * Memeriksa username dan password ke tabel {@code pengguna}.
     *
     * @return akun bila cocok dan aktif, atau {@code null} bila username/password salah
     * @throws IllegalStateException bila database tidak dapat dihubungi
     */
    public Pengguna autentikasi(String username, String password) {
        String sql = "SELECT id, nama, username, password_hash, peran, aktif "
                + "FROM pengguna WHERE username=? LIMIT 1";
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                boolean aktif = rs.getBoolean("aktif");
                String hash = rs.getString("password_hash");
                if (!aktif || !KataSandi.cocok(password, hash)) {
                    return null;
                }
                return new Pengguna(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("username"),
                        hash,
                        Peran.dariDb(rs.getString("peran")),
                        true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database tidak dapat dihubungi: " + ringkas(e), e);
        }
    }

    /** Semua akun aktif, dipakai untuk cache login offline. */
    public List<Pengguna> muatPengguna() {
        List<Pengguna> hasil = new ArrayList<>();
        String sql = "SELECT id, nama, username, password_hash, peran, aktif "
                + "FROM pengguna WHERE aktif=1 ORDER BY id";
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new Pengguna(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        Peran.dariDb(rs.getString("peran")),
                        rs.getBoolean("aktif")));
            }
        } catch (SQLException e) {
            gagal(e);
        }
        return hasil;
    }

    // ------------------------------------------------------------- barang

    /** Membaca master barang dari tabel {@code barang}. */
    public List<Barang> muatBarang() {
        List<Barang> hasil = new ArrayList<>();
        String sql = "SELECT b.kode, b.nama, b.kategori, b.satuan, b.harga_beli, b.harga_jual, "
                + "b.stok, b.stok_minimum, b.stok_rusak, b.aktif, "
                + "(SELECT hk.harga_jual FROM harga_khusus hk "
                + " WHERE hk.kode_barang=b.kode AND hk.aktif=1 "
                + " ORDER BY hk.waktu DESC, hk.id DESC LIMIT 1) AS harga_khusus "
                + "FROM barang b ORDER BY b.kode";
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Barang b = new Barang(
                        rs.getString("kode"),
                        rs.getString("nama"),
                        rs.getString("kategori"),
                        rs.getString("satuan"),
                        rs.getLong("harga_beli"),
                        rs.getLong("harga_jual"),
                        rs.getInt("stok"),
                        rs.getInt("stok_minimum"),
                        rs.getInt("stok_rusak"));
                long khusus = rs.getLong("harga_khusus");
                if (!rs.wasNull()) {
                    b.setHargaKhusus(khusus);
                }
                b.setAktif(rs.getBoolean("aktif"));
                hasil.add(b);
            }
            tersedia = true;
            pesan = "terhubung";
        } catch (SQLException e) {
            gagal(e);
        }
        return hasil;
    }

    /**
     * Menyimpan master barang (tambah/ubah) secara idempoten.
     * Dipakai admin gudang saat menambah barang atau mengoreksi stok.
     */
    public boolean simpanBarang(Barang b) {
        if (!tersedia) {
            return false;
        }
        String sql = "INSERT INTO barang "
                + "(kode, nama, kategori, satuan, harga_beli, harga_jual, stok, stok_minimum, "
                + "stok_rusak, aktif) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE nama=VALUES(nama), kategori=VALUES(kategori), "
                + "satuan=VALUES(satuan), harga_beli=VALUES(harga_beli), "
                + "harga_jual=VALUES(harga_jual), stok=VALUES(stok), "
                + "stok_minimum=VALUES(stok_minimum), stok_rusak=VALUES(stok_rusak), "
                + "aktif=VALUES(aktif)";
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getKode());
            ps.setString(2, b.getNama());
            ps.setString(3, b.getKategori());
            ps.setString(4, b.getSatuan());
            ps.setLong(5, b.getHargaBeli());
            ps.setLong(6, b.getHargaJual());
            ps.setInt(7, b.getStok());
            ps.setInt(8, b.getStokMinimum());
            ps.setInt(9, b.getStokRusak());
            ps.setBoolean(10, b.isAktif());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            gagal(e);
            return false;
        }
    }

    // --------------------------------------------------------------- retur

    /**
     * Mengajukan retur lewat prosedur {@code sp_ajukan_retur}. Prosedur ini
     * memvalidasi batas 2 hari, sisa pembelian, dan menyimpan status
     * {@code menunggu}. Stok belum berubah sampai pemilik menyetujui.
     */
    public boolean ajukanRetur(Retur r, String namaPengguna, String peranDb) {
        if (!tersedia) {
            return false;
        }
        try (Connection c = buka()) {
            int penggunaId = pastikanPengguna(c, namaPengguna, peranDb);
            try (CallableStatement cs = c.prepareCall(
                    "{CALL sp_ajukan_retur(?, ?, ?, ?, ?, ?, ?)}")) {
                cs.setString(1, r.getNoTransaksi());
                cs.setString(2, r.getKodeBarang());
                cs.setInt(3, r.getJumlah());
                cs.setString(4, r.getAlasan());
                cs.setString(5, r.getTindakan());
                cs.setBoolean(6, r.isLayakJual());
                cs.setInt(7, penggunaId);
                boolean adaHasil = cs.execute();
                if (adaHasil) {
                    try (ResultSet rs = cs.getResultSet()) {
                        if (rs.next()) {
                            String noDb = rs.getString("no_retur");
                            if (noDb != null && !noDb.isBlank()) {
                                // Prosedur menerbitkan nomor sendiri; samakan data lokal.
                                r.setNoRetur(noDb);
                            }
                        }
                    }
                }
            }
            tersedia = true;
            pesan = "terhubung";
            return true;
        } catch (SQLException e) {
            gagal(e);
            return false;
        }
    }

    /** Menyetujui/menolak retur. Trigger database yang menambah stok/stock rusak. */
    public boolean setujuiRetur(String noRetur, boolean setuju, String namaPemilik) {
        if (!tersedia) {
            return false;
        }
        try (Connection c = buka()) {
            int id = cariIdRetur(c, noRetur);
            if (id <= 0) {
                pesan = "Retur " + noRetur + " tidak ditemukan di database.";
                return false;
            }
            int penggunaId = pastikanPengguna(c, namaPemilik, "pemilik");
            try (CallableStatement cs = c.prepareCall(
                    "{CALL sp_setujui_retur(?, ?, ?)}")) {
                cs.setInt(1, id);
                cs.setInt(2, penggunaId);
                cs.setBoolean(3, setuju);
                cs.execute();
            }
            tersedia = true;
            pesan = "terhubung";
            return true;
        } catch (SQLException e) {
            gagal(e);
            return false;
        }
    }

    private int cariIdRetur(Connection c, String noRetur) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM retur WHERE no_retur=?")) {
            ps.setString(1, noRetur);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /** Membaca retur (termasuk status persetujuan) dari database. */
    public List<Retur> muatRetur() {
        List<Retur> hasil = new ArrayList<>();
        if (!tersedia) {
            return hasil;
        }
        String sql = "SELECT r.no_retur, t.no_transaksi, r.waktu, r.kode_barang, b.nama, "
                + "r.jumlah, r.alasan, r.layak_jual, r.tindakan, r.status, "
                + "COALESCE(p.nama, '') AS disetujui_oleh, "
                + "COALESCE((SELECT dt.harga_satuan FROM detail_transaksi dt "
                + "          WHERE dt.transaksi_id=r.transaksi_id AND dt.kode_barang=r.kode_barang "
                + "          LIMIT 1), 0) AS harga_satuan "
                + "FROM retur r "
                + "JOIN transaksi t ON t.id=r.transaksi_id "
                + "JOIN barang b ON b.kode=r.kode_barang "
                + "LEFT JOIN pengguna p ON p.id=r.disetujui_oleh "
                + "ORDER BY r.waktu, r.id";
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Retur.Status status;
                try {
                    status = Retur.Status.valueOf(
                            rs.getString("status").toUpperCase());
                } catch (RuntimeException e) {
                    status = Retur.Status.MENUNGGU;
                }
                long nominal = rs.getLong("harga_satuan") * rs.getInt("jumlah");
                Retur r = new Retur(
                        rs.getString("no_retur"),
                        rs.getString("no_transaksi"),
                        rs.getObject("waktu", LocalDateTime.class),
                        rs.getString("kode_barang"),
                        rs.getString("nama"),
                        rs.getInt("jumlah"),
                        rs.getString("alasan"),
                        rs.getBoolean("layak_jual"),
                        nominal,
                        rs.getString("tindakan"),
                        status,
                        rs.getString("disetujui_oleh"));
                hasil.add(r);
            }
            tersedia = true;
            pesan = "terhubung";
        } catch (SQLException e) {
            gagal(e);
        }
        return hasil;
    }

    // ------------------------------------------------------- gudang / masuk

    /**
     * Mencatat penerimaan barang dari pemasok lewat prosedur
     * {@code sp_catat_penerimaan}. Status awal {@code menunggu}; stok baru
     * bertambah setelah pemilik memverifikasi.
     *
     * @return id penerimaan, atau -1 jika gagal.
     */
    public int simpanPenerimaan(Barang b, int jumlah, String namaPemasok, String noFaktur,
                                String namaPengguna, String peranDb) {
        return simpanPenerimaan(b, jumlah, 0, namaPemasok, noFaktur, namaPengguna, peranDb);
    }

    /**
     * Mencatat penerimaan dengan rincian barang baik dan rusak. Total faktur
     * harus sama dengan jumlah baik + jumlah rusak (check constraint database).
     */
    public int simpanPenerimaan(Barang b, int jumlah, int jumlahRusak, String namaPemasok,
                                String noFaktur, String namaPengguna, String peranDb) {
        if (!tersedia) {
            return -1;
        }
        if (jumlahRusak < 0 || jumlahRusak > jumlah) {
            pesan = "Jumlah rusak tidak valid (0 s.d. " + jumlah + ").";
            return -1;
        }
        int jumlahBaik = jumlah - jumlahRusak;
        String faktur = (noFaktur == null || noFaktur.isBlank())
                ? "FKT-" + LocalDateTime.now().format(
                        DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                : noFaktur.trim();
        try (Connection c = buka()) {
            int pemasokId = pastikanPemasok(c, namaPemasok);
            int penggunaId = pastikanPengguna(c, namaPengguna, peranDb);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("kode", b.getKode());
            item.put("jumlah_faktur", jumlah);
            item.put("jumlah_baik", jumlahBaik);
            item.put("jumlah_rusak", jumlahRusak);
            item.put("harga_beli", b.getHargaBeli());
            item.put("catatan", "");
            List<Object> items = new ArrayList<>();
            items.add(item);

            try (CallableStatement cs = c.prepareCall(
                    "{CALL sp_catat_penerimaan(?, ?, ?, ?, ?, ?, ?)}")) {
                cs.setString(1, faktur);
                cs.setInt(2, pemasokId);
                cs.setString(3, Json.write(items));
                cs.setString(4, "tunai");
                cs.setNull(5, java.sql.Types.DATE);
                cs.setInt(6, penggunaId);
                cs.setNull(7, java.sql.Types.INTEGER);
                int id = -1;
                boolean adaHasil = cs.execute();
                if (adaHasil) {
                    try (ResultSet rs = cs.getResultSet()) {
                        if (rs.next()) {
                            id = rs.getInt("id");
                        }
                    }
                }
                tersedia = true;
                pesan = "terhubung";
                return id;
            }
        } catch (SQLException e) {
            gagal(e);
            return -1;
        }
    }

    private int cariIdPenerimaan(Connection c, String faktur) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM penerimaan WHERE no_faktur=?")) {
            ps.setString(1, faktur);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    /** Pemilik menyetujui/menolak penerimaan; stok baik/rusak diperbarui trigger. */
    public boolean verifikasiPenerimaan(int penerimaanId, boolean setuju, String namaPemilik) {
        if (!tersedia) {
            return false;
        }
        try (Connection c = buka()) {
            int penggunaId = pastikanPengguna(c, namaPemilik, "pemilik");
            try (CallableStatement cs = c.prepareCall(
                    "{CALL sp_verifikasi_penerimaan(?, ?, ?)}")) {
                cs.setInt(1, penerimaanId);
                cs.setInt(2, penggunaId);
                cs.setBoolean(3, setuju);
                cs.execute();
            }
            tersedia = true;
            pesan = "terhubung";
            return true;
        } catch (SQLException e) {
            gagal(e);
            return false;
        }
    }

    /** Daftar penerimaan yang masih menunggu verifikasi pemilik. */
    public List<PenerimaanRingkas> muatPenerimaanMenunggu() {
        List<PenerimaanRingkas> hasil = new ArrayList<>();
        if (!tersedia) {
            return hasil;
        }
        String sql = "SELECT p.id, p.no_faktur, ps.nama AS pemasok, p.tanggal, "
                + "p.status_bayar, "
                + "COALESCE(SUM(dp.jumlah_faktur * dp.harga_beli), 0) AS total, "
                + "COALESCE(SUM(dp.jumlah_baik), 0) AS baik, "
                + "COALESCE(SUM(dp.jumlah_rusak), 0) AS rusak "
                + "FROM penerimaan p "
                + "JOIN pemasok ps ON ps.id=p.pemasok_id "
                + "LEFT JOIN detail_penerimaan dp ON dp.penerimaan_id=p.id "
                + "WHERE p.status_verifikasi='menunggu' "
                + "GROUP BY p.id, p.no_faktur, ps.nama, p.tanggal, p.status_bayar "
                + "ORDER BY p.tanggal, p.id";
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new PenerimaanRingkas(
                        rs.getInt("id"),
                        rs.getString("no_faktur"),
                        rs.getString("pemasok"),
                        rs.getObject("tanggal", LocalDate.class),
                        rs.getString("status_bayar"),
                        rs.getLong("total"),
                        rs.getInt("baik"),
                        rs.getInt("rusak")));
            }
            tersedia = true;
            pesan = "terhubung";
        } catch (SQLException e) {
            gagal(e);
        }
        return hasil;
    }

    private int pastikanPemasok(Connection c, String nama) throws SQLException {
        String bersih = (nama == null || nama.isBlank()) ? "Pemasok Umum" : nama.trim();
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM pemasok WHERE nama=? ORDER BY id LIMIT 1")) {
            ps.setString(1, bersih);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        try (PreparedStatement ps = c.prepareStatement(
                "INSERT INTO pemasok (nama, kontak) VALUES (?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, bersih);
            ps.setString(2, "-");
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) {
                    return k.getInt(1);
                }
            }
        }
        throw new SQLException("Gagal membuat pemasok: " + bersih);
    }

    // --------------------------------------------------------------- shift

    /**
     * Mencatat shift baru ke database. Shift lama yang masih terbuka untuk
     * kasir yang sama ditutup otomatis agar aturan satu shift aktif tetap jalan.
     *
     * @return id shift di database, atau -1 jika gagal.
     */
    public int bukaShift(Shift s) {
        if (!tersedia) {
            return -1;
        }
        try (Connection c = buka()) {
            c.setAutoCommit(false);
            try {
                int kasirId = pastikanPenggunaUntukShift(c, s.getKasir());
                tutupShiftLama(c, kasirId);
                int id = sisipkanShift(c, kasirId, s);
                c.commit();
                return id;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            gagal(e);
            return -1;
        }
    }

    /**
     * Menutup shift lewat prosedur {@code sp_tutup_shift_v2}. Prosedur ini
     * menghitung ulang penjualan tunai dari database, menolak bila masih ada
     * outbox pending, dan mewajibkan catatan bila selisih tidak nol.
     *
     * @return true bila database menerima penutupan shift.
     */
    public boolean tutupShift(int shiftId, long uangFisik, LocalDateTime waktuTutup,
                              String catatan) {
        if (!tersedia) {
            return true;
        }
        try (Connection c = buka();
             CallableStatement cs = c.prepareCall(
                     "{CALL sp_tutup_shift_v2(?, ?, ?, ?)}")) {
            cs.setInt(1, shiftId);
            cs.setLong(2, uangFisik);
            cs.setObject(3, waktuTutup == null ? LocalDateTime.now() : waktuTutup);
            cs.setString(4, catatan);
            cs.execute();
            tersedia = true;
            pesan = "terhubung";
            return true;
        } catch (SQLException e) {
            gagal(e);
            return false;
        }
    }

    /**
     * Mencari pengguna berdasarkan nama tanpa memandang peran, karena shift
     * boleh dibuka oleh kasir, admin gudang, maupun pemilik. Bila belum ada,
     * pengguna baru dibuat sebagai kasir.
     */
    private int pastikanPenggunaUntukShift(Connection c, String nama) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT id FROM pengguna WHERE nama=? ORDER BY id LIMIT 1")) {
            ps.setString(1, nama);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return pastikanPengguna(c, nama, "kasir");
    }

    private int pastikanPengguna(Connection c, String nama, String peran) throws SQLException {
        String cari = "SELECT id FROM pengguna WHERE nama=? AND peran=? ORDER BY id LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(cari)) {
            ps.setString(1, nama);
            ps.setString(2, peran);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        String username = nama.toLowerCase().replaceAll("[^a-z0-9]+", "");
        if (username.isEmpty()) {
            username = peran.replace('_', ' ');
            username = username.toLowerCase().replaceAll("[^a-z0-9]+", "");
        }
        String dasar = username;
        int urut = 1;
        while (usernameTerpakai(c, username)) {
            username = dasar + (++urut);
        }

        String insert = "INSERT INTO pengguna (nama, username, password_hash, peran, aktif) "
                + "VALUES (?, ?, SHA2('sinarmart', 256), ?, 1)";
        try (PreparedStatement ps = c.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nama);
            ps.setString(2, username);
            ps.setString(3, peran);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) {
                    return k.getInt(1);
                }
            }
        }
        throw new SQLException("Gagal membuat pengguna " + peran + ": " + nama);
    }

    private boolean usernameTerpakai(Connection c, String username) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM pengguna WHERE username=?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private void tutupShiftLama(Connection c, int kasirId) throws SQLException {
        String sql = "UPDATE shift SET terkunci=1, "
                + "waktu_tutup=COALESCE(waktu_tutup, NOW()), "
                + "catatan_klarifikasi=COALESCE(catatan_klarifikasi, "
                + "'Ditutup otomatis karena kasir membuka shift baru') "
                + "WHERE kasir_id=? AND terkunci=0";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, kasirId);
            ps.executeUpdate();
        }
    }

    private int sisipkanShift(Connection c, int kasirId, Shift s) throws SQLException {
        String sql = "INSERT INTO shift (kasir_id, waktu_buka, modal_awal, terkunci) "
                + "VALUES (?, ?, ?, 0)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, kasirId);
            ps.setObject(2, s.getWaktuBuka());
            ps.setLong(3, s.getModalAwal());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) {
                    return k.getInt(1);
                }
            }
        }
        throw new SQLException("Gagal menyimpan shift");
    }

    // ----------------------------------------------------------- transaksi

    /**
     * Menyimpan transaksi lunas ke database secara idempoten.
     * Kunci unik {@code kunci_idempoten} dicek lebih dulu, sehingga kirim
     * ulang tidak menambah baris transaksi maupun mengurangi stok dua kali.
     *
     * @return true jika baris baru disimpan; false jika duplikat/gagal.
     */
    public boolean simpanTransaksi(Transaksi t) {
        if (!tersedia || !t.isLunas()) {
            return false;
        }
        try (Connection c = buka()) {
            c.setAutoCommit(false);
            try {
                if (sudahAda(c, t.getKunciUnik())) {
                    c.rollback();
                    return false;
                }
                int shiftId = shiftUntukTransaksi(c, t);
                int transaksiId = sisipkanTransaksi(c, t, shiftId);
                sisipkanDetail(c, transaksiId, t);
                c.commit();
                tersedia = true;
                pesan = "terhubung";
                return true;
            } catch (SQLIntegrityConstraintViolationException e) {
                c.rollback();
                // Balapan dua pengiriman: kunci unik sudah menang di sisi server.
                return false;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        } catch (SQLException e) {
            gagal(e);
            return false;
        }
    }

    private boolean sudahAda(Connection c, String kunci) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT 1 FROM transaksi WHERE kunci_idempoten=?")) {
            ps.setString(1, kunci);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private int shiftUntukTransaksi(Connection c, Transaksi t) throws SQLException {
        if (t.getShiftDbId() != null) {
            return t.getShiftDbId();
        }
        String cari = "SELECT s.id FROM shift s JOIN pengguna p ON p.id=s.kasir_id "
                + "WHERE p.nama=? AND s.terkunci=0 ORDER BY s.id DESC LIMIT 1";
        try (PreparedStatement ps = c.prepareStatement(cari)) {
            ps.setString(1, t.getKasir());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        int kasirId = pastikanPenggunaUntukShift(c, t.getKasir());
        String insert = "INSERT INTO shift (kasir_id, waktu_buka, modal_awal, terkunci) "
                + "VALUES (?, ?, 0, 0)";
        try (PreparedStatement ps = c.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, kasirId);
            ps.setObject(2, t.getWaktu().minusMinutes(1));
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) {
                    return k.getInt(1);
                }
            }
        }
        throw new SQLException("Gagal membuat shift untuk transaksi " + t.getNomor());
    }

    private int sisipkanTransaksi(Connection c, Transaksi t, int shiftId) throws SQLException {
        String metode = t.getPembayaran().getMetode().toLowerCase();
        String bukti = t.getBuktiBayar();
        if ((bukti == null || bukti.isBlank()) && !"tunai".equals(metode)) {
            bukti = metode.toUpperCase() + "-" + t.getNomor();
        }
        String sql = "INSERT INTO transaksi "
                + "(no_transaksi, kunci_idempoten, shift_id, waktu, subtotal, diskon, total, "
                + "metode, nominal_bayar, kembalian, status, bukti_bayar, diskon_manual, diskon_oleh) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'lunas', ?, 0, NULL)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNomor());
            ps.setString(2, t.getKunciUnik());
            ps.setInt(3, shiftId);
            ps.setObject(4, t.getWaktu());
            ps.setLong(5, t.subtotal());
            ps.setLong(6, t.diskon());
            ps.setLong(7, t.total());
            ps.setString(8, metode);
            ps.setLong(9, t.getPembayaran().getNominal());
            ps.setLong(10, t.getPembayaran().kembalian(t.total()));
            ps.setString(11, bukti);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) {
                    return k.getInt(1);
                }
            }
        }
        throw new SQLException("Gagal menyimpan transaksi " + t.getNomor());
    }

    private void sisipkanDetail(Connection c, int transaksiId, Transaksi t) throws SQLException {
        String detailSql = "INSERT INTO detail_transaksi "
                + "(transaksi_id, kode_barang, jumlah, harga_satuan, harga_beli) "
                + "VALUES (?, ?, ?, ?, ?)";
        String stokSql = "UPDATE barang SET stok = GREATEST(0, stok - ?) WHERE kode=?";
        boolean triggerStok = adaTriggerKurangiStok(c);
        try (PreparedStatement detail = c.prepareStatement(detailSql);
             PreparedStatement stok = c.prepareStatement(stokSql)) {
            for (DetailTransaksi d : t.getDetail()) {
                Barang b = d.getBarang();
                if (pastikanBarang(c, b, d.getJumlah(), triggerStok)) {
                    // Barang baru: stok lokal sudah final.
                } else if (!triggerStok) {
                    // Database tanpa trigger: kurangi stok dari aplikasi.
                    stok.setInt(1, d.getJumlah());
                    stok.setString(2, b.getKode());
                    stok.executeUpdate();
                }
                detail.setInt(1, transaksiId);
                detail.setString(2, b.getKode());
                detail.setInt(3, d.getJumlah());
                detail.setLong(4, d.getHargaSatuan());
                detail.setLong(5, b.getHargaBeli());
                detail.executeUpdate();
            }
        }
    }

    /**
     * Beberapa database sinar_mart sudah punya trigger yang mengurangi stok
     * otomatis saat detail transaksi disisipkan. Jika trigger ada, aplikasi
     * tidak boleh mengurangi stok lagi supaya tidak dobel.
     */
    private boolean adaTriggerKurangiStok(Connection c) throws SQLException {
        String sql = "SELECT COUNT(*) FROM information_schema.TRIGGERS "
                + "WHERE TRIGGER_SCHEMA=DATABASE() "
                + "AND TRIGGER_NAME='trg_t2_kurangi_stok_detail_transaksi'";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) > 0;
        }
    }

    /** @return true jika barang baru dibuat (stok lokal sudah final). */
    private boolean pastikanBarang(Connection c, Barang b, int jumlah, boolean triggerStok)
            throws SQLException {
        try (PreparedStatement cek = c.prepareStatement(
                "SELECT 1 FROM barang WHERE kode=?")) {
            cek.setString(1, b.getKode());
            try (ResultSet rs = cek.executeQuery()) {
                if (rs.next()) {
                    return false;
                }
            }
        }
        String sql = "INSERT INTO barang "
                + "(kode, nama, kategori, satuan, harga_beli, harga_jual, stok, stok_minimum, aktif) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, b.getKode());
            ps.setString(2, b.getNama());
            ps.setString(3, b.getKategori());
            ps.setString(4, b.getSatuan());
            ps.setLong(5, b.getHargaBeli());
            ps.setLong(6, b.getHargaJual());
            // Trigger akan mengurangi stok setelah detail disisipkan.
            ps.setInt(7, b.getStok() + (triggerStok ? jumlah : 0));
            ps.setInt(8, b.getStokMinimum());
            ps.setBoolean(9, b.isAktif());
            ps.executeUpdate();
        }
        return true;
    }

    // ------------------------------------------------------------- nomor

    /** Nomor urut terakhir di database untuk tanggal tertentu (0 jika belum ada). */
    public int nomorTerakhir(LocalDate tanggal) {
        if (!tersedia) {
            return 0;
        }
        String prefix = "TRX-" + tanggal.format(DateTimeFormatter.BASIC_ISO_DATE) + "-";
        String sql = "SELECT no_transaksi FROM transaksi WHERE no_transaksi LIKE ? "
                + "ORDER BY no_transaksi DESC LIMIT 1";
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String nomor = rs.getString(1);
                    return Integer.parseInt(nomor.substring(prefix.length()));
                }
            }
        } catch (SQLException | RuntimeException e) {
            if (e instanceof SQLException se) {
                gagal(se);
            }
        }
        return 0;
    }

    /** Jumlah transaksi unik di database, untuk indikator demo. */
    public int jumlahTransaksi() {
        if (!tersedia) {
            return 0;
        }
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM transaksi");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            gagal(e);
            return 0;
        }
    }

    // ------------------------------------------------------------- laporan

    /**
     * Ringkasan laporan langsung dari view database:
     * {@code v_laporan_penjualan_harian}, {@code v_laba_kotor},
     * {@code v_barang_terlaris}, dan {@code v_stok_menipis}.
     */
    public String ringkasanDatabase(LocalDate dari, LocalDate sampai) {
        if (!tersedia) {
            return "Database MySQL tidak terhubung.";
        }
        String label = (dari == null && sampai == null) ? "Semua data"
                : (dari == null ? "s.d. " + sampai : sampai == null ? "sejak " + dari
                : dari + " s.d. " + sampai);
        long total = 0;
        long tunai = 0;
        long qris = 0;
        long transfer = 0;
        int jumlah = 0;
        try (Connection c = buka()) {
            String sql = "SELECT tanggal, metode, jumlah_transaksi, total_penjualan "
                    + "FROM v_laporan_penjualan_harian WHERE 1=1"
                    + (dari != null ? " AND tanggal >= ?" : "")
                    + (sampai != null ? " AND tanggal <= ?" : "")
                    + " ORDER BY tanggal";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                int idx = 1;
                if (dari != null) {
                    ps.setObject(idx++, dari);
                }
                if (sampai != null) {
                    ps.setObject(idx, sampai);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int n = rs.getInt("jumlah_transaksi");
                        long nilai = rs.getLong("total_penjualan");
                        jumlah += n;
                        total += nilai;
                        switch (rs.getString("metode")) {
                            case "tunai" -> tunai += nilai;
                            case "qris" -> qris += nilai;
                            case "transfer" -> transfer += nilai;
                            default -> { }
                        }
                    }
                }
            }

            long hpp = 0;
            long laba = 0;
            String sqlLaba = "SELECT COALESCE(SUM(hpp),0) hpp, COALESCE(SUM(laba_kotor),0) laba "
                    + "FROM v_laba_kotor WHERE 1=1"
                    + (dari != null ? " AND tanggal >= ?" : "")
                    + (sampai != null ? " AND tanggal <= ?" : "");
            try (PreparedStatement ps = c.prepareStatement(sqlLaba)) {
                int idx = 1;
                if (dari != null) {
                    ps.setObject(idx++, dari);
                }
                if (sampai != null) {
                    ps.setObject(idx, sampai);
                }
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        hpp = rs.getLong("hpp");
                        laba = rs.getLong("laba");
                    }
                }
            }

            StringBuilder sb = new StringBuilder();
            sb.append("LAPORAN PENJUALAN (SUMBER: MYSQL)\n");
            sb.append("Periode: ").append(label).append('\n');
            sb.append("========================================\n");
            sb.append(String.format("Jumlah transaksi : %d%n", jumlah));
            sb.append(String.format("Total penjualan  : Rp %s%n", Struk.rp(total)));
            sb.append(String.format("  Tunai          : Rp %s%n", Struk.rp(tunai)));
            sb.append(String.format("  QRIS           : Rp %s%n", Struk.rp(qris)));
            sb.append(String.format("  Transfer       : Rp %s%n", Struk.rp(transfer)));
            sb.append(String.format("HPP              : Rp %s%n", Struk.rp(hpp)));
            sb.append(String.format("Laba kotor       : Rp %s%n", Struk.rp(laba)));

            sb.append("\nBARANG TERLARIS\n");
            sb.append("----------------------------------------\n");
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT kode_barang, nama, jumlah_terjual, omzet "
                            + "FROM v_barang_terlaris ORDER BY jumlah_terjual DESC LIMIT 5");
                 ResultSet rs = ps.executeQuery()) {
                boolean ada = false;
                int urut = 0;
                while (rs.next()) {
                    ada = true;
                    sb.append(String.format("%d. %-22s %d terjual (Rp %s)%n",
                            ++urut, rs.getString("nama"), rs.getInt("jumlah_terjual"),
                            Struk.rp(rs.getLong("omzet"))));
                }
                if (!ada) {
                    sb.append("(belum ada penjualan)\n");
                }
            }

            sb.append("\nSTOK MENIPIS\n");
            sb.append("----------------------------------------\n");
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT kode, nama, stok, stok_minimum, stok_rusak, kekurangan "
                            + "FROM v_stok_menipis ORDER BY kekurangan DESC, kode");
                 ResultSet rs = ps.executeQuery()) {
                boolean ada = false;
                while (rs.next()) {
                    ada = true;
                    sb.append(String.format("- %-20s stok %d (min %d, rusak %d, kurang %d)%n",
                            rs.getString("nama"), rs.getInt("stok"),
                            rs.getInt("stok_minimum"), rs.getInt("stok_rusak"),
                            rs.getInt("kekurangan")));
                }
                if (!ada) {
                    sb.append("(semua stok aman)\n");
                }
            }
            tersedia = true;
            pesan = "terhubung";
            return sb.toString();
        } catch (SQLException e) {
            gagal(e);
            return "Gagal membaca laporan database: " + pesan;
        }
    }

    /** Daftar utang pemasok dari view {@code v_utang_pemasok}. */
    public List<UtangPemasok> utangPemasok() {
        List<UtangPemasok> hasil = new ArrayList<>();
        if (!tersedia) {
            return hasil;
        }
        String sql = "SELECT penerimaan_id, no_faktur, pemasok, tanggal, jatuh_tempo, "
                + "status_bayar, total_pembelian, total_dibayar, sisa_utang "
                + "FROM v_utang_pemasok ORDER BY jatuh_tempo, penerimaan_id";
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new UtangPemasok(
                        rs.getInt("penerimaan_id"),
                        rs.getString("no_faktur"),
                        rs.getString("pemasok"),
                        rs.getObject("tanggal", LocalDate.class),
                        rs.getObject("jatuh_tempo", LocalDate.class),
                        rs.getString("status_bayar"),
                        rs.getLong("total_pembelian"),
                        rs.getLong("total_dibayar"),
                        rs.getLong("sisa_utang")));
            }
            tersedia = true;
            pesan = "terhubung";
        } catch (SQLException e) {
            gagal(e);
        }
        return hasil;
    }

    /** Jejak perubahan harga/stok untuk audit pemilik. */
    public List<JejakPerubahan> jejakPerubahan(int batas) {
        List<JejakPerubahan> hasil = new ArrayList<>();
        if (!tersedia) {
            return hasil;
        }
        String sql = "SELECT j.waktu, COALESCE(p.nama, '-') AS pengguna, j.tabel, j.aksi, "
                + "j.nilai_lama, j.nilai_baru, j.alasan "
                + "FROM jejak_perubahan j LEFT JOIN pengguna p ON p.id=j.pengguna_id "
                + "ORDER BY j.waktu DESC, j.id DESC LIMIT ?";
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, Math.max(1, batas));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new JejakPerubahan(
                            rs.getObject("waktu", LocalDateTime.class),
                            rs.getString("pengguna"),
                            rs.getString("tabel"),
                            rs.getString("aksi"),
                            rs.getString("nilai_lama"),
                            rs.getString("nilai_baru"),
                            rs.getString("alasan")));
                }
            }
            tersedia = true;
            pesan = "terhubung";
        } catch (SQLException e) {
            gagal(e);
        }
        return hasil;
    }

    // -------------------------------------------------------- harga khusus

    /**
     * Menetapkan harga khusus (clearance) lewat {@code sp_setujui_harga_khusus}.
     * Harga khusus otomatis menonaktifkan harga khusus lama untuk barang itu.
     */
    public boolean setujuiHargaKhusus(String kode, long harga, String alasan, String namaPemilik) {
        if (!tersedia) {
            return false;
        }
        try (Connection c = buka()) {
            int penggunaId = pastikanPengguna(c, namaPemilik, "pemilik");
            try (CallableStatement cs = c.prepareCall(
                    "{CALL sp_setujui_harga_khusus(?, ?, ?, ?)}")) {
                cs.setString(1, kode);
                cs.setLong(2, harga);
                cs.setInt(3, penggunaId);
                cs.setString(4, alasan);
                cs.execute();
            }
            tersedia = true;
            pesan = "terhubung";
            return true;
        } catch (SQLException e) {
            gagal(e);
            return false;
        }
    }

    // ------------------------------------------------- barang rusak terimaan

    /** Rincian barang rusak dari penerimaan yang sudah disetujui dan belum diputuskan. */
    public List<DetailRusakRingkas> muatDetailRusakMenunggu() {
        List<DetailRusakRingkas> hasil = new ArrayList<>();
        if (!tersedia) {
            return hasil;
        }
        String sql = "SELECT dp.id, p.no_faktur, dp.kode_barang, b.nama, dp.jumlah_rusak "
                + "FROM detail_penerimaan dp "
                + "JOIN penerimaan p ON p.id=dp.penerimaan_id "
                + "JOIN barang b ON b.kode=dp.kode_barang "
                + "WHERE p.status_verifikasi='disetujui' "
                + "AND dp.jumlah_rusak > 0 AND dp.keputusan_rusak='belum' "
                + "ORDER BY p.tanggal, dp.id";
        try (Connection c = buka();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(new DetailRusakRingkas(
                        rs.getInt("id"),
                        rs.getString("no_faktur"),
                        rs.getString("kode_barang"),
                        rs.getString("nama"),
                        rs.getInt("jumlah_rusak")));
            }
            tersedia = true;
            pesan = "terhubung";
        } catch (SQLException e) {
            gagal(e);
        }
        return hasil;
    }

    /** Keputusan pemilik atas barang rusak: dikembalikan, dibuang, atau dijual murah. */
    public boolean putuskanBarangRusak(int detailId, String keputusan, String namaPemilik) {
        if (!tersedia) {
            return false;
        }
        try (Connection c = buka()) {
            int penggunaId = pastikanPengguna(c, namaPemilik, "pemilik");
            try (CallableStatement cs = c.prepareCall(
                    "{CALL sp_putuskan_barang_rusak(?, ?, ?)}")) {
                cs.setInt(1, detailId);
                cs.setInt(2, penggunaId);
                cs.setString(3, keputusan);
                cs.execute();
            }
            tersedia = true;
            pesan = "terhubung";
            return true;
        } catch (SQLException e) {
            gagal(e);
            return false;
        }
    }

    // --------------------------------------------------- pembayaran pemasok

    /** Mencatat pembayaran utang pemasok lewat {@code sp_catat_pembayaran_pemasok}. */
    public boolean catatPembayaranPemasok(int penerimaanId, long jumlah, String metode,
                                          String catatan, String namaPengguna, String peranDb) {
        if (!tersedia) {
            return false;
        }
        try (Connection c = buka()) {
            int penggunaId = pastikanPengguna(c, namaPengguna, peranDb);
            try (CallableStatement cs = c.prepareCall(
                    "{CALL sp_catat_pembayaran_pemasok(?, ?, ?, ?, ?, ?)}")) {
                cs.setInt(1, penerimaanId);
                cs.setObject(2, LocalDate.now());
                cs.setLong(3, jumlah);
                cs.setString(4, metode);
                cs.setInt(5, penggunaId);
                cs.setString(6, catatan);
                cs.execute();
            }
            tersedia = true;
            pesan = "terhubung";
            return true;
        } catch (SQLException e) {
            gagal(e);
            return false;
        }
    }

    // ------------------------------------------------------- kelas ringkas

    public static final class PenerimaanRingkas {
        public final int id;
        public final String noFaktur;
        public final String pemasok;
        public final LocalDate tanggal;
        public final String statusBayar;
        public final long total;
        public final int jumlahBaik;
        public final int jumlahRusak;

        public PenerimaanRingkas(int id, String noFaktur, String pemasok, LocalDate tanggal,
                                 String statusBayar, long total, int jumlahBaik, int jumlahRusak) {
            this.id = id;
            this.noFaktur = noFaktur;
            this.pemasok = pemasok;
            this.tanggal = tanggal;
            this.statusBayar = statusBayar;
            this.total = total;
            this.jumlahBaik = jumlahBaik;
            this.jumlahRusak = jumlahRusak;
        }
    }

    public static final class DetailRusakRingkas {
        public final int detailId;
        public final String noFaktur;
        public final String kodeBarang;
        public final String namaBarang;
        public final int jumlahRusak;

        public DetailRusakRingkas(int detailId, String noFaktur, String kodeBarang,
                                  String namaBarang, int jumlahRusak) {
            this.detailId = detailId;
            this.noFaktur = noFaktur;
            this.kodeBarang = kodeBarang;
            this.namaBarang = namaBarang;
            this.jumlahRusak = jumlahRusak;
        }
    }

    public static final class UtangPemasok {
        public final int penerimaanId;
        public final String noFaktur;
        public final String pemasok;
        public final LocalDate tanggal;
        public final LocalDate jatuhTempo;
        public final String statusBayar;
        public final long totalPembelian;
        public final long totalDibayar;
        public final long sisaUtang;

        public UtangPemasok(int penerimaanId, String noFaktur, String pemasok,
                            LocalDate tanggal, LocalDate jatuhTempo, String statusBayar,
                            long totalPembelian, long totalDibayar, long sisaUtang) {
            this.penerimaanId = penerimaanId;
            this.noFaktur = noFaktur;
            this.pemasok = pemasok;
            this.tanggal = tanggal;
            this.jatuhTempo = jatuhTempo;
            this.statusBayar = statusBayar;
            this.totalPembelian = totalPembelian;
            this.totalDibayar = totalDibayar;
            this.sisaUtang = sisaUtang;
        }
    }

    public static final class JejakPerubahan {
        public final LocalDateTime waktu;
        public final String pengguna;
        public final String tabel;
        public final String aksi;
        public final String nilaiLama;
        public final String nilaiBaru;
        public final String alasan;

        public JejakPerubahan(LocalDateTime waktu, String pengguna, String tabel, String aksi,
                              String nilaiLama, String nilaiBaru, String alasan) {
            this.waktu = waktu;
            this.pengguna = pengguna;
            this.tabel = tabel;
            this.aksi = aksi;
            this.nilaiLama = nilaiLama;
            this.nilaiBaru = nilaiBaru;
            this.alasan = alasan;
        }
    }
}
