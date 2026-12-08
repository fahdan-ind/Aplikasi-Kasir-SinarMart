package sinarmart.app;

import sinarmart.model.AntreanKirim;
import sinarmart.model.Barang;
import sinarmart.model.DetailTransaksi;
import sinarmart.model.LayananServer;
import sinarmart.model.ManajerShift;
import sinarmart.model.Pengguna;
import sinarmart.model.Peran;
import sinarmart.model.Retur;
import sinarmart.model.Shift;
import sinarmart.model.Transaksi;
import sinarmart.util.DatabaseSinarMart;
import sinarmart.util.KataSandi;
import sinarmart.util.Penyimpanan;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Konteks aplikasi: menampung seluruh objek dan menyimpan data.
 * GUI hanya memanggil objek-objek ini, tidak menyimpan logika bisnis.
 *
 * <p>Data tetap disimpan lokal (JSON) agar aman saat offline. Jika database
 * MySQL XAMPP {@code sinar_mart} tersedia, master barang dimuat dari database
 * dan setiap transaksi/shift ikut dicatat ke database secara idempoten.</p>
 */
public class Aplikasi {

    public final Penyimpanan penyimpanan;
    public final DatabaseSinarMart database = new DatabaseSinarMart();
    public final List<Barang> daftarBarang = new ArrayList<>();
    public final List<Transaksi> daftarTransaksi = new ArrayList<>();
    public final List<Retur> daftarRetur = new ArrayList<>();
    public final ManajerShift manajerShift = new ManajerShift();
    public final LayananServer server = new LayananServer();
    public final AntreanKirim antrean = new AntreanKirim();

    public Shift shift;
    public String namaKasir = "";
    public Peran peran = Peran.KASIR;
    public Pengguna pengguna;

    public Aplikasi() {
        this(new Penyimpanan());
    }

    public Aplikasi(Penyimpanan penyimpanan) {
        this.penyimpanan = penyimpanan;
        daftarBarang.addAll(penyimpanan.muatBarang());

        // Jika MySQL hidup, jadikan tabel barang sebagai sumber data utama.
        if (database.cekKoneksi()) {
            List<Barang> dariDatabase = database.muatBarang();
            if (!dariDatabase.isEmpty()) {
                daftarBarang.clear();
                daftarBarang.addAll(dariDatabase);
                penyimpanan.simpanBarang(daftarBarang);
            }
            LocalDate hariIni = LocalDate.now();
            penyimpanan.sinkronNomor(hariIni, database.nomorTerakhir(hariIni));
            perbaruiCachePengguna();
        }

        daftarTransaksi.addAll(penyimpanan.muatTransaksi(daftarBarang));
        daftarRetur.addAll(penyimpanan.muatRetur());
        if (database.isTersedia()) {
            gabungkanReturDatabase();
        }
        for (Transaksi t : daftarTransaksi) {
            if (t.getStatusKirim() == Transaksi.StatusKirim.MENUNGGU) {
                antrean.tambah(t);
            }
        }
        server.muatKunci(penyimpanan.muatKunciServer());

        // Transaksi lama yang belum ada di database ikut disinkronkan (idempoten).
        if (database.isTersedia()) {
            for (Transaksi t : daftarTransaksi) {
                if (t.isLunas()) {
                    database.simpanTransaksi(t);
                }
            }
        }
    }

    /**
     * Login memakai username dan password dari tabel {@code pengguna}.
     * Bila database hidup, kredensial dicek ke database dan cache lokal
     * diperbarui. Bila database mati, cache lokal dipakai agar demo tetap jalan.
     */
    public Pengguna masuk(String username, String password) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username wajib diisi.");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password wajib diisi.");
        }
        Pengguna hasil;
        try {
            hasil = database.autentikasi(username.trim(), password);
            if (hasil == null) {
                throw new IllegalArgumentException("Username atau password salah.");
            }
            perbaruiCachePengguna();
        } catch (IllegalStateException e) {
            Pengguna cache = cariPenggunaCache(username.trim());
            if (cache == null) {
                throw new IllegalArgumentException(
                        "Database tidak dapat dihubungi dan akun tidak ada di cache lokal. "
                                + "Nyalakan XAMPP/MySQL lalu coba lagi.");
            }
            if (!KataSandi.cocok(password, cache.getPasswordHash())) {
                throw new IllegalArgumentException("Password salah (mode offline).");
            }
            hasil = cache;
        }
        if (hasil.getPeran() == Peran.PEMASOK) {
            throw new IllegalArgumentException(
                    "Akun pemasok tidak memakai aplikasi kasir.");
        }
        this.pengguna = hasil;
        this.namaKasir = hasil.getNama();
        this.peran = hasil.getPeran();
        return hasil;
    }

    /** Menyalin akun aktif dari database ke cache lokal. */
    private void perbaruiCachePengguna() {
        try {
            List<Pengguna> daftar = database.muatPengguna();
            if (!daftar.isEmpty()) {
                penyimpanan.simpanPengguna(daftar);
            }
        } catch (RuntimeException e) {
            System.err.println("Gagal memperbarui cache pengguna: " + e.getMessage());
        }
    }

    /** Mencari akun aktif pada cache lokal berdasarkan username. */
    private Pengguna cariPenggunaCache(String username) {
        for (Pengguna p : penyimpanan.muatPengguna()) {
            if (p.isAktif() && p.getUsername().equalsIgnoreCase(username)) {
                return p;
            }
        }
        return null;
    }

    public Shift bukaShift(String kasir, long modal) {
        Shift s = manajerShift.bukaShift(kasir, modal);
        if (database.isTersedia()) {
            int id = database.bukaShift(s);
            if (id > 0) {
                s.setIdDatabase(id);
            }
        }
        this.shift = s;
        return s;
    }

    public long tutupShift(long uangFisik) {
        return tutupShift(uangFisik, null);
    }

    /**
     * Menutup shift. Database dihubungi lebih dulu agar aturan
     * {@code sp_tutup_shift_v2} (pending sync, catatan selisih) dipatuhi.
     * Bila database menolak, shift lokal tetap terbuka.
     */
    public long tutupShift(long uangFisik, String catatan) {
        if (shift == null) {
            throw new IllegalStateException("Belum ada shift yang dibuka");
        }
        if (database.isTersedia() && shift.getIdDatabase() != null) {
            boolean diterima = database.tutupShift(shift.getIdDatabase(), uangFisik,
                    LocalDateTime.now(), catatan);
            if (!diterima) {
                throw new IllegalStateException(
                        "Database menolak penutupan shift: " + database.getPesan());
            }
        }
        return shift.tutup(uangFisik);
    }

    public void simpanTransaksiKeDatabase(Transaksi t) {
        if (t.getShiftDbId() == null && shift != null && shift.getIdDatabase() != null) {
            t.setShiftDbId(shift.getIdDatabase());
        }
        database.simpanTransaksi(t);
    }

    public Barang cariBarang(String kode) {
        for (Barang b : daftarBarang) {
            if (b.getKode().equals(kode)) {
                return b;
            }
        }
        return null;
    }

    public Transaksi cariTransaksi(String nomor) {
        for (Transaksi t : daftarTransaksi) {
            if (t.getNomor().equals(nomor)) {
                return t;
            }
        }
        return null;
    }

    // -------------------------------------------------------------- retur

    /**
     * Mengajukan retur: validasi 2 hari/jumlah, menyimpan status MENUNGGU.
     * Stok baru berubah setelah pemilik menyetujui lewat
     * {@link #setujuiRetur(Retur, boolean)}.
     */
    public Retur prosesRetur(String noTransaksi, String kodeBarang, int jumlah,
                             String alasan, boolean layakJual) {
        Transaksi t = cariTransaksi(noTransaksi);
        if (t == null) {
            throw new IllegalArgumentException(
                    "Transaksi " + noTransaksi + " tidak ditemukan");
        }
        Barang b = cariBarang(kodeBarang);
        if (b == null) {
            throw new IllegalArgumentException(
                    "Barang " + kodeBarang + " tidak ditemukan");
        }
        DetailTransaksi d = t.cariDetail(kodeBarang);
        if (d == null) {
            throw new IllegalStateException(
                    "Barang " + b.getNama() + " tidak ada pada transaksi " + noTransaksi);
        }
        int sudah = 0;
        for (Retur r : daftarRetur) {
            if (r.getNoTransaksi().equals(noTransaksi)
                    && r.getKodeBarang().equals(kodeBarang)
                    && r.getStatus() != Retur.Status.DITOLAK) {
                sudah += r.getJumlah();
            }
        }
        if (sudah + jumlah > d.getJumlah()) {
            throw new IllegalStateException(
                    "Jumlah retur melebihi pembelian. Sudah diretur " + sudah
                            + " dari " + d.getJumlah());
        }

        Retur r = Retur.buat(penyimpanan.nomorReturBerikutnya(LocalDate.now()),
                t, b, jumlah, alasan, layakJual, LocalDateTime.now());
        daftarRetur.add(r);
        if (database.isTersedia()) {
            boolean ok = database.ajukanRetur(r, namaKasir, peranDb());
            if (!ok) {
                daftarRetur.remove(r);
                throw new IllegalStateException(
                        "Retur ditolak database: " + database.getPesan());
            }
        }
        simpanSemua();
        return r;
    }

    /**
     * Persetujuan retur oleh pemilik. Bila disetujui dan database tersedia,
     * trigger {@code trg_retur_stok} menambah stok/stock rusak; aplikasi
     * memuat ulang master barang agar angka lokal sama dengan database.
     */
    public void setujuiRetur(Retur r, boolean setuju) {
        if (r == null) {
            throw new IllegalArgumentException("Retur wajib dipilih");
        }
        if (peran != Peran.PEMILIK) {
            throw new IllegalStateException("Hanya Pemilik yang boleh menyetujui retur");
        }
        if (r.getStatus() != Retur.Status.MENUNGGU) {
            throw new IllegalStateException("Retur " + r.getNoRetur() + " sudah diproses");
        }
        if (database.isTersedia()) {
            boolean ok = database.setujuiRetur(r.getNoRetur(), setuju, namaKasir);
            if (!ok) {
                throw new IllegalStateException(
                        "Database menolak persetujuan retur: " + database.getPesan());
            }
            muatUlangBarang();
        } else if (setuju) {
            Barang b = cariBarang(r.getKodeBarang());
            if (b != null) {
                if (r.isLayakJual()) {
                    b.tambahStok(r.getJumlah());
                } else {
                    b.tambahStokRusak(r.getJumlah());
                }
            }
        }
        r.setStatus(setuju ? Retur.Status.DISETUJUI : Retur.Status.DITOLAK);
        r.setDisetujuiOleh(namaKasir);
        simpanSemua();
    }

    public List<Retur> daftarReturMenunggu() {
        List<Retur> hasil = new ArrayList<>();
        for (Retur r : daftarRetur) {
            if (r.getStatus() == Retur.Status.MENUNGGU) {
                hasil.add(r);
            }
        }
        return hasil;
    }

    // ------------------------------------------------------- gudang / barang

    public void tambahBarangBaru(Barang b) {
        if (cariBarang(b.getKode()) != null) {
            throw new IllegalArgumentException("Kode barang " + b.getKode() + " sudah ada");
        }
        daftarBarang.add(b);
        database.simpanBarang(b);
        simpanSemua();
    }

    public void perbaruiBarang(Barang b) {
        database.simpanBarang(b);
        simpanSemua();
    }

    /** Mengganti objek barang lama dengan data baru (kode tetap sama). */
    public void gantiBarang(Barang lama, Barang baru) {
        int idx = daftarBarang.indexOf(lama);
        if (idx >= 0) {
            daftarBarang.set(idx, baru);
        }
        database.simpanBarang(baru);
        simpanSemua();
    }

    /**
     * Barang masuk dari pemasok. Bila database tersedia, penerimaan dicatat
     * berstatus {@code menunggu}. Pemilik langsung memverifikasi; admin gudang
     * menunggu persetujuan pemilik. Stok baru bertambah setelah verifikasi.
     */
    public void terimaBarang(Barang b, int jumlah, String pemasok, String noFaktur) {
        terimaBarang(b, jumlah, 0, pemasok, noFaktur);
    }

    public void terimaBarang(Barang b, int jumlah, int jumlahRusak,
                             String pemasok, String noFaktur) {
        if (b == null) {
            throw new IllegalArgumentException("Barang wajib dipilih");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah barang masuk harus lebih dari 0");
        }
        if (jumlahRusak < 0 || jumlahRusak > jumlah) {
            throw new IllegalArgumentException(
                    "Jumlah rusak harus 0 sampai " + jumlah);
        }
        int jumlahBaik = jumlah - jumlahRusak;
        if (database.isTersedia()) {
            int id = database.simpanPenerimaan(b, jumlah, jumlahRusak, pemasok, noFaktur,
                    namaKasir, peranDb());
            if (id <= 0) {
                throw new IllegalStateException(
                        "Penerimaan ditolak database: " + database.getPesan());
            }
            if (peran == Peran.PEMILIK) {
                if (!database.verifikasiPenerimaan(id, true, namaKasir)) {
                    throw new IllegalStateException(
                            "Penerimaan tercatat, tetapi verifikasi gagal: " + database.getPesan());
                }
            }
            muatUlangBarang();
        } else {
            if (jumlahBaik > 0) {
                b.tambahStok(jumlahBaik);
            }
            if (jumlahRusak > 0) {
                b.tambahStokRusak(jumlahRusak);
            }
        }
        simpanSemua();
    }

    /** Verifikasi penerimaan oleh pemilik; stok dimuat ulang dari database. */
    public void verifikasiPenerimaan(int penerimaanId, boolean setuju) {
        if (peran != Peran.PEMILIK) {
            throw new IllegalStateException("Hanya Pemilik yang boleh memverifikasi penerimaan");
        }
        if (!database.isTersedia()) {
            throw new IllegalStateException("Database MySQL tidak terhubung");
        }
        if (!database.verifikasiPenerimaan(penerimaanId, setuju, namaKasir)) {
            throw new IllegalStateException(
                    "Verifikasi ditolak database: " + database.getPesan());
        }
        muatUlangBarang();
        simpanSemua();
    }

    public List<DatabaseSinarMart.PenerimaanRingkas> daftarPenerimaanMenunggu() {
        return database.muatPenerimaanMenunggu();
    }

    /** Menetapkan harga khusus; hanya pemilik dan hanya saat database tersedia. */
    public void setHargaKhusus(Barang b, long harga, String alasan) {
        if (peran != Peran.PEMILIK) {
            throw new IllegalStateException("Harga khusus hanya dapat disetujui Pemilik");
        }
        if (b == null) {
            throw new IllegalArgumentException("Barang wajib dipilih");
        }
        if (alasan == null || alasan.isBlank()) {
            throw new IllegalArgumentException("Alasan harga khusus wajib diisi");
        }
        if (!database.isTersedia()) {
            throw new IllegalStateException("Harga khusus memerlukan database MySQL");
        }
        if (!database.setujuiHargaKhusus(b.getKode(), harga, alasan, namaKasir)) {
            throw new IllegalStateException(
                    "Harga khusus ditolak database: " + database.getPesan());
        }
        muatUlangBarang();
        simpanSemua();
    }

    public List<DatabaseSinarMart.DetailRusakRingkas> daftarBarangRusak() {
        return database.muatDetailRusakMenunggu();
    }

    /** Keputusan pemilik atas barang rusak hasil penerimaan. */
    public void putuskanBarangRusak(int detailId, String keputusan) {
        if (peran != Peran.PEMILIK) {
            throw new IllegalStateException("Keputusan barang rusak hanya untuk Pemilik");
        }
        if (!database.isTersedia()) {
            throw new IllegalStateException("Keputusan barang rusak memerlukan database MySQL");
        }
        if (!database.putuskanBarangRusak(detailId, keputusan, namaKasir)) {
            throw new IllegalStateException(
                    "Keputusan ditolak database: " + database.getPesan());
        }
        muatUlangBarang();
        simpanSemua();
    }

    /** Mencatat pembayaran utang pemasok. */
    public void bayarUtangPemasok(int penerimaanId, long jumlah, String metode, String catatan) {
        if (peran != Peran.PEMILIK && peran != Peran.ADMIN_GUDANG) {
            throw new IllegalStateException("Pembayaran pemasok hanya untuk Pemilik/Admin Gudang");
        }
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah pembayaran harus lebih dari 0");
        }
        if (!database.isTersedia()) {
            throw new IllegalStateException("Pembayaran pemasok memerlukan database MySQL");
        }
        if (!database.catatPembayaranPemasok(penerimaanId, jumlah, metode, catatan,
                namaKasir, peranDb())) {
            throw new IllegalStateException(
                    "Pembayaran ditolak database: " + database.getPesan());
        }
    }

    /** Memuat ulang master barang dari database (stok, stok rusak, harga). */
    public void muatUlangBarang() {
        List<Barang> dariDatabase = database.muatBarang();
        if (!dariDatabase.isEmpty()) {
            daftarBarang.clear();
            daftarBarang.addAll(dariDatabase);
            penyimpanan.simpanBarang(daftarBarang);
        }
    }

    private String peranDb() {
        return switch (peran) {
            case PEMILIK -> "pemilik";
            case ADMIN_GUDANG -> "admin_gudang";
            case KASIR -> "kasir";
            case PEMASOK -> "pemasok";
        };
    }

    /** Menggabungkan status retur dari database ke data lokal. */
    private void gabungkanReturDatabase() {
        List<Retur> dariDatabase = database.muatRetur();
        for (Retur db : dariDatabase) {
            Retur lokal = null;
            for (Retur r : daftarRetur) {
                if (r.getNoRetur().equals(db.getNoRetur())) {
                    lokal = r;
                    break;
                }
            }
            if (lokal == null) {
                daftarRetur.add(db);
            } else {
                lokal.setStatus(db.getStatus());
                lokal.setDisetujuiOleh(db.getDisetujuiOleh());
            }
        }
    }

    public void simpanSemua() {
        penyimpanan.simpanBarang(daftarBarang);
        penyimpanan.simpanTransaksi(daftarTransaksi);
        penyimpanan.simpanRetur(daftarRetur);
        penyimpanan.simpanKunciServer(server.getKunciTersimpan());
    }

    /** Mengirim antrean; status tetap tersimpan walau pengiriman gagal di tengah jalan. */
    public int kirimAntrean() {
        try {
            return antrean.kirimSemua(server);
        } finally {
            simpanSemua();
            if (database.isTersedia()) {
                for (Transaksi t : daftarTransaksi) {
                    if (t.isLunas()) {
                        database.simpanTransaksi(t);
                    }
                }
            }
        }
    }
}
