public class VIPRoom extends Kamar {
    private static final long serialVersionUID = 1L;

    public VIPRoom(String kode, String nama, int stok) {
        super(kode, nama, stok);
    }

    @Override
    public double getHargaPerMalam() { return 2500000; }

    @Override
    public String getKategori() { return "VIP"; }

    @Override
    public double hitungBiaya(int jumlahMalam) {
        return super.hitungBiaya(jumlahMalam) * 1.15;           //VIP kena service charge sebesar 15%
    }
}