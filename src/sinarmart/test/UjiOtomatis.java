package sinarmart.test;

import sinarmart.model.AntreanKirim;
import sinarmart.model.Barang;
import sinarmart.model.LayananServer;
import sinarmart.model.ManajerShift;
import sinarmart.model.NonTunai;
import sinarmart.model.Pengguna;
import sinarmart.model.Peran;
import sinarmart.model.Retur;
import sinarmart.model.Shift;
import sinarmart.model.Struk;
import sinarmart.model.Transaksi;
import sinarmart.model.Tunai;
import sinarmart.util.Laporan;
import sinarmart.util.KataSandi;
import sinarmart.util.Penyimpanan;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Uji otomatis tanpa dependensi eksternal (minimal 6 skenario sesuai soal).
 * Jalankan: java -cp out sinarmart.test.UjiOtomatis
 */
public final class UjiOtomatis {

    private static int lulus;
    private static int gagal;

    private UjiOtomatis() {
    }

    public static void main(String[] args) throws Exception {
        Path tmp = Files.createTempDirectory("sinarmart-uji");
        System.setProperty("sinarmart.data", tmp.toString());
        System.out.println("=== UJI OTOMATIS APLIKASI KASIR SINAR MART ===");
        try {
            uji("1. Diskon 5% hanya bila subtotal > Rp100.000", UjiOtomatis::ujiDiskon);
            uji("2. Pembayaran tunai, kembalian, dan penolakan nominal kurang", UjiOtomatis::ujiPembayaran);
            uji("3. Stok tidak cukup ditolak dan stok berkurang saat lunas", UjiOtomatis::ujiStok);
            uji("4. Nomor transaksi otomatis berurutan TRX-yyyymmdd-nnnn", UjiOtomatis::ujiNomor);
            uji("5. Shift kedua oleh kasir yang sama ditolak", UjiOtomatis::ujiShift);
            uji("6. Transaksi lunas tidak dapat diubah atau dihapus", UjiOtomatis::ujiImmutability);
            uji("7. Offline, respons hilang, kirim ulang tidak menggandakan", UjiOtomatis::ujiOfflineKirimUlang);
            uji("8. Struk sesuai format dan angka contoh Bukti 1", UjiOtomatis::ujiStruk);
            uji("9. Simpan lalu muat ulang transaksi dari JSON", UjiOtomatis::ujiPersistensi);
            uji("10. Retur maksimal 2 hari dan tidak melebihi jumlah beli", UjiOtomatis::ujiRetur);
            uji("11. Hak akses peran kasir, admin gudang, dan pemilik", UjiOtomatis::ujiPeran);
            uji("12. Laporan penjualan, laba kotor, dan barang terlaris", UjiOtomatis::ujiLaporan);
            uji("13. Peringatan stok di bawah minimum", UjiOtomatis::ujiStokMenipis);
            uji("14. Nomor dan penyimpanan retur RTR-yyyymmdd-nnnn", UjiOtomatis::ujiReturPersistensi);
            uji("15. Stok rusak terpisah dari stok jual dan tersimpan", UjiOtomatis::ujiStokRusak);
            uji("16. Harga khusus aktif dipakai saat menjual", UjiOtomatis::ujiHargaKhusus);
            uji("17. Status persetujuan retur tersimpan dan termuat", UjiOtomatis::ujiStatusRetur);
            uji("18. Bukti bayar QRIS/transfer tersimpan bersama transaksi",
                    UjiOtomatis::ujiBuktiBayar);
            uji("19. Login memeriksa hash bcrypt/SHA-256 dan peran akun",
                    UjiOtomatis::ujiLogin);
            uji("20. Cache pengguna menyimpan hash untuk login offline",
                    UjiOtomatis::ujiCachePengguna);
        } finally {
            hapus(tmp);
        }
        System.out.println();
        System.out.println("HASIL AKHIR: " + lulus + " lulus, " + gagal + " gagal");
        if (gagal > 0) {
            System.exit(1);
        }
    }

    // ------------------------------------------------------------------ kasus

    private static void ujiDiskon() {
        Barang beras = barang("B1", "Beras 5 kg", 68_000, 10);
        Barang minyak = barang("B2", "Minyak 1 L", 18_000, 10);
        Barang teh = barang("B3", "Teh Botol", 5_000, 10);
        Transaksi t = transaksi();
        t.tambahBarang(beras, 1);
        t.tambahBarang(minyak, 2);
        t.tambahBarang(teh, 3);
        sama(119_000, t.subtotal(), "subtotal Bukti 1");
        sama(5_950, t.diskon(), "diskon Bukti 1");
        sama(113_050, t.total(), "total Bukti 1");

        // Tepat Rp100.000 TIDAK boleh diskon.
        Transaksi tepat = transaksi();
        tepat.tambahBarang(barang("B4", "Paket 100rb", 100_000, 5), 1);
        sama(100_000, tepat.subtotal(), "subtotal tepat 100.000");
        sama(0, tepat.diskon(), "diskon tepat 100.000 harus 0");
        sama(100_000, tepat.total(), "total tepat 100.000");

        Transaksi bawah = transaksi();
        bawah.tambahBarang(barang("B5", "Paket 99rb", 99_000, 5), 1);
        sama(0, bawah.diskon(), "diskon 99.000 harus 0");

        Transaksi atas = transaksi();
        atas.tambahBarang(barang("B6", "Paket 150rb", 150_000, 5), 1);
        sama(7_500, atas.diskon(), "diskon 150.000");
        sama(142_500, atas.total(), "total 150.000");
    }

    private static void ujiPembayaran() {
        Transaksi t = transaksiBukti1();
        Tunai tunai = new Tunai(120_000);
        tunai.validasi(t.total());
        sama(6_950, tunai.kembalian(t.total()), "kembalian Bukti 1");

        harusGagal(() -> new Tunai(100_000).validasi(113_050),
                "nominal tunai kurang harus ditolak");

        NonTunai qris = new NonTunai("QRIS", 113_050);
        qris.validasi(t.total());
        sama(0, qris.kembalian(t.total()), "kembalian QRIS");
    }

    private static void ujiStok() {
        Barang teh = barang("B3", "Teh Botol", 5_000, 3);
        Transaksi t = transaksi();
        harusGagal(() -> t.tambahBarang(teh, 4), "menambah 4 dari stok 3 harus ditolak");

        t.tambahBarang(teh, 3);
        t.lunasi(new Tunai(t.total()));
        sama(0, teh.getStok(), "stok setelah lunas");

        harusGagal(() -> t.tambahBarang(teh, 1), "transaksi lunas tidak boleh diubah");
    }

    private static void ujiNomor() {
        Penyimpanan p = new Penyimpanan(Path.of(System.getProperty("sinarmart.data"))
                .resolve("uji-nomor"));
        LocalDate tanggal = LocalDate.of(2026, 12, 5);
        String pertama = p.nomorBerikutnya(tanggal);
        String kedua = p.nomorBerikutnya(tanggal);
        sama("TRX-20261205-0001", pertama, "nomor pertama");
        sama("TRX-20261205-0002", kedua, "nomor kedua");
        benar(kedua.matches("TRX-\\d{8}-\\d{4}"), "format nomor TRX-yyyymmdd-nnnn");
    }

    private static void ujiShift() {
        ManajerShift m = new ManajerShift();
        Shift shift = m.bukaShift("Rina", 200_000);
        harusGagal(() -> m.bukaShift("Rina", 100_000),
                "shift kedua kasir yang sama harus ditolak");

        Transaksi t = transaksiBukti1();
        t.lunasi(new Tunai(120_000));
        shift.catatTransaksi(t);

        sama(113_050, shift.getTotalTunai(), "total tunai shift");
        sama(313_050, shift.uangSeharusnya(), "uang seharusnya di laci");
        sama(-5_000, shift.tutup(308_050), "selisih kas Bukti 5");
        benar(shift.isTerkunci(), "shift terkunci setelah ditutup");

        Shift baru = m.bukaShift("Rina", 200_000);
        benar(!baru.isTerkunci(), "kasir boleh membuka shift baru setelah shift lama ditutup");
    }

    private static void ujiImmutability() {
        Transaksi t = transaksiBukti1();
        t.lunasi(new Tunai(120_000));
        harusGagal(() -> t.tambahBarang(barang("B7", "Extra", 1_000, 5), 1),
                "tambah barang setelah lunas harus ditolak");
        harusGagal(() -> t.ubahJumlah("B1", 2), "ubah jumlah setelah lunas harus ditolak");
        harusGagal(() -> t.batalkanBarang("B1"), "hapus item setelah lunas harus ditolak");
        harusGagal(() -> t.lunasi(new Tunai(200_000)), "lunasi dua kali harus ditolak");
    }

    private static void ujiOfflineKirimUlang() {
        LayananServer server = new LayananServer();
        AntreanKirim antrean = new AntreanKirim();
        Transaksi t = transaksiBukti1();
        t.lunasi(new Tunai(120_000));
        antrean.tambah(t);

        server.setOnline(false);
        harusGagal(() -> antrean.kirimSemua(server), "kirim saat offline harus gagal");
        sama(Transaksi.StatusKirim.MENUNGGU, t.getStatusKirim(), "status tetap menunggu");

        server.setOnline(true);
        server.setHilangkanResponsBerikutnya(true);
        harusGagal(() -> antrean.kirimSemua(server),
                "respons hilang harus terdeteksi sebagai gagal");
        sama(1, server.jumlahTransaksi(), "data sudah tersimpan sekali di server");
        sama(Transaksi.StatusKirim.MENUNGGU, t.getStatusKirim(),
                "klien belum menerima respons, status masih menunggu");

        int diproses = antrean.kirimSemua(server);
        sama(1, diproses, "kirim ulang memproses satu antrean");
        sama(1, server.jumlahTransaksi(), "kirim ulang TIDAK menggandakan data server");
        sama(Transaksi.StatusKirim.TERKIRIM, t.getStatusKirim(), "status menjadi terkirim");
        benar(antrean.isEmpty(), "antrean kosong setelah terkirim");
    }

    private static void ujiStruk() {
        Transaksi t = transaksiBukti1();
        t.lunasi(new Tunai(120_000));
        String struk = Struk.buat(t);
        benar(struk.contains("TOKO SINAR MART"), "judul struk");
        benar(struk.contains("TRX-20261205-0007"), "nomor transaksi");
        benar(struk.contains("119.000"), "subtotal struk");
        benar(struk.contains("5.950"), "diskon struk");
        benar(struk.contains("113.050"), "total struk");
        benar(struk.contains("6.950"), "kembalian struk");
        benar(t.tandaiStrukDicetak(), "cetak pertama berhasil");
        benar(!t.tandaiStrukDicetak(), "cetak kedua ditolak (struk tidak ganda)");
    }

    private static void ujiPersistensi() {
        Path folder = Path.of(System.getProperty("sinarmart.data")).resolve("uji-simpan");
        Penyimpanan p = new Penyimpanan(folder);
        List<Barang> barang = p.muatBarang();
        Transaksi t = new Transaksi("TRX-20261205-0099", UUID.randomUUID().toString(),
                LocalDateTime.of(2026, 12, 5, 10, 0), "Rina", "SHIFT-1");
        t.tambahBarang(barang.get(0), 1);
        t.lunasi(new Tunai(t.total()));
        p.simpanTransaksi(List.of(t));

        List<Transaksi> muat = p.muatTransaksi(barang);
        sama(1, muat.size(), "jumlah transaksi termuat");
        sama(t.total(), muat.get(0).total(), "total setelah muat ulang");
        sama(Transaksi.Status.LUNAS, muat.get(0).getStatus(), "status lunas termuat");
        sama(t.getKunciUnik(), muat.get(0).getKunciUnik(), "kunci unik termuat");
    }

    private static void ujiRetur() {
        Barang teh = barang("B3", "Teh Botol", 5_000, 10);
        Transaksi t = new Transaksi("TRX-20261203-0001", UUID.randomUUID().toString(),
                LocalDateTime.now().minusHours(3), "Rina", "SHIFT-1");
        t.tambahBarang(teh, 3);
        t.lunasi(new Tunai(t.total()));

        Retur r = Retur.buat("RTR-20261203-0001", t, teh, 2, "Kemasan rusak", true,
                LocalDateTime.now());
        sama(2, r.getJumlah(), "jumlah retur");
        sama(10_000, r.getNominalKembali(), "nominal retur 2 x 5.000");

        harusGagal(() -> Retur.buat("RTR-20261203-0002", t, teh, 4, "Rusak", true,
                LocalDateTime.now()), "retur melebihi jumlah beli harus ditolak");

        harusGagal(() -> Retur.buat("RTR-20261203-0003", t, teh, 1, "Rusak", true,
                LocalDateTime.now().plusDays(3)), "retur lebih dari 2 hari harus ditolak");

        Barang lain = barang("B9", "Sabun", 4_000, 5);
        harusGagal(() -> Retur.buat("RTR-20261203-0004", t, lain, 1, "Salah barang", true,
                LocalDateTime.now()), "barang yang tidak dibeli tidak boleh diretur");
    }

    private static void ujiPeran() {
        benar(Peran.KASIR.bolehTransaksi(), "kasir boleh bertransaksi");
        benar(!Peran.KASIR.bolehGudang(), "kasir tidak boleh mengelola gudang");
        benar(!Peran.KASIR.bolehLaporan(), "kasir tidak boleh melihat laporan pemilik");

        benar(Peran.ADMIN_GUDANG.bolehGudang(), "admin gudang boleh mengelola gudang");
        benar(!Peran.ADMIN_GUDANG.bolehTransaksi(), "admin gudang tidak bertransaksi");

        benar(Peran.PEMILIK.bolehTransaksi() && Peran.PEMILIK.bolehGudang()
                && Peran.PEMILIK.bolehLaporan(), "pemilik boleh mengakses semua menu");
        sama(Peran.PEMILIK, Peran.dariLabel("Pemilik"), "label peran dapat dibaca kembali");
    }

    private static void ujiLaporan() {
        Barang beras = barang("B1", "Beras 5 kg", 68_000, 10);
        Barang teh = barang("B3", "Teh Botol", 5_000, 10);
        LocalDate hari = LocalDate.now();
        Transaksi t = new Transaksi("TRX-20261203-0001", UUID.randomUUID().toString(),
                hari.atTime(9, 0), "Rina", "SHIFT-1");
        t.tambahBarang(beras, 1);
        t.tambahBarang(teh, 3);
        t.lunasi(new Tunai(100_000));

        String lap = Laporan.ringkasan(List.of(t), List.of(beras, teh), hari);
        benar(lap.contains("Jumlah transaksi : 1"), "jumlah transaksi pada laporan");
        benar(lap.contains("Rp 83.000"), "total penjualan pada laporan");
        benar(lap.contains("Beras 5 kg"), "barang terlaris tampil");
        benar(lap.contains("Laba kotor"), "laba kotor dihitung");

        String kosong = Laporan.ringkasan(List.of(t), List.of(beras, teh),
                hari.minusDays(3), hari.minusDays(2), "uji kosong");
        benar(kosong.contains("Jumlah transaksi : 0"), "periode tanpa transaksi");
    }

    private static void ujiStokMenipis() {
        Barang aman = barang("B1", "Aman", 10_000, 10);
        Barang tipis = new Barang("B2", "Tipis", "Umum", "pcs", 1_000, 2_000, 1, 2);
        benar(!aman.stokMenipis(), "stok aman tidak menipis");
        benar(tipis.stokMenipis(), "stok di bawah minimum terdeteksi");

        List<Barang> daftar = Laporan.stokMenipis(List.of(aman, tipis));
        sama(1, daftar.size(), "hanya satu barang menipis");
        sama("Tipis", daftar.get(0).getNama(), "barang menipis yang benar");
    }

    private static void ujiReturPersistensi() {
        Path folder = Path.of(System.getProperty("sinarmart.data")).resolve("uji-retur");
        Penyimpanan p = new Penyimpanan(folder);
        String no1 = p.nomorReturBerikutnya(LocalDate.of(2026, 12, 3));
        String no2 = p.nomorReturBerikutnya(LocalDate.of(2026, 12, 3));
        sama("RTR-20261203-0001", no1, "nomor retur pertama");
        sama("RTR-20261203-0002", no2, "nomor retur kedua");

        Retur r = new Retur(no1, "TRX-20261203-0001",
                LocalDateTime.of(2026, 12, 3, 10, 0), "B3", "Teh Botol", 2,
                "Kemasan rusak", true, 10_000);
        p.simpanRetur(List.of(r));
        List<Retur> muat = p.muatRetur();
        sama(1, muat.size(), "jumlah retur termuat");
        sama(no1, muat.get(0).getNoRetur(), "nomor retur termuat");
        sama(10_000, muat.get(0).getNominalKembali(), "nominal retur termuat");
    }

    private static void ujiStokRusak() {
        Barang kaca = new Barang("B20", "Kaca Rusak", "Umum", "pcs",
                5_000, 8_000, 10, 2, 3);
        sama(10, kaca.getStok(), "stok jual tidak tercampur stok rusak");
        sama(3, kaca.getStokRusak(), "stok rusak awal");
        kaca.tambahStokRusak(2);
        sama(5, kaca.getStokRusak(), "stok rusak bertambah");
        kaca.kurangiStokRusak(5);
        sama(0, kaca.getStokRusak(), "stok rusak berkurang");
        harusGagal(() -> kaca.kurangiStokRusak(1), "stok rusak tidak boleh minus");
        harusGagal(() -> new Barang("B21", "Minus", "Umum", "pcs",
                1_000, 2_000, 1, 1, -1), "stok rusak negatif harus ditolak");

        Path folder = Path.of(System.getProperty("sinarmart.data")).resolve("uji-rusak");
        Penyimpanan p = new Penyimpanan(folder);
        p.simpanBarang(List.of(kaca));
        List<Barang> muat = p.muatBarang();
        sama(1, muat.size(), "jumlah barang termuat");
        sama(0, muat.get(0).getStokRusak(), "stok rusak termuat dari JSON");
    }

    private static void ujiHargaKhusus() {
        Barang promo = barang("B30", "Barang Promo", 10_000, 5);
        sama(10_000, promo.getHargaJualEfektif(), "tanpa harga khusus memakai harga normal");
        promo.setHargaKhusus(7_000L);
        sama(7_000, promo.getHargaJualEfektif(), "harga khusus dipakai");

        Transaksi t = transaksi();
        t.tambahBarang(promo, 3);
        sama(21_000, t.subtotal(), "subtotal memakai harga khusus");
        sama(0, t.diskon(), "subtotal di bawah 100rb tidak diskon");

        Path folder = Path.of(System.getProperty("sinarmart.data")).resolve("uji-harga-khusus");
        Penyimpanan p = new Penyimpanan(folder);
        p.simpanBarang(List.of(promo));
        Barang muat = p.muatBarang().get(0);
        sama(7_000L, muat.getHargaKhusus().longValue(), "harga khusus tersimpan di JSON");
        sama(7_000L, muat.getHargaJualEfektif(), "harga khusus termuat dipakai lagi");

        promo.setHargaKhusus(null);
        sama(10_000, promo.getHargaJualEfektif(), "harga normal kembali setelah khusus dicabut");
    }

    private static void ujiStatusRetur() {
        Path folder = Path.of(System.getProperty("sinarmart.data")).resolve("uji-status-retur");
        Penyimpanan p = new Penyimpanan(folder);
        Retur r = new Retur("RTR-20261203-0009", "TRX-20261203-0001",
                LocalDateTime.of(2026, 12, 3, 10, 0), "B3", "Teh Botol", 2,
                "Kemasan rusak", false, 10_000, "uang_kembali",
                Retur.Status.MENUNGGU, null);
        p.simpanRetur(List.of(r));
        sama(Retur.Status.MENUNGGU, p.muatRetur().get(0).getStatus(), "status awal menunggu");

        r.setStatus(Retur.Status.DISETUJUI);
        r.setDisetujuiOleh("Pemilik");
        p.simpanRetur(List.of(r));
        Retur muat = p.muatRetur().get(0);
        sama(Retur.Status.DISETUJUI, muat.getStatus(), "status disetujui termuat");
        sama("Pemilik", muat.getDisetujuiOleh(), "nama penyetuju termuat");
        benar(!muat.isMenunggu(), "retur yang disetujui tidak lagi menunggu");
        sama("uang_kembali", muat.getTindakan(), "tindakan retur termuat");
    }

    private static void ujiBuktiBayar() {
        Path folder = Path.of(System.getProperty("sinarmart.data")).resolve("uji-bukti");
        Penyimpanan p = new Penyimpanan(folder);
        Barang teh = barang("B3", "Teh Botol", 5_000, 10);
        Transaksi t = new Transaksi("TRX-20261205-0100", UUID.randomUUID().toString(),
                LocalDateTime.of(2026, 12, 5, 11, 0), "Rina", "SHIFT-1");
        t.tambahBarang(teh, 2);
        t.lunasi(new NonTunai("QRIS", t.total()));
        t.setBuktiBayar("QRIS-REF-12345");
        p.simpanTransaksi(List.of(t));

        Transaksi muat = p.muatTransaksi(List.of(teh)).get(0);
        sama("QRIS-REF-12345", muat.getBuktiBayar(), "bukti bayar QRIS termuat");
        sama("QRIS", muat.getPembayaran().getMetode(), "metode non-tunai termuat");
        sama(t.total(), muat.total(), "total non-tunai termuat");
    }

    private static void ujiLogin() {
        String bcrypt = KataSandi.hashBcrypt("kasir123");
        benar(KataSandi.cocok("kasir123", bcrypt), "password benar cocok dengan bcrypt");
        benar(!KataSandi.cocok("salah", bcrypt), "password salah harus ditolak");

        String dariDb = "$2y$12$GN/3asKLeXyjKUyPSpey1epD1RrJkKANXdJfdJZxzim6xVJelCOES";
        benar(KataSandi.cocok("pemilik123", dariDb),
                "hash $2y$ dari MySQL dapat diverifikasi");

        sama(Peran.KASIR, Peran.dariDb("kasir"), "peran kasir dikenali");
        sama(Peran.ADMIN_GUDANG, Peran.dariDb("admin_gudang"), "peran admin gudang dikenali");
        sama(Peran.PEMILIK, Peran.dariDb("pemilik"), "peran pemilik dikenali");
        sama(Peran.PEMASOK, Peran.dariDb("pemasok"), "peran pemasok dikenali");
        benar(!Peran.PEMASOK.bolehTransaksi(), "pemasok tidak boleh bertransaksi di kasir");
        benar(!Peran.PEMASOK.bolehGudang(), "pemasok tidak mengelola gudang toko");
    }

    private static void ujiCachePengguna() {
        Path folder = Path.of(System.getProperty("sinarmart.data")).resolve("uji-pengguna");
        Penyimpanan p = new Penyimpanan(folder);
        Pengguna asli = new Pengguna(3, "Admin Gudang", "gudang",
                KataSandi.hashBcrypt("gudang123"), Peran.ADMIN_GUDANG, true);
        p.simpanPengguna(List.of(asli));

        Pengguna muat = p.muatPengguna().get(0);
        sama("gudang", muat.getUsername(), "username cache termuat");
        sama("Admin Gudang", muat.getNama(), "nama cache termuat");
        sama(Peran.ADMIN_GUDANG, muat.getPeran(), "peran cache termuat");
        sama("admin_gudang", muat.getPeranDb(), "kode peran database benar");
        benar(muat.isAktif(), "akun cache tetap aktif");
        benar(KataSandi.cocok("gudang123", muat.getPasswordHash()),
                "hash cache dapat dipakai login offline");
    }

    // ------------------------------------------------------------------ util

    private static Barang barang(String kode, String nama, long harga, int stok) {
        return new Barang(kode, nama, "Umum", "pcs", harga / 2, harga, stok, 1);
    }

    private static Transaksi transaksi() {
        return new Transaksi("TRX-20261205-" + (1000 + (int) (Math.random() * 8999)),
                UUID.randomUUID().toString(), LocalDateTime.now(), "Rina", "SHIFT-UJI");
    }

    private static Transaksi transaksiBukti1() {
        Barang beras = barang("B1", "Beras 5 kg", 68_000, 10);
        Barang minyak = barang("B2", "Minyak 1 L", 18_000, 10);
        Barang teh = barang("B3", "Teh Botol", 5_000, 10);
        Transaksi t = new Transaksi("TRX-20261205-0007", UUID.randomUUID().toString(),
                LocalDateTime.of(2026, 12, 5, 9, 41), "Rina", "SHIFT-1");
        t.tambahBarang(beras, 1);
        t.tambahBarang(minyak, 2);
        t.tambahBarang(teh, 3);
        return t;
    }

    private interface Aksi {
        void jalankan();
    }

    private static void uji(String nama, Aksi aksi) {
        try {
            aksi.jalankan();
            lulus++;
            System.out.println("[LULUS] " + nama);
        } catch (Throwable t) {
            gagal++;
            System.out.println("[GAGAL] " + nama + " -> " + t.getMessage());
        }
    }

    private static void sama(long harap, long nyata, String pesan) {
        if (harap != nyata) {
            throw new AssertionError(pesan + " (harap " + harap + ", nyata " + nyata + ")");
        }
    }

    private static void sama(Object harap, Object nyata, String pesan) {
        if (!harap.equals(nyata)) {
            throw new AssertionError(pesan + " (harap " + harap + ", nyata " + nyata + ")");
        }
    }

    private static void benar(boolean kondisi, String pesan) {
        if (!kondisi) {
            throw new AssertionError(pesan);
        }
    }

    private static void harusGagal(Aksi aksi, String pesan) {
        try {
            aksi.jalankan();
        } catch (RuntimeException ex) {
            return;
        }
        throw new AssertionError(pesan + " (ternyata tidak melempar kesalahan)");
    }

    private static void hapus(Path folder) {
        try (var jalan = Files.walk(folder)) {
            jalan.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try {
                    Files.deleteIfExists(p);
                } catch (Exception ignored) {
                    // abaikan
                }
            });
        } catch (Exception ignored) {
            // abaikan
        }
    }
}
