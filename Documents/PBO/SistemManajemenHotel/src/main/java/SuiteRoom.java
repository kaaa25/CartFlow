public class SuiteRoom extends Kamar{
    private static final long serialVersionUID = 1L;
    
    public SuiteRoom(String kode, String nama, int stok){
        super(kode, nama, stok);
    }
    
    @Override
    public double getHargaPerMalam() { return 1500000; }
    
    @Override
    public  String getKategori() { return "Premium"; }
    
    @Override
    public double hitungBiaya(int jumlahMalam){
        return super.hitungBiaya(jumlahMalam) * 1.10;       //Suite kena service charger sebesar 10%
    }
}