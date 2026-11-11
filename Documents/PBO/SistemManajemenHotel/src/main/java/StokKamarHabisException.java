public class StokKamarHabisException extends HotelException {
    public StokKamarHabisException(String namaKamar, int diminta, int sisa) {
        super("Stok " + namaKamar + " tidak cukup (diminta " + diminta + ", sisa " + sisa + ")");
    }
}