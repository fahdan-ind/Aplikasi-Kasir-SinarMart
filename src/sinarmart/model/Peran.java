package sinarmart.model;

/**
 * Peran pengguna pada aplikasi kasir (aturan bisnis nomor 10).
 * Kasir hanya boleh bertransaksi dan menutup kasir; admin gudang mengelola
 * barang dan stok; pemilik dapat mengakses semua menu termasuk laporan.
 */
public enum Peran {

    KASIR("Kasir", "kasir"),
    ADMIN_GUDANG("Admin Gudang", "admin_gudang"),
    PEMILIK("Pemilik", "pemilik"),
    PEMASOK("Pemasok", "pemasok");

    private final String label;
    private final String kodeDb;

    Peran(String label, String kodeDb) {
        this.label = label;
        this.kodeDb = kodeDb;
    }

    public String getLabel() {
        return label;
    }

    /** Kode peran sesuai enum kolom {@code pengguna.peran}. */
    public String getKodeDb() {
        return kodeDb;
    }

    public boolean bolehTransaksi() {
        return this == KASIR || this == PEMILIK;
    }

    public boolean bolehGudang() {
        return this == ADMIN_GUDANG || this == PEMILIK;
    }

    public boolean bolehLaporan() {
        return this == PEMILIK;
    }

    public static Peran dariLabel(String label) {
        if (label != null) {
            for (Peran p : values()) {
                if (p.label.equalsIgnoreCase(label.trim())) {
                    return p;
                }
            }
        }
        return KASIR;
    }

    /** Membaca kode peran dari database ({@code pemilik}, {@code kasir}, ...). */
    public static Peran dariDb(String kode) {
        if (kode != null) {
            String k = kode.trim().toLowerCase().replace(' ', '_');
            for (Peran p : values()) {
                if (p.kodeDb.equals(k) || p.name().equalsIgnoreCase(k)) {
                    return p;
                }
            }
        }
        return KASIR;
    }

    @Override
    public String toString() {
        return label;
    }
}
