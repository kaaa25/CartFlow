package com.mycompany.cartflow;

public class Gudang {
    private String nama;
    private int kapasitas;
 
    public Gudang(String nama, int kapasitas) {
        this.nama = nama;
        this.kapasitas = kapasitas;
    }
 
    public String getNama() {
        return nama;
    }
    public int getKapasitas() {
        return kapasitas;
    }
    public void cekKapasitas(int stokSekarang, int tambahan)
            throws DataTidakValidException {
 
        if (stokSekarang + tambahan > kapasitas) {
            throw new DataTidakValidException(
                    "Kapasitas gudang tidak cukup! Sisa ruang: "
                    + (kapasitas - stokSekarang) + " unit.");
        }
    }
    public void bukaGudang(int stokSekarang) {
        System.out.println("[GUDANG] " + nama + " telah dibuka.");
        System.out.println("         Kapasitas : " + kapasitas + " unit");
        System.out.println("         Terisi    : " + stokSekarang + " unit");
        System.out.println("         Sisa      : " + (kapasitas - stokSekarang) + " unit");
    }
}