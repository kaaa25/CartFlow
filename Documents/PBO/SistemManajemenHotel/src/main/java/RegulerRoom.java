public class RegulerRoom extends Kamar {
    private static final long serialVersionUID = 1L;
    
    public RegulerRoom(String kode, String nama, int stok){
        super(kode, nama, stok);
    }
    
    @Override
    public double getHargaPerMalam() { return 500000; }
    
    @Override
    public String getKategori() { return "Reguler"; }
}