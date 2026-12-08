package sinarmart.util;

import sinarmart.model.Barang;
import sinarmart.model.Pengguna;
import sinarmart.model.Retur;
import sinarmart.model.Transaksi;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/**
 * Penyimpanan lokal berbasis berkas JSON + properties.
 * Semua data berada di folder "data" (dapat diubah lewat -Dsinarmart.data=...).
 */
public class Penyimpanan {

    private final Path dataDir;

    public Penyimpanan() {
        this(Paths.get(System.getProperty("sinarmart.data", "data")));
    }

    public Penyimpanan(Path dataDir) {
        this.dataDir = dataDir.toAbsolutePath();
        try {
            Files.createDirectories(this.dataDir);
        } catch (IOException e) {
            throw new UncheckedIOException("Tidak dapat membuat folder data: " + this.dataDir, e);
        }
    }

    public Path getDataDir() {
        return dataDir;
    }

    // ------------------------------------------------------------------ barang

    public List<Barang> muatBarang() {
        Path file = dataDir.resolve("barang.json");
        if (!Files.exists(file)) {
            List<Barang> seed = dataContoh();
            simpanBarang(seed);
            return seed;
        }
        try {
            Object root = Json.parse(Files.readString(file, StandardCharsets.UTF_8));
            List<Barang> hasil = new ArrayList<>();
            if (root instanceof List<?> list) {
                for (Object o : list) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> m = (Map<String, Object>) o;
                    Barang b = new Barang(
                            str(m.get("kode")), str(m.get("nama")), str(m.get("kategori")),
                            str(m.get("satuan")), angka(m.get("hargaBeli")), angka(m.get("hargaJual")),
                            (int) angka(m.get("stok")), (int) angka(m.get("stokMinimum")),
                            (int) angka(m.getOrDefault("stokRusak", 0)));
                    b.setAktif(Boolean.TRUE.equals(m.get("aktif")));
                    Object hargaKhusus = m.get("hargaKhusus");
                    if (hargaKhusus != null) {
                        b.setHargaKhusus((long) angka(hargaKhusus));
                    }
                    hasil.add(b);
                }
            }
            return hasil;
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Gagal membaca barang.json: " + e.getMessage(), e);
        }
    }

    public void simpanBarang(List<Barang> daftar) {
        List<Object> data = new ArrayList<>();
        for (Barang b : daftar) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("kode", b.getKode());
            m.put("nama", b.getNama());
            m.put("kategori", b.getKategori());
            m.put("satuan", b.getSatuan());
            m.put("hargaBeli", b.getHargaBeli());
            m.put("hargaJual", b.getHargaJual());
            m.put("stok", b.getStok());
            m.put("stokMinimum", b.getStokMinimum());
            m.put("stokRusak", b.getStokRusak());
            m.put("aktif", b.isAktif());
            if (b.getHargaKhusus() != null) {
                m.put("hargaKhusus", b.getHargaKhusus());
            }
            data.add(m);
        }
        tulis(dataDir.resolve("barang.json"), Json.write(data));
    }

    // --------------------------------------------------------------- transaksi

    public List<Transaksi> muatTransaksi(List<Barang> daftarBarang) {
        Path file = dataDir.resolve("transaksi.json");
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        List<Transaksi> hasil = new ArrayList<>();
        try {
            Object root = Json.parse(Files.readString(file, StandardCharsets.UTF_8));
            if (root instanceof List<?> list) {
                for (Object o : list) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> m = (Map<String, Object>) o;
                    hasil.add(Transaksi.dariMap(m, kode -> cari(daftarBarang, kode)));
                }
            }
            return hasil;
        } catch (IOException | RuntimeException e) {
            // Jangan menghapus data pengguna: cadangkan berkas rusak lalu mulai kosong.
            try {
                Files.copy(file, dataDir.resolve("transaksi.rusak.json"),
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                // abaikan
            }
            System.err.println("transaksi.json tidak terbaca, dicadangkan: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void simpanTransaksi(List<Transaksi> daftar) {
        List<Object> data = new ArrayList<>();
        for (Transaksi t : daftar) {
            data.add(t.keMap());
        }
        tulis(dataDir.resolve("transaksi.json"), Json.write(data));
    }

    private static Barang cari(List<Barang> daftar, String kode) {
        for (Barang b : daftar) {
            if (b.getKode().equals(kode)) {
                return b;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ retur

    public List<Retur> muatRetur() {
        Path file = dataDir.resolve("retur.json");
        List<Retur> hasil = new ArrayList<>();
        if (!Files.exists(file)) {
            return hasil;
        }
        try {
            Object root = Json.parse(Files.readString(file, StandardCharsets.UTF_8));
            if (root instanceof List<?> list) {
                for (Object o : list) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> m = (Map<String, Object>) o;
                    hasil.add(Retur.dariMap(m));
                }
            }
            return hasil;
        } catch (IOException | RuntimeException e) {
            try {
                Files.copy(file, dataDir.resolve("retur.rusak.json"),
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ignored) {
                // abaikan
            }
            System.err.println("retur.json tidak terbaca, dicadangkan: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void simpanRetur(List<Retur> daftar) {
        List<Object> data = new ArrayList<>();
        for (Retur r : daftar) {
            data.add(r.keMap());
        }
        tulis(dataDir.resolve("retur.json"), Json.write(data));
    }

    /** Nomor retur berurutan per tanggal: RTR-yyyymmdd-nnnn. */
    public synchronized String nomorReturBerikutnya(LocalDate tanggal) {
        Path file = dataDir.resolve("nomor-retur.properties");
        Properties p = muatNomor(file);
        String kunci = tanggal.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int urut = Integer.parseInt(p.getProperty(kunci, "0")) + 1;
        p.setProperty(kunci, String.valueOf(urut));
        simpanNomor(file, p);
        return Retur.buatNomor(tanggal, urut);
    }

    // -------------------------------------------------------- nomor transaksi

    /** Nomor otomatis berurutan per tanggal: TRX-yyyymmdd-nnnn. */
    public synchronized String nomorBerikutnya(LocalDate tanggal) {
        Path file = dataDir.resolve("nomor.properties");
        Properties p = muatNomor(file);
        String kunci = tanggal.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int urut = Integer.parseInt(p.getProperty(kunci, "0")) + 1;
        p.setProperty(kunci, String.valueOf(urut));
        simpanNomor(file, p);
        return String.format("TRX-%s-%04d", kunci, urut);
    }

    /**
     * Menyamakan counter lokal dengan nomor terakhir di database.
     * Dipakai agar nomor baru tidak bentrok dengan transaksi yang sudah ada
     * di MySQL (misalnya setelah database diisi dari sesi lain).
     */
    public synchronized void sinkronNomor(LocalDate tanggal, int nomorTerakhir) {
        if (nomorTerakhir <= 0) {
            return;
        }
        Path file = dataDir.resolve("nomor.properties");
        Properties p = muatNomor(file);
        String kunci = tanggal.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int sekarang = Integer.parseInt(p.getProperty(kunci, "0"));
        if (nomorTerakhir > sekarang) {
            p.setProperty(kunci, String.valueOf(nomorTerakhir));
            simpanNomor(file, p);
        }
    }

    private Properties muatNomor(Path file) {
        Properties p = new Properties();
        if (Files.exists(file)) {
            try (Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                p.load(r);
            } catch (IOException e) {
                throw new UncheckedIOException("Gagal membaca nomor.properties", e);
            }
        }
        return p;
    }

    private void simpanNomor(Path file, Properties p) {
        try (Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            p.store(w, "Penomoran transaksi Sinar Mart");
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal menyimpan nomor.properties", e);
        }
    }

    // ---------------------------------------------------------------- struk

    public Path simpanStruk(Transaksi t) {
        Path file = dataDir.resolve("struk").resolve(t.getNomor() + ".txt");
        tulis(file, sinarmart.model.Struk.buat(t));
        return file;
    }

    // ------------------------------------------------------- kunci server

    public Set<String> muatKunciServer() {
        Path file = dataDir.resolve("server.json");
        Set<String> hasil = new LinkedHashSet<>();
        if (!Files.exists(file)) {
            return hasil;
        }
        try {
            Object root = Json.parse(Files.readString(file, StandardCharsets.UTF_8));
            if (root instanceof List<?> list) {
                for (Object o : list) {
                    hasil.add(String.valueOf(o));
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("server.json tidak terbaca: " + e.getMessage());
        }
        return hasil;
    }

    public void simpanKunciServer(Set<String> kunci) {
        tulis(dataDir.resolve("server.json"), Json.write(new ArrayList<>(kunci)));
    }

    // --------------------------------------------------------------- pengguna

    /**
     * Cache akun untuk login saat database mati. Berkas ini berisi hash
     * password (bcrypt/SHA-256), bukan password asli.
     */
    public List<Pengguna> muatPengguna() {
        Path file = dataDir.resolve("pengguna.json");
        List<Pengguna> hasil = new ArrayList<>();
        if (!Files.exists(file)) {
            return hasil;
        }
        try {
            Object root = Json.parse(Files.readString(file, StandardCharsets.UTF_8));
            if (root instanceof List<?> list) {
                for (Object o : list) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> m = (Map<String, Object>) o;
                    hasil.add(new Pengguna(
                            (int) angka(m.getOrDefault("id", 0)),
                            str(m.get("nama")),
                            str(m.get("username")),
                            str(m.get("passwordHash")),
                            sinarmart.model.Peran.dariDb(str(m.get("peran"))),
                            Boolean.TRUE.equals(m.get("aktif"))));
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("pengguna.json tidak terbaca: " + e.getMessage());
        }
        return hasil;
    }

    public void simpanPengguna(List<Pengguna> daftar) {
        List<Object> data = new ArrayList<>();
        for (Pengguna p : daftar) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", p.getId());
            m.put("nama", p.getNama());
            m.put("username", p.getUsername());
            m.put("passwordHash", p.getPasswordHash());
            m.put("peran", p.getPeranDb());
            m.put("aktif", p.isAktif());
            data.add(m);
        }
        tulis(dataDir.resolve("pengguna.json"), Json.write(data));
    }

    // ------------------------------------------------------------------ util

    private void tulis(Path file, String isi) {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, isi, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal menulis " + file + ": " + e.getMessage(), e);
        }
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private static long angka(Object o) {
        if (o instanceof Number n) {
            return n.longValue();
        }
        return Long.parseLong(String.valueOf(o));
    }

    // ------------------------------------------------------------ data contoh

    public static List<Barang> dataContoh() {
        List<Barang> d = new ArrayList<>();
        d.add(new Barang("BRG001", "Beras 5 kg", "Sembako", "karung", 62_000, 68_000, 40, 10));
        d.add(new Barang("BRG002", "Minyak 1 L", "Sembako", "botol", 15_000, 18_000, 60, 15));
        d.add(new Barang("BRG003", "Teh Botol", "Minuman", "botol", 3_500, 5_000, 20, 5));
        d.add(new Barang("BRG004", "Gula Pasir 1 kg", "Sembako", "kg", 14_000, 17_000, 30, 10));
        d.add(new Barang("BRG005", "Telur 1 kg", "Sembako", "kg", 25_000, 29_000, 25, 8));
        d.add(new Barang("BRG006", "Mie Instan", "Makanan", "bungkus", 2_800, 3_500, 100, 20));
        d.add(new Barang("BRG007", "Kopi Sachet", "Minuman", "sachet", 1_200, 2_000, 80, 20));
        d.add(new Barang("BRG008", "Sabun Mandi", "Perlengkapan Mandi", "pcs", 3_500, 5_000, 40, 10));
        d.add(new Barang("BRG009", "Shampo Sachet", "Perlengkapan Mandi", "sachet", 800, 1_500, 60, 15));
        d.add(new Barang("BRG010", "Air Mineral 600 ml", "Minuman", "botol", 2_500, 4_000, 50, 12));
        d.add(new Barang("BRG011", "Roti Tawar", "Makanan", "bungkus", 12_000, 15_000, 15, 5));
        d.add(new Barang("BRG012", "Susu UHT 1 L", "Minuman", "kotak", 16_000, 20_000, 2, 6));
        d.add(new Barang("BRG013", "Detergen 800 g", "Rumah Tangga", "bungkus", 18_000, 23_000, 12, 5));
        d.add(new Barang("BRG014", "Tisu Gulung", "Rumah Tangga", "pcs", 4_000, 6_000, 9, 4));
        d.add(new Barang("BRG015", "Beras 1 kg", "Sembako", "kg", 13_000, 15_000, 7, 10));
        d.add(new Barang("BRG016", "Minyak 2 L", "Sembako", "botol", 29_000, 35_000, 25, 8));
        return d;
    }
}
