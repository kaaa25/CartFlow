public class StandarRoom extends Kamar {
    private static final long serialVersionUID = 1L;
    
    public StandarRoom(String kode, String nama, int stok){
        super(kode, nama, stok);
    }
    
    @Override
    public double getHargaPerMalam() { return 250000; }
    
    @Override
    public String getKategori() { return "Ekonomis"; }
}