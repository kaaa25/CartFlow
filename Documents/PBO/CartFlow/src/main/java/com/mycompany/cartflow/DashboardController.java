package com.mycompany.cartflow;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    // Referensi model & callback logout dari CartFlowApp
    private Toko toko;
    private Runnable onLogoutCallback;

    // Menyimpan indeks asli agar ListView tetap akurat saat difilter
    private final List<Integer> indeksTampil = new ArrayList<>();

    private static final String STYLE_ERROR = "-fx-border-color: #dc2626;";

    @FXML private Label lblJudulToko;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    // TAB 1: BARANG
    @FXML private ToggleGroup tgKategori;
    @FXML private RadioButton rbBaju;
    @FXML private RadioButton rbCelana;
    @FXML private RadioButton rbSepatu;
    @FXML private RadioButton rbTas;
    @FXML private RadioButton rbAksesoris;

    @FXML private TextField tfNama;
    @FXML private Label lblErrorNama;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private TextField tfJumlah;
    @FXML private Label lblErrorJumlah;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblK1;
    @FXML private TextField tfK1;
    @FXML private Label lblErrorK1;
    @FXML private Label lblK2;
    @FXML private TextField tfK2;
    @FXML private Label lblErrorK2;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkUnggulan;
    @FXML private Button btnTambahBarang;
    @FXML private Button btnResetBarang;

    @FXML private TextField tfCariBarang;
    @FXML private ComboBox<String> cbFilterKategori;
    @FXML private ListView<String> lvBarang;

    // TAB 2: ANGGOTA
    @FXML private TextField tfIdAnggota;
    @FXML private Label lblErrorId;
    @FXML private TextField tfNamaAnggota;
    @FXML private Label lblErrorNamaAnggota;
    @FXML private TextField tfEmail;
    @FXML private Label lblErrorEmail;
    @FXML private CheckBox chkSetuju;
    @FXML private Label lblErrorSetuju;
    @FXML private Button btnDaftarAnggota;
    @FXML private Button btnResetAnggota;
    @FXML private ListView<String> lvAnggota;

    // TAB 3: TRANSAKSI & LOG
    @FXML private TextField tfIdBeli;
    @FXML private ComboBox<String> cbPilihBarang;
    @FXML private TextField tfJumlahBeli;
    @FXML private DatePicker dpTanggalBeli;
    @FXML private Button btnProsesBeli;
    @FXML private TextArea taLogTransaksi;

    @FXML
    public void initialize() {
        cbFilterKategori.getItems().addAll("Semua", "Baju", "Celana", "Sepatu", "Tas", "Aksesoris");
        cbFilterKategori.setValue("Semua");
        dpTanggalMasuk.setValue(LocalDate.now());
        dpTanggalBeli.setValue(LocalDate.now());
        aturFormKhusus();
    }

    // Disuntikkan dari CartFlowApp setelah FXMLLoader.load() selesai
    public void initData(Toko tokoUtama, String namaPetugas, Runnable onLogout) {
        this.toko = tokoUtama;
        this.onLogoutCallback = onLogout;
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        refreshSemuaTampilan();
        lblStatusBar.setText("Berhasil login sebagai " + namaPetugas + ".");
    }

    // TAB 1: EVENT HANDLING, VALIDASI, ERROR HANDLING, DIALOG
    
    // ActionEvent dari RadioButton: ubah label atribut khusus
    @FXML
    private void handlePilihKategori(ActionEvent event) {
        aturFormKhusus();
        lblStatusBar.setText("Kategori dipilih: " + getKategoriTerpilih());
    }

    // 1. Parameter ActionEvent: getSource() membedakan dua tombol dalam satu handler
    @FXML
    private void handleAksiBarang(ActionEvent event) {
        Object sumber = event.getSource();
        if (sumber == btnTambahBarang) {
            prosesTambahBarang();
        } else if (sumber == btnResetBarang) {
            resetFormBarang();
            lblStatusBar.setText("Form barang dibersihkan.");
        }
    }

    // 2. Parameter KeyEvent: getCode() dan isControlDown()
    @FXML
    private void handleKeyFormBarang(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahBarang();
        } else if (event.isControlDown() && event.getCode() == KeyCode.S) {
            handleSimpanData();
        }
    }

    private void prosesTambahBarang() {
        bersihkanErrorBarang();
        boolean valid = true;

        String kategori = getKategoriTerpilih();
        String nama = tfNama.getText().trim();
        String teksHarga = tfHarga.getText().trim();
        String teksJumlah = tfJumlah.getText().trim();
        String k1 = tfK1.getText().trim();
        String k2 = tfK2.getText().trim();
        boolean pakaiK2 = tfK2.isVisible();
        LocalDate tanggal = dpTanggalMasuk.getValue();

        // VALIDASI 1: Presence + Length
        if (nama.isEmpty()) {
            setErrorField(tfNama, lblErrorNama, "Nama barang wajib diisi.");
            valid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNama, lblErrorNama, "Nama barang minimal 3 karakter.");
            valid = false;
        }

        // VALIDASI 2: Tipe data (Regex) + Range
        if (teksHarga.isEmpty()) {
            setErrorField(tfHarga, lblErrorHarga, "Harga wajib diisi.");
            valid = false;
        } else if (!teksHarga.matches("\\d{1,9}")) {
            setErrorField(tfHarga, lblErrorHarga, "Harga harus berupa angka bulat (maks. 9 digit).");
            valid = false;
        } else if (Integer.parseInt(teksHarga) <= 0) {
            setErrorField(tfHarga, lblErrorHarga, "Harga harus lebih dari 0.");
            valid = false;
        }

        if (teksJumlah.isEmpty()) {
            setErrorField(tfJumlah, lblErrorJumlah, "Jumlah stok wajib diisi.");
            valid = false;
        } else if (!teksJumlah.matches("\\d{1,6}")) {
            setErrorField(tfJumlah, lblErrorJumlah, "Jumlah harus berupa angka bulat.");
            valid = false;
        } else if (Integer.parseInt(teksJumlah) <= 0) {
            setErrorField(tfJumlah, lblErrorJumlah, "Jumlah harus lebih dari 0.");
            valid = false;
        }

        // VALIDASI 3: Null check pada DatePicker + Range tanggal
        if (tanggal == null) {
            dpTanggalMasuk.setStyle(STYLE_ERROR);
            lblErrorTanggal.setText("Tanggal masuk wajib dipilih.");
            valid = false;
        } else if (tanggal.isAfter(LocalDate.now())) {
            dpTanggalMasuk.setStyle(STYLE_ERROR);
            lblErrorTanggal.setText("Tanggal masuk tidak boleh melebihi hari ini.");
            valid = false;
        }

        // Atribut khusus per kategori
        boolean k1Angka = "Celana".equals(kategori) || "Sepatu".equals(kategori);
        boolean k2Angka = "Tas".equals(kategori);

        if (k1.isEmpty()) {
            setErrorField(tfK1, lblErrorK1, "Kolom ini wajib diisi.");
            valid = false;
        } else if (k1Angka && !k1.matches("\\d{1,3}")) {
            setErrorField(tfK1, lblErrorK1, "Ukuran harus berupa angka.");
            valid = false;
        }

        if (pakaiK2) {
            if (k2.isEmpty()) {
                setErrorField(tfK2, lblErrorK2, "Kolom ini wajib diisi.");
                valid = false;
            } else if (k2Angka && !k2.matches("\\d{1,4}")) {
                setErrorField(tfK2, lblErrorK2, "Kapasitas harus berupa angka.");
                valid = false;
            }
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Barang Belum Lengkap",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan.");
            lblStatusBar.setText("Validasi gagal: periksa kolom bertanda merah.");
            return;
        }

        // Error Handling Berlapis
        try {
            int harga = Integer.parseInt(teksHarga);
            int jumlah = Integer.parseInt(teksJumlah);
            Barang barangBaru;

            switch (kategori) {
                case "Baju":
                    barangBaru = new Baju(nama, harga, jumlah, k1, k2);
                    break;
                case "Celana":
                    barangBaru = new Celana(nama, harga, jumlah, Integer.parseInt(k1), k2);
                    break;
                case "Sepatu":
                    barangBaru = new Sepatu(nama, harga, jumlah, Integer.parseInt(k1), k2);
                    break;
                case "Tas":
                    barangBaru = new Tas(nama, harga, jumlah, k1, Integer.parseInt(k2));
                    break;
                default:
                    barangBaru = new Aksesoris(nama, harga, jumlah, k1);
                    break;
            }

            // Metadata tambahan dari DatePicker, TextArea, CheckBox
            barangBaru.setTanggalMasuk(tanggal);
            barangBaru.setCatatan(taCatatan.getText().trim());
            barangBaru.setUnggulan(chkUnggulan.isSelected());

            toko.tambahBarang(barangBaru); // validasi kapasitas gudang ada di model

            resetFormBarang();
            refreshSemuaTampilan();
            lblStatusBar.setText("Barang \"" + nama + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Barang \"" + nama + "\" berhasil ditambahkan ke " + toko.getNama() + ".");

        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException terdeteksi",
                    "Kolom harga, jumlah, dan ukuran/kapasitas hanya boleh berisi angka bulat.");
        } catch (DataTidakValidException e) {
            // Custom exception dari class Model / aturan bisnis
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Data ditolak oleh sistem", e.getMessage());
            lblStatusBar.setText("Ditolak: " + e.getMessage());
        } catch (Exception e) {
            // Penangkap darurat untuk error tak terduga
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Terjadi kesalahan tak terduga", e.getMessage());
            e.printStackTrace();
        }
    }

    // 3. Parameter KeyEvent untuk Live Search (setiap huruf diketik)
    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListBarang();
        lblStatusBar.setText("Filter aktif: \"" + tfCariBarang.getText() + "\" ("
                + indeksTampil.size() + " barang)");
    }

    @FXML
    private void handleFilterKategori(ActionEvent event) {
        muatListBarang();
        lblStatusBar.setText("Filter kategori: " + cbFilterKategori.getValue());
    }

    // 4. Parameter MouseEvent: getButton(), getClickCount(), getX(), getY()
    @FXML
    private void handleKlikDaftarBarang(MouseEvent event) {
        int idxAsli = ambilIndeksAsli();
        if (idxAsli < 0) {
            return;
        }
        try {
            Barang terpilih = toko.getBarang(idxAsli);
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Barang",
                        terpilih.getNama(), terpilih.getDetailLengkap());
            } else if (event.getButton() == MouseButton.SECONDARY) {
                lblStatusBar.setText(String.format(
                        "Klik kanan pada '%s' di koordinat (%.0f, %.0f). Gunakan tombol di bawah daftar untuk Tambah Stok atau Hapus.",
                        terpilih.getNama(), event.getX(), event.getY()));
            }
        } catch (DataTidakDitemukanException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Data Tidak Ditemukan", e.getMessage());
        }
    }

    // 5. TextInputDialog + Custom Exception (DataTidakDitemukanException)
    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Barang (Nama Persis)", "Pencarian Nama Barang",
                "Masukkan nama lengkap barang:", "");

        hasil.ifPresent(namaCari -> {
            if (namaCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong",
                        "Nama barang yang dicari tidak boleh kosong.");
                return;
            }
            try {
                Barang ditemukan = toko.cariBarangObjek(namaCari);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Barang Ditemukan",
                        ditemukan.getNama(), ditemukan.getDetailLengkap());
            } catch (DataTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    // 6. ChoiceDialog<Integer> untuk menambah stok
    @FXML
    private void handleRestock(ActionEvent event) {
        final int idxAsli = ambilIndeksAsli();
        if (idxAsli < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih barang pada daftar terlebih dahulu.");
            return;
        }

        List<Integer> pilihan = List.of(5, 10, 20, 50);
        Optional<Integer> hasil = DialogHelper.tampilkanPilihan(
                "Tambah Stok", "Restock Barang",
                "Pilih jumlah stok yang ditambahkan:", 10, pilihan);

        hasil.ifPresent(banyak -> {
            try {
                toko.tambahStok(idxAsli, banyak);
                refreshSemuaTampilan();
                lblStatusBar.setText("Stok bertambah " + banyak + " unit.");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Stok Diperbarui",
                        "Stok berhasil ditambah " + banyak + " unit.");
            } catch (DataTidakValidException | DataTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Restock Gagal",
                        "Stok tidak dapat ditambahkan", e.getMessage());
            }
        });
    }

    // 7. AlertType.CONFIRMATION (Optional<ButtonType> ada di DialogHelper)
    @FXML
    private void handleHapusBarang(ActionEvent event) {
        int idxAsli = ambilIndeksAsli();
        if (idxAsli < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih barang yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }
        try {
            Barang target = toko.getBarang(idxAsli);
            boolean setuju = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Penghapusan",
                    "Hapus Barang: " + target.getNama(),
                    "Apakah Anda yakin ingin menghapus barang ini secara permanen?");

            if (setuju) {
                toko.hapusBarang(idxAsli);
                refreshSemuaTampilan();
                lblStatusBar.setText("Barang \"" + target.getNama() + "\" telah dihapus.");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus",
                        "Data barang berhasil dihapus.");
            } else {
                lblStatusBar.setText("Penghapusan dibatalkan.");
            }
        } catch (DataTidakDitemukanException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Data Tidak Ditemukan", e.getMessage());
        }
    }
    
    // TAB 2: REGISTRASI ANGGOTA (REGEX, LENGTH, UNIQUENESS, CHECKBOX)
    @FXML
    private void handleAksiAnggota(ActionEvent event) {
        if (event.getSource() == btnResetAnggota) {
            resetFormAnggota();
            lblStatusBar.setText("Form anggota dibersihkan.");
            return;
        }

        bersihkanErrorAnggota();
        boolean valid = true;

        String id = tfIdAnggota.getText().trim();
        String nama = tfNamaAnggota.getText().trim();
        String email = tfEmail.getText().trim();

        // Presence + Regex + Business Rule (keunikan ID)
        if (id.isEmpty()) {
            setErrorField(tfIdAnggota, lblErrorId, "ID / NPM wajib diisi.");
            valid = false;
        } else if (!id.matches("\\d{5,10}")) {
            setErrorField(tfIdAnggota, lblErrorId, "ID harus terdiri dari 5-10 digit angka.");
            valid = false;
        } else if (toko.isIdTerdaftar(id)) {
            setErrorField(tfIdAnggota, lblErrorId, "ID " + id + " sudah terdaftar (duplikasi ditolak).");
            valid = false;
        }

        // Presence + Length
        if (nama.isEmpty()) {
            setErrorField(tfNamaAnggota, lblErrorNamaAnggota, "Nama lengkap wajib diisi.");
            valid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNamaAnggota, lblErrorNamaAnggota, "Nama minimal 3 karakter.");
            valid = false;
        }

        // Format Email (Regex)
        if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            setErrorField(tfEmail, lblErrorEmail, "Format email tidak valid (contoh: nama@unila.ac.id).");
            valid = false;
        }

        // Validasi CheckBox persetujuan
        if (!chkSetuju.isSelected()) {
            lblErrorSetuju.setText("Anggota wajib menyetujui tata tertib toko.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Anggota Gagal",
                    "Periksa kembali kolom ID, Nama, Email, dan persetujuan tata tertib.");
            return;
        }

        try {
            toko.tambahAnggota(new Anggota(id, nama, email));
            resetFormAnggota();
            refreshSemuaTampilan();
            lblStatusBar.setText("Anggota baru terdaftar: " + nama + " (" + id + ")");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Pendaftaran Sukses",
                    "Anggota " + nama + " berhasil didaftarkan.");
        } catch (DataTidakValidException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Pendaftaran Ditolak", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem", e.getMessage());
            e.printStackTrace();
        }
    }

    // TAB 3: TRANSAKSI & LOG (FILE I/O)
    @FXML
    private void handleProsesBeli(ActionEvent event) {
        String id = tfIdBeli.getText().trim();
        int idxBarang = cbPilihBarang.getSelectionModel().getSelectedIndex();
        String teksJumlah = tfJumlahBeli.getText().trim();
        LocalDate tanggal = dpTanggalBeli.getValue();

        if (id.isEmpty() || idxBarang < 0 || teksJumlah.isEmpty() || tanggal == null) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Form Belum Lengkap",
                    "Lengkapi ID pembeli, pilihan barang, jumlah, dan tanggal transaksi.");
            return;
        }
        if (!teksJumlah.matches("\\d{1,6}") || Integer.parseInt(teksJumlah) <= 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Jumlah Tidak Valid",
                    "Jumlah beli harus berupa angka bulat lebih dari 0.");
            return;
        }

        try {
            int jumlah = Integer.parseInt(teksJumlah);
            Anggota pembeli = toko.getAnggota(id);
            Barang barang = toko.getBarang(idxBarang);

            String struk = TransaksiPembelian.prosesBeliGUI(pembeli, barang, jumlah, tanggal);

            tfIdBeli.clear();
            tfJumlahBeli.clear();
            refreshSemuaTampilan();
            lblStatusBar.setText("Transaksi dicatat untuk " + pembeli.getNama() + ".");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Struk Pembelian",
                    "Transaksi Berhasil", struk);
        } catch (DataTidakDitemukanException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Data Tidak Ditemukan",
                    "Custom Exception Tertangkap", e.getMessage());
        } catch (DataTidakValidException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Transaksi Ditolak", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem", e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleMuatLog(ActionEvent event) {
        taLogTransaksi.setText(toko.bacaLogTransaksiTeks());
        lblStatusBar.setText("File log_transaksi.txt berhasil dimuat ulang.");
    }

    // AKSI TOOLBAR (TEXT INPUT DIALOG, SIMPAN, LOGOUT)
    @FXML
    private void handleUbahNamaToko(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Toko", "Pembaruan Identitas Toko",
                "Masukkan nama toko baru:", toko.getNama());

        hasil.ifPresent(namaBaru -> {
            try {
                toko.setNama(namaBaru);
                lblJudulToko.setText(toko.getNama().toUpperCase());
                lblStatusBar.setText("Nama toko diubah menjadi: " + toko.getNama());
            } catch (DataTidakValidException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Tidak Valid", e.getMessage());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        toko.simpanDataKeFile();
        lblStatusBar.setText("Data berhasil disimpan ke " + Toko.FILE_DATA + ".");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                "Seluruh data barang dan anggota telah disimpan ke " + Toko.FILE_DATA + ".");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            toko.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    // ======================================================
    // HELPER INTERNAL
    // ======================================================
    private String getKategoriTerpilih() {
        if (rbCelana.isSelected()) {
            return "Celana";
        } else if (rbSepatu.isSelected()) {
            return "Sepatu";
        } else if (rbTas.isSelected()) {
            return "Tas";
        } else if (rbAksesoris.isSelected()) {
            return "Aksesoris";
        }
        return "Baju";
    }

    // Mengubah label dan petunjuk atribut khusus sesuai kategori
    private void aturFormKhusus() {
        String kategori = getKategoriTerpilih();
        boolean dua = true;
        switch (kategori) {
            case "Baju":
                lblK1.setText("Ukuran Baju:");
                tfK1.setPromptText("Contoh: L");
                lblK2.setText("Warna:");
                tfK2.setPromptText("Contoh: Merah");
                break;
            case "Celana":
                lblK1.setText("Ukuran Celana (angka):");
                tfK1.setPromptText("Contoh: 32");
                lblK2.setText("Model:");
                tfK2.setPromptText("Contoh: Slim Fit");
                break;
            case "Sepatu":
                lblK1.setText("Ukuran Sepatu (20-50):");
                tfK1.setPromptText("Contoh: 42");
                lblK2.setText("Merek:");
                tfK2.setPromptText("Contoh: Nike");
                break;
            case "Tas":
                lblK1.setText("Bahan:");
                tfK1.setPromptText("Contoh: Kanvas");
                lblK2.setText("Kapasitas (Liter):");
                tfK2.setPromptText("Contoh: 20");
                break;
            default:
                lblK1.setText("Jenis Aksesoris:");
                tfK1.setPromptText("Contoh: Topi");
                dua = false;
                break;
        }
        lblK2.setVisible(dua);
        lblK2.setManaged(dua);
        tfK2.setVisible(dua);
        tfK2.setManaged(dua);
        lblErrorK2.setVisible(dua);
        lblErrorK2.setManaged(dua);
        tfK1.clear();
        tfK2.clear();
        lblErrorK1.setText("");
        lblErrorK2.setText("");
        tfK1.setStyle("");
        tfK2.setStyle("");
    }

    private int ambilIndeksAsli() {
        int idx = lvBarang.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= indeksTampil.size()) {
            return -1;
        }
        return indeksTampil.get(idx);
    }

    private void refreshSemuaTampilan() {
        lblJudulToko.setText(toko.getNama().toUpperCase());
        muatListBarang();

        lvAnggota.getItems().clear();
        for (Anggota a : toko.getDaftarAnggota()) {
            lvAnggota.getItems().add(a.getInfoTeks());
        }

        cbPilihBarang.getItems().clear();
        List<Barang> semua = toko.getDaftarBarang();
        for (Barang b : semua) {
            cbPilihBarang.getItems().add(b.getNama() + " (stok: " + b.getJumlah() + ")");
        }

        taLogTransaksi.setText(toko.bacaLogTransaksiTeks());
        lblStatistik.setText("Barang: " + toko.getJumlahBarang()
                + " | Stok: " + toko.getTotalStok() + "/" + toko.getKapasitasGudang()
                + " | Anggota: " + toko.getJumlahAnggota());
    }

    private void muatListBarang() {
        lvBarang.getItems().clear();
        indeksTampil.clear();

        String kunci = (tfCariBarang.getText() == null) ? "" : tfCariBarang.getText().trim().toLowerCase();
        String kategori = cbFilterKategori.getValue();
        if (kategori == null) {
            kategori = "Semua";
        }

        List<Barang> semua = toko.getDaftarBarang();
        for (int i = 0; i < semua.size(); i++) {
            Barang b = semua.get(i);
            boolean cocokNama = kunci.isEmpty() || b.getNama().toLowerCase().contains(kunci);
            boolean cocokKategori = "Semua".equals(kategori)
                    || b.getClass().getSimpleName().equals(kategori);
            if (cocokNama && cocokKategori) {
                String bintang = b.isUnggulan() ? " *" : "";
                lvBarang.getItems().add((indeksTampil.size() + 1) + ". " + b.getInfoTeks() + bintang);
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle(STYLE_ERROR);
        labelError.setText(pesan);
    }

    private void bersihkanErrorBarang() {
        tfNama.setStyle("");
        lblErrorNama.setText("");
        tfHarga.setStyle("");
        lblErrorHarga.setText("");
        tfJumlah.setStyle("");
        lblErrorJumlah.setText("");
        dpTanggalMasuk.setStyle("");
        lblErrorTanggal.setText("");
        tfK1.setStyle("");
        lblErrorK1.setText("");
        tfK2.setStyle("");
        lblErrorK2.setText("");
    }

    private void resetFormBarang() {
        tfNama.clear();
        tfHarga.clear();
        tfJumlah.clear();
        taCatatan.clear();
        chkUnggulan.setSelected(false);
        rbBaju.setSelected(true);
        dpTanggalMasuk.setValue(LocalDate.now());
        aturFormKhusus();
        bersihkanErrorBarang();
    }

    private void bersihkanErrorAnggota() {
        tfIdAnggota.setStyle("");
        lblErrorId.setText("");
        tfNamaAnggota.setStyle("");
        lblErrorNamaAnggota.setText("");
        tfEmail.setStyle("");
        lblErrorEmail.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetFormAnggota() {
        tfIdAnggota.clear();
        tfNamaAnggota.clear();
        tfEmail.clear();
        chkSetuju.setSelected(false);
        bersihkanErrorAnggota();
    }
}
