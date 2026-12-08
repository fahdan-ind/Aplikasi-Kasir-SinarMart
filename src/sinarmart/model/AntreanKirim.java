package sinarmart.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Antrean transaksi lokal yang belum terkirim ke server.
 * Pengiriman aman: status baru menjadi TERKIRIM setelah server memberi respons
 * (termasuk respons "duplikat" untuk kiriman ulang).
 */
public class AntreanKirim {

    private final List<Transaksi> antrean = new ArrayList<>();

    public void tambah(Transaksi transaksi) {
        if (transaksi == null) {
            throw new IllegalArgumentException("Transaksi tidak boleh null");
        }
        if (!transaksi.isLunas()) {
            throw new IllegalArgumentException("Hanya transaksi lunas yang masuk antrean");
        }
        if (!antrean.contains(transaksi)) {
            antrean.add(transaksi);
        }
    }

    /** @return jumlah transaksi yang diproses pada pemanggilan ini. */
    public int kirimSemua(LayananServer server) {
        int diproses = 0;
        Iterator<Transaksi> it = antrean.iterator();
        while (it.hasNext()) {
            Transaksi t = it.next();
            boolean baru = server.terima(t); // melempar exception bila offline/respons hilang
            t.setStatusKirim(Transaksi.StatusKirim.TERKIRIM);
            it.remove();
            diproses++;
            if (!baru) {
                // Duplikat: tetap dianggap selesai, tidak menambah data di server.
                continue;
            }
        }
        return diproses;
    }

    public List<Transaksi> getAntrean() {
        return Collections.unmodifiableList(antrean);
    }

    public int jumlah() {
        return antrean.size();
    }

    public boolean isEmpty() {
        return antrean.isEmpty();
    }
}
