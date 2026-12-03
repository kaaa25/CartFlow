package com.mycompany.cartflow;

// Subclass 3 (Sepatu)
public class Sepatu extends Barang implements DapatDikemas, BisaDiberiLabel {

    private static final long serialVersionUID = 1L;

    private int ukuranSepatu;
    private String merek;

    public Sepatu(String nama, int harga, int jumlah, int ukuranSepatu, String merek)
            throws DataTidakValidException {
        super(nama, harga, jumlah);
        setUkuranSepatu(ukuranSepatu);
        setMerek(merek);
    }

    public int getUkuranSepatu() {
        return this.ukuranSepatu;
    }

    public void setUkuranSepatu(int ukuranSepatu) throws DataTidakValidException {
        if (ukuranSepatu < 20 || ukuranSepatu > 50) {
            throw new DataTidakValidException("Ukuran sepatu harus antara 20 dan 50!");
        }
        this.ukuranSepatu = ukuranSepatu;
    }

    public String getMerek() {
        return this.merek;
    }

    public void setMerek(String merek) throws DataTidakValidException {
        this.merek = validasiTeks(merek, "Merek sepatu");
    }

    @Override
    public void tampilkanInfoBarang() {
        super.tampilkanInfoBarang();
        System.out.printf("  -> Kategori: Sepatu | Ukuran: %d | Merek: %s%n", this.ukuranSepatu, this.merek);
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Sepatu] %s | Ukuran: %d | Merek: %s",
                super.getInfoTeks(), this.ukuranSepatu, this.merek);
    }

    @Override
    public void prosesLayanan() {
        System.out.println("[Layanan Sepatu] " + getNama() + " dimasukkan ke dalam kotak sepatu eksklusif.");
    }

    @Override
    public void kemasBarang() {
        System.out.println("Sepatu " + getNama() + " sedang dikemas.");
    }

    @Override
    public void beriLabel() {
        System.out.println("Label kategori Sepatu dipasang pada " + getNama() + ".");
    }
}
