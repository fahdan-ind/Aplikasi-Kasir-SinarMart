package sinarmart.model;

/** Pembayaran tunai: nominal harus >= total, kelebihan menjadi kembalian (aturan 4). */
public class Tunai extends Pembayaran {

    public Tunai(long nominal) {
        super(nominal);
    }

    @Override
    public String getMetode() {
        return "TUNAI";
    }

    @Override
    public void validasi(long total) {
        if (nominal < total) {
            throw new TidakValidException(
                    "Nominal tunai kurang. Total " + total + ", dibayar " + nominal);
        }
    }
}
