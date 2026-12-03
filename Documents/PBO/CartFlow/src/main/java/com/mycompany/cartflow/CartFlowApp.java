package com.mycompany.cartflow;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CartFlowApp extends Application {

    // Gaya tombol (dipakai ulang untuk efek hover)
    private static final String BTN_BIRU = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_BIRU_HOVER = "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_HIJAU = "-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_HIJAU_HOVER = "-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String INFO_NORMAL = "-fx-font-size: 11px; -fx-text-fill: #666666;";
    private static final String INFO_ERROR = "-fx-font-size: 11px; -fx-text-fill: #dc2626;";
    private static final String INFO_SHORTCUT = "-fx-font-size: 11px; -fx-text-fill: #0284c7;";

    // Model dari tahap sebelumnya (tetap dipakai ulang)
    private Toko toko;

    // Satu Stage, dua Scene
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    // Komponen dashboard yang diperbarui secara dinamis
    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarBarang;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Inisialisasi model + deserialization (sama seperti versi CLI)
        toko = new Toko("CartFlow Fashion Store");
        boolean berhasilMuat = toko.muatDataDariFile();
        if (!berhasilMuat || toko.getJumlahBarang() == 0) {
            CartFlow.isiDataAwal(toko);
        }
        toko.bukaToko();

        // Membangun dua Scene berbeda
        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        tampilkanLogin();

        // Simpan otomatis (Serialization) saat jendela ditutup lewat tombol [X]
        primaryStage.setOnCloseRequest(event -> {
            toko.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    //PERPINDAHAN SCENE (1 Stage, 2 Scene)
    private void tampilkanLogin() {
        primaryStage.setTitle("CartFlow - Login Petugas");
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.setResizable(false);
        primaryStage.setScene(sceneLogin);
        primaryStage.sizeToScene();
        primaryStage.centerOnScreen();
    }

    private void tampilkanDashboard() {
        primaryStage.setTitle("CartFlow - Dashboard Utama");
        primaryStage.setResizable(true);
        primaryStage.setMinWidth(860);
        primaryStage.setMinHeight(600);
        primaryStage.setScene(sceneDashboard);
        primaryStage.setWidth(940);
        primaryStage.setHeight(660);
        primaryStage.centerOnScreen();
    }

    // SCENE 1: HALAMAN LOGIN (VBox, GridPane, HBox)
    private Scene buatSceneLogin() {
        // LAYOUT 1: VBox sebagai wadah utama
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        // CONTROL 1: Label
        Label lblJudul = new Label("CARTFLOW FASHION STORE");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        // LAYOUT 2: GridPane untuk form (baris & kolom)
        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        // CONTROL 2: TextField
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        // CONTROL 3: PasswordField
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(new Label("Username:"), 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(new Label("Password:"), 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle(INFO_NORMAL);

        // CONTROL 4: Button
        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle(BTN_BIRU);
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        // LAYOUT 3: HBox untuk tombol horizontal
        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 320);

        // Logika login dipakai ulang oleh Button & PasswordField
        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilan();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle(INFO_NORMAL);

                tampilkanDashboard(); // berpindah Scene pada Stage yang sama
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle(INFO_ERROR);
            }
        };

        // --- VARIASI EVENT DI SCENE LOGIN ---

        // 1. ActionEvent (klik tombol & Enter pada PasswordField)
        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle(INFO_NORMAL);
        });

        // 2. MouseEvent (efek hover pada tombol Masuk)
        btnLogin.setOnMouseEntered(event -> btnLogin.setStyle(BTN_BIRU_HOVER));
        btnLogin.setOnMouseExited(event -> btnLogin.setStyle(BTN_BIRU));

        // 3. KeyEvent (shortcut ESC untuk reset)
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle(INFO_SHORTCUT);
            }
        });

        return scene;
    }

    // ======================================================
    // SCENE 2: DASHBOARD (BorderPane, HBox, VBox, GridPane)
    // ======================================================
    private Scene buatSceneDashboard() {
        // LAYOUT 4: BorderPane sebagai kerangka utama
        BorderPane rootDashboard = new BorderPane();

        // --- TOP: Navbar (HBox) ---
        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("CARTFLOW - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        // --- LEFT: Sidebar (VBox) ---
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnMuat = new Button("Muat Data dari File");
        btnMuat.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar barang untuk menyegarkan daftar.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnMuat, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        // --- CENTER: Form tambah barang + pencarian + daftar ---
        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Barang Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        // Bagian A: Form (GridPane)
        GridPane gridBarang = new GridPane();
        gridBarang.setHgap(10);
        gridBarang.setVgap(8);

        // CONTROL 5: ComboBox untuk memilih kategori
        ComboBox<String> cbKategori = new ComboBox<>();
        cbKategori.getItems().addAll("Baju", "Celana", "Sepatu", "Tas", "Aksesoris");
        cbKategori.setValue("Baju");
        cbKategori.setPrefWidth(240);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Kemeja Flanel");
        tfNama.setPrefWidth(240);

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 150000");

        TextField tfJumlah = new TextField();
        tfJumlah.setPromptText("Contoh: 10");

        // Dua kolom atribut khusus yang berubah sesuai kategori
        Label lblK1 = new Label();
        TextField tfK1 = new TextField();
        Label lblK2 = new Label();
        TextField tfK2 = new TextField();

        Button btnTambah = new Button("Tambah Barang");
        btnTambah.setStyle(BTN_HIJAU);

        gridBarang.add(new Label("Kategori:"), 0, 0);
        gridBarang.add(cbKategori, 1, 0);
        gridBarang.add(new Label("Nama Barang:"), 0, 1);
        gridBarang.add(tfNama, 1, 1);
        gridBarang.add(new Label("Harga (Rp):"), 0, 2);
        gridBarang.add(tfHarga, 1, 2);
        gridBarang.add(new Label("Jumlah:"), 0, 3);
        gridBarang.add(tfJumlah, 1, 3);
        gridBarang.add(lblK1, 0, 4);
        gridBarang.add(tfK1, 1, 4);
        gridBarang.add(lblK2, 0, 5);
        gridBarang.add(tfK2, 1, 5);
        gridBarang.add(btnTambah, 1, 6);

        aturFormKhusus("Baju", lblK1, tfK1, lblK2, tfK2);

        // Bagian B: Bar pencarian (HBox)
        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik nama barang untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Barang:"), tfCari);

        // CONTROL 6: TextArea untuk menampilkan daftar barang
        taDaftarBarang = new TextArea();
        taDaftarBarang.setEditable(false);
        taDaftarBarang.setWrapText(true);
        taDaftarBarang.setPrefRowCount(8);
        taDaftarBarang.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarBarang, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridBarang, barCari, taDaftarBarang);
        rootDashboard.setCenter(kontenUtama);

        // --- BOTTOM: Status bar (HBox) ---
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        // --- VARIASI EVENT DI SCENE DASHBOARD ---

        // 1. ActionEvent: ubah label atribut khusus saat kategori dipilih
        cbKategori.setOnAction(event ->
                aturFormKhusus(cbKategori.getValue(), lblK1, tfK1, lblK2, tfK2));

        // 2. ActionEvent: tambah objek Barang ke Toko
        btnTambah.setOnAction(event -> {
            try {
                String kategori = cbKategori.getValue();
                String nama = tfNama.getText().trim();
                String k1 = tfK1.getText().trim();
                String k2 = tfK2.getText().trim();
                boolean pakaiK2 = tfK2.isManaged();

                if (nama.isEmpty() || tfHarga.getText().trim().isEmpty()
                        || tfJumlah.getText().trim().isEmpty()
                        || k1.isEmpty() || (pakaiK2 && k2.isEmpty())) {
                    lblStatusBar.setText("Gagal: semua kolom wajib diisi!");
                    return;
                }

                int harga = Integer.parseInt(tfHarga.getText().trim());
                int jumlah = Integer.parseInt(tfJumlah.getText().trim());

                if (harga <= 0 || jumlah <= 0) {
                    throw new DataTidakValidException("Harga dan jumlah harus lebih dari 0!");
                }

                Barang barang;
                switch (kategori) {
                    case "Baju":
                        barang = new Baju(nama, harga, jumlah, k1, k2);
                        break;
                    case "Celana":
                        barang = new Celana(nama, harga, jumlah, Integer.parseInt(k1), k2);
                        break;
                    case "Sepatu":
                        barang = new Sepatu(nama, harga, jumlah, Integer.parseInt(k1), k2);
                        break;
                    case "Tas":
                        barang = new Tas(nama, harga, jumlah, k1, Integer.parseInt(k2));
                        break;
                    default:
                        barang = new Aksesoris(nama, harga, jumlah, k1);
                        break;
                }

                toko.tambahBarang(barang); 

                tfNama.clear();
                tfHarga.clear();
                tfJumlah.clear();
                tfK1.clear();
                tfK2.clear();
                perbaruiTampilan();
                lblStatusBar.setText("Sukses: barang \"" + nama + "\" berhasil ditambahkan.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: harga, jumlah, dan ukuran/kapasitas harus berupa angka!");
            } catch (DataTidakValidException e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        // 3. ActionEvent: simpan & muat file (Serialization / Deserialization)
        btnSimpanFile.setOnAction(event -> {
            toko.simpanDataKeFile();
            lblStatusBar.setText("Data barang & anggota disimpan ke " + Toko.FILE_DATA + ".");
        });

        btnMuat.setOnAction(event -> {
            boolean berhasil = toko.muatDataDariFile();
            tfCari.clear();
            perbaruiTampilan();
            lblStatusBar.setText(berhasil
                    ? "Data berhasil dimuat dari file."
                    : "Gagal memuat data (file belum ada atau rusak).");
        });

        // 4. ActionEvent: logout -> kembali ke Scene 1
        btnLogout.setOnAction(event -> {
            toko.simpanDataKeFile();
            tampilkanLogin();
        });

        // 5. KeyEvent: live search setiap huruf diketik
        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarBarang.setText(toko.cariBarangLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        // 6. MouseEvent: hover pada tombol & double-click pada daftar
        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle(BTN_HIJAU_HOVER);
            lblStatusBar.setText("Klik untuk menambahkan barang baru ke toko.");
        });
        btnTambah.setOnMouseExited(event -> btnTambah.setStyle(BTN_HIJAU));

        taDaftarBarang.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilan();
                lblStatusBar.setText("Double-click terdeteksi: daftar barang disegarkan.");
            }
        });

        return new Scene(rootDashboard, 940, 660);
    }

    // Mengubah label/kolom atribut khusus sesuai kategori barang
    private void aturFormKhusus(String kategori, Label lblK1, TextField tfK1,
                                Label lblK2, TextField tfK2) {
        boolean dua = true;
        if ("Baju".equals(kategori)) {
            lblK1.setText("Ukuran Baju:");
            tfK1.setPromptText("Contoh: L");
            lblK2.setText("Warna:");
            tfK2.setPromptText("Contoh: Merah");
        } else if ("Celana".equals(kategori)) {
            lblK1.setText("Ukuran Celana:");
            tfK1.setPromptText("Contoh: 32");
            lblK2.setText("Model:");
            tfK2.setPromptText("Contoh: Slim Fit");
        } else if ("Sepatu".equals(kategori)) {
            lblK1.setText("Ukuran Sepatu:");
            tfK1.setPromptText("Contoh: 42 (20-50)");
            lblK2.setText("Merek:");
            tfK2.setPromptText("Contoh: Nike");
        } else if ("Tas".equals(kategori)) {
            lblK1.setText("Bahan:");
            tfK1.setPromptText("Contoh: Kanvas");
            lblK2.setText("Kapasitas (Liter):");
            tfK2.setPromptText("Contoh: 20");
        } else {
            lblK1.setText("Jenis Aksesoris:");
            tfK1.setPromptText("Contoh: Topi");
            dua = false;
        }
        lblK2.setVisible(dua);
        lblK2.setManaged(dua);
        tfK2.setVisible(dua);
        tfK2.setManaged(dua);
        tfK1.clear();
        tfK2.clear();
    }

    // Menyegarkan daftar barang dan statistik dari model
    private void perbaruiTampilan() {
        taDaftarBarang.setText(toko.getSemuaBarangTeks());
        lblStatistik.setText(
                "Toko: " + toko.getNama() + "\n"
                + "Jenis barang : " + toko.getJumlahBarang() + "\n"
                + "Total stok   : " + toko.getTotalStok() + " / " + toko.getKapasitasGudang() + "\n"
                + "Total nilai  : Rp" + String.format("%,d", toko.getTotalHarga()) + "\n"
                + "Anggota      : " + toko.getJumlahAnggota());
    }

    public static void main(String[] args) {
        // Memulai JavaFX Application Thread dan otomatis memanggil start()
        launch(args);
    }
}
