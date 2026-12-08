package sinarmart.model;

/**
 * Akun pengguna aplikasi kasir. Data ini berasal dari tabel {@code pengguna}
 * di database {@code sinar_mart} dan disalin ke cache lokal agar login tetap
 * dapat dilakukan saat jaringan/database sedang mati.
 */
public final class Pengguna {

    private final int id;
    private final String nama;
    private final String username;
    private final String passwordHash;
    private final Peran peran;
    private final boolean aktif;

    public Pengguna(int id, String nama, String username, String passwordHash,
                    Peran peran, boolean aktif) {
        this.id = id;
        this.nama = nama == null ? "" : nama;
        this.username = username == null ? "" : username;
        this.passwordHash = passwordHash == null ? "" : passwordHash;
        this.peran = peran == null ? Peran.KASIR : peran;
        this.aktif = aktif;
    }

    public int getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Peran getPeran() {
        return peran;
    }

    public boolean isAktif() {
        return aktif;
    }

    public String getPeranDb() {
        return peran.getKodeDb();
    }
}
