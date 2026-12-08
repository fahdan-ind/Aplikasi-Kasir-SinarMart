package sinarmart.util;

import sinarmart.model.Barang;
import sinarmart.model.DetailTransaksi;
import sinarmart.model.Struk;
import sinarmart.model.Transaksi;
import sinarmart.model.Tunai;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Perhitungan laporan penjualan untuk pemilik (proses bisnis P6):
 * penjualan harian, metode bayar, barang terlaris, stok menipis, dan laba kotor.
 */
public final class Laporan {

    private Laporan() {
    }

    public static String ringkasan(List<Transaksi> transaksi, List<Barang> barang,
                                   LocalDate tanggal) {
        if (tanggal == null) {
            return ringkasan(transaksi, barang, null, null, "Semua data");
        }
        return ringkasan(transaksi, barang, tanggal, tanggal,
                tanggal.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    }

    /** Ringkasan untuk rentang tanggal inklusif; null berarti tanpa batas. */
    public static String ringkasan(List<Transaksi> transaksi, List<Barang> barang,
                                   LocalDate dari, LocalDate sampai, String label) {
        long total = 0;
        long tunai = 0;
        long diskon = 0;
        long laba = 0;
        int jumlah = 0;
        Map<String, Integer> terjual = new LinkedHashMap<>();

        for (Transaksi t : transaksi) {
            if (!t.isLunas()) {
                continue;
            }
            LocalDate hari = t.getWaktu().toLocalDate();
            if (dari != null && hari.isBefore(dari)) {
                continue;
            }
            if (sampai != null && hari.isAfter(sampai)) {
                continue;
            }
            jumlah++;
            total += t.total();
            diskon += t.diskon();
            if (t.getPembayaran() instanceof Tunai) {
                tunai += t.total();
            }
            for (DetailTransaksi d : t.getDetail()) {
                laba += (d.getHargaSatuan() - d.getBarang().getHargaBeli()) * d.getJumlah();
                terjual.merge(d.getBarang().getNama(), d.getJumlah(), Integer::sum);
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("LAPORAN PENJUALAN\n");
        sb.append("Periode: ").append(label == null ? "Semua data" : label).append('\n');
        sb.append("========================================\n");
        sb.append(String.format("Jumlah transaksi : %d%n", jumlah));
        sb.append(String.format("Total penjualan  : Rp %s%n", Struk.rp(total)));
        sb.append(String.format("  Tunai          : Rp %s%n", Struk.rp(tunai)));
        sb.append(String.format("  Non-tunai      : Rp %s%n", Struk.rp(total - tunai)));
        sb.append(String.format("Total diskon     : Rp %s%n", Struk.rp(diskon)));
        sb.append(String.format("Laba kotor       : Rp %s%n", Struk.rp(laba)));

        sb.append("\nBARANG TERLARIS\n");
        sb.append("----------------------------------------\n");
        List<Map.Entry<String, Integer>> urut = new ArrayList<>(terjual.entrySet());
        urut.sort(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder()));
        if (urut.isEmpty()) {
            sb.append("(belum ada penjualan)\n");
        } else {
            int batas = Math.min(5, urut.size());
            for (int i = 0; i < batas; i++) {
                Map.Entry<String, Integer> e = urut.get(i);
                sb.append(String.format("%d. %-24s %d terjual%n",
                        i + 1, e.getKey(), e.getValue()));
            }
        }

        sb.append("\nSTOK MENIPIS\n");
        sb.append("----------------------------------------\n");
        List<Barang> menipis = stokMenipis(barang);
        if (menipis.isEmpty()) {
            sb.append("(semua stok aman)\n");
        } else {
            for (Barang b : menipis) {
                sb.append(String.format("- %-22s stok %d (min %d)%n",
                        b.getNama(), b.getStok(), b.getStokMinimum()));
            }
        }
        return sb.toString();
    }

    public static long labaKotor(Transaksi t) {
        long laba = 0;
        for (DetailTransaksi d : t.getDetail()) {
            laba += (d.getHargaSatuan() - d.getBarang().getHargaBeli()) * d.getJumlah();
        }
        return laba;
    }

    public static List<Barang> stokMenipis(List<Barang> barang) {
        List<Barang> hasil = new ArrayList<>();
        for (Barang b : barang) {
            if (b.isAktif() && b.stokMenipis()) {
                hasil.add(b);
            }
        }
        return hasil;
    }
}
