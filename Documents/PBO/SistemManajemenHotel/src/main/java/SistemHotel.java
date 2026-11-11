import java.io.*;
import java.util.*;

public class SistemHotel implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String namaHotel;
    private Map<String, Customer> daftarCustomer = new LinkedHashMap<>();
    private Map<String, Kamar> daftarKamar = new LinkedHashMap<>();
    private ArrayList<Transaksi> logTransaksi = new ArrayList<>();

    public SistemHotel(String namaHotel){
        this.namaHotel = namaHotel;
        tambahKamar("OBJ-D", "VIP Room", 5);
        tambahKamar("OBJ-E", "Private Room", 3);
    }
    
    public void tambahCustomer(String id, String nama){
        daftarCustomer.put(id, new Customer(id, nama));
    }
    
    public void tambahKamar(String kode, String nama, int stok){
        Kamar k;
        if(nama.contains("VIP")){
            k = new VIPRoom(kode, nama, stok);
        } else if (nama.contains("Private")){
            k = new PrivateRoom(kode, nama, stok);
        } else if(nama.contains("SuiteRoom")){
            k = new SuiteRoom(kode,nama, stok);
        } else if (nama.contains("Reguler")){
            k = new RegulerRoom(kode, nama, stok);
        }else{
            k = new StandarRoom(kode, nama, stok);
        }
        daftarKamar.put(kode, k);
    }
    
    //Membaca File & Parsing
    public void jalankanTransaksiDariFile(String namaFile) throws Exception{
        try (BufferedReader br = new BufferedReader(new FileReader(namaFile))) {
            String baris;
            int nomor = 0;
            while ((baris = br.readLine()) != null) {
                nomor++;
                baris = baris.trim();
                if (baris.isEmpty()) continue;

                try {
                    prosesBaris(baris);
                    System.out.println("[OK]    Baris " + nomor + " berhasil diproses");
                } catch (HotelException e) {
                    System.out.println("[GAGAL] Baris " + nomor + ": " + e.getMessage());
                }
            }
        }
    }

    private void prosesBaris(String baris) throws HotelException {
        //Format: ID-ACT-01/KD-OBJ-A/JML-3/
        Map<String, String> data = new HashMap<>();
        for (String bagian : baris.split("/")) {
            bagian = bagian.trim();
            if (bagian.isEmpty()) continue;
            int idx = bagian.indexOf('-');     
            if (idx < 0) {
                throw new FormatDataException("bagian '" + bagian + "' tidak valid");
            }
            data.put(bagian.substring(0, idx).trim(), bagian.substring(idx + 1).trim());
        }
        String idCustomer = data.get("ID");
        String kodeKamar = data.get("KD");
        String jmlStr = data.get("JML");
        if (idCustomer == null || kodeKamar == null || jmlStr == null) {
            throw new FormatDataException("field ID/KD/JML tidak lengkap");
        }

        int jumlah;
        try {
            jumlah = Integer.parseInt(jmlStr);
        } catch (NumberFormatException e) {
            throw new FormatDataException("JML '" + jmlStr + "' bukan angka");
        }
        if (jumlah <= 0) {
            throw new FormatDataException("JML harus lebih dari 0");
        }

        Customer customer= daftarCustomer.get(idCustomer);
        if (customer == null) throw new CustomerTidakDitemukanException(idCustomer);

        Kamar kamar = daftarKamar.get(kodeKamar);
        if (kamar == null) throw new KamarTidakDitemukanException(kodeKamar);

        kamar.kurangiStok(jumlah);
        double total = kamar.hitungBiaya(jumlah);
        logTransaksi.add(new Transaksi(customer, kamar, jumlah, total));
    }

    //Laporan Akhir
    public void simpanLaporanAkhir() {
        // 1. Object Serialization -> snapshot.obj
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("snapshot.obj"))) {
            oos.writeObject(this);
            System.out.println("[INFO] Serialisasi berhasil -> snapshot.obj");
        } catch (IOException e) {
            System.out.println("[ERROR] Serialisasi gagal: " + e.getMessage());
        }

        //File I/O
        try (FileWriter fw = new FileWriter("laporan.txt")) {
            fw.write("=== LAPORAN DAFTAR KUNCI (ID SAJA) - " + namaHotel + " ===\n");
            fw.write("\nDaftar ID Customer:\n");
            int no = 1;
            for (String id : daftarCustomer.keySet()) {
                fw.write(no++ + ". " + id + "\n");
            }

            fw.write("\nDaftar Kode Kamar:\n");
            no = 1;
            for (String kode : daftarKamar.keySet()) {
                fw.write(no++ + ". " + kode + "\n");
            }

            System.out.println("[INFO] Laporan teks berhasil -> laporan.txt");
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menulis laporan: " + e.getMessage());
        }
    }
}