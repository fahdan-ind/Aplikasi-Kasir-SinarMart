package sinarmart.app;

import sinarmart.model.Barang;
import sinarmart.model.DetailTransaksi;
import sinarmart.model.NonTunai;
import sinarmart.model.Pembayaran;
import sinarmart.model.Pengguna;
import sinarmart.model.Peran;
import sinarmart.model.Retur;
import sinarmart.model.Shift;
import sinarmart.model.Struk;
import sinarmart.model.Transaksi;
import sinarmart.model.Tunai;
import sinarmart.util.DatabaseSinarMart;
import sinarmart.util.Laporan;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Antarmuka kasir Toko Sinar Mart.
 * GUI sengaja hanya memanggil method objek model; seluruh logika bisnis ada di model.
 */
public class KasirApp extends JFrame {

    private static final Color HIJAU = new Color(0x1B5E20);
    private static final Color HIJAU_TERANG = new Color(0x2E7D32);
    private static final Color MERAH = new Color(0xB71C1C);
    private static final Color LATAR = new Color(0xEDF3ED);

    /**
     * Tombol datar dengan warna latar yang benar-benar digambar sendiri.
     * Look & Feel Windows mengabaikan setBackground() biasa, sehingga tombol
     * bisa tampak putih dan teks putihnya hilang. Kelas ini menggambar
     * latar membulat, efek hover, dan status nonaktif secara manual.
     */
    private static final class TombolFlat extends JButton {

        private Color latar;
        private final Color garis;

        TombolFlat(String teks, Color latar, Color teksWarna, Color garis) {
            super(teks);
            this.latar = latar;
            this.garis = garis;
            setForeground(teksWarna);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        }

        void setLatar(Color warna) {
            this.latar = warna;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            Color isi;
            if (!isEnabled()) {
                isi = new Color(0x9AA99A);
            } else if (getModel().isPressed()) {
                isi = latar.darker();
            } else if (getModel().isRollover()) {
                isi = cerah(latar, 28);
            } else {
                isi = latar;
            }

            g2.setColor(isi);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);

            if (garis != null) {
                g2.setColor(isEnabled() ? garis : new Color(0xB9C4B9));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            g2.dispose();

            super.paintComponent(g);
        }

        private static Color cerah(Color c, int tambah) {
            return new Color(
                    Math.min(255, c.getRed() + tambah),
                    Math.min(255, c.getGreen() + tambah),
                    Math.min(255, c.getBlue() + tambah));
        }
    }

    private static JButton tombolUtama(String teks) {
        return new TombolFlat(teks, HIJAU, Color.WHITE, null);
    }

    private static JButton tombolSekunder(String teks) {
        return new TombolFlat(teks, Color.WHITE, HIJAU, new Color(0x9CCC9F));
    }

    private static JButton tombolGaris(String teks, Color warna) {
        return new TombolFlat(teks, Color.WHITE, warna, warna);
    }

    private final Aplikasi app = new Aplikasi();
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final CardLayout isiCards = new CardLayout();
    private final JPanel isiUtama = new JPanel(isiCards);
    private JPanel panelBeranda;

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtModal;
    private JTextField txtCari;

    private DefaultTableModel modelProduk;
    private DefaultTableModel modelKeranjang;
    private JTable tabelProduk;
    private JTable tabelKeranjang;

    private JLabel lblJudul;
    private JLabel lblKasir;
    private JLabel lblShift;
    private JLabel lblPeran;
    private JLabel lblSubtotal;
    private JLabel lblDiskon;
    private JLabel lblTotal;
    private JLabel lblItem;
    private JLabel lblJaringan;
    private JLabel lblStatus;
    private JLabel lblDatabase;

    private TombolFlat btnJaringan;
    private JButton btnBayar;
    private JButton btnRiwayat;
    private JButton btnTutupShift;
    private TombolFlat btnStok;
    private JCheckBox chkResponsHilang;

    private JMenu mnTransaksi;
    private JMenu mnGudang;
    private JMenu mnLaporan;
    private JMenuItem miBeranda;
    private JMenuItem miKasir;
    private JMenuItem miRetur;
    private JMenuItem miPersetujuanRetur;
    private JMenuItem miVerifikasiPenerimaan;
    private JMenuItem miHargaKhusus;
    private JMenuItem miBarangRusak;
    private JMenuItem miUtang;
    private JMenuItem miJejak;

    private Transaksi transaksiAktif;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // pakai look and feel default
            }
            new KasirApp().setVisible(true);
        });
    }

    public KasirApp() {
        super("Toko Sinar Mart - Aplikasi Kasir (SAS PBTG XI RPL)");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(980, 640));
        setSize(1180, 740);
        setLocationRelativeTo(null);

        root.add(buatPanelBukaShift(), "BUKA");
        root.add(buatPanelKasir(), "KASIR");
        setContentPane(root);
        setJMenuBar(buatMenu());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                keluar();
            }
        });

        tampilkanBukaShift();
    }

    // ================================================================ BUKA SHIFT

    private JPanel buatPanelBukaShift() {
        JPanel luar = new JPanel(new java.awt.GridBagLayout());
        luar.setBackground(LATAR);

        JPanel kartu = new JPanel();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xC8E6C9), 1),
                BorderFactory.createEmptyBorder(30, 42, 30, 42)));

        JLabel judul = new JLabel("TOKO SINAR MART");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 28));
        judul.setForeground(HIJAU);
        judul.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Aplikasi Kasir - SAS PBTG XI RPL");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(0x555555));
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(4));
        kartu.add(sub);
        kartu.add(Box.createVerticalStrut(26));

        JLabel l1 = new JLabel("Username");
        l1.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUsername = new JTextField("rina");
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUsername.setToolTipText("Username akun pada tabel pengguna, contoh: rina, gudang, pemilik");

        JLabel l2 = new JLabel("Password");
        l2.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPassword = new JPasswordField();
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPassword.setToolTipText("Password akun, contoh: kasir123, gudang123, pemilik123");

        JLabel l3 = new JLabel("Modal Awal Laci (Rp)");
        l3.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtModal = new JTextField("200000");
        txtModal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        txtModal.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnBuka = tombolUtama("Login & Buka Shift");
        btnBuka.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnBuka.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnBuka.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnBuka.addActionListener(e -> bukaShift());
        txtPassword.addActionListener(e -> bukaShift());

        kartu.add(l1);
        kartu.add(Box.createVerticalStrut(4));
        kartu.add(txtUsername);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(l2);
        kartu.add(Box.createVerticalStrut(4));
        kartu.add(txtPassword);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(l3);
        kartu.add(Box.createVerticalStrut(4));
        kartu.add(txtModal);
        kartu.add(Box.createVerticalStrut(22));
        kartu.add(btnBuka);

        JLabel akunDemo = new JLabel(
                "<html><div style='text-align:center'>Akun demo: "
                        + "<b>rina / kasir123</b> &middot; <b>gudang / gudang123</b><br>"
                        + "<b>pemilik / pemilik123</b></div></html>");
        akunDemo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        akunDemo.setForeground(new Color(0x555555));
        akunDemo.setAlignmentX(Component.CENTER_ALIGNMENT);
        kartu.add(Box.createVerticalStrut(16));
        kartu.add(akunDemo);

        JLabel catatan = new JLabel("Aturan 9: satu kasir hanya boleh punya satu shift terbuka.");
        catatan.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        catatan.setForeground(new Color(0x777777));
        catatan.setAlignmentX(Component.CENTER_ALIGNMENT);
        kartu.add(Box.createVerticalStrut(12));
        kartu.add(catatan);

        luar.add(kartu);
        return luar;
    }

    private void bukaShift() {
        long modal;
        try {
            modal = parseUang(txtModal.getText());
        } catch (RuntimeException ex) {
            error("Modal awal harus berupa angka, contoh 200000.");
            return;
        }
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        if (username.isEmpty()) {
            error("Username wajib diisi. Contoh: rina.");
            return;
        }
        if (password.isEmpty()) {
            error("Password wajib diisi.");
            return;
        }
        try {
            Pengguna p = app.masuk(username, password);
            app.shift = app.bukaShift(p.getNama(), modal);
        } catch (RuntimeException ex) {
            txtPassword.setText("");
            error(ex.getMessage());
            return;
        }
        txtPassword.setText("");
        perbaruiHeader();
        perbaruiMenu();
        perbaruiJaringan();
        cards.show(root, "KASIR");
        if (app.peran == Peran.KASIR) {
            tampilkanKasir();
        } else {
            tampilkanBeranda();
        }
    }

    private void tampilkanBukaShift() {
        cards.show(root, "BUKA");
        app.shift = null;
        app.pengguna = null;
        app.peran = Peran.KASIR;
        app.namaKasir = "";
        txtPassword.setText("");
        perbaruiHeader();
        perbaruiMenu();
    }

    // ================================================================ MENU

    private JMenuBar buatMenu() {
        JMenuBar bar = new JMenuBar();

        JMenu berkas = new JMenu("Berkas");
        miBeranda = new JMenuItem("Beranda");
        miBeranda.addActionListener(e -> tampilkanBeranda());
        JMenuItem miKeluar = new JMenuItem("Keluar");
        miKeluar.addActionListener(e -> keluar());
        berkas.add(miBeranda);
        berkas.addSeparator();
        berkas.add(miKeluar);

        mnTransaksi = new JMenu("Transaksi");
        miKasir = new JMenuItem("Layar Kasir");
        miKasir.addActionListener(e -> tampilkanKasir());
        JMenuItem miRiwayat = new JMenuItem("Riwayat & Kirim Ulang");
        miRiwayat.addActionListener(e -> tampilkanRiwayat());
        miRetur = new JMenuItem("Retur Barang (maks. 2 hari)");
        miRetur.addActionListener(e -> tampilkanRetur());
        miPersetujuanRetur = new JMenuItem("Persetujuan Retur (Pemilik)");
        miPersetujuanRetur.addActionListener(e -> tampilkanPersetujuanRetur());
        mnTransaksi.add(miKasir);
        mnTransaksi.addSeparator();
        mnTransaksi.add(miRiwayat);
        mnTransaksi.add(miRetur);
        mnTransaksi.add(miPersetujuanRetur);

        mnGudang = new JMenu("Gudang");
        JMenuItem miKelola = new JMenuItem("Kelola Barang & Stok");
        miKelola.addActionListener(e -> tampilkanGudang());
        JMenuItem miMasuk = new JMenuItem("Barang Masuk dari Pemasok");
        miMasuk.addActionListener(e -> tampilkanBarangMasuk());
        miVerifikasiPenerimaan = new JMenuItem("Verifikasi Penerimaan (Pemilik)");
        miVerifikasiPenerimaan.addActionListener(e -> tampilkanVerifikasiPenerimaan());
        miHargaKhusus = new JMenuItem("Harga Khusus (Pemilik)");
        miHargaKhusus.addActionListener(e -> tampilkanHargaKhusus());
        miBarangRusak = new JMenuItem("Keputusan Barang Rusak (Pemilik)");
        miBarangRusak.addActionListener(e -> tampilkanBarangRusak());
        mnGudang.add(miKelola);
        mnGudang.add(miMasuk);
        mnGudang.add(miVerifikasiPenerimaan);
        mnGudang.add(miHargaKhusus);
        mnGudang.add(miBarangRusak);

        mnLaporan = new JMenu("Laporan");
        JMenuItem miLaporan = new JMenuItem("Laporan Penjualan & Laba");
        miLaporan.addActionListener(e -> tampilkanLaporan());
        JMenuItem miStok = new JMenuItem("Daftar Stok Menipis");
        miStok.addActionListener(e -> tampilkanStokMenipis());
        miUtang = new JMenuItem("Utang Pemasok (MySQL)");
        miUtang.addActionListener(e -> tampilkanUtangPemasok());
        miJejak = new JMenuItem("Jejak Perubahan / Audit (MySQL)");
        miJejak.addActionListener(e -> tampilkanJejakPerubahan());
        mnLaporan.add(miLaporan);
        mnLaporan.add(miStok);
        mnLaporan.add(miUtang);
        mnLaporan.add(miJejak);

        JMenu bantuan = new JMenu("Bantuan");
        JMenuItem miTentang = new JMenuItem("Tentang Aplikasi");
        miTentang.addActionListener(e -> info(
                "Toko Sinar Mart - Aplikasi Kasir\n"
                        + "SAS PBTG XI RPL\n\n"
                        + "Login memakai username + password dari tabel pengguna.\n"
                        + "Akun demo:\n"
                        + "- rina / kasir123 (Kasir)\n"
                        + "- gudang / gudang123 (Admin Gudang)\n"
                        + "- pemilik / pemilik123 (Pemilik)\n\n"
                        + "Aturan 10 - hak akses:\n"
                        + "- Kasir: transaksi, retur, tutup shift\n"
                        + "- Admin Gudang: kelola barang, barang masuk\n"
                        + "- Pemilik: semua menu termasuk laporan"));
        bantuan.add(miTentang);

        bar.add(berkas);
        bar.add(mnTransaksi);
        bar.add(mnGudang);
        bar.add(mnLaporan);
        bar.add(bantuan);
        return bar;
    }

    private void perbaruiMenu() {
        boolean aktif = app.shift != null;
        boolean pemilik = app.peran == Peran.PEMILIK;
        boolean kasir = app.peran == Peran.KASIR;
        if (miBeranda != null) {
            miBeranda.setEnabled(aktif && !kasir);
        }
        if (mnTransaksi != null) {
            mnTransaksi.setEnabled(aktif && app.peran.bolehTransaksi());
            if (miKasir != null) {
                miKasir.setEnabled(aktif && app.peran.bolehTransaksi());
            }
            if (miRetur != null) {
                miRetur.setEnabled(aktif && app.peran.bolehTransaksi());
            }
            if (miPersetujuanRetur != null) {
                miPersetujuanRetur.setEnabled(aktif && pemilik);
            }
        }
        if (mnGudang != null) {
            mnGudang.setEnabled(aktif && app.peran.bolehGudang());
            if (miVerifikasiPenerimaan != null) {
                miVerifikasiPenerimaan.setEnabled(aktif && pemilik);
            }
            if (miHargaKhusus != null) {
                miHargaKhusus.setEnabled(aktif && pemilik);
            }
            if (miBarangRusak != null) {
                miBarangRusak.setEnabled(aktif && pemilik);
            }
        }
        if (mnLaporan != null) {
            mnLaporan.setEnabled(aktif && app.peran.bolehLaporan());
            if (miUtang != null) {
                miUtang.setEnabled(aktif && pemilik);
            }
            if (miJejak != null) {
                miJejak.setEnabled(aktif && pemilik);
            }
        }
    }

    // ================================================================ BERANDA

    /** Menampilkan layar kasir. Hanya peran yang berhak yang boleh masuk. */
    private void tampilkanKasir() {
        if (!app.peran.bolehTransaksi()) {
            error("Peran " + app.peran.getLabel()
                    + " tidak berhak membuka layar kasir.");
            return;
        }
        isiCards.show(isiUtama, "TRANSAKSI");
        muatProduk();
        segarkanKeranjang();
        if (txtCari != null) {
            txtCari.requestFocusInWindow();
        }
    }

    /** Menampilkan beranda sesuai peran akun yang sedang login. */
    private void tampilkanBeranda() {
        if (panelBeranda == null || app.pengguna == null) {
            return;
        }
        panelBeranda.removeAll();
        panelBeranda.add(buatPanelBeranda(), BorderLayout.CENTER);
        panelBeranda.revalidate();
        panelBeranda.repaint();
        isiCards.show(isiUtama, "BERANDA");
    }

    private JPanel buatPanelBeranda() {
        JPanel luar = new JPanel(new BorderLayout(0, 14));
        luar.setBackground(LATAR);
        luar.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel kepala = new JPanel();
        kepala.setOpaque(false);
        kepala.setLayout(new BoxLayout(kepala, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("Beranda " + app.peran.getLabel());
        judul.setFont(new Font("Segoe UI", Font.BOLD, 22));
        judul.setForeground(HIJAU);

        JLabel sub = new JLabel("<html><div style='width:760px'>Masuk sebagai <b>"
                + app.pengguna.getNama() + "</b> (" + app.pengguna.getUsername()
                + "). Menu di bawah mengikuti hak akses peran, bukan pilihan manual.</div></html>");
        sub.setForeground(new Color(0x555555));

        kepala.add(judul);
        kepala.add(Box.createVerticalStrut(4));
        kepala.add(sub);
        luar.add(kepala, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(0, 3, 14, 14));
        grid.setOpaque(false);

        if (app.peran == Peran.ADMIN_GUDANG) {
            grid.add(kartuMenu("Kelola Barang & Stok",
                    "Tambah barang, ubah harga, atur stok jual dan stok rusak.",
                    "Buka", e -> tampilkanGudang()));
            grid.add(kartuMenu("Barang Masuk dari Pemasok",
                    "Catat penerimaan barang baik/rusak dari pemasok.",
                    "Buka", e -> tampilkanBarangMasuk()));
            grid.add(kartuMenu("Daftar Stok Menipis",
                    "Lihat barang yang stoknya sudah di bawah batas minimum.",
                    "Buka", e -> tampilkanStokMenipis()));
            grid.add(kartuMenu("Tutup Shift",
                    "Hitung uang fisik laci dan tutup shift akun ini.",
                    "Buka", e -> tampilkanTutupShift()));
        } else if (app.peran == Peran.PEMILIK) {
            grid.add(kartuMenu("Laporan Penjualan & Laba",
                    "Rekap omzet, laba kotor, dan barang terlaris.",
                    "Buka", e -> tampilkanLaporan()));
            grid.add(kartuMenu("Persetujuan Retur",
                    "Setujui atau tolak retur yang diajukan kasir.",
                    "Buka", e -> tampilkanPersetujuanRetur()));
            grid.add(kartuMenu("Verifikasi Penerimaan",
                    "Periksa barang masuk dari pemasok sebelum stok bertambah.",
                    "Buka", e -> tampilkanVerifikasiPenerimaan()));
            grid.add(kartuMenu("Harga Khusus",
                    "Pasang harga promo/clearance untuk barang tertentu.",
                    "Buka", e -> tampilkanHargaKhusus()));
            grid.add(kartuMenu("Keputusan Barang Rusak",
                    "Tentukan barang rusak dikembalikan atau dibuang.",
                    "Buka", e -> tampilkanBarangRusak()));
            grid.add(kartuMenu("Kelola Barang & Stok",
                    "Kelola master barang, harga, dan stok toko.",
                    "Buka", e -> tampilkanGudang()));
            grid.add(kartuMenu("Barang Masuk dari Pemasok",
                    "Catat penerimaan barang dari pemasok.",
                    "Buka", e -> tampilkanBarangMasuk()));
            grid.add(kartuMenu("Riwayat & Kirim Ulang",
                    "Lihat transaksi lokal dan kirim ulang antrean offline.",
                    "Buka", e -> tampilkanRiwayat()));
            grid.add(kartuMenu("Layar Kasir",
                    "Pemilik juga boleh melayani transaksi penjualan.",
                    "Buka", e -> tampilkanKasir()));
            grid.add(kartuMenu("Tutup Shift",
                    "Hitung uang fisik laci dan tutup shift akun ini.",
                    "Buka", e -> tampilkanTutupShift()));
        } else {
            grid.add(kartuMenu("Layar Kasir",
                    "Mulai melayani transaksi penjualan.",
                    "Buka", e -> tampilkanKasir()));
        }

        JScrollPane gulir = new JScrollPane(grid);
        gulir.setBorder(null);
        gulir.getViewport().setBackground(LATAR);
        gulir.getVerticalScrollBar().setUnitIncrement(16);
        luar.add(gulir, BorderLayout.CENTER);
        return luar;
    }

    private JPanel kartuMenu(String judul, String keterangan, String tombol,
                             java.awt.event.ActionListener aksi) {
        JPanel kartu = new JPanel(new BorderLayout(0, 8));
        kartu.setBackground(Color.WHITE);
        kartu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xC8E6C9), 1),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel t = new JLabel(judul);
        t.setFont(new Font("Segoe UI", Font.BOLD, 14));
        t.setForeground(new Color(0x1B5E20));

        JLabel d = new JLabel("<html><div style='width:200px;height:46px'>"
                + keterangan + "</div></html>");
        d.setForeground(new Color(0x666666));

        JButton b = tombolSekunder(tombol);
        b.addActionListener(aksi);

        kartu.add(t, BorderLayout.NORTH);
        kartu.add(d, BorderLayout.CENTER);
        kartu.add(b, BorderLayout.SOUTH);
        return kartu;
    }

    // ================================================================ KASIR

    private JPanel buatPanelKasir() {
        JPanel p = new JPanel(new BorderLayout());
        p.add(buatHeader(), BorderLayout.NORTH);

        isiUtama.add(buatIsiKasir(), "TRANSAKSI");
        panelBeranda = new JPanel(new BorderLayout());
        panelBeranda.setBackground(LATAR);
        isiUtama.add(panelBeranda, "BERANDA");

        p.add(isiUtama, BorderLayout.CENTER);
        p.add(buatStatusBar(), BorderLayout.SOUTH);
        return p;
    }

    private JPanel buatHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setBackground(HIJAU);
        h.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JPanel kiri = new JPanel();
        kiri.setOpaque(false);
        kiri.setLayout(new BoxLayout(kiri, BoxLayout.Y_AXIS));

        JLabel judul = new JLabel("SINAR MART  |  KASIR");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 20));
        judul.setForeground(Color.WHITE);
        lblJudul = judul;

        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        info.setOpaque(false);
        lblKasir = new JLabel("Kasir: -");
        lblKasir.setForeground(new Color(0xC8E6C9));
        lblShift = new JLabel("   Shift: -");
        lblShift.setForeground(new Color(0xC8E6C9));
        lblPeran = new JLabel("   Peran: -");
        lblPeran.setForeground(new Color(0xC8E6C9));
        info.add(lblKasir);
        info.add(lblShift);
        info.add(lblPeran);

        kiri.add(judul);
        kiri.add(info);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);

        chkResponsHilang = new JCheckBox("Simulasi respons hilang");
        chkResponsHilang.setOpaque(false);
        chkResponsHilang.setForeground(Color.WHITE);
        chkResponsHilang.setToolTipText(
                "Jika dicentang, transaksi berikutnya tersimpan di server tetapi responsnya hilang. "
                        + "Gunakan Riwayat > Kirim Ulang untuk membuktikan tidak terjadi duplikat.");
        chkResponsHilang.addActionListener(
                e -> app.server.setHilangkanResponsBerikutnya(chkResponsHilang.isSelected()));

        lblJaringan = new JLabel();
        lblJaringan.setForeground(Color.WHITE);
        lblJaringan.setFont(new Font("Segoe UI", Font.BOLD, 12));

        btnJaringan = (TombolFlat) tombolUtama("Jaringan: ONLINE");
        btnJaringan.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnJaringan.addActionListener(e -> toggleJaringan());

        kanan.add(chkResponsHilang);
        kanan.add(lblJaringan);
        kanan.add(btnJaringan);

        h.add(kiri, BorderLayout.WEST);
        h.add(kanan, BorderLayout.EAST);
        return h;
    }

    private JPanel buatIsiKasir() {
        JPanel isi = new JPanel(new BorderLayout(12, 12));
        isi.setBackground(LATAR);
        isi.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                buatPanelProduk(), buatPanelKeranjang());
        split.setResizeWeight(0.46);
        split.setBorder(null);
        isi.add(split, BorderLayout.CENTER);
        return isi;
    }

    private JPanel buatPanelProduk() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Daftar Barang"),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));

        JPanel atas = new JPanel(new BorderLayout(8, 0));
        atas.setOpaque(false);
        txtCari = new JTextField();
        txtCari.putClientProperty("JTextField.placeholderText", "Cari kode atau nama barang...");
        txtCari.addActionListener(e -> {
            if (modelProduk.getRowCount() > 0) {
                tabelProduk.setRowSelectionInterval(0, 0);
                tambahBarangTerpilih();
            }
        });
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                muatProduk();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                muatProduk();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                muatProduk();
            }
        });

        JButton btnTambah = tombolUtama("Tambah ke Keranjang");
        btnTambah.addActionListener(e -> tambahBarangTerpilih());

        atas.add(new JLabel("Cari:"), BorderLayout.WEST);
        atas.add(txtCari, BorderLayout.CENTER);
        atas.add(btnTambah, BorderLayout.EAST);

        modelProduk = new DefaultTableModel(
                new Object[]{"Kode", "Nama Barang", "Kategori", "Harga", "Stok"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelProduk = new JTable(modelProduk);
        tabelProduk.setRowHeight(26);
        tabelProduk.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabelProduk.getTableHeader().setReorderingAllowed(false);
        aturLebar(tabelProduk, 70, 190, 120, 90, 55);
        tabelProduk.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    tambahBarangTerpilih();
                }
            }
        });

        p.add(atas, BorderLayout.NORTH);
        p.add(new JScrollPane(tabelProduk), BorderLayout.CENTER);
        return p;
    }

    private JPanel buatPanelKeranjang() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Keranjang & Pembayaran"),
                BorderFactory.createEmptyBorder(4, 4, 4, 4)));

        modelKeranjang = new DefaultTableModel(
                new Object[]{"Nama", "Harga", "Qty", "Subtotal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelKeranjang = new JTable(modelKeranjang);
        tabelKeranjang.setRowHeight(26);
        tabelKeranjang.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabelKeranjang.getTableHeader().setReorderingAllowed(false);
        aturLebar(tabelKeranjang, 210, 90, 50, 100);

        JPanel bawah = new JPanel(new BorderLayout(0, 8));
        bawah.setOpaque(false);

        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        aksi.setOpaque(false);
        JButton btnKurang = tombolSekunder("-");
        JButton btnTambahQty = tombolSekunder("+");
        JButton btnHapus = tombolSekunder("Batalkan item");
        btnKurang.setPreferredSize(new Dimension(38, 30));
        btnTambahQty.setPreferredSize(new Dimension(38, 30));
        btnKurang.addActionListener(e -> ubahQty(-1));
        btnTambahQty.addActionListener(e -> ubahQty(1));
        btnHapus.addActionListener(e -> batalkanItem());
        aksi.add(new JLabel("Qty:"));
        aksi.add(btnKurang);
        aksi.add(btnTambahQty);
        aksi.add(btnHapus);

        bawah.add(aksi, BorderLayout.NORTH);
        bawah.add(buatRingkasan(), BorderLayout.CENTER);

        btnBayar = tombolUtama("BAYAR / PROSES TRANSAKSI");
        btnBayar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnBayar.setPreferredSize(new Dimension(100, 46));
        btnBayar.addActionListener(e -> prosesBayar());
        bawah.add(btnBayar, BorderLayout.SOUTH);

        p.add(new JScrollPane(tabelKeranjang), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buatRingkasan() {
        JPanel r = new JPanel(new GridLayout(0, 1, 0, 2));
        r.setBackground(new Color(0xF7FBF7));
        r.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xDDDDDD)),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));

        lblSubtotal = new JLabel("Rp 0");
        lblDiskon = new JLabel("Rp 0");
        lblTotal = new JLabel("Rp 0");
        lblItem = new JLabel("0 item");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTotal.setForeground(HIJAU);

        r.add(barisRingkasan("Subtotal", lblSubtotal, false));
        r.add(barisRingkasan("Diskon 5% (jika > Rp100.000)", lblDiskon, false));
        r.add(barisRingkasan("TOTAL", lblTotal, true));
        r.add(barisRingkasan("Jumlah item", lblItem, false));
        return r;
    }

    private JPanel barisRingkasan(String label, JLabel nilai, boolean tebal) {
        JPanel b = new JPanel(new BorderLayout());
        b.setOpaque(false);
        JLabel l = new JLabel(label);
        if (tebal) {
            l.setFont(l.getFont().deriveFont(Font.BOLD, 15f));
        }
        nilai.setHorizontalAlignment(JLabel.RIGHT);
        nilai.setPreferredSize(new Dimension(160, 26));
        b.add(l, BorderLayout.WEST);
        b.add(nilai, BorderLayout.EAST);
        return b;
    }

    private JPanel buatStatusBar() {
        JPanel s = new JPanel(new BorderLayout());
        s.setBackground(new Color(0xE0E8E0));
        s.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));

        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        lblDatabase = new JLabel("DB sinar_mart: -");
        lblDatabase.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        kanan.setOpaque(false);
        btnStok = (TombolFlat) tombolGaris("Stok Menipis (0)", MERAH);
        btnStok.addActionListener(e -> tampilkanStokMenipis());
        btnRiwayat = tombolSekunder("Riwayat & Kirim Ulang");
        btnRiwayat.addActionListener(e -> tampilkanRiwayat());
        btnTutupShift = tombolGaris("Tutup Shift", MERAH);
        btnTutupShift.addActionListener(e -> tampilkanTutupShift());
        kanan.add(lblDatabase);
        kanan.add(btnStok);
        kanan.add(btnRiwayat);
        kanan.add(btnTutupShift);

        s.add(lblStatus, BorderLayout.WEST);
        s.add(kanan, BorderLayout.EAST);
        return s;
    }

    // ================================================================ AKSI KASIR

    private Transaksi buatTransaksiBaru() {
        String nomor = app.penyimpanan.nomorBerikutnya(LocalDate.now());
        return new Transaksi(nomor, UUID.randomUUID().toString(), LocalDateTime.now(),
                app.namaKasir, app.shift.getId());
    }

    private void tambahBarangTerpilih() {
        if (!app.peran.bolehTransaksi()) {
            error("Peran " + app.peran.getLabel()
                    + " tidak berhak menambah barang ke keranjang.");
            return;
        }
        int row = tabelProduk.getSelectedRow();
        if (row < 0) {
            info("Pilih barang pada daftar terlebih dahulu (atau tekan Enter setelah mencari).");
            return;
        }
        String kode = String.valueOf(modelProduk.getValueAt(row, 0));
        Barang barang = app.cariBarang(kode);
        if (barang == null) {
            error("Barang tidak ditemukan.");
            return;
        }
        try {
            if (transaksiAktif == null) {
                if (!barang.cekStok(1)) {
                    throw new IllegalStateException(
                            "Stok " + barang.getNama() + " tidak cukup. Tersedia " + barang.getStok());
                }
                transaksiAktif = buatTransaksiBaru();
            }
            transaksiAktif.tambahBarang(barang, 1);
            segarkanKeranjang();
        } catch (RuntimeException ex) {
            error(ex.getMessage());
        }
    }

    private DetailTransaksi detailTerpilih() {
        if (transaksiAktif == null) {
            return null;
        }
        int row = tabelKeranjang.getSelectedRow();
        if (row < 0) {
            return null;
        }
        List<DetailTransaksi> detail = transaksiAktif.getDetail();
        if (row >= detail.size()) {
            return null;
        }
        return detail.get(row);
    }

    private void ubahQty(int delta) {
        DetailTransaksi d = detailTerpilih();
        if (d == null) {
            info("Pilih item di keranjang terlebih dahulu.");
            return;
        }
        int baris = tabelKeranjang.getSelectedRow();
        try {
            int baru = d.getJumlah() + delta;
            if (baru < 1) {
                info("Qty minimal 1. Gunakan tombol Batalkan item untuk menghapus.");
                return;
            }
            transaksiAktif.ubahJumlah(d.getBarang().getKode(), baru);
            segarkanKeranjang();
            if (baris < modelKeranjang.getRowCount()) {
                tabelKeranjang.setRowSelectionInterval(baris, baris);
            }
        } catch (RuntimeException ex) {
            error(ex.getMessage());
        }
    }

    private void batalkanItem() {
        DetailTransaksi d = detailTerpilih();
        if (d == null) {
            info("Pilih item di keranjang terlebih dahulu.");
            return;
        }
        int jawab = JOptionPane.showConfirmDialog(this,
                "Batalkan " + d.getBarang().getNama() + " dari keranjang?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (jawab != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            transaksiAktif.batalkanBarang(d.getBarang().getKode());
            segarkanKeranjang();
        } catch (RuntimeException ex) {
            error(ex.getMessage());
        }
    }

    private void prosesBayar() {
        if (!app.peran.bolehTransaksi()) {
            error("Peran " + app.peran.getLabel()
                    + " tidak berhak memproses pembayaran.");
            return;
        }
        if (transaksiAktif == null || transaksiAktif.isEmpty()) {
            info("Keranjang masih kosong.");
            return;
        }
        DialogPembayaran dlg = new DialogPembayaran(this, transaksiAktif);
        dlg.setVisible(true);
        if (dlg.sukses) {
            Transaksi selesai = transaksiAktif;
            transaksiAktif = null;
            segarkanKeranjang();
            muatProduk();
            perbaruiHeader();
            perbaruiJaringan();
            tampilkanStruk(selesai);
        }
    }

    private void segarkanKeranjang() {
        modelKeranjang.setRowCount(0);
        if (transaksiAktif != null) {
            for (DetailTransaksi d : transaksiAktif.getDetail()) {
                modelKeranjang.addRow(new Object[]{
                        d.getBarang().getNama(),
                        "Rp " + rp(d.getHargaSatuan()),
                        d.getJumlah(),
                        "Rp " + rp(d.subtotal())});
            }
            lblSubtotal.setText("Rp " + rp(transaksiAktif.subtotal()));
            long diskonAktif = transaksiAktif.diskon();
            lblDiskon.setText(diskonAktif > 0
                    ? "- Rp " + rp(diskonAktif)
                    : "Rp 0");
            lblTotal.setText("Rp " + rp(transaksiAktif.total()));
            lblItem.setText(transaksiAktif.getDetail().size() + " jenis barang");
        } else {
            lblSubtotal.setText("Rp 0");
            lblDiskon.setText("Rp 0");
            lblTotal.setText("Rp 0");
            lblItem.setText("0 item");
        }
        btnBayar.setEnabled(transaksiAktif != null && !transaksiAktif.isEmpty());
    }

    private void muatProduk() {
        if (modelProduk == null) {
            return;
        }
        modelProduk.setRowCount(0);
        String q = txtCari == null ? "" : txtCari.getText().trim().toLowerCase();
        for (Barang b : app.daftarBarang) {
            if (!b.isAktif()) {
                continue;
            }
            if (!q.isEmpty()
                    && !b.getNama().toLowerCase().contains(q)
                    && !b.getKode().toLowerCase().contains(q)) {
                continue;
            }
            modelProduk.addRow(new Object[]{
                    b.getKode(), b.getNama(), b.getKategori(),
                    "Rp " + rp(b.getHargaJualEfektif()), b.getStok()});
        }
        perbaruiStok();
    }

    private void perbaruiHeader() {
        if (app.shift == null) {
            lblKasir.setText("Pengguna: -");
            lblShift.setText("   Shift: -");
            lblPeran.setText("   Peran: -");
        } else {
            String akun = app.pengguna == null ? "" : " (" + app.pengguna.getUsername() + ")";
            lblKasir.setText("Pengguna: " + app.shift.getKasir() + akun);
            lblShift.setText("   Shift: " + app.shift.getId());
            lblPeran.setText("   Peran: " + app.peran.getLabel());
        }
        if (lblJudul != null) {
            lblJudul.setText(app.pengguna == null
                    ? "SINAR MART  |  KASIR"
                    : "SINAR MART  |  " + app.peran.getLabel().toUpperCase());
        }
        if (btnRiwayat != null) {
            btnRiwayat.setVisible(app.peran != Peran.ADMIN_GUDANG);
        }
        btnTutupShift.setEnabled(app.shift != null);
        perbaruiStok();
        perbaruiJaringan();
    }

    private void perbaruiStok() {
        if (btnStok == null) {
            return;
        }
        int n = Laporan.stokMenipis(app.daftarBarang).size();
        btnStok.setText("Stok Menipis (" + n + ")");
        btnStok.setForeground(Color.WHITE);
        btnStok.setLatar(n > 0 ? MERAH : HIJAU_TERANG);
        btnStok.setToolTipText(n > 0
                ? n + " barang berada pada atau di bawah stok minimum"
                : "Semua stok di atas batas minimum");
    }

    private void perbaruiJaringan() {
        boolean online = app.server.isOnline();
        btnJaringan.setText("Jaringan: " + (online ? "ONLINE" : "OFFLINE"));
        btnJaringan.setLatar(online ? HIJAU_TERANG : MERAH);
        lblJaringan.setText(online ? "● " : "● ");
        lblJaringan.setForeground(online ? new Color(0x69F0AE) : new Color(0xFF8A80));
        boolean db = app.database.isTersedia();
        lblDatabase.setText(app.database.statusRingkas());
        lblDatabase.setForeground(db ? HIJAU : MERAH);
        lblDatabase.setToolTipText(db
                ? "Terhubung ke MySQL XAMPP: database sinar_mart"
                : "Database offline: " + app.database.getPesan()
                        + ". Aplikasi tetap berjalan dengan data lokal.");
        lblStatus.setText(String.format(
                "Antrean lokal: %d transaksi   |   Data unik di server: %d transaksi",
                app.antrean.jumlah(), app.server.jumlahTransaksi()));
    }

    private void toggleJaringan() {
        boolean baru = !app.server.isOnline();
        app.server.setOnline(baru);
        if (baru) {
            try {
                int n = app.kirimAntrean();
                perbaruiJaringan();
                if (n > 0) {
                    info(n + " transaksi dari antrean diproses. Data unik di server: "
                            + app.server.jumlahTransaksi() + " transaksi.");
                }
            } catch (RuntimeException ex) {
                error("Pengiriman gagal: " + ex.getMessage());
            }
        }
        perbaruiJaringan();
    }

    // ================================================================ STOK MENIPIS

    private void tampilkanStokMenipis() {
        List<Barang> menipis = Laporan.stokMenipis(app.daftarBarang);

        JDialog d = new JDialog(this, "Peringatan Stok Menipis (aturan 8)", true);
        d.setSize(620, 400);
        d.setLocationRelativeTo(this);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Kode", "Nama Barang", "Kategori", "Stok", "Minimum"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Barang b : menipis) {
            model.addRow(new Object[]{
                    b.getKode(), b.getNama(), b.getKategori(),
                    b.getStok(), b.getStokMinimum()});
        }

        JTable tabel = new JTable(model);
        tabel.setRowHeight(26);
        aturLebar(tabel, 90, 250, 120, 60, 70);

        JLabel info = new JLabel(menipis.isEmpty()
                ? "Semua stok aman (di atas batas minimum)."
                : menipis.size() + " barang sudah mencapai batas minimum dan perlu diisi ulang.");
        info.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));

        JButton btnTutup = tombolSekunder("Tutup");
        btnTutup.addActionListener(e -> d.dispose());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        tombol.add(btnTutup);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(info, BorderLayout.WEST);
        bawah.add(tombol, BorderLayout.EAST);

        d.getContentPane().add(new JScrollPane(tabel), BorderLayout.CENTER);
        d.getContentPane().add(bawah, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ================================================================ RETUR

    private void tampilkanRetur() {
        if (!app.peran.bolehTransaksi()) {
            error("Peran " + app.peran.getLabel() + " tidak berhak melakukan retur.");
            return;
        }
        List<Transaksi> lunas = new ArrayList<>();
        for (int i = app.daftarTransaksi.size() - 1; i >= 0; i--) {
            Transaksi t = app.daftarTransaksi.get(i);
            if (t.isLunas()) {
                lunas.add(t);
            }
        }
        if (lunas.isEmpty()) {
            info("Belum ada transaksi lunas. Lakukan penjualan terlebih dahulu.");
            return;
        }

        JDialog d = new JDialog(this, "Retur Barang (aturan 7: maksimal 2 hari)", true);
        d.setSize(540, 470);
        d.setLocationRelativeTo(this);

        JComboBox<String> cmbTrx = new JComboBox<>();
        for (Transaksi t : lunas) {
            cmbTrx.addItem(t.getNomor() + " - Rp " + rp(t.total()) + " - "
                    + t.getWaktu().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
        JComboBox<String> cmbBarang = new JComboBox<>();
        JTextField txtJumlah = new JTextField("1");
        JTextArea txtAlasan = new JTextArea(2, 20);
        txtAlasan.setLineWrap(true);
        JCheckBox chkLayak = new JCheckBox("Barang masih layak jual (stok dikembalikan)");
        chkLayak.setSelected(true);
        JLabel lblNominal = new JLabel("Nominal kembali: Rp 0");
        lblNominal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblNominal.setForeground(HIJAU);

        Runnable isiBarang = () -> {
            cmbBarang.removeAllItems();
            int idx = cmbTrx.getSelectedIndex();
            if (idx < 0) {
                return;
            }
            Transaksi t = lunas.get(idx);
            for (DetailTransaksi dt : t.getDetail()) {
                cmbBarang.addItem(dt.getBarang().getKode() + " - " + dt.getBarang().getNama()
                        + " (dibeli " + dt.getJumlah() + ")");
            }
            perbaruiNominalRetur(cmbBarang, t, txtJumlah, lblNominal);
        };

        cmbTrx.addActionListener(e -> isiBarang.run());
        cmbBarang.addActionListener(e -> {
            int idx = cmbTrx.getSelectedIndex();
            if (idx >= 0) {
                perbaruiNominalRetur(cmbBarang, lunas.get(idx), txtJumlah, lblNominal);
            }
        });
        txtJumlah.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                segarkanNominal();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                segarkanNominal();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                segarkanNominal();
            }

            private void segarkanNominal() {
                int idx = cmbTrx.getSelectedIndex();
                if (idx >= 0) {
                    perbaruiNominalRetur(cmbBarang, lunas.get(idx), txtJumlah, lblNominal);
                }
            }
        });

        isiBarang.run();

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        barisForm(form, "Transaksi", cmbTrx, 30);
        barisForm(form, "Barang yang diretur", cmbBarang, 30);
        barisForm(form, "Jumlah retur", txtJumlah, 30);
        barisForm(form, "Alasan retur", new JScrollPane(txtAlasan), 70);
        chkLayak.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(chkLayak);
        form.add(Box.createVerticalStrut(10));
        lblNominal.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblNominal);

        JButton btnProses = tombolUtama("Proses Retur");
        JButton btnBatal = tombolSekunder("Batal");
        btnBatal.addActionListener(e -> d.dispose());
        btnProses.addActionListener(e -> {
            try {
                int idx = cmbTrx.getSelectedIndex();
                Transaksi t = lunas.get(idx);
                String kode = kodeDari(cmbBarang.getSelectedItem());
                int jumlah = Integer.parseInt(txtJumlah.getText().trim());
                Retur r = app.prosesRetur(t.getNomor(), kode, jumlah,
                        txtAlasan.getText(), chkLayak.isSelected());
                info("Retur berhasil diajukan.\nNomor retur: " + r.getNoRetur()
                        + "\nBarang: " + r.getNamaBarang() + " x" + r.getJumlah()
                        + "\nNominal kembali: Rp " + rp(r.getNominalKembali())
                        + "\nStatus: MENUNGGU persetujuan Pemilik."
                        + (r.isLayakJual()
                                ? "\nJika disetujui, barang masuk kembali ke stok jual."
                                : "\nJika disetujui, barang masuk ke stok rusak."));
                d.dispose();
                muatProduk();
                perbaruiHeader();
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        });

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        tombol.add(btnBatal);
        tombol.add(btnProses);

        d.getContentPane().add(new JScrollPane(form), BorderLayout.CENTER);
        d.getContentPane().add(tombol, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private static void perbaruiNominalRetur(JComboBox<String> cmbBarang, Transaksi t,
                                             JTextField txtJumlah, JLabel lblNominal) {
        try {
            String kode = kodeDari(cmbBarang.getSelectedItem());
            DetailTransaksi dt = t.cariDetail(kode);
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            long nominal = dt == null ? 0 : dt.getHargaSatuan() * jumlah;
            lblNominal.setText("Nominal kembali: Rp " + rp(nominal));
        } catch (RuntimeException ex) {
            lblNominal.setText("Nominal kembali: -");
        }
    }

    private static String kodeDari(Object item) {
        String teks = String.valueOf(item);
        int pisah = teks.indexOf(" - ");
        return pisah > 0 ? teks.substring(0, pisah) : teks;
    }

    // ===================================================== PERSETUJUAN RETUR

    private void tampilkanPersetujuanRetur() {
        if (app.peran != Peran.PEMILIK) {
            error("Persetujuan retur hanya untuk Pemilik.");
            return;
        }
        JDialog d = new JDialog(this, "Persetujuan Retur (Pemilik)", true);
        d.setSize(900, 480);
        d.setLocationRelativeTo(this);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"No Retur", "Tanggal", "No Transaksi", "Barang",
                        "Jumlah", "Layak Jual", "Alasan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(model);
        tabel.setRowHeight(26);
        aturLebar(tabel, 135, 110, 135, 170, 55, 80, 210);

        List<Retur> daftar = new ArrayList<>();
        Runnable isi = () -> {
            model.setRowCount(0);
            daftar.clear();
            daftar.addAll(app.daftarReturMenunggu());
            for (Retur r : daftar) {
                model.addRow(new Object[]{
                        r.getNoRetur(),
                        r.getWaktu().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                        r.getNoTransaksi(), r.getNamaBarang(), r.getJumlah(),
                        r.isLayakJual() ? "Ya" : "Tidak", r.getAlasan()});
            }
        };
        isi.run();

        JButton btnSetuju = tombolUtama("Setujui");
        JButton btnTolak = tombolGaris("Tolak", MERAH);
        JButton btnTutup = tombolSekunder("Tutup");
        btnSetuju.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row < 0) {
                info("Pilih retur yang akan disetujui.");
                return;
            }
            try {
                Retur r = daftar.get(row);
                app.setujuiRetur(r, true);
                info("Retur " + r.getNoRetur() + " disetujui.\n"
                        + (r.isLayakJual()
                        ? "Stok jual bertambah " + r.getJumlah() + "."
                        : "Stok rusak bertambah " + r.getJumlah() + "."));
                isi.run();
                muatProduk();
                perbaruiHeader();
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        });
        btnTolak.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row < 0) {
                info("Pilih retur yang akan ditolak.");
                return;
            }
            try {
                Retur r = daftar.get(row);
                app.setujuiRetur(r, false);
                info("Retur " + r.getNoRetur() + " ditolak. Stok tidak berubah.");
                isi.run();
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        });
        btnTutup.addActionListener(e -> d.dispose());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        tombol.add(btnSetuju);
        tombol.add(btnTolak);
        tombol.add(btnTutup);

        d.getContentPane().add(new JScrollPane(tabel), BorderLayout.CENTER);
        d.getContentPane().add(tombol, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ================================================= VERIFIKASI PENERIMAAN

    private void tampilkanVerifikasiPenerimaan() {
        if (app.peran != Peran.PEMILIK) {
            error("Verifikasi penerimaan hanya untuk Pemilik.");
            return;
        }
        if (!app.database.isTersedia()) {
            error("Database MySQL tidak terhubung. Verifikasi penerimaan memerlukan database.");
            return;
        }
        JDialog d = new JDialog(this, "Verifikasi Penerimaan Barang (Pemilik)", true);
        d.setSize(860, 440);
        d.setLocationRelativeTo(this);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "No Faktur", "Tanggal", "Pemasok",
                        "Baik", "Rusak", "Total", "Status Bayar"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(model);
        tabel.setRowHeight(26);
        aturLebar(tabel, 45, 150, 100, 190, 55, 55, 110, 90);

        List<DatabaseSinarMart.PenerimaanRingkas> daftar = new ArrayList<>();
        Runnable isi = () -> {
            model.setRowCount(0);
            daftar.clear();
            daftar.addAll(app.daftarPenerimaanMenunggu());
            for (DatabaseSinarMart.PenerimaanRingkas p : daftar) {
                model.addRow(new Object[]{
                        p.id, p.noFaktur,
                        p.tanggal == null ? "-" : p.tanggal.format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                        p.pemasok, p.jumlahBaik, p.jumlahRusak,
                        "Rp " + rp(p.total), p.statusBayar});
            }
        };
        isi.run();

        JButton btnSetuju = tombolUtama("Setujui & Tambah Stok");
        JButton btnTolak = tombolGaris("Tolak", MERAH);
        JButton btnTutup = tombolSekunder("Tutup");
        btnSetuju.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row < 0) {
                info("Pilih penerimaan yang akan disetujui.");
                return;
            }
            try {
                DatabaseSinarMart.PenerimaanRingkas p = daftar.get(row);
                app.verifikasiPenerimaan(p.id, true);
                info("Penerimaan " + p.noFaktur + " disetujui.\n"
                        + "Stok baik +" + p.jumlahBaik
                        + (p.jumlahRusak > 0 ? ", stok rusak +" + p.jumlahRusak : "") + ".");
                isi.run();
                muatProduk();
                perbaruiHeader();
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        });
        btnTolak.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row < 0) {
                info("Pilih penerimaan yang akan ditolak.");
                return;
            }
            try {
                DatabaseSinarMart.PenerimaanRingkas p = daftar.get(row);
                app.verifikasiPenerimaan(p.id, false);
                info("Penerimaan " + p.noFaktur + " ditolak. Stok tidak berubah.");
                isi.run();
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        });
        btnTutup.addActionListener(e -> d.dispose());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        tombol.add(btnSetuju);
        tombol.add(btnTolak);
        tombol.add(btnTutup);

        d.getContentPane().add(new JScrollPane(tabel), BorderLayout.CENTER);
        d.getContentPane().add(tombol, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ======================================================= HARGA KHUSUS

    private void tampilkanHargaKhusus() {
        if (app.peran != Peran.PEMILIK) {
            error("Harga khusus hanya untuk Pemilik.");
            return;
        }
        if (!app.database.isTersedia()) {
            error("Harga khusus memerlukan database MySQL.");
            return;
        }
        JDialog d = new JDialog(this, "Harga Khusus / Clearance (Pemilik)", true);
        d.setSize(820, 520);
        d.setLocationRelativeTo(this);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Kode", "Nama", "Harga Beli", "Harga Normal",
                        "Harga Khusus"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(model);
        tabel.setRowHeight(26);
        aturLebar(tabel, 70, 260, 115, 115, 115);

        List<Barang> daftar = new ArrayList<>();
        Runnable isi = () -> {
            model.setRowCount(0);
            daftar.clear();
            for (Barang b : app.daftarBarang) {
                daftar.add(b);
                model.addRow(new Object[]{
                        b.getKode(), b.getNama(),
                        "Rp " + rp(b.getHargaBeli()),
                        "Rp " + rp(b.getHargaJual()),
                        b.getHargaKhusus() == null ? "-" : "Rp " + rp(b.getHargaKhusus())});
            }
        };
        isi.run();

        JTextField txtHarga = new JTextField(12);
        JTextField txtAlasan = new JTextField(24);
        JButton btnTetap = tombolUtama("Tetapkan");
        btnTetap.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row < 0) {
                info("Pilih barang terlebih dahulu.");
                return;
            }
            try {
                Barang b = daftar.get(row);
                long harga = parseUang(txtHarga.getText());
                if (harga <= 0) {
                    throw new IllegalArgumentException("Harga khusus harus lebih dari 0");
                }
                if (harga >= b.getHargaBeli()) {
                    throw new IllegalArgumentException(
                            "Harga khusus harus lebih rendah dari harga beli Rp "
                                    + rp(b.getHargaBeli()));
                }
                app.setHargaKhusus(b, harga, txtAlasan.getText());
                info("Harga khusus " + b.getNama() + " = Rp " + rp(harga)
                        + ".\nHarga ini otomatis dipakai saat barang dijual.");
                isi.run();
                muatProduk();
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        });
        JButton btnTutup = tombolSekunder("Tutup");
        btnTutup.addActionListener(e -> d.dispose());

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bawah.add(new JLabel("Harga khusus (Rp):"));
        bawah.add(txtHarga);
        bawah.add(new JLabel("Alasan:"));
        bawah.add(txtAlasan);
        bawah.add(btnTetap);
        bawah.add(btnTutup);

        d.getContentPane().add(new JScrollPane(tabel), BorderLayout.CENTER);
        d.getContentPane().add(bawah, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ==================================================== BARANG RUSAK

    private void tampilkanBarangRusak() {
        if (app.peran != Peran.PEMILIK) {
            error("Keputusan barang rusak hanya untuk Pemilik.");
            return;
        }
        if (!app.database.isTersedia()) {
            error("Keputusan barang rusak memerlukan database MySQL.");
            return;
        }
        JDialog d = new JDialog(this, "Keputusan Barang Rusak (Pemilik)", true);
        d.setSize(760, 440);
        d.setLocationRelativeTo(this);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "No Faktur", "Kode", "Nama Barang", "Jumlah Rusak"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(model);
        tabel.setRowHeight(26);
        aturLebar(tabel, 50, 170, 80, 260, 100);

        List<DatabaseSinarMart.DetailRusakRingkas> daftar = new ArrayList<>();
        Runnable isi = () -> {
            model.setRowCount(0);
            daftar.clear();
            daftar.addAll(app.daftarBarangRusak());
            for (DatabaseSinarMart.DetailRusakRingkas r : daftar) {
                model.addRow(new Object[]{
                        r.detailId, r.noFaktur, r.kodeBarang,
                        r.namaBarang, r.jumlahRusak});
            }
        };
        isi.run();

        JComboBox<String> cmbKeputusan = new JComboBox<>(
                new String[]{"dikembalikan", "dibuang", "dijual_murah"});
        JButton btnProses = tombolUtama("Proses Keputusan");
        btnProses.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row < 0) {
                info("Pilih rincian barang rusak terlebih dahulu.");
                return;
            }
            try {
                DatabaseSinarMart.DetailRusakRingkas r = daftar.get(row);
                String keputusan = (String) cmbKeputusan.getSelectedItem();
                app.putuskanBarangRusak(r.detailId, keputusan);
                info("Keputusan untuk " + r.namaBarang + " x" + r.jumlahRusak
                        + " dicatat: " + keputusan + ".");
                isi.run();
                muatProduk();
                perbaruiHeader();
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        });
        JButton btnTutup = tombolSekunder("Tutup");
        btnTutup.addActionListener(e -> d.dispose());

        JPanel bawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        bawah.add(new JLabel("Keputusan:"));
        bawah.add(cmbKeputusan);
        bawah.add(btnProses);
        bawah.add(btnTutup);

        d.getContentPane().add(new JScrollPane(tabel), BorderLayout.CENTER);
        d.getContentPane().add(bawah, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ================================================================ GUDANG

    private void tampilkanGudang() {
        if (!app.peran.bolehGudang()) {
            error("Peran " + app.peran.getLabel()
                    + " tidak berhak mengelola gudang. Pilih Admin Gudang atau Pemilik.");
            return;
        }
        JDialog d = new JDialog(this, "Kelola Barang & Stok", true);
        d.setSize(940, 540);
        d.setLocationRelativeTo(this);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"Kode", "Nama", "Kategori", "H. Beli", "H. Jual",
                        "Stok", "Rusak", "Min", "Aktif"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(model);
        tabel.setRowHeight(26);
        aturLebar(tabel, 70, 210, 100, 85, 85, 50, 50, 45, 50);

        Runnable isi = () -> {
            model.setRowCount(0);
            for (Barang b : app.daftarBarang) {
                model.addRow(new Object[]{
                        b.getKode(), b.getNama(), b.getKategori(),
                        "Rp " + rp(b.getHargaBeli()), "Rp " + rp(b.getHargaJual()),
                        b.getStok(), b.getStokRusak(), b.getStokMinimum(),
                        b.isAktif() ? "Ya" : "Tidak"});
            }
        };
        isi.run();

        JButton btnTambah = tombolUtama("Tambah Barang");
        btnTambah.addActionListener(e -> {
            dialogBarang(null);
            isi.run();
        });
        JButton btnUbah = tombolSekunder("Ubah Barang");
        btnUbah.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row < 0) {
                info("Pilih barang yang akan diubah.");
                return;
            }
            dialogBarang(app.daftarBarang.get(row));
            isi.run();
        });
        JButton btnMasuk = tombolSekunder("Barang Masuk");
        btnMasuk.addActionListener(e -> {
            tampilkanBarangMasuk();
            isi.run();
        });
        JButton btnTutup = tombolSekunder("Tutup");
        btnTutup.addActionListener(e -> d.dispose());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        tombol.add(btnTambah);
        tombol.add(btnUbah);
        tombol.add(btnMasuk);
        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        kanan.add(btnTutup);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(tombol, BorderLayout.WEST);
        bawah.add(kanan, BorderLayout.EAST);

        d.getContentPane().add(new JScrollPane(tabel), BorderLayout.CENTER);
        d.getContentPane().add(bawah, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private void dialogBarang(Barang lama) {
        JDialog d = new JDialog(this, lama == null ? "Tambah Barang" : "Ubah Barang", true);
        d.setSize(440, 540);
        d.setLocationRelativeTo(this);

        JTextField kode = new JTextField(lama == null ? "" : lama.getKode());
        JTextField nama = new JTextField(lama == null ? "" : lama.getNama());
        JTextField kategori = new JTextField(lama == null ? "Umum" : lama.getKategori());
        JTextField satuan = new JTextField(lama == null ? "pcs" : lama.getSatuan());
        JTextField hb = new JTextField(lama == null ? "0" : String.valueOf(lama.getHargaBeli()));
        JTextField hj = new JTextField(lama == null ? "0" : String.valueOf(lama.getHargaJual()));
        JTextField stok = new JTextField(lama == null ? "0" : String.valueOf(lama.getStok()));
        JTextField min = new JTextField(lama == null ? "5" : String.valueOf(lama.getStokMinimum()));
        JTextField rusak = new JTextField(lama == null ? "0" : String.valueOf(lama.getStokRusak()));
        JCheckBox aktif = new JCheckBox("Aktif dijual", lama == null || lama.isAktif());
        kode.setEnabled(lama == null);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        form.add(new JLabel("Kode barang"));
        form.add(kode);
        form.add(new JLabel("Nama barang"));
        form.add(nama);
        form.add(new JLabel("Kategori"));
        form.add(kategori);
        form.add(new JLabel("Satuan"));
        form.add(satuan);
        form.add(new JLabel("Harga beli (Rp)"));
        form.add(hb);
        form.add(new JLabel("Harga jual (Rp)"));
        form.add(hj);
        form.add(new JLabel("Stok"));
        form.add(stok);
        form.add(new JLabel("Stok minimum"));
        form.add(min);
        form.add(new JLabel("Stok rusak"));
        form.add(rusak);
        form.add(new JLabel(""));
        form.add(aktif);

        JButton btnSimpan = tombolUtama("Simpan");
        JButton btnBatal = tombolSekunder("Batal");
        btnBatal.addActionListener(e -> d.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                long hbVal = parseUang(hb.getText());
                long hjVal = parseUang(hj.getText());
                int stokVal = Integer.parseInt(stok.getText().trim());
                int minVal = Integer.parseInt(min.getText().trim());
                int rusakVal = Integer.parseInt(rusak.getText().trim());
                if (nama.getText().trim().isEmpty()) {
                    throw new IllegalArgumentException("Nama barang wajib diisi");
                }
                if (lama == null) {
                    Barang baru = new Barang(kode.getText().trim(), nama.getText().trim(),
                            kategori.getText().trim(), satuan.getText().trim(),
                            hbVal, hjVal, stokVal, minVal, rusakVal);
                    baru.setAktif(aktif.isSelected());
                    app.tambahBarangBaru(baru);
                } else {
                    Barang baru = new Barang(lama.getKode(), nama.getText().trim(),
                            kategori.getText().trim(), satuan.getText().trim(),
                            hbVal, hjVal, stokVal, minVal, rusakVal);
                    baru.setAktif(aktif.isSelected());
                    app.gantiBarang(lama, baru);
                }
                muatProduk();
                perbaruiHeader();
                d.dispose();
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        });

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        tombol.add(btnBatal);
        tombol.add(btnSimpan);

        d.getContentPane().add(form, BorderLayout.CENTER);
        d.getContentPane().add(tombol, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private void tampilkanBarangMasuk() {
        if (!app.peran.bolehGudang()) {
            error("Peran " + app.peran.getLabel()
                    + " tidak berhak mencatat barang masuk. Pilih Admin Gudang atau Pemilik.");
            return;
        }
        if (app.daftarBarang.isEmpty()) {
            info("Belum ada barang. Tambahkan barang terlebih dahulu.");
            return;
        }

        JDialog d = new JDialog(this, "Barang Masuk dari Pemasok (P2)", true);
        d.setSize(500, 460);
        d.setLocationRelativeTo(this);

        JComboBox<String> cmbBarang = new JComboBox<>();
        for (Barang b : app.daftarBarang) {
            cmbBarang.addItem(b.getKode() + " - " + b.getNama()
                    + " (stok " + b.getStok() + ")");
        }
        JTextField txtJumlah = new JTextField("10");
        JTextField txtRusak = new JTextField("0");
        JTextField txtPemasok = new JTextField("PT Sumber Makmur");
        JTextField txtFaktur = new JTextField(
                "FKT-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")));

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        barisForm(form, "Barang", cmbBarang, 30);
        barisForm(form, "Jumlah faktur (total)", txtJumlah, 30);
        barisForm(form, "Jumlah rusak (0 bila semua baik)", txtRusak, 30);
        barisForm(form, "Nama pemasok", txtPemasok, 30);
        barisForm(form, "Nomor faktur", txtFaktur, 30);

        JButton btnSimpan = tombolUtama("Catat Barang Masuk");
        JButton btnBatal = tombolSekunder("Batal");
        btnBatal.addActionListener(e -> d.dispose());
        btnSimpan.addActionListener(e -> {
            try {
                int idx = cmbBarang.getSelectedIndex();
                Barang b = app.daftarBarang.get(idx);
                int jumlah = Integer.parseInt(txtJumlah.getText().trim());
                int rusak = Integer.parseInt(txtRusak.getText().trim());
                app.terimaBarang(b, jumlah, rusak, txtPemasok.getText(), txtFaktur.getText());
                String status = app.peran == Peran.PEMILIK
                        ? "\nStatus: disetujui pemilik, stok sudah ditambahkan."
                        : "\nStatus: menunggu verifikasi pemilik. Stok belum berubah.";
                info("Barang masuk tercatat.\n" + b.getNama()
                        + "\nFaktur: " + jumlah
                        + (rusak > 0 ? " (baik " + (jumlah - rusak) + ", rusak " + rusak + ")" : "")
                        + "\nStok saat ini: " + b.getStok()
                        + (b.getStokRusak() > 0 ? " (rusak " + b.getStokRusak() + ")" : "")
                        + "\nPemasok: " + txtPemasok.getText().trim()
                        + status);
                d.dispose();
                muatProduk();
                perbaruiHeader();
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        });

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        tombol.add(btnBatal);
        tombol.add(btnSimpan);

        d.getContentPane().add(form, BorderLayout.CENTER);
        d.getContentPane().add(tombol, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ================================================================ LAPORAN

    private void tampilkanLaporan() {
        if (!app.peran.bolehLaporan()) {
            error("Laporan hanya untuk Pemilik (aturan 10).");
            return;
        }

        JDialog d = new JDialog(this, "Laporan Penjualan (P6)", true);
        d.setSize(700, 580);
        d.setLocationRelativeTo(this);

        JComboBox<String> cmbPeriode = new JComboBox<>(
                new String[]{"Hari ini", "7 hari terakhir", "Bulan ini", "Semua data"});
        JCheckBox chkDatabase = new JCheckBox("Ambil dari MySQL");
        chkDatabase.setEnabled(app.database.isTersedia());
        chkDatabase.setToolTipText(
                "Laporan dari view database: v_laporan_penjualan_harian, v_laba_kotor, "
                        + "v_barang_terlaris, v_stok_menipis.");
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        Runnable tampil = () -> {
            LocalDate hariIni = LocalDate.now();
            String pilih = (String) cmbPeriode.getSelectedItem();
            LocalDate dari;
            LocalDate sampai;
            String label;
            if ("Hari ini".equals(pilih)) {
                dari = hariIni;
                sampai = hariIni;
                label = hariIni.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            } else if ("7 hari terakhir".equals(pilih)) {
                dari = hariIni.minusDays(6);
                sampai = hariIni;
                label = "7 hari terakhir";
            } else if ("Bulan ini".equals(pilih)) {
                dari = hariIni.withDayOfMonth(1);
                sampai = hariIni;
                label = "Bulan ini";
            } else {
                dari = null;
                sampai = null;
                label = "Semua data";
            }
            String teks;
            if (chkDatabase.isSelected() && app.database.isTersedia()) {
                teks = app.database.ringkasanDatabase(dari, sampai);
            } else if (dari != null && dari.equals(sampai)) {
                teks = Laporan.ringkasan(app.daftarTransaksi, app.daftarBarang, dari);
            } else if (dari != null) {
                teks = Laporan.ringkasan(app.daftarTransaksi, app.daftarBarang,
                        dari, sampai, label);
            } else {
                teks = Laporan.ringkasan(app.daftarTransaksi, app.daftarBarang, null);
            }
            area.setText(teks);
            area.setCaretPosition(0);
        };
        cmbPeriode.addActionListener(e -> tampil.run());
        chkDatabase.addActionListener(e -> tampil.run());
        tampil.run();

        JPanel atas = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        atas.add(new JLabel("Periode:"));
        atas.add(cmbPeriode);
        atas.add(chkDatabase);

        JButton btnSimpan = tombolSekunder("Simpan .txt");
        btnSimpan.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("laporan-sinar-mart.txt"));
            if (fc.showSaveDialog(d) == JFileChooser.APPROVE_OPTION) {
                try {
                    java.nio.file.Files.writeString(fc.getSelectedFile().toPath(), area.getText());
                    info("Laporan disimpan di:\n" + fc.getSelectedFile().getAbsolutePath());
                } catch (java.io.IOException ex) {
                    error("Gagal menyimpan laporan: " + ex.getMessage());
                }
            }
        });
        JButton btnTutup = tombolSekunder("Tutup");
        btnTutup.addActionListener(e -> d.dispose());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        tombol.add(btnSimpan);
        tombol.add(btnTutup);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(atas, BorderLayout.WEST);
        bawah.add(tombol, BorderLayout.EAST);

        d.getContentPane().add(new JScrollPane(area), BorderLayout.CENTER);
        d.getContentPane().add(bawah, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private void tampilkanUtangPemasok() {
        if (app.peran != Peran.PEMILIK) {
            error("Laporan utang pemasok hanya untuk Pemilik.");
            return;
        }
        if (!app.database.isTersedia()) {
            error("Database MySQL tidak terhubung.");
            return;
        }
        JDialog d = new JDialog(this, "Utang Pemasok (v_utang_pemasok)", true);
        d.setSize(960, 480);
        d.setLocationRelativeTo(this);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"No Faktur", "Pemasok", "Tanggal", "Jatuh Tempo",
                        "Status", "Total", "Dibayar", "Sisa"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(model);
        tabel.setRowHeight(26);
        aturLebar(tabel, 145, 185, 95, 95, 75, 105, 105, 105);

        List<DatabaseSinarMart.UtangPemasok> daftar = new ArrayList<>();
        JLabel info = new JLabel();
        info.setFont(new Font("Segoe UI", Font.BOLD, 13));
        Runnable isi = () -> {
            model.setRowCount(0);
            daftar.clear();
            daftar.addAll(app.database.utangPemasok());
            long totalSisa = 0;
            for (DatabaseSinarMart.UtangPemasok u : daftar) {
                totalSisa += u.sisaUtang;
                model.addRow(new Object[]{
                        u.noFaktur, u.pemasok,
                        u.tanggal == null ? "-" : u.tanggal.format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                        u.jatuhTempo == null ? "-" : u.jatuhTempo.format(
                                DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                        u.statusBayar, "Rp " + rp(u.totalPembelian),
                        "Rp " + rp(u.totalDibayar), "Rp " + rp(u.sisaUtang)});
            }
            info.setText("Total sisa utang: Rp " + rp(totalSisa));
        };
        isi.run();

        JButton btnBayar = tombolUtama("Catat Pembayaran");
        btnBayar.addActionListener(e -> {
            int row = tabel.getSelectedRow();
            if (row < 0) {
                info("Pilih faktur yang akan dibayar.");
                return;
            }
            try {
                DatabaseSinarMart.UtangPemasok u = daftar.get(row);
                if (u.sisaUtang <= 0) {
                    info("Faktur " + u.noFaktur + " sudah lunas.");
                    return;
                }
                JTextField txtJumlah = new JTextField(String.valueOf(u.sisaUtang));
                JComboBox<String> cmbMetode = new JComboBox<>(
                        new String[]{"tunai", "transfer"});
                JTextField txtCatatan = new JTextField();
                JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
                form.add(new JLabel("Jumlah bayar (Rp):"));
                form.add(txtJumlah);
                form.add(new JLabel("Metode:"));
                form.add(cmbMetode);
                form.add(new JLabel("Catatan:"));
                form.add(txtCatatan);
                int pilih = JOptionPane.showConfirmDialog(d, form,
                        "Pembayaran " + u.noFaktur + " - " + u.pemasok,
                        JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (pilih != JOptionPane.OK_OPTION) {
                    return;
                }
                long jumlah = parseUang(txtJumlah.getText());
                if (jumlah > u.sisaUtang) {
                    throw new IllegalArgumentException(
                            "Jumlah bayar melebihi sisa utang Rp " + rp(u.sisaUtang));
                }
                app.bayarUtangPemasok(u.penerimaanId, jumlah,
                        (String) cmbMetode.getSelectedItem(), txtCatatan.getText().trim());
                info("Pembayaran Rp " + rp(jumlah) + " untuk " + u.noFaktur + " tercatat.");
                isi.run();
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        });
        JButton btnTutup = tombolSekunder("Tutup");
        btnTutup.addActionListener(e -> d.dispose());

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        bawah.add(info, BorderLayout.WEST);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.add(btnBayar);
        tombol.add(btnTutup);
        bawah.add(tombol, BorderLayout.EAST);

        d.getContentPane().add(new JScrollPane(tabel), BorderLayout.CENTER);
        d.getContentPane().add(bawah, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    private void tampilkanJejakPerubahan() {
        if (app.peran != Peran.PEMILIK) {
            error("Jejak perubahan hanya untuk Pemilik.");
            return;
        }
        if (!app.database.isTersedia()) {
            error("Database MySQL tidak terhubung.");
            return;
        }
        List<DatabaseSinarMart.JejakPerubahan> daftar = app.database.jejakPerubahan(100);
        JDialog d = new JDialog(this, "Jejak Perubahan / Audit", true);
        d.setSize(900, 520);
        d.setLocationRelativeTo(this);

        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        if (daftar.isEmpty()) {
            area.setText("Belum ada jejak perubahan.");
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("JEJAK PERUBAHAN (100 TERBARU)\n");
            sb.append("============================================================\n");
            for (DatabaseSinarMart.JejakPerubahan j : daftar) {
                sb.append(j.waktu == null ? "-" : j.waktu.format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
                sb.append(" | ").append(j.pengguna)
                        .append(" | ").append(j.tabel)
                        .append(" | ").append(j.aksi).append('\n');
                if (j.alasan != null && !j.alasan.isBlank()) {
                    sb.append("   Alasan: ").append(j.alasan).append('\n');
                }
                if (j.nilaiLama != null && !j.nilaiLama.isBlank()) {
                    sb.append("   Lama  : ").append(j.nilaiLama).append('\n');
                }
                if (j.nilaiBaru != null && !j.nilaiBaru.isBlank()) {
                    sb.append("   Baru  : ").append(j.nilaiBaru).append('\n');
                }
                sb.append("------------------------------------------------------------\n");
            }
            area.setText(sb.toString());
        }
        area.setCaretPosition(0);

        JButton btnTutup = tombolSekunder("Tutup");
        btnTutup.addActionListener(e -> d.dispose());
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        tombol.add(btnTutup);

        d.getContentPane().add(new JScrollPane(area), BorderLayout.CENTER);
        d.getContentPane().add(tombol, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ================================================================ STRUK

    private void tampilkanStruk(Transaksi t) {
        JDialog d = new JDialog(this, "Struk " + t.getNomor(), true);
        d.setSize(480, 570);
        d.setLocationRelativeTo(this);

        JTextArea area = new JTextArea(Struk.buat(t));
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 12));
        area.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel status = new JLabel(t.isStrukDicetak()
                ? "Struk sudah pernah dicetak (tidak dicetak ulang otomatis)"
                : "Pratinjau struk - belum dicetak");
        status.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JButton btnCetak = tombolUtama("Cetak (simulasi)");
        JButton btnSimpan = tombolSekunder("Simpan .txt");
        JButton btnTutup = tombolSekunder("Tutup");
        btnCetak.setEnabled(!t.isStrukDicetak());

        btnCetak.addActionListener(e -> {
            if (t.tandaiStrukDicetak()) {
                app.simpanSemua();
                status.setText("Struk dicetak 1x pada "
                        + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
                btnCetak.setEnabled(false);
                info("Struk dicetak satu kali. Percobaan cetak berikutnya akan ditolak.");
            } else {
                info("Struk sudah pernah dicetak. Sistem tidak mencetak ulang otomatis.");
            }
        });

        btnSimpan.addActionListener(e -> {
            Path folder = app.penyimpanan.getDataDir().resolve("struk");
            try {
                java.nio.file.Files.createDirectories(folder);
            } catch (java.io.IOException ex) {
                error("Tidak dapat membuat folder struk: " + ex.getMessage());
                return;
            }
            JFileChooser fc = new JFileChooser(folder.toFile());
            fc.setSelectedFile(new File(t.getNomor() + ".txt"));
            if (fc.showSaveDialog(d) == JFileChooser.APPROVE_OPTION) {
                try {
                    Path file = fc.getSelectedFile().toPath();
                    Struk.simpan(t, file);
                    info("Struk disimpan di:\n" + file.toAbsolutePath());
                } catch (RuntimeException ex) {
                    error(ex.getMessage());
                }
            }
        });

        btnTutup.addActionListener(e -> d.dispose());

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.add(btnCetak);
        tombol.add(btnSimpan);
        tombol.add(btnTutup);

        JPanel bawah = new JPanel(new BorderLayout(0, 4));
        bawah.setBorder(BorderFactory.createEmptyBorder(2, 8, 6, 8));
        bawah.add(status, BorderLayout.NORTH);
        bawah.add(tombol, BorderLayout.SOUTH);

        d.getContentPane().add(new JScrollPane(area), BorderLayout.CENTER);
        d.getContentPane().add(bawah, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ================================================================ RIWAYAT

    private void tampilkanRiwayat() {
        JDialog d = new JDialog(this, "Riwayat Transaksi Lokal", true);
        d.setSize(820, 500);
        d.setLocationRelativeTo(this);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"No", "Waktu", "Total", "Metode", "Status Kirim"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabel = new JTable(model);
        tabel.setRowHeight(26);
        aturLebar(tabel, 140, 135, 105, 90, 110);

        JLabel info = new JLabel();
        isiModelRiwayat(model);

        JButton btnKirim = tombolUtama("Kirim Ulang Antrean");
        btnKirim.setEnabled(!app.antrean.isEmpty());
        btnKirim.addActionListener(e -> {
            if (!app.server.isOnline()) {
                error("Jaringan sedang offline. Aktifkan jaringan terlebih dahulu.");
                return;
            }
            try {
                int n = app.kirimAntrean();
                isiModelRiwayat(model);
                info.setText(infoRiwayat());
                btnKirim.setEnabled(!app.antrean.isEmpty());
                perbaruiJaringan();
                info(n + " antrean diproses.\n" + infoRiwayat()
                        + "\nKirim ulang tidak menambah data duplikat di server.");
            } catch (RuntimeException ex) {
                error("Pengiriman gagal: " + ex.getMessage());
                isiModelRiwayat(model);
                info.setText(infoRiwayat());
            }
        });

        JButton btnTutup = tombolSekunder("Tutup");
        btnTutup.addActionListener(e -> d.dispose());

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        bawah.add(info, BorderLayout.WEST);
        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tombol.add(btnKirim);
        tombol.add(btnTutup);
        bawah.add(tombol, BorderLayout.EAST);

        d.getContentPane().add(new JScrollPane(tabel), BorderLayout.CENTER);
        d.getContentPane().add(bawah, BorderLayout.SOUTH);
        info.setText(infoRiwayat());
        d.setVisible(true);
    }

    private void isiModelRiwayat(DefaultTableModel model) {
        model.setRowCount(0);
        for (int i = app.daftarTransaksi.size() - 1; i >= 0; i--) {
            Transaksi t = app.daftarTransaksi.get(i);
            String metode = t.getPembayaran() == null ? "-" : t.getPembayaran().getMetode();
            model.addRow(new Object[]{
                    t.getNomor(),
                    t.getWaktu().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
                    "Rp " + rp(t.total()),
                    metode,
                    t.getStatusKirim() == Transaksi.StatusKirim.TERKIRIM
                            ? "Terkirim" : "Menunggu kirim"});
        }
    }

    private String infoRiwayat() {
        return "Antrean lokal: " + app.antrean.jumlah()
                + "   |   Data unik di server: " + app.server.jumlahTransaksi();
    }

    // ================================================================ TUTUP SHIFT

    private void tampilkanTutupShift() {
        Shift s = app.shift;
        if (s == null) {
            error("Belum ada shift yang dibuka.");
            return;
        }
        JDialog d = new JDialog(this, "Tutup Shift - " + s.getId(), true);
        d.setSize(500, 560);
        d.setLocationRelativeTo(this);

        JTextArea rekap = new JTextArea();
        rekap.setEditable(false);
        rekap.setFont(new Font("Consolas", Font.PLAIN, 13));
        rekap.setText("""
                REKAP SHIFT
                ------------------------------------
                Kasir             : %s
                Modal awal        : Rp %s
                Penjualan tunai   : Rp %s
                Penjualan non-tunai: Rp %s
                Jumlah transaksi  : %d
                ------------------------------------
                Uang seharusnya   : Rp %s
                """.formatted(s.getKasir(), rp(s.getModalAwal()), rp(s.getTotalTunai()),
                rp(s.getTotalNonTunai()), s.getJumlahTransaksi(), rp(s.uangSeharusnya())));

        JTextField txtFisik = new JTextField();
        JLabel lblSelisih = new JLabel("Selisih: -");
        lblSelisih.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JTextArea txtCatatan = new JTextArea(3, 30);
        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);
        txtCatatan.setBorder(BorderFactory.createLineBorder(new Color(0xB0B0B0)));

        // Selisih dihitung langsung saat kasir mengetik uang fisik.
        txtFisik.getDocument().addDocumentListener(new DocumentListener() {
            private void hitung() {
                String teks = txtFisik.getText().trim();
                if (teks.isEmpty()) {
                    lblSelisih.setText("Selisih: -");
                    lblSelisih.setForeground(Color.DARK_GRAY);
                    return;
                }
                try {
                    long selisih = parseUang(teks) - s.uangSeharusnya();
                    lblSelisih.setText("Selisih: Rp " + rp(selisih)
                            + (selisih == 0 ? " (pas)" : selisih > 0 ? " (lebih)" : " (kurang)"));
                    lblSelisih.setForeground(selisih == 0 ? new Color(0x2E7D32) : MERAH);
                } catch (RuntimeException ex) {
                    lblSelisih.setText("Nominal tidak valid");
                    lblSelisih.setForeground(MERAH);
                }
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                hitung();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                hitung();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                hitung();
            }
        });

        JButton btnTutup = tombolUtama("Hitung & Tutup Shift");
        btnTutup.addActionListener(e -> {
            try {
                long fisik = parseUang(txtFisik.getText());
                long selisihLokal = fisik - s.uangSeharusnya();
                String catatan = txtCatatan.getText().trim();
                if (selisihLokal != 0 && catatan.isEmpty()) {
                    throw new IllegalArgumentException(
                            "Selisih kas Rp " + rp(selisihLokal)
                                    + ". Catatan klarifikasi wajib diisi sebelum menutup shift.");
                }
                long selisih = app.tutupShift(fisik, catatan);
                app.simpanSemua();
                lblSelisih.setText("Selisih: Rp " + rp(selisih)
                        + (selisih == 0 ? " (pas)" : selisih > 0 ? " (lebih)" : " (kurang)"));
                info("Shift ditutup dan terkunci. Selisih kas: Rp " + rp(selisih)
                        + (catatan.isEmpty() ? "" : "\nCatatan: " + catatan));
                String username = app.pengguna != null ? app.pengguna.getUsername() : "";
                d.dispose();
                tampilkanBukaShift();
                txtUsername.setText(username);
                txtModal.setText("200000");
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        });

        JPanel isian = new JPanel();
        isian.setLayout(new BoxLayout(isian, BoxLayout.Y_AXIS));
        isian.setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        isian.add(new JLabel("Uang fisik di laci (Rp):"));
        isian.add(txtFisik);
        isian.add(Box.createVerticalStrut(4));
        isian.add(lblSelisih);
        isian.add(Box.createVerticalStrut(8));
        isian.add(new JLabel("Catatan klarifikasi (wajib bila selisih ≠ 0):"));
        isian.add(new JScrollPane(txtCatatan));

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(new JScrollPane(rekap), BorderLayout.CENTER);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        JButton batal = tombolSekunder("Batal");
        batal.addActionListener(e -> d.dispose());
        tombol.add(btnTutup);
        tombol.add(batal);

        d.getContentPane().add(atas, BorderLayout.CENTER);
        d.getContentPane().add(isian, BorderLayout.NORTH);
        d.getContentPane().add(tombol, BorderLayout.SOUTH);
        d.setVisible(true);
    }

    // ================================================================ DIALOG BAYAR

    private class DialogPembayaran extends JDialog {

        private final Transaksi trx;
        private final JComboBox<String> cmbMetode = new JComboBox<>(
                new String[]{"TUNAI", "QRIS", "TRANSFER"});
        private final JTextField txtNominal = new JTextField();
        private final JTextField txtBukti = new JTextField();
        private final JLabel lblBukti = new JLabel("Bukti Pembayaran (No. Referensi QRIS/Transfer)");
        private final JLabel lblKembali = new JLabel("Rp 0");
        private boolean sukses;

        DialogPembayaran(JFrame owner, Transaksi trx) {
            super(owner, "Pembayaran - " + trx.getNomor(), true);
            this.trx = trx;
            setSize(430, 470);
            setLocationRelativeTo(owner);

            JPanel p = new JPanel();
            p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
            p.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

            JLabel judul = new JLabel("Total Belanja");
            judul.setForeground(new Color(0x555555));
            JLabel total = new JLabel("Rp " + rp(trx.total()));
            total.setFont(new Font("Segoe UI", Font.BOLD, 30));
            total.setForeground(HIJAU);
            JLabel rincian = new JLabel("Subtotal Rp " + rp(trx.subtotal())
                    + "  -  diskon Rp " + rp(trx.diskon()));
            rincian.setForeground(new Color(0x777777));

            p.add(judul);
            p.add(total);
            p.add(rincian);
            p.add(Box.createVerticalStrut(18));

            JLabel lMetode = new JLabel("Metode Pembayaran");
            cmbMetode.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
            p.add(lMetode);
            p.add(cmbMetode);
            p.add(Box.createVerticalStrut(12));

            JLabel lNominal = new JLabel("Nominal Dibayar (Rp)");
            txtNominal.setText(String.valueOf(trx.total()));
            txtNominal.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            p.add(lNominal);
            p.add(txtNominal);
            p.add(Box.createVerticalStrut(12));

            lblBukti.setVisible(false);
            txtBukti.setVisible(false);
            txtBukti.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            p.add(lblBukti);
            p.add(txtBukti);
            p.add(Box.createVerticalStrut(12));

            JLabel lKembali = new JLabel("Kembalian");
            lblKembali.setFont(new Font("Segoe UI", Font.BOLD, 18));
            lblKembali.setForeground(HIJAU);
            p.add(lKembali);
            p.add(lblKembali);
            p.add(Box.createVerticalStrut(18));

            JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            JButton batal = tombolSekunder("Batal");
            batal.addActionListener(e -> dispose());
            JButton bayar = tombolUtama("Bayar");
            bayar.addActionListener(e -> bayar());
            tombol.add(batal);
            tombol.add(bayar);
            tombol.setAlignmentX(Component.LEFT_ALIGNMENT);
            p.add(tombol);

            for (Component c : p.getComponents()) {
                if (c instanceof javax.swing.JComponent jc) {
                    jc.setAlignmentX(Component.LEFT_ALIGNMENT);
                }
            }

            setContentPane(p);

            txtNominal.getDocument().addDocumentListener(new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    hitungKembalian();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    hitungKembalian();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    hitungKembalian();
                }
            });

            cmbMetode.addActionListener(e -> {
                boolean tunai = "TUNAI".equals(cmbMetode.getSelectedItem());
                if (!tunai) {
                    txtNominal.setText(String.valueOf(trx.total()));
                }
                lblBukti.setVisible(!tunai);
                txtBukti.setVisible(!tunai);
                revalidate();
                repaint();
            });

            hitungKembalian();
        }

        private void hitungKembalian() {
            try {
                long nominal = parseUang(txtNominal.getText());
                long kembali = nominal - trx.total();
                if (kembali < 0) {
                    lblKembali.setText("Kurang Rp " + rp(-kembali));
                    lblKembali.setForeground(MERAH);
                } else {
                    lblKembali.setText("Rp " + rp(kembali));
                    lblKembali.setForeground(HIJAU);
                }
            } catch (RuntimeException ex) {
                lblKembali.setText("-");
                lblKembali.setForeground(Color.GRAY);
            }
        }

        private void bayar() {
            long nominal;
            try {
                nominal = parseUang(txtNominal.getText());
            } catch (RuntimeException ex) {
                error("Nominal pembayaran harus berupa angka.");
                return;
            }
            String metode = (String) cmbMetode.getSelectedItem();
            boolean tunai = "TUNAI".equals(metode);
            String bukti = txtBukti.getText().trim();
            if (!tunai && bukti.isEmpty()) {
                error("Bukti pembayaran (nomor referensi QRIS/transfer) wajib diisi.");
                return;
            }
            Pembayaran pembayaran = tunai
                    ? new Tunai(nominal)
                    : new NonTunai(metode, nominal);
            try {
                trx.lunasi(pembayaran);
                trx.setBuktiBayar(tunai ? null : bukti);
                app.shift.catatTransaksi(trx);
                trx.setShiftDbId(app.shift.getIdDatabase());
                app.daftarTransaksi.add(trx);
                app.antrean.tambah(trx);
                app.simpanTransaksiKeDatabase(trx);
                app.simpanSemua();

                String catatan = "";
                if (app.server.isOnline()) {
                    try {
                        app.kirimAntrean();
                    } catch (RuntimeException ex) {
                        catatan = "\n\nCatatan: " + ex.getMessage();
                    }
                } else {
                    catatan = "\n\nJaringan offline: transaksi disimpan lokal dan masuk antrean.";
                }
                if (!app.database.isTersedia()) {
                    catatan += "\nDatabase MySQL tidak terhubung; transaksi aman di penyimpanan lokal.";
                }
                sukses = true;
                dispose();
                JOptionPane.showMessageDialog(KasirApp.this,
                        "Pembayaran berhasil.\nNomor: " + trx.getNomor()
                                + "\nKembalian: Rp " + rp(pembayaran.kembalian(trx.total()))
                                + catatan,
                        "Transaksi Lunas", JOptionPane.INFORMATION_MESSAGE);
            } catch (RuntimeException ex) {
                error(ex.getMessage());
            }
        }
    }

    // ================================================================ UTIL

    private void keluar() {
        int jawab = JOptionPane.showConfirmDialog(this,
                "Keluar dari aplikasi?\nSeluruh data transaksi sudah disimpan lokal.",
                "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION);
        if (jawab == JOptionPane.YES_OPTION) {
            app.simpanSemua();
            dispose();
            System.exit(0);
        }
    }

    private void error(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    private void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    private static void aturLebar(JTable tabel, int... lebar) {
        for (int i = 0; i < lebar.length && i < tabel.getColumnModel().getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    private static void barisForm(JPanel panel, String label,
                                  javax.swing.JComponent field, int tinggi) {
        JLabel l = new JLabel(label);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggi));
        panel.add(l);
        panel.add(field);
        panel.add(Box.createVerticalStrut(8));
    }

    private static long parseUang(String teks) {
        if (teks == null) {
            throw new NumberFormatException();
        }
        String digit = teks.replaceAll("[^0-9]", "");
        if (digit.isEmpty()) {
            throw new NumberFormatException();
        }
        return Long.parseLong(digit);
    }

    private static String rp(long nilai) {
        return Struk.rp(nilai);
    }
}
