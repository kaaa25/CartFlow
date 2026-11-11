public class PrivateRoom extends Kamar {
    private static final long serialVersionUID = 1L;

    public PrivateRoom(String kode, String nama, int stok) {
        super(kode, nama, stok);
    }

    @Override
    public double getHargaPerMalam() { return 3500000; }

    @Override
    public String getKategori() { return "Private"; }

    @Override
    public double hitungBiaya(int jumlahMalam) {
        double biaya = super.hitungBiaya(jumlahMalam);
        if (jumlahMalam >= 3) {
            biaya = biaya * 0.95;            //Diskon 5% jika menginap 3 malam atau lebih
        }
        return biaya;
    }
}