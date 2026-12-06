package com.mycompany.cartflow;

import java.io.Serializable;

public class Anggota implements Serializable {

    private static final long serialVersionUID = 1L;

    private String id;
    private String nama;
    private String email;

    public Anggota(String id, String nama) throws DataTidakValidException {
        this(id, nama, null);
    }

    public Anggota(String id, String nama, String email) throws DataTidakValidException {
        if (id == null || id.trim().isEmpty()) {
            throw new DataTidakValidException("ID tidak boleh kosong!");
        }
        this.id = id.trim();
        setNama(nama);
        setEmail(email);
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

    public String getEmail() {
        return (email == null || email.isBlank()) ? "-" : email;
    }

    public void setEmail(String email) {
        this.email = (email == null) ? null : email.trim();
    }

    public void tampilkanInfo() {
        System.out.println("ID: " + id + " | Nama: " + nama + " | Email: " + getEmail());
    }

    public String getInfoTeks() {
        return id + " - " + nama + " (" + getEmail() + ")";
    }
}
