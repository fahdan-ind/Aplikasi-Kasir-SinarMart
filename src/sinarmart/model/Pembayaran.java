package sinarmart.model;

/**
 * Abstraksi pembayaran. Tunai dan NonTunai (QRIS/transfer) mewarisi kelas ini
 * sehingga kasir dapat memperlakukan semua metode pembayaran secara polimorfik.
 */
public abstract class Pembayaran {

    public static class TidakValidException extends RuntimeException {
        public TidakValidException(String message) {
            super(message);
        }
    }

    protected final long nominal;

    protected Pembayaran(long nominal) {
        if (nominal < 0) {
            throw new IllegalArgumentException("Nominal pembayaran tidak boleh negatif");
        }
        this.nominal = nominal;
    }

    public long getNominal() {
        return nominal;
    }

    public abstract String getMetode();

    /** Melempar TidakValidException jika pembayaran tidak memenuhi aturan. */
    public abstract void validasi(long total);

    public long kembalian(long total) {
        return nominal - total;
    }
}
