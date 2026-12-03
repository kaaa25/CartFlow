package com.mycompany.cartflow;

// Subclass 5 (Aksesoris)
public class Aksesoris extends Barang implements DapatDikemas, BisaDiberiLabel {

    private static final long serialVersionUID = 1L;

    private String jenisAksesoris;

    public Aksesoris(String nama, int harga, int jumlah, String jenisAksesoris)
            throws DataTidakValidException {
        super(nama, harga, jumlah);
        setJenisAksesoris(jenisAksesoris);
    }

    public String getJenisAksesoris() {
        return this.jenisAksesoris;
    }

    public void setJenisAksesoris(String jenisAksesoris) throws DataTidakValidException {
        this.jenisAksesoris = validasiTeks(jenisAksesoris, "Jenis aksesoris");
    }

    @Override
    public void tampilkanInfoBarang() {
        super.tampilkanInfoBarang();
        System.out.printf("  -> Kategori: Aksesoris | Jenis: %s%n", this.jenisAksesoris);
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Aksesoris] %s | Jenis: %s",
                super.getInfoTeks(), this.jenisAksesoris);
    }

    @Override
    public void prosesLayanan() {
        System.out.println("[Layanan Aksesoris] " + getNama() + " dimasukkan ke dalam kantong beludru cantik.");
    }

    @Override
    public void kemasBarang() {
        System.out.println("Aksesoris " + getNama() + " sedang dikemas.");
    }

    @Override
    public void beriLabel() {
        System.out.println("Label kategori Aksesoris dipasang pada " + getNama() + ".");
    }
}
