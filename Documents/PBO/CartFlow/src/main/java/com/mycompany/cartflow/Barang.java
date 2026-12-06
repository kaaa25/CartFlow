package com.mycompany.cartflow;

import java.io.Serializable;
import java.time.LocalDate;

// Superclass
public abstract class Barang implements Serializable {

    private static final long serialVersionUID = 1L;

    private static int totalBarangBerhasilDibuat = 0;

    private String nama;
    private int harga;
    private int jumlah;

    private LocalDate tanggalMasuk;
    private String catatan;
    private boolean unggulan;

    public Barang(String nama, int harga, int jumlah) throws DataTidakValidException {
        setNama(nama);
        setHarga(harga);
        setJumlah(jumlah);
        totalBarangBerhasilDibuat++;
    }

    public static int getTotalBarangBerhasilDibuat() {
        return totalBarangBerhasilDibuat;
    }

    // Dipakai Toko setelah deserialization
    static void sinkronkanTotal(int total) {
        totalBarangBerhasilDibuat = total;
    }

    // Helper validasi untuk Barang dan subclass-nya
    protected static String validasiTeks(String teks, String label)
            throws DataTidakValidException {
        if (teks == null || teks.trim().isEmpty()) {
            throw new DataTidakValidException(label + " tidak boleh kosong!");
        }
        return teks.trim();
    }

    protected static int validasiPositif(int nilai, String label)
            throws DataTidakValidException {
        if (nilai <= 0) {
            throw new DataTidakValidException(label + " harus lebih dari 0!");
        }
        return nilai;
    }

    public String getNama() {
        return this.nama;
    }

    public void setNama(String nama) throws DataTidakValidException {
        this.nama = validasiTeks(nama, "Nama barang");
    }

    public int getHarga() {
        return this.harga;
    }

    public void setHarga(int harga) throws DataTidakValidException {
        this.harga = validasiPositif(harga, "Harga");
    }

    public int getJumlah() {
        return this.jumlah;
    }

    public void setJumlah(int jumlah) throws DataTidakValidException {
        if (jumlah < 0) {
            throw new DataTidakValidException("Jumlah tidak boleh negatif!");
        }
        this.jumlah = jumlah;
    }

    public void kurangiStok(int banyak) throws DataTidakValidException {
        if (banyak <= 0) {
            throw new DataTidakValidException("Jumlah pembelian harus lebih dari 0!");
        }
        if (banyak > jumlah) {
            throw new DataTidakValidException("Stok tidak cukup! Stok tersedia: " + jumlah);
        }
        jumlah -= banyak;
    }

    public long getTotalHarga() {
        return (long) harga * jumlah;
    }

    public void tampilkanInfoBarang() {
        System.out.printf("Nama: %-20s | Harga: Rp%-10d | Jumlah: %-3d | Total: Rp%d%n",
                this.nama, this.harga, this.jumlah, getTotalHarga());
    }

    public String getInfoTeks() {
        return String.format("%s | Harga: Rp%,d | Stok: %d", nama, harga, jumlah);
    }

    public LocalDate getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(LocalDate tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public String getCatatan() {
        return (catatan == null || catatan.isBlank()) ? "-" : catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public boolean isUnggulan() {
        return unggulan;
    }

    public void setUnggulan(boolean unggulan) {
        this.unggulan = unggulan;
    }

    //Detail lengkap untuk ditampilkan di Alert
    public String getDetailLengkap() {
        String tgl = (tanggalMasuk != null) ? tanggalMasuk.toString() : "-";
        return getInfoTeks()
                + "\nTanggal Masuk : " + tgl
                + "\nBarang Unggulan: " + (unggulan ? "Ya" : "Tidak")
                + "\nCatatan       : " + getCatatan();
    }
    public abstract void prosesLayanan();
}
