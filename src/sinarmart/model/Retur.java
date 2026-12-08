package sinarmart.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Retur barang (aturan bisnis nomor 7 dan proses bisnis P5).
 * Retur hanya boleh maksimal 2 hari setelah transaksi, harus menyertakan
 * nomor transaksi, dan jumlahnya tidak boleh melebihi jumlah yang dibeli.
 */
public class Retur {

    /** Status persetujuan sesuai enum {@code retur.status} di database. */
    public enum Status { MENUNGGU, DISETUJUI, DITOLAK }

    private String noRetur;
    private final String noTransaksi;
    private final LocalDateTime waktu;
    private final String kodeBarang;
    private final String namaBarang;
    private final int jumlah;
    private final String alasan;
    private final boolean layakJual;
    private final long nominalKembali;
    private final String tindakan;
    private Status status;
    private String disetujuiOleh;

    public Retur(String noRetur, String noTransaksi, LocalDateTime waktu,
                 String kodeBarang, String namaBarang, int jumlah, String alasan,
                 boolean layakJual, long nominalKembali) {
        this(noRetur, noTransaksi, waktu, kodeBarang, namaBarang, jumlah, alasan,
                layakJual, nominalKembali, "uang_kembali", Status.MENUNGGU, null);
    }

    public Retur(String noRetur, String noTransaksi, LocalDateTime waktu,
                 String kodeBarang, String namaBarang, int jumlah, String alasan,
                 boolean layakJual, long nominalKembali, String tindakan,
                 Status status, String disetujuiOleh) {
        if (noRetur == null || noRetur.isBlank()) {
            throw new IllegalArgumentException("Nomor retur wajib diisi");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah retur harus lebih dari 0");
        }
        if (alasan == null || alasan.isBlank()) {
            throw new IllegalArgumentException("Alasan retur wajib diisi");
        }
        if (nominalKembali < 0) {
            throw new IllegalArgumentException("Nominal kembali tidak boleh negatif");
        }
        if (tindakan == null || tindakan.isBlank()) {
            tindakan = "uang_kembali";
        }
        if (!"uang_kembali".equals(tindakan) && !"tukar_barang".equals(tindakan)) {
            throw new IllegalArgumentException("Tindakan retur harus uang_kembali atau tukar_barang");
        }
        this.noRetur = noRetur;
        this.noTransaksi = noTransaksi;
        this.waktu = waktu;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.jumlah = jumlah;
        this.alasan = alasan;
        this.layakJual = layakJual;
        this.nominalKembali = nominalKembali;
        this.tindakan = tindakan;
        this.status = status == null ? Status.MENUNGGU : status;
        this.disetujuiOleh = disetujuiOleh;
    }

    /**
     * Membuat retur setelah memvalidasi aturan bisnis.
     *
     * @param sekarang waktu proses retur; dipakai untuk menguji batas 2 hari
     */
    public static Retur buat(String noRetur, Transaksi transaksi, Barang barang, int jumlah,
                             String alasan, boolean layakJual, LocalDateTime sekarang) {
        if (transaksi == null || !transaksi.isLunas()) {
            throw new IllegalStateException("Retur hanya untuk transaksi yang sudah lunas");
        }
        if (barang == null) {
            throw new IllegalArgumentException("Barang retur wajib dipilih");
        }
        if (alasan == null || alasan.isBlank()) {
            throw new IllegalArgumentException("Alasan retur wajib diisi");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah retur harus lebih dari 0");
        }
        long hari = ChronoUnit.DAYS.between(
                transaksi.getWaktu().toLocalDate(), sekarang.toLocalDate());
        if (hari < 0 || hari > 2) {
            throw new IllegalStateException(
                    "Retur hanya boleh maksimal 2 hari setelah pembelian (sudah " + hari + " hari)");
        }
        DetailTransaksi detail = transaksi.cariDetail(barang.getKode());
        if (detail == null) {
            throw new IllegalStateException(
                    "Barang " + barang.getNama() + " tidak ada pada transaksi " + transaksi.getNomor());
        }
        if (jumlah > detail.getJumlah()) {
            throw new IllegalStateException(
                    "Jumlah retur melebihi jumlah pembelian (" + detail.getJumlah() + ")");
        }
        long nominal = detail.getHargaSatuan() * jumlah;
        return new Retur(noRetur, transaksi.getNomor(), sekarang, barang.getKode(),
                barang.getNama(), jumlah, alasan.trim(), layakJual, nominal);
    }

    public static String buatNomor(LocalDate tanggal, int urut) {
        return String.format("RTR-%s-%04d",
                tanggal.format(DateTimeFormatter.BASIC_ISO_DATE), urut);
    }

    public Map<String, Object> keMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("noRetur", noRetur);
        m.put("noTransaksi", noTransaksi);
        m.put("waktu", waktu.toString());
        m.put("kodeBarang", kodeBarang);
        m.put("namaBarang", namaBarang);
        m.put("jumlah", jumlah);
        m.put("alasan", alasan);
        m.put("layakJual", layakJual);
        m.put("nominalKembali", nominalKembali);
        m.put("tindakan", tindakan);
        m.put("status", status.name());
        if (disetujuiOleh != null && !disetujuiOleh.isBlank()) {
            m.put("disetujuiOleh", disetujuiOleh);
        }
        return m;
    }

    public static Retur dariMap(Map<String, Object> m) {
        Status status = Status.MENUNGGU;
        if (m.get("status") != null) {
            try {
                status = Status.valueOf(String.valueOf(m.get("status")));
            } catch (IllegalArgumentException ignored) {
                status = Status.MENUNGGU;
            }
        }
        String tindakan = m.get("tindakan") == null
                ? "uang_kembali" : String.valueOf(m.get("tindakan"));
        String disetujuiOleh = m.get("disetujuiOleh") == null
                ? null : String.valueOf(m.get("disetujuiOleh"));
        return new Retur(
                String.valueOf(m.get("noRetur")),
                String.valueOf(m.get("noTransaksi")),
                LocalDateTime.parse(String.valueOf(m.get("waktu"))),
                String.valueOf(m.get("kodeBarang")),
                String.valueOf(m.get("namaBarang")),
                (int) angka(m.get("jumlah")),
                String.valueOf(m.get("alasan")),
                Boolean.TRUE.equals(m.get("layakJual")),
                angka(m.get("nominalKembali")),
                tindakan, status, disetujuiOleh);
    }

    private static long angka(Object o) {
        if (o instanceof Number n) {
            return n.longValue();
        }
        return Long.parseLong(String.valueOf(o));
    }

    public String getNoRetur() {
        return noRetur;
    }

    /**
     * Nomor retur dapat diganti sekali bila database menerbitkan nomor sendiri
     * lewat {@code sp_ajukan_retur}, agar data lokal dan MySQL memakai nomor sama.
     */
    public void setNoRetur(String noRetur) {
        if (noRetur == null || noRetur.isBlank()) {
            throw new IllegalArgumentException("Nomor retur wajib diisi");
        }
        this.noRetur = noRetur;
    }

    public String getNoTransaksi() {
        return noTransaksi;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public int getJumlah() {
        return jumlah;
    }

    public String getAlasan() {
        return alasan;
    }

    public boolean isLayakJual() {
        return layakJual;
    }

    public long getNominalKembali() {
        return nominalKembali;
    }

    public String getTindakan() {
        return tindakan;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status == null ? Status.MENUNGGU : status;
    }

    public String getDisetujuiOleh() {
        return disetujuiOleh;
    }

    public void setDisetujuiOleh(String disetujuiOleh) {
        this.disetujuiOleh = disetujuiOleh;
    }

    public boolean isMenunggu() {
        return status == Status.MENUNGGU;
    }
}
