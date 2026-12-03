package com.mycompany.cartflow;

// Subclass 1 (Baju)
public class Baju extends Barang implements DapatDikemas, BisaDiberiLabel {

    private static final long serialVersionUID = 1L;

    private String ukuran;
    private String warna;

    public Baju(String nama, int harga, int jumlah, String ukuran, String warna)
            throws DataTidakValidException {
        super(nama, harga, jumlah);
        setUkuran(ukuran);
        setWarna(warna);
    }

    public String getUkuran() {
        return this.ukuran;
    }

    public void setUkuran(String ukuran) throws DataTidakValidException {
        this.ukuran = validasiTeks(ukuran, "Ukuran baju");
    }

    public String getWarna() {
        return this.warna;
    }

    public void setWarna(String warna) throws DataTidakValidException {
        this.warna = validasiTeks(warna, "Warna");
    }

    @Override
    public void tampilkanInfoBarang() {
        super.tampilkanInfoBarang();
        System.out.printf("  -> Kategori: Baju | Ukuran: %s | Warna: %s%n", this.ukuran, this.warna);
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Baju] %s | Ukuran: %s | Warna: %s",
                super.getInfoTeks(), this.ukuran, this.warna);
    }

    @Override
    public void prosesLayanan() {
        System.out.println("[Layanan Baju] " + getNama() + " siap dilipat dan dikemas dalam plastik pembungkus.");
    }

    @Override
    public void kemasBarang() {
        System.out.println("Baju " + getNama() + " sedang dikemas.");
    }

    @Override
    public void beriLabel() {
        System.out.println("Label kategori Baju dipasang pada " + getNama() + ".");
    }
}
