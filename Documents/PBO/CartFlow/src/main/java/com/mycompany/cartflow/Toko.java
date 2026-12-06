package com.mycompany.cartflow;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Scanner;

public class Toko {

    public static final String FILE_DATA = "data_cartflow.dat";

    private String nama;

    private Gudang gudang;

    // AGGREGATION
    private ArrayList<Barang> daftarBarang;
    private HashMap<String, Anggota> dataAnggota;

    public Toko(String nama) {
        this.nama = nama;
        this.gudang = new Gudang("Gudang Utama", 200);
        this.daftarBarang = new ArrayList<>();
        this.dataAnggota = new LinkedHashMap<>();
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

    public void tambahBarang(Barang barang) throws DataTidakValidException {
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
            throws DataTidakValidException, DataTidakDitemukanException {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            throw new DataTidakValidException("Kata kunci tidak boleh kosong!");
        }
        String kunci = kataKunci.trim().toLowerCase();
        boolean ditemukan = false;
        for (Barang barang : daftarBarang) {
            if (barang.getNama().toLowerCase().contains(kunci)) {
                barang.tampilkanInfoBarang();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new DataTidakDitemukanException("Barang tidak ditemukan!");
        }
    }

    public void cariBarang(int harga) throws DataTidakDitemukanException {
        boolean ditemukan = false;
        for (Barang barang : daftarBarang) {
            if (barang.getHarga() == harga) {
                barang.tampilkanInfoBarang();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new DataTidakDitemukanException("Barang tidak ditemukan!");
        }
    }

    public Barang getBarang(int index) throws DataTidakDitemukanException {
        if (index < 0 || index >= daftarBarang.size()) {
            throw new DataTidakDitemukanException("Nomor barang tidak ditemukan!");
        }
        return daftarBarang.get(index);
    }

    public int getJumlahBarang() {
        return daftarBarang.size();
    }

    public long getTotalHarga() {
        long total = 0;
        for (Barang barang : daftarBarang) {
            total += barang.getTotalHarga();
        }
        return total;
    }

    public String getSemuaBarangTeks() {
        if (daftarBarang.isEmpty()) {
            return "Belum ada barang di toko.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarBarang.size(); i++) {
            sb.append(i + 1).append(". ")
                    .append(daftarBarang.get(i).getInfoTeks())
                    .append("\n");
        }
        return sb.toString();
    }

    // Pencarian real-time (Live Search) untuk KeyEvent di GUI
    public String cariBarangLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaBarangTeks();
        }
        String kunci = kataKunci.trim().toLowerCase();
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (Barang barang : daftarBarang) {
            if (barang.getNama().toLowerCase().contains(kunci)) {
                sb.append(nomor++).append(". ")
                        .append(barang.getInfoTeks())
                        .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada barang yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }

    public int getJumlahAnggota() {
        return dataAnggota.size();
    }

    public int getKapasitasGudang() {
        return gudang.getKapasitas();
    }

    public void setNama(String namaBaru) throws DataTidakValidException {
        if (namaBaru == null || namaBaru.trim().length() < 3) {
            throw new DataTidakValidException("Nama toko minimal 3 karakter!");
        }
        this.nama = namaBaru.trim();
    }

    public ArrayList<Barang> getDaftarBarang() {
        return daftarBarang;
    }

    public ArrayList<Anggota> getDaftarAnggota() {
        return new ArrayList<>(dataAnggota.values());
    }

    // Validasi aturan bisnis (keunikan ID)
    public boolean isIdTerdaftar(String id) {
        return id != null && dataAnggota.containsKey(id.trim());
    }

    public Barang cariBarangObjek(String namaBarang) throws DataTidakDitemukanException {
        for (Barang barang : daftarBarang) {
            if (barang.getNama().equalsIgnoreCase(namaBarang.trim())) {
                return barang;
            }
        }
        throw new DataTidakDitemukanException(
                "Barang dengan nama '" + namaBarang.trim() + "' tidak terdaftar di toko.");
    }

    public void hapusBarang(int index) throws DataTidakDitemukanException {
        getBarang(index);
        daftarBarang.remove(index);
        Barang.sinkronkanTotal(daftarBarang.size());
    }

    // Restock
    public void tambahStok(int index, int banyak)
            throws DataTidakValidException, DataTidakDitemukanException {
        Barang barang = getBarang(index);
        if (banyak <= 0) {
            throw new DataTidakValidException("Jumlah tambahan harus lebih dari 0!");
        }
        gudang.cekKapasitas(getTotalStok(), banyak);
        barang.setJumlah(barang.getJumlah() + banyak);
    }

    public String bacaLogTransaksiTeks() {
        File fileLog = new File(TransaksiPembelian.FILE_LOG);
        if (!fileLog.exists()) {
            return "Belum ada catatan transaksi pada " + TransaksiPembelian.FILE_LOG + ".";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                sb.append(mesinBaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }

    public void tambahAnggota(Anggota anggota) throws DataTidakValidException {
        if (anggota == null) {
            throw new DataTidakValidException("Anggota tidak boleh null!");
        }
        if (dataAnggota.containsKey(anggota.getId())) {
            throw new DataTidakValidException("ID anggota sudah terdaftar!");
        }
        dataAnggota.put(anggota.getId(), anggota);
    }

    public void ubahNamaAnggota(String id, String namaBaru)
            throws DataTidakValidException, DataTidakDitemukanException {
        Anggota anggota = getAnggota(id);
        anggota.setNama(namaBaru);
    }

    public Anggota getAnggota(String id) throws DataTidakDitemukanException {
        Anggota anggota = (id == null) ? null : dataAnggota.get(id.trim());
        if (anggota == null) {
            throw new DataTidakDitemukanException("Anggota tidak ditemukan!");
        }
        return anggota;
    }

    public void cariAnggota(String id) throws DataTidakDitemukanException {
        getAnggota(id).tampilkanInfo();
    }

    public void hapusAnggota(String id) throws DataTidakDitemukanException {
        Anggota anggota = getAnggota(id);
        dataAnggota.remove(anggota.getId());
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

    //FILE I/O

    //SERIALIZATION
    public void simpanDataKeFile() {
        try (ObjectOutputStream mesinPembeku =
                new ObjectOutputStream(new FileOutputStream(FILE_DATA))) {

            mesinPembeku.writeObject(this.daftarBarang);
            mesinPembeku.writeObject(this.dataAnggota);

            System.out.println("-> [SYSTEM LOG] Data berhasil disimpan (Serialization) ke "
                    + FILE_DATA + " | Barang: " + daftarBarang.size()
                    + ", Anggota: " + dataAnggota.size());
        } catch (IOException e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    //DESERIALIZATION
    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() {
        File fileData = new File(FILE_DATA);
        if (!fileData.exists()) {
            System.out.println("-> [SYSTEM LOG] File " + FILE_DATA + " belum ada (pertama kali dijalankan).");
            return false;
        }

        try (ObjectInputStream mesinPembangkit =
                new ObjectInputStream(new FileInputStream(fileData))) {

            ArrayList<Barang> barangMuat = (ArrayList<Barang>) mesinPembangkit.readObject();
            HashMap<String, Anggota> anggotaMuat =
                    (HashMap<String, Anggota>) mesinPembangkit.readObject();

            this.daftarBarang = barangMuat;
            this.dataAnggota = anggotaMuat;

            Barang.sinkronkanTotal(this.daftarBarang.size());

            System.out.println("-> [SYSTEM LOG] Data berhasil dimuat (Deserialization) dari "
                    + FILE_DATA + " | Barang: " + daftarBarang.size()
                    + ", Anggota: " + dataAnggota.size());
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
            return false;
        }
    }

    //FILE I/O TEKS
    public void bacaLogTransaksi() {
        System.out.println("\n--- Riwayat Log Transaksi ---");
        File fileLog = new File(TransaksiPembelian.FILE_LOG);
        if (!fileLog.exists()) {
            System.out.println("Belum ada log transaksi.");
            return;
        }
        try (Scanner mesinBaca = new Scanner(fileLog)) {
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log.");
        }
    }
}
