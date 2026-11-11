import java.io.Serializable;

public abstract class Kamar implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String kode;
    private String nama;
    private int stok;
    
    public Kamar(String kode, String nama, int stok){
        this.kode = kode;
        this.nama = nama;
        this.stok = stok;
    }
    public String getKode(){ return kode; }
    public String getNama(){ return nama; }
    public int getStok() { return stok; }
    
    public void kurangiStok(int jumlah) throws StokKamarHabisException{
        if (jumlah > stok){
            throw new StokKamarHabisException(nama, jumlah, stok);
        }
        stok -= jumlah;
    }
    
    //Polymorphism
    public abstract double getHargaPerMalam();
    public abstract String getKategori();
    
    public double hitungBiaya(int jumlahMalam){
        return getHargaPerMalam() * jumlahMalam;
    }
}