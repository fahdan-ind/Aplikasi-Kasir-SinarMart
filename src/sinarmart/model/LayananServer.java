package sinarmart.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Simulasi layanan server pusat. Menyimpan transaksi berdasarkan KUNCI UNIK.
 * Jika kunci yang sama datang lagi (kirim ulang / respons hilang), transaksi
 * diabaikan sehingga tidak terjadi pencatatan ganda.
 */
public class LayananServer {

    public static class ResponsHilangException extends RuntimeException {
        public ResponsHilangException(String message) {
            super(message);
        }
    }

    private final Map<String, Transaksi> diterima = new LinkedHashMap<>();
    private final Set<String> kunciTersimpan = new LinkedHashSet<>();
    private boolean online = true;
    private boolean hilangkanResponsBerikutnya = false;

    public synchronized boolean terima(Transaksi t) {
        if (!online) {
            throw new IllegalStateException("Server sedang offline. Transaksi tetap di antrean lokal.");
        }
        if (kunciTersimpan.contains(t.getKunciUnik())) {
            return false; // duplikat: diabaikan, tidak dicatat dua kali
        }
        kunciTersimpan.add(t.getKunciUnik());
        diterima.put(t.getKunciUnik(), t);
        if (hilangkanResponsBerikutnya) {
            hilangkanResponsBerikutnya = false;
            // Data SUDAH tersimpan, tetapi respons gagal sampai ke klien.
            throw new ResponsHilangException(
                    "Simulasi: data tersimpan di server tetapi respons hilang (timeout)");
        }
        return true;
    }

    public synchronized int jumlahTransaksi() {
        return diterima.size();
    }

    public synchronized Transaksi cari(String kunciUnik) {
        return diterima.get(kunciUnik);
    }

    public boolean isOnline() {
        return online;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    public boolean isHilangkanResponsBerikutnya() {
        return hilangkanResponsBerikutnya;
    }

    public void setHilangkanResponsBerikutnya(boolean nilai) {
        this.hilangkanResponsBerikutnya = nilai;
    }

    public synchronized Set<String> getKunciTersimpan() {
        return Collections.unmodifiableSet(kunciTersimpan);
    }

    public synchronized void muatKunci(Iterable<String> kunci) {
        for (String k : kunci) {
            kunciTersimpan.add(k);
        }
    }
}
