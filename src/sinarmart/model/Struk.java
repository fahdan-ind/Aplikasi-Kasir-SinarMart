package sinarmart.model;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;

/** Membuat teks struk sesuai format contoh pada soal SAS. */
public final class Struk {

    private static final int LEBAR = 41;
    private static final String GARIS = "-".repeat(LEBAR);

    private Struk() {
    }

    public static String buat(Transaksi t, String namaToko, String alamat) {
        if (t.getPembayaran() == null) {
            throw new IllegalStateException("Struk hanya untuk transaksi lunas");
        }
        StringBuilder sb = new StringBuilder();
        sb.append(tengah(namaToko)).append('\n');
        sb.append(tengah(alamat)).append('\n');
        sb.append(GARIS).append('\n');
        sb.append(String.format("No   : %s%n", t.getNomor()));
        sb.append(String.format("Tgl  : %s%n",
                t.getWaktu().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        sb.append(String.format("Kasir: %s%n", t.getKasir()));
        sb.append(GARIS).append('\n');
        for (DetailTransaksi d : t.getDetail()) {
            sb.append(String.format("%-18s %2d x %7s %8s%n",
                    potong(d.getBarang().getNama(), 18),
                    d.getJumlah(),
                    rp(d.getHargaSatuan()),
                    rp(d.subtotal())));
        }
        sb.append(GARIS).append('\n');
        sb.append(baris("Subtotal", rp(t.subtotal())));
        sb.append(baris("Diskon 5%", (t.diskon() > 0 ? "-" : "") + rp(t.diskon())));
        sb.append(baris("TOTAL", rp(t.total())));
        sb.append(baris(t.getPembayaran().getMetode(), rp(t.getPembayaran().getNominal())));
        if (t.getBuktiBayar() != null && !t.getBuktiBayar().isBlank()) {
            sb.append(String.format("Bukti: %s%n", potong(t.getBuktiBayar(), 33)));
        }
        sb.append(baris("Kembali", rp(t.getPembayaran().kembalian(t.total()))));
        sb.append(GARIS).append('\n');
        sb.append(tengah("Terima kasih, selamat belanja")).append('\n');
        return sb.toString();
    }

    public static String buat(Transaksi t) {
        return buat(t, "TOKO SINAR MART",
                "Jl. Jalan RT01/12, KEC. Ke Padang, Kota Tangerang Setalan.");
    }

    public static void simpan(Transaksi t, Path file) {
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            Files.writeString(file, buat(t), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Gagal menyimpan struk: " + e.getMessage(), e);
        }
    }

    public static String rp(long nilai) {
        return String.format("%,d", nilai).replace(',', '.');
    }

    private static String baris(String label, String nilai) {
        return String.format("%-26s %10s%n", label, nilai);
    }

    private static String tengah(String teks) {
        String bersih = teks.trim();
        if (bersih.length() <= LEBAR) {
            int kiri = (LEBAR - bersih.length()) / 2;
            return " ".repeat(kiri) + bersih;
        }
        StringBuilder sb = new StringBuilder();
        String sisa = bersih;
        while (sisa.length() > LEBAR) {
            int potong = sisa.lastIndexOf(' ', LEBAR);
            if (potong <= 0) {
                potong = LEBAR;
            }
            sb.append(tengah(sisa.substring(0, potong))).append('\n');
            sisa = sisa.substring(potong).trim();
        }
        if (!sisa.isEmpty()) {
            sb.append(tengah(sisa));
        }
        return sb.toString();
    }

    private static String potong(String teks, int maks) {
        return teks.length() <= maks ? teks : teks.substring(0, maks);
    }
}
