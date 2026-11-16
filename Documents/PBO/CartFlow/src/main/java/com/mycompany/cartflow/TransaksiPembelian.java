package com.mycompany.cartflow;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TransaksiPembelian {

    public static final String FILE_LOG = "log_transaksi.txt";

    public static void prosesBeli(Anggota pembeli, Barang barang, int jumlah)
            throws DataTidakValidException {

        if (pembeli == null || barang == null) {
            throw new DataTidakValidException("Pembeli dan barang harus ada!");
        }

        barang.kurangiStok(jumlah);
        long total = (long) barang.getHarga() * jumlah;

        System.out.println("\n========== STRUK PEMBELIAN ==========");
        System.out.println("Pembeli     : " + pembeli.getNama() + " (" + pembeli.getId() + ")");
        System.out.println("Barang      : " + barang.getNama());
        System.out.println("Jumlah beli : " + jumlah);
        System.out.println("Total bayar : Rp" + total);
        System.out.println("Sisa stok   : " + barang.getJumlah());
        System.out.println("Status      : TRANSAKSI BERHASIL");
        System.out.println("=====================================");

        if (barang instanceof DapatDikemas) {
            ((DapatDikemas) barang).kemasBarang();
        }
        if (barang instanceof BisaDiberiLabel) {
            ((BisaDiberiLabel) barang).beriLabel();
        }

        // FILE I/O (WRITE)
        String waktu = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        String log = "[" + waktu + "] Pembeli: " + pembeli.getNama()
                + " (" + pembeli.getId() + ") | Barang: " + barang.getNama()
                + " | Jumlah: " + jumlah + " | Total: Rp" + total + "\n";
        try (FileWriter pipaTulis = new FileWriter(FILE_LOG, true)) {
            pipaTulis.write(log);
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log transaksi ke file. " + e.getMessage());
        }
    }
}