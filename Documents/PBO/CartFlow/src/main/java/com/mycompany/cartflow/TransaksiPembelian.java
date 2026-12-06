package com.mycompany.cartflow;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TransaksiPembelian {

    public static final String FILE_LOG = "log_transaksi.txt";

    // Versi konsol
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

    public static String prosesBeliGUI(Anggota pembeli, Barang barang, int jumlah, LocalDate tanggal)
            throws DataTidakValidException {

        if (pembeli == null || barang == null || tanggal == null) {
            throw new DataTidakValidException("Pembeli, barang, dan tanggal harus ada!");
        }

        barang.kurangiStok(jumlah);
        long total = (long) barang.getHarga() * jumlah;

        StringBuilder struk = new StringBuilder();
        struk.append("Pembeli     : ").append(pembeli.getNama())
                .append(" (").append(pembeli.getId()).append(")\n");
        struk.append("Barang      : ").append(barang.getNama()).append("\n");
        struk.append("Tanggal     : ").append(tanggal).append("\n");
        struk.append("Jumlah beli : ").append(jumlah).append("\n");
        struk.append("Total bayar : Rp").append(total).append("\n");
        struk.append("Sisa stok   : ").append(barang.getJumlah()).append("\n");

        if (barang instanceof DapatDikemas) {
            struk.append("Layanan     : barang dikemas\n");
        }
        if (barang instanceof BisaDiberiLabel) {
            struk.append("Layanan     : label kategori dipasang\n");
        }

        String waktu = tanggal + " "
                + LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String log = "[" + waktu + "] Pembeli: " + pembeli.getNama()
                + " (" + pembeli.getId() + ") | Barang: " + barang.getNama()
                + " | Jumlah: " + jumlah + " | Total: Rp" + total + "\n";
        try (FileWriter pipaTulis = new FileWriter(FILE_LOG, true)) {
            pipaTulis.write(log);
        } catch (IOException e) {
            struk.append("\n[Peringatan] Gagal menulis log: ").append(e.getMessage());
        }

        return struk.toString();
    }
}
