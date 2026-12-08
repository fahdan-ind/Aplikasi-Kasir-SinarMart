package sinarmart.model;

/** Satu baris barang di dalam transaksi (snapshot harga saat transaksi dibuat). */
public class DetailTransaksi {

    private final Barang barang;
    private int jumlah;
    private final long hargaSatuan;

    public DetailTransaksi(Barang barang, int jumlah, long hargaSatuan) {
        if (barang == null) {
            throw new IllegalArgumentException("Barang wajib diisi");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        this.barang = barang;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
    }

    public long subtotal() {
        return hargaSatuan * jumlah;
    }

    public Barang getBarang() {
        return barang;
    }

    public int getJumlah() {
        return jumlah;
    }

    void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        this.jumlah = jumlah;
    }

    public long getHargaSatuan() {
        return hargaSatuan;
    }
}
