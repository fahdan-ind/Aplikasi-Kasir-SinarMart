package sinarmart.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/** Mengatur aturan bisnis nomor 9: satu kasir hanya boleh punya satu shift terbuka. */
public class ManajerShift {

    private final Map<String, Shift> shiftAktif = new HashMap<>();

    public Shift bukaShift(String kasir, long modalAwal) {
        if (kasir == null || kasir.isBlank()) {
            throw new IllegalArgumentException("Nama kasir wajib diisi");
        }
        Shift lama = shiftAktif.get(kasir);
        if (lama != null && !lama.isTerkunci()) {
            throw new IllegalStateException(
                    "Kasir " + kasir + " masih memiliki shift terbuka (" + lama.getId() + ")");
        }
        Shift shift = new Shift(Shift.buatId(kasir, LocalDateTime.now()), kasir, modalAwal,
                LocalDateTime.now());
        shiftAktif.put(kasir, shift);
        return shift;
    }

    public Shift getShiftAktif(String kasir) {
        return shiftAktif.get(kasir);
    }

    public void tutupShift(Shift shift, long uangFisik) {
        shift.tutup(uangFisik);
    }
}
