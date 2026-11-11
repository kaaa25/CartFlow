public class Customer extends User {
    private static final long serialVersionUID = 1L;
    
    public Customer(String id, String nama){
        super(id, nama);
    }
    
    @Override
    public String getTipe(){
        return "Customer Hotel";
    }
}