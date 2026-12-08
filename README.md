# Aplikasi Kasir Toko Sinar Mart — Jawaban Referensi SAS PBTG XI RPL

Proyek contoh **lengkap dan dapat dijalankan** untuk soal SAS
*Pemrograman Berbasis Teks dan Grafis* (Java Swing, OOP, GUI, offline queue).

> Dibuat sebagai **bahan demo/presentasi guru**, bukan untuk diserahkan sebagai
> pekerjaan siswa. Soal secara eksplisit melarang menyalin hasil AI sebagai
> karya sendiri.

---

## 1. Cara menjalankan

Prasyarat: **JDK 17 atau lebih baru** (diuji dengan JDK 22/24), **NetBeans 21**
(opsional jika mau lewat terminal), dan **XAMPP** dengan MySQL/MariaDB aktif
(opsional; aplikasi tetap bisa jalan offline tanpa database).

### A. Siapkan database (XAMPP)

1. Buka **XAMPP Control Panel** → **Start** pada **MySQL**.
2. Pastikan database `sinar_mart` sudah ada. Jika belum, impor berkas
   `database/sinar_mart.sql` lewat phpMyAdmin atau terminal:

   ```bat
   C:\xampp\mysql\bin\mysql.exe -u root < database\sinar_mart.sql
   ```

3. Sesuaikan `db.properties` bila password MySQL Anda bukan kosong:

   ```properties
   db.url=jdbc:mysql://127.0.0.1:3306/sinar_mart?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Jakarta
   db.user=root
   db.password=
   ```

4. Indikator di kanan bawah aplikasi akan menampilkan
   **`DB sinar_mart: terhubung`** (hijau) atau **`offline`** (merah).

### Akun demo (username + password)

Login memakai tabel `pengguna` (password disimpan sebagai hash **bcrypt**).
Akun bawaan database contoh:

| Username | Password | Peran |
|---|---|---|
| `pemilik` | `pemilik123` | Pemilik (semua menu + laporan) |
| `rina` | `kasir123` | Kasir (transaksi, retur, tutup shift) |
| `gudang` | `gudang123` | Admin Gudang (barang & stok, barang masuk) |
| `pemasok` | `pemasok123` | Pemasok (ditolak di aplikasi kasir) |

Setelah login berhasil, akun aktif disalin ke `data/pengguna.json` (hash saja,
bukan password). Dengan begitu login tetap bisa dilakukan saat MySQL mati.

### B. Lewat NetBeans (disarankan)

1. Buka **NetBeans 21**.
2. **File → Open Project**, pilih folder:
   `...\SAS\PBTG\JAWABAN_REFERENSI_SINAR_MART`
3. Project **SinarMartKasir** akan muncul di panel Projects.
4. Tekan **F6** (Run Project). Main class sudah diatur ke
   `sinarmart.app.KasirApp`.
5. Jika NetBeans meminta Java Platform, pilih **JDK 17/22**.
6. Untuk unit test: klik kanan `build.xml` → **Run Target** → `uji-otomatis`.
7. **Shift+F11** (Clean and Build) menghasilkan `dist/SinarMartKasir.jar`.

Project ini bertipe **Java with Ant** (bukan Maven), sehingga punya
`build.xml` + folder `nbproject/`.

### C. Lewat terminal

```bat
run.bat
```

atau manual:

```bat
build.bat
java -cp "out;lib/*" sinarmart.app.KasirApp
```

Atau jalankan JAR hasil build NetBeans:

```bat
java -jar dist\SinarMartKasir.jar
```

Jika JAR tidak menemukan driver database, jalankan dengan classpath eksplisit:

```bat
java -cp "dist\SinarMartKasir.jar;lib/*" sinarmart.app.KasirApp
```

Menjalankan uji otomatis saja:

```bat
build.bat
```

Data disimpan di folder `data/` (dibuat otomatis):

| Berkas | Isi |
|---|---|
| `data/barang.json` | master barang + stok |
| `data/transaksi.json` | seluruh transaksi lokal |
| `data/retur.json` | data retur barang |
| `data/nomor.properties` | counter nomor TRX per tanggal |
| `data/nomor-retur.properties` | counter nomor retur per tanggal |
| `data/server.json` | kunci unik yang sudah diterima server |
| `data/struk/*.txt` | struk yang disimpan |

Reset demo: `reset-data-demo.bat`.

---

## 2. Koneksi database MySQL XAMPP

| Komponen | Nilai |
|---|---|
| Database | `sinar_mart` (MariaDB 10.4 bawaan XAMPP) |
| Host / port | `127.0.0.1:3306` |
| Driver | `lib/mysql-connector-j-26.7.0.jar` |
| Konfigurasi | `db.properties` |
| Skema + data awal | `database/sinar_mart.sql` |

Tabel yang dipakai aplikasi:

| Tabel | Fungsi di aplikasi |
|---|---|
| `barang` | master barang, harga, stok, **stok_rusak**, stok minimum |
| `pengguna` | kasir/admin gudang/pemilik; dibuat otomatis jika belum ada |
| `shift` | shift buka/tutup, modal, uang fisik, selisih, catatan klarifikasi |
| `transaksi` | header transaksi + `kunci_idempoten`, bukti bayar, diskon manual |
| `detail_transaksi` | item transaksi + harga saat jual |
| `retur` | retur + status `menunggu/disetujui/ditolak` |
| `pemasok` | daftar pemasok |
| `penerimaan` | faktur barang masuk + status verifikasi pemilik |
| `detail_penerimaan` | rincian barang baik/rusak + keputusan barang rusak |
| `harga_khusus` | harga clearance yang disetujui pemilik |
| `pembayaran_pemasok` | pembayaran utang faktur pemasok |
| `jejak_perubahan` | audit perubahan harga/stok/retur |
| `outbox_transaksi` | antrean sinkronisasi transaksi offline |

View database yang dipakai laporan: `v_laporan_penjualan_harian`,
`v_laporan_penjualan_mingguan`, `v_laporan_penjualan_bulanan`,
`v_laba_kotor`, `v_barang_terlaris`, `v_stok_menipis`, `v_utang_pemasok`.

Prosedur/fungsi utama:

| Routine | Fungsi |
|---|---|
| `fn_hitung_diskon` | diskon 5% bila subtotal > 100.000 |
| `sp_simpan_transaksi` / `sp_simpan_transaksi_multi` | simpan transaksi + detail + validasi stok |
| `sp_ajukan_retur` / `sp_setujui_retur` | pengajuan dan persetujuan retur |
| `sp_catat_penerimaan` / `sp_verifikasi_penerimaan` | barang masuk dan verifikasi pemilik |
| `sp_tutup_shift_v2` | tutup shift + cek outbox + catatan selisih |
| `sp_setujui_harga_khusus` | harga khusus/clearance |
| `sp_putuskan_barang_rusak` | keputusan barang rusak |
| `sp_catat_pembayaran_pemasok` | pembayaran utang pemasok |
| `sp_buat_pesanan` / `sp_kirim_pesanan` | pesanan pembelian |
| `sp_ambil_outbox_belum_terkirim` | baca antrean outbox |
| `sp_set_status_barang` | aktif/nonaktif barang |

Alur integrasi:

1. Saat aplikasi mulai, koneksi dicek. Jika hidup, master barang + **harga khusus
   aktif** dibaca dari tabel `barang`/`harga_khusus` dan disalin ke
   `data/barang.json` sebagai cadangan offline.
2. **Login** → username + password dicek ke tabel `pengguna` (bcrypt).
   Setelah cocok, **Buka shift** membuat baris `shift` untuk akun tersebut.
3. **Bayar** → `transaksi` + `detail_transaksi` disimpan. `kunci_idempoten`
   yang unik membuat kirim ulang tidak menggandakan data. QRIS/transfer
   menyimpan `bukti_bayar`.
4. **Tutup shift** → prosedur `sp_tutup_shift_v2` menghitung ulang penjualan
   tunai, menolak bila masih ada outbox pending, dan mewajibkan catatan bila
   selisih ≠ 0.
5. **Retur** → `sp_ajukan_retur` membuat status `menunggu`; stok baru berubah
   setelah pemilik menyetujui lewat `sp_setujui_retur` (trigger `trg_retur_stok`).
6. **Barang masuk** → `sp_catat_penerimaan` mencatat faktur berstatus
   `menunggu`; `sp_verifikasi_penerimaan` menambah stok baik dan stok rusak.
7. **Kelola barang** → `barang` ditambah/diubah (upsert), termasuk harga,
   stok, dan `stok_rusak`.
8. **Laporan & utang** → dibaca langsung dari view database; pembayaran utang
   dicatat lewat `sp_catat_pembayaran_pemasok`.
9. Jika MySQL mati, aplikasi otomatis memakai JSON lokal + antrean offline.
   Indikator kanan bawah berubah menjadi **`DB sinar_mart: offline`**.

Database contoh ini memiliki **9 trigger**:

| Trigger | Tugas |
|---|---|
| `trg_t1_cek_stok_detail_transaksi` | tolak detail jika stok kurang |
| `trg_t2_kurangi_stok_detail_transaksi` | kurangi stok otomatis saat detail masuk |
| `trg_t3_cegah_ubah_transaksi_lunas` | transaksi lunas tidak boleh diubah |
| `trg_t3_cegah_hapus_transaksi_lunas` | transaksi lunas tidak boleh dihapus |
| `trg_cek_satu_shift_terbuka` | satu kasir hanya satu shift terbuka |
| `trg_t4_catat_perubahan_harga` | catat perubahan harga ke `jejak_perubahan` |
| `trg_barang_reset_harga_khusus` | nonaktifkan harga khusus saat harga normal berubah |
| `trg_harga_khusus_pemilik` | validasi harga khusus hanya oleh pemilik |
| `trg_retur_stok` | tambah stok/stok rusak saat retur disetujui |

Berkas `database/sinar_mart.sql` adalah **dump lengkap** database `sinar_mart`
(kondisi terbaru: tabel, data, view, trigger, prosedur). Karena dump memakai
`DROP TABLE IF EXISTS`, mengimpor ulang akan **membuat ulang** tabel dan
mengganti data — cocok untuk menyiapkan/reset database demo, bukan untuk
dijalankan di database yang sedang dipakai produksi.

Aplikasi mendeteksi keberadaan trigger stok, sehingga stok **tidak dikurangi
dua kali** (sekali oleh aplikasi, sekali oleh trigger).

---

## 3. Fitur sesuai tugas soal

### Tugas 1 — Kelas & interaksi antar objek
- `Barang`, `DetailTransaksi`, `Transaksi`, `Pembayaran` (abstract),
  `Tunai`, `NonTunai`, `Shift`, `ManajerShift`, `Struk`, `AntreanKirim`,
  `LayananServer`.
- Fitur tambahan: `Peran` (hak akses), `Retur` (aturan 7), `Laporan` (P6).
- Interaksi lewat method: `Transaksi.lunasi()` → `Barang.cekStok()` /
  `Barang.kurangiStok()`; `Transaksi.lunasi()` → `Pembayaran.validasi()`;
  `Struk.buat()` membaca `Transaksi`; `AntreanKirim.kirimSemua()` →
  `LayananServer.terima()`.
- GUI (`KasirApp`, `DialogPembayaran`) tidak menyimpan logika bisnis.

### Tugas 2 — Logika & validasi
- Subtotal, diskon 5% **hanya jika subtotal > Rp100.000** (tepat Rp100.000 = 0),
  total, kembalian.
- Tolak stok kurang, nominal tunai kurang, shift kedua, perubahan transaksi lunas.
- Nomor otomatis `TRX-yyyymmdd-nnnn`, berurutan per hari.
- Retur maksimal 2 hari dan tidak melebihi jumlah pembelian.
- Nomor retur otomatis `RTR-yyyymmdd-nnnn`.

### Tugas 3 — Antarmuka grafis
- Layar **login** (username + password) sekaligus buka shift (modal awal).
  Peran mengikuti akun: Kasir / Admin Gudang / Pemilik.
- **Beranda per peran**: setelah login, Kasir langsung ke layar transaksi,
  Admin Gudang ke beranda gudang, dan Pemilik ke beranda laporan. Menu
  Transaksi/Gudang/Laporan hanya aktif sesuai hak akses akun.
- Pencarian/pemilihan barang, ubah qty, batalkan item.
- Keranjang + ringkasan subtotal/diskon/total.
- Pembayaran tunai/QRIS/transfer, kembalian.
- Pratinjau struk, cetak simulasi **satu kali**, simpan `.txt`.
- Indikator online/offline + tombol simulasi putus koneksi.
- Riwayat lokal berstatus **Menunggu kirim / Terkirim** + kirim ulang.
- Tutup shift: rekap, uang fisik, selisih, **catatan klarifikasi wajib bila
  selisih ≠ 0**, shift terkunci.
- **Menu Transaksi**: retur barang + **persetujuan retur oleh Pemilik**.
- **Menu Gudang** (admin gudang/pemilik): kelola barang & stok rusak, barang
  masuk pemasok (baik/rusak), **verifikasi penerimaan**, **harga khusus**, dan
  **keputusan barang rusak**.
- **Menu Laporan** (pemilik): laporan harian/7 hari/bulanan/semua (lokal atau
  **langsung dari view MySQL**), laba kotor, barang terlaris, stok menipis,
  **utang pemasok + pembayaran**, serta **jejak perubahan/audit**.
- **Peringatan stok menipis** di status bar + dialog daftar barang (aturan 8).

### Tugas 4 — Offline & kirim ulang aman
- Transaksi lunas saat offline masuk `AntreanKirim` dan tetap tersimpan di JSON.
- Setiap transaksi punya `kunciUnik` (UUID) yang dibuat **sekali**.
- `LayananServer.terima()` mengabaikan kunci yang sudah ada → kirim ulang
  (termasuk saat respons hilang) tidak mencatat transaksi ganda.
- Jika MySQL XAMPP hidup, transaksi yang sama juga ditulis ke database
  `sinar_mart`; kolom `kunci_idempoten` yang unik menjaga idempotensi di sisi
  database.
- QRIS/transfer menyimpan **bukti bayar** (nomor referensi) di transaksi.
- Struk ditandai `strukDicetak`; cetak kedua ditolak.

### Tugas 6 — Pengujian
- 20 uji otomatis di `src/sinarmart/test/UjiOtomatis.java` (soal meminta minimal 6).
- Hasil: **20 lulus, 0 gagal**.

### Fitur proses bisnis tambahan
- **P1** — kelola barang & harga (tambah/ubah/nonaktifkan), harga lama tetap
  tersimpan pada detail transaksi.
- **P2** — barang masuk dari pemasok + faktur; stok baik dan stok rusak
  terpisah; verifikasi pemilik lewat prosedur database.
- **P5** — retur maksimal 2 hari; status menunggu → disetujui/ditolak; stok
  kembali hanya setelah disetujui (layak jual → stok, tidak layak → stok rusak).
- **P6** — laporan penjualan, laba kotor, barang terlaris, stok menipis,
  utang pemasok, dan audit perubahan.
- **Aturan 10** — hak akses Kasir / Admin Gudang / Pemilik.

---

## 4. Struktur proyek

```
JAWABAN_REFERENSI_SINAR_MART/
├─ build.xml                 # project NetBeans (Java with Ant)
├─ nbproject/                # metadata project NetBeans
├─ dist/SinarMartKasir.jar   # hasil build NetBeans
├─ lib/mysql-connector-j-26.7.0.jar
├─ db.properties             # konfigurasi koneksi MySQL
├─ database/sinar_mart.sql   # skema + data awal (idempoten)
├─ src/sinarmart/
│  ├─ app/
│  │  ├─ Aplikasi.java       # konteks objek + simpan/kirim + database
│  │  └─ KasirApp.java       # GUI Java Swing
│  ├─ model/
│  │  ├─ Barang.java
│  │  ├─ DetailTransaksi.java
│  │  ├─ Transaksi.java
│  │  ├─ Pembayaran.java
│  │  ├─ Tunai.java
│  │  ├─ NonTunai.java
│  │  ├─ Shift.java
│  │  ├─ ManajerShift.java
│  │  ├─ Struk.java
│  │  ├─ AntreanKirim.java
│  │  ├─ LayananServer.java
│  │  ├─ Peran.java          # hak akses (aturan 10)
│  │  └─ Retur.java          # retur (aturan 7 / P5)
│  ├─ util/
│  │  ├─ Json.java           # parser/penulis JSON tanpa dependensi
│  │  ├─ Penyimpanan.java    # barang, transaksi, retur, nomor, struk, kunci server
│  │  ├─ Laporan.java        # laporan penjualan, laba, stok menipis (P6)
│  │  └─ DatabaseSinarMart.java # JDBC ke MySQL XAMPP
│  └─ test/
│     └─ UjiOtomatis.java
├─ dokumentasi/screenshot/    # 31 screenshot untuk LKPD
├─ build.bat / run.bat / reset-data-demo.bat
├─ README.md
├─ PANDUAN_PRESENTASI.md
├─ LKPD_JAWABAN.md
├─ LKPD_JAWABAN_SINAR_MART.docx
├─ LKPD_JAWABAN_SINAR_MART.pdf
└─ Presentasi_SinarMart.html
```

---

## 5. Diagram kelas

```mermaid
classDiagram
    class Barang {
      -String kode
      -String nama
      -String kategori
      -long hargaBeli
      -long hargaJual
      -int stok
      -int stokMinimum
      -boolean aktif
      +cekStok(jumlah) boolean
      +kurangiStok(jumlah) void
      +tambahStok(jumlah) void
      +stokMenipis() boolean
    }

    class DetailTransaksi {
      -Barang barang
      -int jumlah
      -long hargaSatuan
      +subtotal() long
    }

    class Transaksi {
      -String nomor
      -String kunciUnik
      -LocalDateTime waktu
      -String kasir
      -List detail
      -Status status
      -Pembayaran pembayaran
      -StatusKirim statusKirim
      -boolean strukDicetak
      +tambahBarang(b, j) void
      +ubahJumlah(kode, j) void
      +batalkanBarang(kode) void
      +subtotal() long
      +diskon() long
      +total() long
      +lunasi(p) void
      +tandaiStrukDicetak() boolean
    }

    class Pembayaran {
      <<abstract>>
      #long nominal
      +getMetode() String
      +validasi(total) void
      +kembalian(total) long
    }
    class Tunai
    class NonTunai

    class Shift {
      -String id
      -String kasir
      -long modalAwal
      -long totalTunai
      -long totalNonTunai
      -int jumlahTransaksi
      -boolean terkunci
      +catatTransaksi(t) void
      +uangSeharusnya() long
      +tutup(uangFisik) long
    }

    class Struk {
      +buat(t) String
      +simpan(t, file) void
    }

    class AntreanKirim {
      -List antrean
      +tambah(t) void
      +kirimSemua(server) int
    }

    class LayananServer {
      -Map diterima
      -Set kunciTersimpan
      -boolean online
      +terima(t) boolean
      +jumlahTransaksi() int
    }

    class ManajerShift {
      -Map shiftAktif
      +bukaShift(kasir, modal) Shift
    }

    Transaksi "1" *-- "many" DetailTransaksi
    DetailTransaksi --> Barang
    Transaksi --> Pembayaran
    Pembayaran <|-- Tunai
    Pembayaran <|-- NonTunai
    Transaksi ..> Struk : dibuatkan
    Shift "1" o-- "many" Transaksi
    AntreanKirim --> LayananServer
    ManajerShift --> Shift
```

---

## 6. Aturan bisnis → implementasi

| Aturan | Implementasi |
|---|---|
| 1. Harga jual ≥ harga beli | `Barang` constructor + `setHargaJual()` |
| 2. Stok tidak cukup ditolak | `Transaksi.tambahBarang()` + validasi ulang di `lunasi()` |
| 3. Diskon 5% bila total > 100.000 | `Transaksi.diskon()` (`subtotal > 100_000`) |
| 4. Tunai kurang ditolak | `Tunai.validasi()` |
| 5. Nomor TRX otomatis | `Penyimpanan.nomorBerikutnya()` |
| 6. Transaksi lunas tidak dapat diubah | `Transaksi.pastikanBelumLunas()` + trigger DB |
| 7. Retur maks. 2 hari | `Retur.buat()` + menu **Transaksi → Retur Barang** |
| 8. Stok minimum | `Barang.stokMenipis()` + `Laporan.stokMenipis()` + tombol status bar |
| 9. Satu shift terbuka per kasir | `ManajerShift.bukaShift()` + trigger DB |
| 10. Hak akses | `Peran` + menu yang aktif sesuai peran |

---

## 7. Alur offline & anti-duplikat

```mermaid
sequenceDiagram
    participant G as GUI Kasir
    participant T as Transaksi
    participant A as AntreanKirim
    participant S as LayananServer

    G->>T: lunasi(pembayaran)
    T->>T: validasi + kurangi stok
    T-->>G: status LUNAS
    G->>A: tambah(transaksi)
    alt Offline
        A-->>G: tetap MENUNGGU (tersimpan JSON)
    else Online
        A->>S: terima(transaksi)
        S->>S: cek kunciUnik
        alt kunci baru
            S->>S: simpan transaksi
            S-->>A: true
        else kunci sudah ada
            S-->>A: false (diabaikan)
        end
        A->>T: status TERKIRIM
    end
```

Skenario Bukti 1–2 pada soal:

1. Bayar transaksi → klik **Jaringan: ONLINE** untuk memutus → transaksi masuk antrean.
2. Centang **Simulasi respons hilang**, lalu bayar transaksi berikutnya saat online.
   Server menyimpan data tetapi klien menerima timeout.
3. Buka **Riwayat & Kirim Ulang** → **Kirim Ulang Antrean**.
4. Hasil: riwayat lokal tetap **satu** baris per transaksi; data unik di server
   tetap **satu**. Tidak ada transaksi ganda.

---

## 8. Skenario angka untuk demo

| Kasus | Komposisi | Subtotal | Diskon | Total | Tunai | Kembali |
|---|---|---:|---:|---:|---:|---:|
| Bukti 1 | Beras 5 kg ×1, Minyak 1 L ×2, Teh Botol ×3 | 119.000 | 5.950 | 113.050 | 120.000 | 6.950 |
| Tepat 100.000 | Minyak 2 L ×2 + Beras 1 kg ×2 | 100.000 | 0 | 100.000 | 100.000 | 0 |
| 99.000 | Minyak 2 L + Beras 1 kg ×4 + Air mineral | 99.000 | 0 | 99.000 | 100.000 | 1.000 |
| 150.000 | Beras 5 kg + Minyak 2 L + Telur 1 kg + Minyak 1 L | 150.000 | 7.500 | 142.500 | 150.000 | 7.500 |

Bukti 5 (tutup shift): modal Rp200.000, penjualan tunai hanya transaksi
Bukti 1 Rp113.050 → uang seharusnya Rp313.050. Jika uang fisik Rp308.050,
selisih **−Rp5.000** (kurang).

---

## 9. Hasil uji otomatis

```
[LULUS] 1. Diskon 5% hanya bila subtotal > Rp100.000
[LULUS] 2. Pembayaran tunai, kembalian, dan penolakan nominal kurang
[LULUS] 3. Stok tidak cukup ditolak dan stok berkurang saat lunas
[LULUS] 4. Nomor transaksi otomatis berurutan TRX-yyyymmdd-nnnn
[LULUS] 5. Shift kedua oleh kasir yang sama ditolak
[LULUS] 6. Transaksi lunas tidak dapat diubah atau dihapus
[LULUS] 7. Offline, respons hilang, kirim ulang tidak menggandakan
[LULUS] 8. Struk sesuai format dan angka contoh Bukti 1
[LULUS] 9. Simpan lalu muat ulang transaksi dari JSON
[LULUS] 10. Retur maksimal 2 hari dan tidak melebihi jumlah beli
[LULUS] 11. Hak akses peran kasir, admin gudang, dan pemilik
[LULUS] 12. Laporan penjualan, laba kotor, dan barang terlaris
[LULUS] 13. Peringatan stok di bawah minimum
[LULUS] 14. Nomor dan penyimpanan retur RTR-yyyymmdd-nnnn
[LULUS] 15. Stok rusak terpisah dari stok jual dan tersimpan
[LULUS] 16. Harga khusus aktif dipakai saat menjual
[LULUS] 17. Status persetujuan retur tersimpan dan termuat
[LULUS] 18. Bukti bayar QRIS/transfer tersimpan bersama transaksi
[LULUS] 19. Login memeriksa hash bcrypt/SHA-256 dan peran akun
[LULUS] 20. Cache pengguna menyimpan hash untuk login offline

HASIL AKHIR: 20 lulus, 0 gagal
```

Uji integrasi database dilakukan terpisah (memerlukan XAMPP aktif):
koneksi `sinar_mart`, muat 16 barang, simpan transaksi, kirim ulang
(idempoten), retur + persetujuan, penerimaan baik/rusak + verifikasi,
harga khusus, keputusan barang rusak, pembayaran utang pemasok, laporan
dari view, dan tutup shift. Hasil: **semua lulus**, data uji dihapus
kembali (pengujian memakai clone `sinar_mart_uji`).

---

## 10. Catatan presentasi

- Buka `Presentasi_SinarMart.html` di browser (F11 untuk layar penuh,
  panah kiri/kanan untuk pindah slide).
- Ikuti `PANDUAN_PRESENTASI.md` untuk urutan demo dan antisipasi pertanyaan.
- `LKPD_JAWABAN.md`, `LKPD_JAWABAN_SINAR_MART.docx`, dan
  `LKPD_JAWABAN_SINAR_MART.pdf` berisi jawaban lengkap;
  screenshot tersedia di `dokumentasi/screenshot/`.

