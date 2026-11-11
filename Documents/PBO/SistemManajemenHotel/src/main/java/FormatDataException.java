public class FormatDataException extends HotelException {
    public FormatDataException(String pesan){
        super("Format data salah: " + pesan);
    }
}