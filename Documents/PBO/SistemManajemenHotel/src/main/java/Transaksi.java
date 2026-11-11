import java.io.Serializable;

public class Transaksi implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Customer customer;
    private Kamar kamar;
    private int jumlah;
    private double total;
    
    public Transaksi(Customer customer, Kamar kamar, int jumlah, double total){
        this.customer = customer;
        this.kamar = kamar;
        this.jumlah = jumlah;
        this.total = total;
    }
    
    public Customer getCustomer() { return customer; }
    public Kamar getkamar() { return kamar; }
    public int getJumlah() { return jumlah; }
    public double getTotal() { return total; }
}
