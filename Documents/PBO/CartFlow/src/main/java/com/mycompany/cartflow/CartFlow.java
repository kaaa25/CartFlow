package com.mycompany.cartflow;

import java.util.Scanner;

public class CartFlow {

    public static int inputAngka(Scanner sc) throws DataTidakValidException {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new DataTidakValidException("Input harus berupa angka!");
        }
    }

    // Membaca teks dan langsung memastikan tidak kosong
    public static String inputTeks(Scanner sc, String label) throws DataTidakValidException {
        System.out.print(label);
        String teks = sc.nextLine().trim();
        if (teks.isEmpty()) {
            throw new DataTidakValidException(label.replace(":", "").trim() + " tidak boleh kosong!");
        }
        return teks;
    }

    public static int inputAngka(Scanner sc, String label) throws DataTidakValidException {
        System.out.print(label);
        return inputAngka(sc);
    }

    // Aggregation
    public static void tambahBarang(Scanner sc, Toko toko) throws DataTidakValidException {

        System.out.println("\n========== TAMBAH BARANG ==========");

        String nama = inputTeks(sc, "Nama Barang: ");
        int harga = inputAngka(sc, "Harga Barang: Rp");
        int jumlah = inputAngka(sc, "Jumlah Barang: ");

        if (harga <= 0 || jumlah <= 0) {
            throw new DataTidakValidException("Harga dan jumlah harus lebih dari 0!");
        }

        System.out.println("\nPilih Kategori:");
        System.out.println("1. Baju");
        System.out.println("2. Celana");
        System.out.println("3. Sepatu");
        System.out.println("4. Tas");
        System.out.println("5. Aksesoris");

        int kategori = inputAngka(sc, "Pilih Kategori: ");

        switch (kategori) {
            case 1: {
                String ukuran = inputTeks(sc, "Ukuran Baju: ");
                String warna = inputTeks(sc, "Warna: ");
                toko.tambahBarang(new Baju(nama, harga, jumlah, ukuran, warna));
                break;
            }
            case 2: {
                int ukuranCelana = inputAngka(sc, "Ukuran Celana: ");
                String model = inputTeks(sc, "Model Celana: ");
                toko.tambahBarang(new Celana(nama, harga, jumlah, ukuranCelana, model));
                break;
            }
            case 3: {
                int ukuranSepatu = inputAngka(sc, "Ukuran Sepatu: ");
                String merek = inputTeks(sc, "Merek Sepatu: ");
                toko.tambahBarang(new Sepatu(nama, harga, jumlah, ukuranSepatu, merek));
                break;
            }
            case 4: {
                String bahan = inputTeks(sc, "Bahan Tas: ");
                int kapasitas = inputAngka(sc, "Kapasitas Tas (Liter): ");
                toko.tambahBarang(new Tas(nama, harga, jumlah, bahan, kapasitas));
                break;
            }
            case 5: {
                String jenis = inputTeks(sc, "Jenis Aksesoris: ");
                toko.tambahBarang(new Aksesoris(nama, harga, jumlah, jenis));
                break;
            }
            default:
                throw new DataTidakValidException("Kategori tidak valid!");
        }

        System.out.println("Barang berhasil ditambahkan!");
    }

    // Mengelola data anggota
    public static void kelolaAnggota(Scanner sc, Toko toko) {

        boolean kembali = false;

        while (!kembali) {
            try {
                System.out.println("\n===== KELOLA DATA ANGGOTA =====");
                System.out.println("1. Tambah Anggota");
                System.out.println("2. Ubah Anggota");
                System.out.println("3. Cari Anggota");
                System.out.println("4. Hapus Anggota");
                System.out.println("5. Tampilkan Semua Anggota");
                System.out.println("6. Kembali");

                int menuA = inputAngka(sc, "Pilih Menu: ");

                String id;
                String nama;

                switch (menuA) {
                    case 1:
                        id = inputTeks(sc, "Masukkan ID/NPM: ");
                        nama = inputTeks(sc, "Nama Anggota: ");
                        // Aggregation: Anggota dibuat di luar Toko, lalu dimasukkan
                        toko.tambahAnggota(new Anggota(id, nama));
                        System.out.println("Anggota berhasil ditambahkan!");
                        break;

                    case 2:
                        id = inputTeks(sc, "Masukkan ID/NPM: ");
                        toko.getAnggota(id); // cek keberadaan dulu
                        nama = inputTeks(sc, "Nama Baru: ");
                        toko.ubahNamaAnggota(id, nama);
                        System.out.println("Data anggota berhasil diubah!");
                        break;

                    case 3:
                        id = inputTeks(sc, "Masukkan ID/NPM: ");
                        toko.cariAnggota(id);
                        break;

                    case 4:
                        id = inputTeks(sc, "Masukkan ID/NPM: ");
                        toko.hapusAnggota(id);
                        System.out.println("Anggota berhasil dihapus!");
                        break;

                    case 5:
                        toko.lihatSemuaAnggota();
                        break;

                    case 6:
                        kembali = true;
                        break;

                    default:
                        throw new DataTidakValidException("Pilihan menu tidak valid!");
                }
            } catch (DataTidakValidException e) {
                System.out.println("\nERROR DATA TIDAK VALID: " + e.getMessage());
            } catch (DataTidakDitemukanException e) {
                System.out.println("\nERROR DATA TIDAK DITEMUKAN: " + e.getMessage());
            }
        }
    }

    // Transaksi
    public static void menuTransaksi(Scanner sc, Toko toko)
            throws DataTidakValidException, DataTidakDitemukanException {

        System.out.println("\n===== TRANSAKSI PEMBELIAN =====");

        if (toko.getJumlahBarang() == 0) {
            throw new DataTidakDitemukanException("Belum ada barang untuk dibeli!");
        }

        String id = inputTeks(sc, "Masukkan ID/NPM Anggota: ");
        Anggota pembeli = toko.getAnggota(id);

        System.out.println("\nHalo, " + pembeli.getNama() + "! Pilih barang yang ingin dibeli:");
        toko.lihatSemuaBarang();

        int nomor = inputAngka(sc, "\nPilih nomor barang: ");
        Barang itemBeli = toko.getBarang(nomor - 1);

        int jumlah = inputAngka(sc, "Jumlah yang dibeli: ");

        TransaksiPembelian.prosesBeli(pembeli, itemBeli, jumlah);
    }

    // Data awal: 5 barang dan 3 anggota (hanya dipakai kalau belum ada file data)
    public static void isiDataAwal(Toko toko) {
        try {
            toko.tambahBarang(new Baju("Kemeja Flanel", 150000, 10, "L", "Merah"));
            toko.tambahBarang(new Celana("Celana Chino", 200000, 8, 32, "Slim Fit"));
            toko.tambahBarang(new Sepatu("Sneakers Putih", 350000, 5, 42, "Nike"));
            toko.tambahBarang(new Tas("Tas Ransel", 250000, 6, "Kanvas", 20));
            toko.tambahBarang(new Aksesoris("Topi Baseball", 75000, 15, "Topi"));

            toko.tambahAnggota(new Anggota("23001", "Revan"));
            toko.tambahAnggota(new Anggota("23002", "Ika"));
            toko.tambahAnggota(new Anggota("23003", "Nadia"));
            System.out.println("-> [SYSTEM LOG] Data awal (5 barang, 3 anggota) berhasil dibuat.");
        } catch (DataTidakValidException e) {
            System.out.println("Gagal mengisi data awal: " + e.getMessage());
        }
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        Toko toko = new Toko("CartFlow Fashion Store");

        System.out.println("=================================");
        System.out.println("         SELAMAT DATANG");
        System.out.println("     CARTFLOW FASHION STORE");
        System.out.println("=================================");

        // DESERIALIZATION otomatis saat program dimulai; data awal hanya kalau belum ada file
        boolean berhasilMuat = toko.muatDataDariFile();
        if (!berhasilMuat || toko.getJumlahBarang() == 0) {
            isiDataAwal(toko);
        }

        toko.bukaToko();

        boolean isRunning = true;

        while (isRunning) {
            try {
                System.out.println("\n========== MENU UTAMA ==========");
                System.out.println("1. Tambah Barang");
                System.out.println("2. Lihat Daftar Barang");
                System.out.println("3. Lihat Jumlah Barang");
                System.out.println("4. Lihat Total Harga");
                System.out.println("5. Cari Barang");
                System.out.println("6. Simulasi Layanan Barang");
                System.out.println("7. Kelola Data Anggota");
                System.out.println("8. Info Toko (Gudang)");
                System.out.println("9. Transaksi Pembelian");
                System.out.println("10. Baca File Log Transaksi (File I/O Teks)");
                System.out.println("11. Simpan Data ke File (Serialization)");
                System.out.println("12. Muat Data dari File (Deserialization)");
                System.out.println("13. Simpan & Keluar");

                int pilihan = inputAngka(sc, "Pilih Menu: ");

                switch (pilihan) {
                    case 1:
                        tambahBarang(sc, toko);
                        break;

                    case 2:
                        toko.lihatSemuaBarang();
                        break;

                    case 3:
                        System.out.println("\n===== JUMLAH BARANG =====");
                        System.out.println("Jumlah jenis barang: " + toko.getJumlahBarang());
                        System.out.println("Total objek barang dibuat: "
                                + Barang.getTotalBarangBerhasilDibuat());
                        break;

                    case 4:
                        System.out.println("\nTotal Harga: Rp" + toko.getTotalHarga());
                        break;

                    case 5: {
                        System.out.println("\n===== CARI BARANG =====");
                        System.out.println("1. Berdasarkan Nama");
                        System.out.println("2. Berdasarkan Harga");

                        int cari = inputAngka(sc, "Pilih: ");

                        if (cari == 1) {
                            System.out.print("Nama Barang: ");
                            toko.cariBarang(sc.nextLine());
                        } else if (cari == 2) {
                            toko.cariBarang(inputAngka(sc, "Harga Barang: "));
                        } else {
                            throw new DataTidakValidException("Pilihan pencarian tidak valid!");
                        }
                        break;
                    }

                    case 6:
                        if (toko.getJumlahBarang() == 0) {
                            throw new DataTidakDitemukanException("Belum ada barang untuk diproses!");
                        }
                        for (int i = 0; i < toko.getJumlahBarang(); i++) {
                            Barang barang = toko.getBarang(i);
                            barang.prosesLayanan();
                            if (barang instanceof DapatDikemas) {
                                ((DapatDikemas) barang).kemasBarang();
                            }
                            if (barang instanceof BisaDiberiLabel) {
                                ((BisaDiberiLabel) barang).beriLabel();
                            }
                        }
                        break;

                    case 7:
                        kelolaAnggota(sc, toko);
                        break;

                    case 8:
                        toko.bukaToko();
                        break;

                    case 9:
                        menuTransaksi(sc, toko);
                        break;

                    case 10:
                        toko.bacaLogTransaksi();
                        break;

                    case 11:
                        toko.simpanDataKeFile();
                        break;

                    case 12:
                        toko.muatDataDariFile();
                        break;

                    case 13:
                        System.out.println("Menyimpan sesi sebelum keluar...");
                        toko.simpanDataKeFile();
                        System.out.println("Terima kasih telah menggunakan CartFlow!");
                        isRunning = false;
                        break;

                    default:
                        throw new DataTidakValidException("Pilihan menu tidak valid!");
                }
            } catch (DataTidakValidException e) {
                System.out.println("\nERROR DATA TIDAK VALID: " + e.getMessage());
            } catch (DataTidakDitemukanException e) {
                System.out.println("\nERROR DATA TIDAK DITEMUKAN: " + e.getMessage());
            }
        }
        sc.close();
    }
}