package com.mycompany.cartflow;

import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CartFlowApp extends Application {

    private static final String BTN_BIRU = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_BIRU_HOVER = "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String INFO_NORMAL = "-fx-font-size: 11px; -fx-text-fill: #666666;";
    private static final String INFO_ERROR = "-fx-font-size: 11px; -fx-text-fill: #dc2626;";
    private static final String INFO_SHORTCUT = "-fx-font-size: 11px; -fx-text-fill: #0284c7;";
    private static final String BORDER_ERROR = "-fx-border-color: #dc2626;";

    private Toko toko;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Inisialisasi model + deserialization
        toko = new Toko("CartFlow Fashion Store");
        boolean berhasilMuat = toko.muatDataDariFile();
        if (!berhasilMuat || toko.getJumlahBarang() == 0) {
            CartFlow.isiDataAwal(toko);
        }
        toko.bukaToko();

        // Scene 1 dibuat secara programmatic; Scene 2 dimuat dari FXML saat login berhasil
        sceneLogin = buatSceneLogin();
        tampilkanLogin();

        // WindowEvent
        primaryStage.setOnCloseRequest(event -> {
            boolean setuju = DialogHelper.tampilkanKonfirmasi(
                    "Konfirmasi Keluar", "Tutup CartFlow?",
                    "Data akan disimpan otomatis sebelum aplikasi ditutup. Lanjutkan?");
            if (setuju) {
                toko.simpanDataKeFile();
            } else {
                event.consume();
            }
        });

        primaryStage.show();
    }

    // PERPINDAHAN SCENE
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
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(650);
        primaryStage.setScene(sceneDashboard);
        primaryStage.setWidth(1000);
        primaryStage.setHeight(720);
        primaryStage.centerOnScreen();
    }

    // Memuat FXML dengan error handling (LoadException, file tidak ditemukan, dll.)
    private void bukaDashboard(String namaPetugas) {
        try {
            URL lokasi = getClass().getResource("/fxml/DashboardView.fxml");

            if (lokasi == null) {
                throw new IOException("File DashboardView.fxml tidak ditemukan di folder fxml!");
            }
            FXMLLoader loader = new FXMLLoader(lokasi);
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(toko, namaPetugas, this::tampilkanLogin);

            sceneDashboard = new Scene(root, 1000, 720);
            tampilkanDashboard();
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Memuat Tampilan",
                    "Halaman Dashboard tidak dapat dimuat", e.getMessage());
        }
    }

    // SCENE 1: LOGIN (Java Programmatic + Validasi + Event)
    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("CARTFLOW FASHION STORE");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(new Label("Username:"), 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(new Label("Password:"), 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle(INFO_NORMAL);

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle(BTN_BIRU);
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 320);

        // Logika login (validasi presence + kredensial) dipakai ulang oleh Button & PasswordField
        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();
            tfUsername.setStyle("");
            pfPassword.setStyle("");

            // Validasi keberadaan (presence)
            if (user.isEmpty() || pass.isEmpty()) {
                if (user.isEmpty()) {
                    tfUsername.setStyle(BORDER_ERROR);
                }
                if (pass.isEmpty()) {
                    pfPassword.setStyle(BORDER_ERROR);
                }
                lblInfoLogin.setText("Username dan password wajib diisi!");
                lblInfoLogin.setStyle(INFO_ERROR);
                return;
            }

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle(INFO_NORMAL);
                bukaDashboard(user);
            } else {
                tfUsername.setStyle(BORDER_ERROR);
                pfPassword.setStyle(BORDER_ERROR);
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle(INFO_ERROR);
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Login Gagal",
                        "Kredensial tidak sesuai",
                        "Username atau password salah. Silakan coba lagi.");
            }
        };

        // ActionEvent
        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            tfUsername.setStyle("");
            pfPassword.setStyle("");
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle(INFO_NORMAL);
        });

        // MouseEvent (efek hover)
        btnLogin.setOnMouseEntered(event -> btnLogin.setStyle(BTN_BIRU_HOVER));
        btnLogin.setOnMouseExited(event -> btnLogin.setStyle(BTN_BIRU));

        // KeyEvent (shortcut ESC)
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                tfUsername.setStyle("");
                pfPassword.setStyle("");
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle(INFO_SHORTCUT);
            }
        });

        return scene;
    }

    public static void main(String[] args) {
        launch(args);
    }
}