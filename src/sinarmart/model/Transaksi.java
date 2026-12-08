package sinarmart.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Transaksi penjualan. Aturan penting:
 * - diskon 5% hanya bila subtotal > Rp100.000 (tepat 100.000 tidak diskon);
 * - nomor TRX dibuat sekali dan berurutan;
 * - kunci unik dibuat sekali saat transaksi dibuat (anti-duplikat);
 * - transaksi LUNAS bersifat immutable (aturan 6).
 */
public class Transaksi {

    public enum Status { DRAFT, LUNAS }

    public enum StatusKirim { MENUNGGU, TERKIRIM }

    private final String nomor;
    private final String kunciUnik;
    private final LocalDateTime waktu;
    private final String kasir;
    private final String shiftId;
    private final List<DetailTransaksi> detail = new ArrayList<>();
    private Status status = Status.DRAFT;
    private Pembayaran pembayaran;
    private StatusKirim statusKirim = StatusKirim.MENUNGGU;
    private boolean strukDicetak;
    private Integer shiftDbId;
    private String buktiBayar;

    public Transaksi(String nomor, String kunciUnik, LocalDateTime waktu,
                     String kasir, String shiftId) {
        this.nomor = nomor;
        this.kunciUnik = kunciUnik;
        this.waktu = waktu;
        this.kasir = kasir;
        this.shiftId = shiftId;
    }

    // ------------------------------------------------------------------ item

    public void tambahBarang(Barang barang, int jumlah) {
        pastikanBelumLunas();
        if (barang == null) {
            throw new IllegalArgumentException("Barang wajib dipilih");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        int sudahDiKeranjang = 0;
        for (DetailTransaksi d : detail) {
            if (d.getBarang().getKode().equals(barang.getKode())) {
                sudahDiKeranjang = d.getJumlah();
            }
        }
        if (!barang.cekStok(sudahDiKeranjang + jumlah)) {
            throw new IllegalStateException(
                    "Stok " + barang.getNama() + " tidak cukup. Tersedia " + barang.getStok());
        }
        for (DetailTransaksi d : detail) {
            if (d.getBarang().getKode().equals(barang.getKode())) {
                d.setJumlah(d.getJumlah() + jumlah);
                return;
            }
        }
        detail.add(new DetailTransaksi(barang, jumlah, barang.getHargaJualEfektif()));
    }

    public void ubahJumlah(String kodeBarang, int jumlahBaru) {
        pastikanBelumLunas();
        DetailTransaksi target = cariDetail(kodeBarang);
        if (target == null) {
            throw new IllegalArgumentException("Barang tidak ada di keranjang");
        }
        if (jumlahBaru <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0. Gunakan batalkan barang.");
        }
        if (jumlahBaru > target.getBarang().getStok()) {
            throw new IllegalStateException(
                    "Stok " + target.getBarang().getNama() + " tidak cukup. Tersedia "
                            + target.getBarang().getStok());
        }
        target.setJumlah(jumlahBaru);
    }

    public void batalkanBarang(String kodeBarang) {
        pastikanBelumLunas();
        DetailTransaksi target = cariDetail(kodeBarang);
        if (target == null) {
            throw new IllegalArgumentException("Barang tidak ada di keranjang");
        }
        detail.remove(target);
    }

    public DetailTransaksi cariDetail(String kodeBarang) {
        for (DetailTransaksi d : detail) {
            if (d.getBarang().getKode().equals(kodeBarang)) {
                return d;
            }
        }
        return null;
    }

    // --------------------------------------------------------------- nominal

    public long subtotal() {
        long total = 0;
        for (DetailTransaksi d : detail) {
            total += d.subtotal();
        }
        return total;
    }

    public long diskon() {
        long subtotal = subtotal();
        if (subtotal > 100_000) {
            return Math.round(subtotal * 0.05);
        }
        return 0;
    }

    public long total() {
        return subtotal() - diskon();
    }

    // -------------------------------------------------------------- pelunasan

    public void lunasi(Pembayaran pembayaran) {
        pastikanBelumLunas();
        if (detail.isEmpty()) {
            throw new IllegalStateException("Transaksi tidak boleh kosong");
        }
        long total = total();
        pembayaran.validasi(total);

        // Validasi stok seluruh item dulu supaya tidak ada pengurangan setengah jalan.
        for (DetailTransaksi d : detail) {
            if (!d.getBarang().cekStok(d.getJumlah())) {
                throw new IllegalStateException(
                        "Stok " + d.getBarang().getNama() + " tidak cukup. Tersedia "
                                + d.getBarang().getStok());
            }
        }
        for (DetailTransaksi d : detail) {
            d.getBarang().kurangiStok(d.getJumlah());
        }
        this.pembayaran = pembayaran;
        this.status = Status.LUNAS;
    }

    private void pastikanBelumLunas() {
        if (status == Status.LUNAS) {
            throw new IllegalStateException(
                    "Transaksi " + nomor + " sudah lunas dan tidak boleh diubah atau dihapus");
        }
    }

    /** @return true jika baru saja dicetak; false jika sudah pernah dicetak. */
    public boolean tandaiStrukDicetak() {
        if (status != Status.LUNAS) {
            throw new IllegalStateException("Struk hanya dapat dicetak untuk transaksi lunas");
        }
        if (strukDicetak) {
            return false;
        }
        strukDicetak = true;
        return true;
    }

    // ------------------------------------------------------------- persistence

    public Map<String, Object> keMap() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("nomor", nomor);
        m.put("kunci", kunciUnik);
        m.put("waktu", waktu.toString());
        m.put("kasir", kasir);
        m.put("shift", shiftId);
        m.put("status", status.name());
        m.put("statusKirim", statusKirim.name());
        m.put("strukDicetak", strukDicetak);
        if (shiftDbId != null) {
            m.put("shiftDbId", shiftDbId);
        }
        if (buktiBayar != null && !buktiBayar.isBlank()) {
            m.put("buktiBayar", buktiBayar);
        }
        if (pembayaran != null) {
            m.put("metode", pembayaran.getMetode());
            m.put("nominal", pembayaran.getNominal());
            m.put("tunai", pembayaran instanceof Tunai);
        }
        List<Object> items = new ArrayList<>();
        for (DetailTransaksi d : detail) {
            Map<String, Object> im = new LinkedHashMap<>();
            im.put("kode", d.getBarang().getKode());
            im.put("nama", d.getBarang().getNama());
            im.put("jumlah", d.getJumlah());
            im.put("harga", d.getHargaSatuan());
            items.add(im);
        }
        m.put("items", items);
        m.put("subtotal", subtotal());
        m.put("diskon", diskon());
        m.put("total", total());
        return m;
    }

    @SuppressWarnings("unchecked")
    public static Transaksi dariMap(Map<String, Object> m, java.util.function.Function<String, Barang> cariBarang) {
        Transaksi t = new Transaksi(
                String.valueOf(m.get("nomor")),
                String.valueOf(m.get("kunci")),
                LocalDateTime.parse(String.valueOf(m.get("waktu"))),
                String.valueOf(m.get("kasir")),
                String.valueOf(m.get("shift")));
        t.status = Status.valueOf(String.valueOf(m.get("status")));
        t.statusKirim = StatusKirim.valueOf(String.valueOf(m.get("statusKirim")));
        t.strukDicetak = Boolean.TRUE.equals(m.get("strukDicetak"));
        if (m.get("shiftDbId") != null) {
            t.shiftDbId = (int) angka(m.get("shiftDbId"));
        }
        if (m.get("buktiBayar") != null) {
            t.buktiBayar = String.valueOf(m.get("buktiBayar"));
        }

        Object itemsObj = m.get("items");
        if (itemsObj instanceof List<?> items) {
            for (Object o : items) {
                Map<String, Object> im = (Map<String, Object>) o;
                String kode = String.valueOf(im.get("kode"));
                Barang barang = cariBarang.apply(kode);
                if (barang == null) {
                    barang = new Barang(kode, String.valueOf(im.get("nama")), "-", "pcs",
                            0, angka(im.get("harga")), 0, 0);
                }
                t.detail.add(new DetailTransaksi(barang, (int) angka(im.get("jumlah")),
                        angka(im.get("harga"))));
            }
        }

        if (m.get("metode") != null) {
            long nominal = angka(m.get("nominal"));
            boolean tunai = Boolean.TRUE.equals(m.get("tunai"));
            t.pembayaran = tunai
                    ? new Tunai(nominal)
                    : new NonTunai(String.valueOf(m.get("metode")), nominal);
        }
        return t;
    }

    private static long angka(Object o) {
        if (o instanceof Number n) {
            return n.longValue();
        }
        return Long.parseLong(String.valueOf(o));
    }

    // ------------------------------------------------------------------ getter

    public String getNomor() {
        return nomor;
    }

    public String getKunciUnik() {
        return kunciUnik;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public String getKasir() {
        return kasir;
    }

    public String getShiftId() {
        return shiftId;
    }

    public List<DetailTransaksi> getDetail() {
        return List.copyOf(detail);
    }

    public boolean isEmpty() {
        return detail.isEmpty();
    }

    public Status getStatus() {
        return status;
    }

    public boolean isLunas() {
        return status == Status.LUNAS;
    }

    public Pembayaran getPembayaran() {
        return pembayaran;
    }

    public StatusKirim getStatusKirim() {
        return statusKirim;
    }

    public void setStatusKirim(StatusKirim statusKirim) {
        this.statusKirim = statusKirim;
    }

    public boolean isStrukDicetak() {
        return strukDicetak;
    }

    /** Id shift di database MySQL; null jika transaksi dibuat saat offline. */
    public Integer getShiftDbId() {
        return shiftDbId;
    }

    public void setShiftDbId(Integer shiftDbId) {
        this.shiftDbId = shiftDbId;
    }

    /** Nomor referensi QRIS/transfer; null untuk pembayaran tunai. */
    public String getBuktiBayar() {
        return buktiBayar;
    }

    public void setBuktiBayar(String buktiBayar) {
        this.buktiBayar = buktiBayar == null || buktiBayar.isBlank() ? null : buktiBayar.trim();
    }
}
