package sinarmart.model;

/**
 * Barang yang dijual di Toko Sinar Mart.
 * Harga jual disimpan sebagai snapshot di DetailTransaksi agar riwayat harga tidak berubah
 * ketika pemilik memperbarui harga (P1 / aturan bisnis).
 */
public class Barang {

    private final String kode;
    private String nama;
    private String kategori;
    private String satuan;
    private long hargaBeli;
    private long hargaJual;
    private int stok;
    private int stokMinimum;
    private int stokRusak;
    private Long hargaKhusus;
    private boolean aktif;

    public Barang(String kode, String nama, String kategori, String satuan,
                  long hargaBeli, long hargaJual, int stok, int stokMinimum) {
        this(kode, nama, kategori, satuan, hargaBeli, hargaJual, stok, stokMinimum, 0);
    }

    /**
     * Konstruktor lengkap sesuai kolom tabel {@code barang} terbaru:
     * {@code stok}, {@code stok_minimum}, dan {@code stok_rusak}.
     */
    public Barang(String kode, String nama, String kategori, String satuan,
                  long hargaBeli, long hargaJual, int stok, int stokMinimum, int stokRusak) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode barang wajib diisi");
        }
        if (hargaJual < hargaBeli) {
            throw new IllegalArgumentException("Harga jual tidak boleh lebih rendah dari harga beli");
        }
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        if (stokMinimum < 0) {
            throw new IllegalArgumentException("Stok minimum tidak boleh negatif");
        }
        if (stokRusak < 0) {
            throw new IllegalArgumentException("Stok rusak tidak boleh negatif");
        }
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.satuan = satuan;
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.stokRusak = stokRusak;
        this.aktif = true;
    }

    public boolean cekStok(int jumlah) {
        return aktif && jumlah > 0 && stok >= jumlah;
    }

    public void kurangiStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        if (!aktif) {
            throw new IllegalStateException("Barang " + nama + " sudah tidak aktif");
        }
        if (stok < jumlah) {
            throw new IllegalStateException(
                    "Stok " + nama + " tidak cukup. Sisa " + stok + ", diminta " + jumlah);
        }
        stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        stok += jumlah;
    }

    /** Barang retur yang tidak layak jual masuk ke kolom {@code stok_rusak}. */
    public void tambahStokRusak(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        stokRusak += jumlah;
    }

    public void kurangiStokRusak(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        }
        if (stokRusak < jumlah) {
            throw new IllegalStateException(
                    "Stok rusak " + nama + " tidak cukup. Sisa " + stokRusak + ", diminta " + jumlah);
        }
        stokRusak -= jumlah;
    }

    public boolean stokMenipis() {
        return stok <= stokMinimum;
    }

    public String getKode() {
        return kode;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public String getSatuan() {
        return satuan;
    }

    public void setSatuan(String satuan) {
        this.satuan = satuan;
    }

    public long getHargaBeli() {
        return hargaBeli;
    }

    public void setHargaBeli(long hargaBeli) {
        if (hargaJual < hargaBeli) {
            throw new IllegalArgumentException("Harga jual tidak boleh lebih rendah dari harga beli");
        }
        this.hargaBeli = hargaBeli;
    }

    public long getHargaJual() {
        return hargaJual;
    }

    public void setHargaJual(long hargaJual) {
        if (hargaJual < hargaBeli) {
            throw new IllegalArgumentException(
                    "Harga jual tidak boleh lebih rendah dari harga beli tanpa persetujuan pemilik");
        }
        this.hargaJual = hargaJual;
    }

    public int getStok() {
        return stok;
    }

    /** Dipakai admin gudang saat mengoreksi stok hasil stock opname. */
    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    public int getStokMinimum() {
        return stokMinimum;
    }

    public void setStokMinimum(int stokMinimum) {
        if (stokMinimum < 0) {
            throw new IllegalArgumentException("Stok minimum tidak boleh negatif");
        }
        this.stokMinimum = stokMinimum;
    }

    public int getStokRusak() {
        return stokRusak;
    }

    public void setStokRusak(int stokRusak) {
        if (stokRusak < 0) {
            throw new IllegalArgumentException("Stok rusak tidak boleh negatif");
        }
        this.stokRusak = stokRusak;
    }

    /**
     * Harga khusus aktif dari tabel {@code harga_khusus}. Null berarti tidak
     * ada harga khusus sehingga harga jual normal yang dipakai.
     */
    public Long getHargaKhusus() {
        return hargaKhusus;
    }

    public void setHargaKhusus(Long hargaKhusus) {
        if (hargaKhusus != null && hargaKhusus < 0) {
            throw new IllegalArgumentException("Harga khusus tidak boleh negatif");
        }
        this.hargaKhusus = hargaKhusus;
    }

    /** Harga yang benar-benar dipakai saat menjual (harga khusus bila ada). */
    public long getHargaJualEfektif() {
        return hargaKhusus == null ? hargaJual : hargaKhusus;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public String toString() {
        return nama;
    }
}
