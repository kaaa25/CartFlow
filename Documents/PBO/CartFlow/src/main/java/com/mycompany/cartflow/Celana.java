package com.mycompany.cartflow;

// Subclass 2 (Celana)
public class Celana extends Barang implements DapatDikemas, BisaDiberiLabel {

    private static final long serialVersionUID = 1L;

    private int ukuranCelana;
    private String model;

    public Celana(String nama, int harga, int jumlah, int ukuranCelana, String model)
            throws DataTidakValidException {
        super(nama, harga, jumlah);
        setUkuranCelana(ukuranCelana);
        setModel(model);
    }

    public int getUkuranCelana() {
        return this.ukuranCelana;
    }

    public void setUkuranCelana(int ukuranCelana) throws DataTidakValidException {
        this.ukuranCelana = validasiPositif(ukuranCelana, "Ukuran celana");
    }

    public String getModel() {
        return this.model;
    }

    public void setModel(String model) throws DataTidakValidException {
        this.model = validasiTeks(model, "Model celana");
    }

    @Override
    public void tampilkanInfoBarang() {
        super.tampilkanInfoBarang();
        System.out.printf("  -> Kategori: Celana | Ukuran: %d | Model: %s%n", this.ukuranCelana, this.model);
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Celana] %s | Ukuran: %d | Model: %s",
                super.getInfoTeks(), this.ukuranCelana, this.model);
    }

    @Override
    public void prosesLayanan() {
        System.out.println("[Layanan Celana] " + getNama() + " dipasang hanger khusus celana.");
    }

    @Override
    public void kemasBarang() {
        System.out.println("Celana " + getNama() + " sedang dikemas.");
    }

    @Override
    public void beriLabel() {
        System.out.println("Label kategori Celana dipasang pada " + getNama() + ".");
    }
}
