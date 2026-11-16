package com.mycompany.cartflow;

public class Gudang {

    private final String nama;
    private final int kapasitas;

    public Gudang(String nama, int kapasitas) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama gudang tidak boleh kosong!");
        }
        if (kapasitas <= 0) {
            throw new IllegalArgumentException("Kapasitas gudang harus lebih dari 0!");
        }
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
                    + Math.max(0, kapasitas - stokSekarang) + " unit.");
        }
    }

    public void bukaGudang(int stokSekarang) {
        System.out.println("[GUDANG] " + nama + " telah dibuka.");
        System.out.println("         Kapasitas : " + kapasitas + " unit");
        System.out.println("         Terisi    : " + stokSekarang + " unit");
        System.out.println("         Sisa      : " + Math.max(0, kapasitas - stokSekarang) + " unit");
    }
}