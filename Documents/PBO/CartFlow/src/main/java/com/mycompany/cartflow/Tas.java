package com.mycompany.cartflow;

// Subclass 4 (Tas)
public class Tas extends Barang implements DapatDikemas, BisaDiberiLabel {

    private static final long serialVersionUID = 1L;

    private String bahan;
    private int kapasitasLiter;

    public Tas(String nama, int harga, int jumlah, String bahan, int kapasitasLiter)
            throws DataTidakValidException {
        super(nama, harga, jumlah);
        setBahan(bahan);
        setKapasitasLiter(kapasitasLiter);
    }

    public String getBahan() {
        return this.bahan;
    }

    public void setBahan(String bahan) throws DataTidakValidException {
        this.bahan = validasiTeks(bahan, "Bahan tas");
    }

    public int getKapasitasLiter() {
        return this.kapasitasLiter;
    }

    public void setKapasitasLiter(int kapasitasLiter) throws DataTidakValidException {
        this.kapasitasLiter = validasiPositif(kapasitasLiter, "Kapasitas tas");
    }

    @Override
    public void tampilkanInfoBarang() {
        super.tampilkanInfoBarang();
        System.out.printf("  -> Kategori: Tas | Bahan: %s | Kapasitas: %d Liter%n", this.bahan, this.kapasitasLiter);
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Tas] %s | Bahan: %s | Kapasitas: %d Liter",
                super.getInfoTeks(), this.bahan, this.kapasitasLiter);
    }

    @Override
    public void prosesLayanan() {
        System.out.println("[Layanan Tas] " + getNama() + " dilapisi dustbag pelindung debu.");
    }

    @Override
    public void kemasBarang() {
        System.out.println("Tas " + getNama() + " sedang dikemas.");
    }

    @Override
    public void beriLabel() {
        System.out.println("Label kategori Tas dipasang pada " + getNama() + ".");
    }
}
