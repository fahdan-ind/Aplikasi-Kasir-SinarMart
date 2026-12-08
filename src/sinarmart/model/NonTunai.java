package sinarmart.model;

/** Pembayaran non-tunai: QRIS atau transfer bank. */
public class NonTunai extends Pembayaran {

    private final String metode;

    public NonTunai(String metode, long nominal) {
        super(nominal);
        if (!"QRIS".equals(metode) && !"TRANSFER".equals(metode)) {
            throw new IllegalArgumentException("Metode non-tunai harus QRIS atau TRANSFER");
        }
        this.metode = metode;
    }

    @Override
    public String getMetode() {
        return metode;
    }

    @Override
    public void validasi(long total) {
        if (nominal < total) {
            throw new TidakValidException(
                    "Nominal " + metode + " kurang. Total " + total + ", dibayar " + nominal);
        }
    }
}
