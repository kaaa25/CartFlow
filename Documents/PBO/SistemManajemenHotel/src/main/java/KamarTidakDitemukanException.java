public class KamarTidakDitemukanException extends HotelException {
    public KamarTidakDitemukanException(String kode){
        super("Kamar dengan kode: " + kode + " tidak ditemukan");
    }
}