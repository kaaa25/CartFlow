package com.mycompany.cartflow;

import java.io.Serializable;

// WAJIB implements Serializable agar objek bisa disimpan ke file .dat
public class Anggota implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String nama;

    public Anggota(String id, String nama) throws DataTidakValidException {
        if (id == null || id.trim().isEmpty()) {
            throw new DataTidakValidException("ID tidak boleh kosong!");
        }
        this.id = id.trim();
        setNama(nama);
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) throws DataTidakValidException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new DataTidakValidException("Nama tidak boleh kosong!");
        }
        this.nama = nama.trim();
    }

    public void tampilkanInfo() {
        System.out.println("ID: " + id + " | Nama: " + nama);
    }
}