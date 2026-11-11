public class CustomerTidakDitemukanException extends HotelException {
    public CustomerTidakDitemukanException(String id){
        super("Customer dengan ID: " + id + " tidak ditemukan");
    }
}