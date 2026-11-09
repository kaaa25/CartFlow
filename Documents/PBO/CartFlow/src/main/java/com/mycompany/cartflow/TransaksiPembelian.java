package com.mycompany.cartflow;
 
import com.mycompany.DapatDikemas;

public class TransaksiPembelian {
 
    public static void prosesBeli(Anggota pembeli, Barang barang, int jumlah)throws DataTidakValidException {
 
        if (pembeli == null || barang == null) {
            throw new DataTidakValidException("Pembeli dan barang harus ada!");
        }
 
        if (jumlah <= 0) {
            throw new DataTidakValidException("Jumlah beli harus lebih dari 0!");
        }
 
        if (jumlah > barang.getJumlah()) {
            throw new DataTidakValidException("Stok tidak cukup! Stok tersedia: " + barang.getJumlah());
        }
        barang.setJumlah(barang.getJumlah() - jumlah);
        int total = barang.getHargaBarang() * jumlah;
 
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
    }
}
 