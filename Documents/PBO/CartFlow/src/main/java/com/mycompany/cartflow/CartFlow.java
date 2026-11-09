package com.mycompany.cartflow;

import java.util.Scanner;
import com.mycompany.DapatDikemas;

public class CartFlow {

    public static int inputAngka(Scanner sc)
            throws DataTidakValidException {
        try {
            return Integer.parseInt(sc.nextLine());
        } catch (NumberFormatException e) {
            throw new DataTidakValidException("Input harus berupa angka!");
        }
    }

    // Menambahkan barang: objek dibuat di sini (di luar Toko), lalu dimasukkan ke Toko (Aggregation)
    public static void tambahBarang(Scanner sc, Toko toko)
            throws DataTidakValidException {

        System.out.println("\n========== TAMBAH BARANG ==========");

        System.out.print("Nama Barang: ");
        String nama = sc.nextLine();
        if (nama.trim().isEmpty()) {
            throw new DataTidakValidException("Nama barang tidak boleh kosong!");
        }

        System.out.print("Harga Barang: Rp");
        int harga = inputAngka(sc);

        System.out.print("Jumlah Barang: ");
        int jumlah = inputAngka(sc);

        if (harga <= 0 || jumlah <= 0) {
            throw new DataTidakValidException("Harga dan jumlah harus lebih dari 0!");
        }

        System.out.println("\nPilih Kategori:");
        System.out.println("1. Baju");
        System.out.println("2. Celana");
        System.out.println("3. Sepatu");
        System.out.println("4. Tas");
        System.out.println("5. Aksesoris");

        System.out.print("Pilih Kategori: ");
        int kategori = inputAngka(sc);

        switch (kategori) {
            case 1: {
                System.out.print("Ukuran Baju: ");
                String ukuran = sc.nextLine();
                System.out.print("Warna: ");
                String warna = sc.nextLine();
                toko.tambahBarang(new Baju(nama, harga, jumlah, ukuran, warna));
                break;
            }
            case 2: {
                System.out.print("Ukuran Celana: ");
                int ukuranCelana = inputAngka(sc);
                System.out.print("Model Celana: ");
                String model = sc.nextLine();
                toko.tambahBarang(new Celana(nama, harga, jumlah, ukuranCelana, model));
                break;
            }
            case 3: {
                System.out.print("Ukuran Sepatu: ");
                int ukuranSepatu = inputAngka(sc);
                System.out.print("Merek Sepatu: ");
                String merek = sc.nextLine();
                toko.tambahBarang(new Sepatu(nama, harga, jumlah, ukuranSepatu, merek));
                break;
            }
            case 4: {
                System.out.print("Bahan Tas: ");
                String bahan = sc.nextLine();
                System.out.print("Kapasitas Tas: ");
                int kapasitas = inputAngka(sc);
                toko.tambahBarang(new Tas(nama, harga, jumlah, bahan, kapasitas));
                break;
            }
            case 5: {
                System.out.print("Jenis Aksesoris: ");
                String jenis = sc.nextLine();
                toko.tambahBarang(new Aksesoris(nama, harga, jumlah, jenis));
                break;
            }
            default:
                throw new DataTidakValidException("Kategori tidak valid!");
        }

        System.out.println("Barang berhasil ditambahkan!");
    }

    // Mengelola data anggota (pengelolaan HashMap didelegasikan ke Toko)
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

                System.out.print("Pilih Menu: ");
                int menuA = inputAngka(sc);

                String id;
                String nama;

                switch (menuA) {
                    case 1:
                        System.out.print("Masukkan ID/NPM: ");
                        id = sc.nextLine();
                        System.out.print("Nama Anggota: ");
                        nama = sc.nextLine();

                        if (id.trim().isEmpty() || nama.trim().isEmpty()) {
                            throw new DataTidakValidException("ID dan nama tidak boleh kosong!");
                        }

                        // Objek Anggota dibuat DI LUAR Toko, lalu disuntikkan (Aggregation)
                        toko.tambahAnggota(new Anggota(id, nama));
                        System.out.println("Anggota berhasil ditambahkan!");
                        break;

                    case 2:
                        System.out.print("Masukkan ID/NPM: ");
                        id = sc.nextLine();
                        toko.getAnggota(id); // cek keberadaan dulu
                        System.out.print("Nama Baru: ");
                        nama = sc.nextLine();
                        if (nama.trim().isEmpty()) {
                            throw new DataTidakValidException("Nama tidak boleh kosong!");
                        }
                        toko.ubahNamaAnggota(id, nama);
                        System.out.println("Data anggota berhasil diubah!");
                        break;

                    case 3:
                        System.out.print("Masukkan ID/NPM: ");
                        id = sc.nextLine();
                        toko.cariAnggota(id);
                        break;

                    case 4:
                        System.out.print("Masukkan ID/NPM: ");
                        id = sc.nextLine();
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

    // Menu transaksi (ASSOCIATION): Anggota + Barang diteruskan ke TransaksiPembelian
    public static void menuTransaksi(Scanner sc, Toko toko)
            throws DataTidakValidException, DataTidakDitemukanException {

        System.out.println("\n===== TRANSAKSI PEMBELIAN =====");

        if (toko.getJumlahBarang() == 0) {
            throw new DataTidakDitemukanException("Belum ada barang untuk dibeli!");
        }

        System.out.print("Masukkan ID/NPM Anggota: ");
        String id = sc.nextLine();
        Anggota pembeli = toko.getAnggota(id);

        System.out.println("\nHalo, " + pembeli.getNama() + "! Pilih barang yang ingin dibeli:");
        toko.lihatSemuaBarang();

        System.out.print("\nPilih nomor barang: ");
        int nomor = inputAngka(sc);

        Barang itemBeli = toko.getBarang(nomor - 1);

        System.out.print("Jumlah yang dibeli: ");
        int jumlah = inputAngka(sc);

        // ASSOCIATION: Anggota dan Barang hanya diteruskan sebagai parameter
        TransaksiPembelian.prosesBeli(pembeli, itemBeli, jumlah);
    }

    // Data awal: 5 barang dan 3 anggota
    public static void isiDataAwal(Toko toko) {
        try {
            toko.tambahBarang(new Baju("Kemeja Flanel", 150000, 10, "L", "Merah"));
            toko.tambahBarang(new Celana("Celana Chino", 200000, 8, 32, "Slim Fit"));
            toko.tambahBarang(new Sepatu("Sneakers Putih", 350000, 5, 42, "Nike"));
            toko.tambahBarang(new Tas("Tas Ransel", 250000, 6, "Kanvas", 20));
            toko.tambahBarang(new Aksesoris("Topi Baseball", 75000, 15, "Topi"));

            // Objek Anggota dibuat di luar, lalu dimasukkan ke Toko
            toko.tambahAnggota(new Anggota("23001", "Revan"));
            toko.tambahAnggota(new Anggota("23002", "Ika"));
            toko.tambahAnggota(new Anggota("23003", "Nadia"));
        } catch (Exception e) {
            System.out.println("Gagal mengisi data awal: " + e.getMessage());
        }
    }

    // PROGRAM MAIN
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        // Class induk pengelola (Composition: Gudang dibuat di dalam constructor-nya)
        Toko toko = new Toko("CartFlow Fashion Store");
        isiDataAwal(toko);

        boolean isRunning = true;

        System.out.println("=================================");
        System.out.println("         SELAMAT DATANG");
        System.out.println("     CARTFLOW FASHION STORE");
        System.out.println("=================================");

        toko.bukaToko();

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
                System.out.println("10. Keluar");

                System.out.print("Pilih Menu: ");
                int pilihan = inputAngka(sc);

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
                                + Barang.totalBarangBerhasilDibuat);
                        break;

                    case 4:
                        System.out.println("\nTotal Harga: Rp" + toko.getTotalHarga());
                        break;

                    case 5: {
                        System.out.println("\n===== CARI BARANG =====");
                        System.out.println("1. Berdasarkan Nama");
                        System.out.println("2. Berdasarkan Harga");

                        System.out.print("Pilih: ");
                        int cari = inputAngka(sc);

                        if (cari == 1) {
                            System.out.print("Nama Barang: ");
                            String nama = sc.nextLine();
                            toko.cariBarang(nama);
                        } else if (cari == 2) {
                            System.out.print("Harga Barang: ");
                            int harga = inputAngka(sc);
                            toko.cariBarang(harga);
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
                        toko.bukaToko(); // menampilkan komponen Composition
                        break;

                    case 9:
                        menuTransaksi(sc, toko); // Association
                        break;

                    case 10:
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