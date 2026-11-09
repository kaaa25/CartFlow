package com.mycompany.cartflow;
 
import java.util.ArrayList;
import java.util.HashMap;

public class Toko {
 
    private String nama;

    // COMPOSITION
    private Gudang gudang;
 
    // AGGREGATION
    private ArrayList<Barang> daftarBarang;
    private HashMap<String, Anggota> dataAnggota;
 
    public Toko(String nama) {
        this.nama = nama;

        this.gudang = new Gudang("Gudang Utama", 200);
 
        this.daftarBarang = new ArrayList<>();
        this.dataAnggota = new HashMap<>();
    }
    public String getNama() {
        return nama;
    }
    public void bukaToko() {
        System.out.println("\n=====================================");
        System.out.println("  " + nama + " TELAH DIBUKA");
        System.out.println("=====================================");
        gudang.bukaGudang(getTotalStok());
    }
    public int getTotalStok() {
        int total = 0;
        for (Barang barang : daftarBarang) {
            total += barang.getJumlah();
        }
        return total;
    }
    public void tambahBarang(Barang barang)throws DataTidakValidException {
 
        if (barang == null) {
            throw new DataTidakValidException("Barang tidak boleh null!");
        }
        gudang.cekKapasitas(getTotalStok(), barang.getJumlah());
 
        daftarBarang.add(barang);
    }
    public void lihatSemuaBarang() {
        System.out.println("\n===== DAFTAR BARANG =====");
        if (daftarBarang.isEmpty()) {
            System.out.println("Belum ada barang.");
            return;
        }
        for (int i = 0; i < daftarBarang.size(); i++) {
            System.out.println("\nBarang ke-" + (i + 1));
            daftarBarang.get(i).tampilkanInfoBarang();
        }
    }
    public void cariBarang(String kataKunci)
            throws DataTidakDitemukanException {
        boolean ditemukan = false;
        for (Barang barang : daftarBarang) {
            if (barang.getNama().toLowerCase()
                    .contains(kataKunci.toLowerCase())) {
                barang.tampilkanInfoBarang();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new DataTidakDitemukanException("Barang tidak ditemukan!");
        }
    }
    public void cariBarang(int harga)
            throws DataTidakDitemukanException {
        boolean ditemukan = false;
        for (Barang barang : daftarBarang) {
            if (barang.getHargaBarang() == harga) {
                barang.tampilkanInfoBarang();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new DataTidakDitemukanException("Barang tidak ditemukan!");
        }
    }
    public Barang getBarang(int index)throws DataTidakDitemukanException {
        if (index < 0 || index >= daftarBarang.size()) {
            throw new DataTidakDitemukanException("Nomor barang tidak ditemukan!");
        }
        return daftarBarang.get(index);
    }
    public int getJumlahBarang() {
        return daftarBarang.size();
    }
    public int getTotalHarga() {
        int total = 0;
        for (Barang barang : daftarBarang) {
            total += barang.getTotalHarga();
        }
        return total;
    }

    public void tambahAnggota(Anggota anggota)throws DataTidakValidException {
        if (anggota == null) {
            throw new DataTidakValidException("Anggota tidak boleh null!");
        }
        if (anggota.getId().trim().isEmpty()
                || anggota.getNama().trim().isEmpty()) {
            throw new DataTidakValidException("ID dan nama tidak boleh kosong!");
        }
        if (dataAnggota.containsKey(anggota.getId())) {
            throw new DataTidakValidException("ID anggota sudah terdaftar!");
        }
        dataAnggota.put(anggota.getId(), anggota);
    }
    public void ubahNamaAnggota(String id, String namaBaru)
            throws DataTidakValidException, DataTidakDitemukanException {
        Anggota anggota = getAnggota(id);
        if (namaBaru.trim().isEmpty()) {
            throw new DataTidakValidException("Nama tidak boleh kosong!");
        }
        anggota.setNama(namaBaru);
    }
    public Anggota getAnggota(String id)
            throws DataTidakDitemukanException {
        if (!dataAnggota.containsKey(id)) {
            throw new DataTidakDitemukanException("Anggota tidak ditemukan!");
        }
        return dataAnggota.get(id);
    }
    public void cariAnggota(String id)
            throws DataTidakDitemukanException {
        getAnggota(id).tampilkanInfo();
    }
    public void hapusAnggota(String id)
            throws DataTidakDitemukanException {
        if (!dataAnggota.containsKey(id)) {
            throw new DataTidakDitemukanException("Anggota tidak ditemukan!");
        }
        dataAnggota.remove(id);
    }
    public void lihatSemuaAnggota() {
        System.out.println("\n===== DAFTAR ANGGOTA =====");
        if (dataAnggota.isEmpty()) {
            System.out.println("Belum ada anggota.");
            return;
        }
        System.out.println("Jumlah anggota: " + dataAnggota.size());
        for (Anggota anggota : dataAnggota.values()) {
            anggota.tampilkanInfo();
        }
    }
}