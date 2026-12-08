package sinarmart.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Shift kasir: modal awal, rekap penjualan, dan selisih saat tutup kasir. */
public class Shift {

    private final String id;
    private final String kasir;
    private final long modalAwal;
    private final LocalDateTime waktuBuka;
    private LocalDateTime waktuTutup;
    private long totalTunai;
    private long totalNonTunai;
    private int jumlahTransaksi;
    private long uangFisik;
    private long selisih;
    private boolean terkunci;
    private Integer idDatabase;

    public Shift(String id, String kasir, long modalAwal, LocalDateTime waktuBuka) {
        if (modalAwal < 0) {
            throw new IllegalArgumentException("Modal awal tidak boleh negatif");
        }
        this.id = id;
        this.kasir = kasir;
        this.modalAwal = modalAwal;
        this.waktuBuka = waktuBuka;
    }

    public static String buatId(String kasir, LocalDateTime waktu) {
        String nama = kasir.trim().toUpperCase().replaceAll("[^A-Z0-9]+", "-");
        return "SHIFT-" + waktu.format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmm")) + "-" + nama;
    }

    public void catatTransaksi(Transaksi transaksi) {
        if (terkunci) {
            throw new IllegalStateException("Shift sudah ditutup dan terkunci");
        }
        if (!transaksi.isLunas()) {
            throw new IllegalArgumentException("Hanya transaksi lunas yang masuk rekap shift");
        }
        if (transaksi.getPembayaran() instanceof Tunai) {
            totalTunai += transaksi.total();
        } else {
            totalNonTunai += transaksi.total();
        }
        jumlahTransaksi++;
    }

    /** Uang yang seharusnya ada di laci = modal awal + penjualan tunai. */
    public long uangSeharusnya() {
        return modalAwal + totalTunai;
    }

    public long tutup(long uangFisik) {
        if (terkunci) {
            throw new IllegalStateException("Shift sudah ditutup");
        }
        if (uangFisik < 0) {
            throw new IllegalArgumentException("Uang fisik tidak boleh negatif");
        }
        this.uangFisik = uangFisik;
        this.selisih = uangFisik - uangSeharusnya();
        this.waktuTutup = LocalDateTime.now();
        this.terkunci = true;
        return selisih;
    }

    public String getId() {
        return id;
    }

    public String getKasir() {
        return kasir;
    }

    public long getModalAwal() {
        return modalAwal;
    }

    public LocalDateTime getWaktuBuka() {
        return waktuBuka;
    }

    public LocalDateTime getWaktuTutup() {
        return waktuTutup;
    }

    public long getTotalTunai() {
        return totalTunai;
    }

    public long getTotalNonTunai() {
        return totalNonTunai;
    }

    public int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    public long getUangFisik() {
        return uangFisik;
    }

    public long getSelisih() {
        return selisih;
    }

    public boolean isTerkunci() {
        return terkunci;
    }

    /** Id baris shift di database MySQL; null jika aplikasi berjalan offline. */
    public Integer getIdDatabase() {
        return idDatabase;
    }

    public void setIdDatabase(Integer idDatabase) {
        this.idDatabase = idDatabase;
    }
}
