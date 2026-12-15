package com.mycompany.sistemparkir;

import com.mycompany.sistemparkir.model.AreaParkir;
import com.mycompany.sistemparkir.model.KendaraanRodaEmpat;
import com.mycompany.sistemparkir.model.KendaraanRodaDua;
import com.mycompany.sistemparkir.model.KendaraanListrik;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Sistemparkir extends Application {

    private AreaParkir areaUnila;

    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarKendaraan;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        areaUnila = new AreaParkir("Area Parkir Utama Unila", "Gate 1 Rektorat", "Zona A");
        areaUnila.bukaAreaParkir();
        areaUnila.muatDataDariFile();

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("Sistem Parkir Kampus - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            areaUnila.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        Label lblJudul = new Label("PARKIR KAMPUS UNILA");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 300);

        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilanKendaraan();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                primaryStage.setTitle("Sistem Parkir Kampus - Dashboard Utama");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(820);
                primaryStage.setMinHeight(540);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk...");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan 'admin' dan '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        btnLogin.setOnAction(e -> aksiLogin.run());
        pfPassword.setOnAction(e -> aksiLogin.run());
        btnReset.setOnAction(e -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
        });

        btnLogin.setOnMouseEntered(e -> btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(e -> btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
            }
        });

        return scene;
    }
    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("PARKIR KAMPUS - DASHBOARD");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(210);
        sidebar.setStyle("-fx-background-color: #e9eef5; -fx-border-color: #cbd5e1; -fx-border-width: 0 1 0 0;");

        Label lblMenu = new Label("PANEL KONTROL");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");

        Button btnSimpanFile = new Button("Simpan Data (.dat)");
        btnSimpanFile.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar kendaraan untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Kendaraan Masuk");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridKendaraan = new GridPane();
        gridKendaraan.setHgap(10);
        gridKendaraan.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Kendaraan Roda Dua (Motor)", "Kendaraan Roda Empat (Mobil)", "Kendaraan Listrik (EV)");
        cbJenis.setValue("Kendaraan Roda Dua (Motor)");
        cbJenis.setPrefWidth(220);

        TextField tfPlat = new TextField();
        tfPlat.setPromptText("Contoh: BE 1234 AB");
        tfPlat.setPrefWidth(220);

        TextField tfPemilik = new TextField();
        tfPemilik.setPromptText("Nama pemilik kendaraan");

        TextField tfJam = new TextField();
        tfJam.setPromptText("Contoh: 8 (Jam 0-24)");

        Label lblKhusus = new Label("Helm SNI (true/false):");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("true atau false");

        Button btnTambah = new Button("Tambah Kendaraan");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridKendaraan.add(new Label("Jenis Kendaraan:"), 0, 0);
        gridKendaraan.add(cbJenis, 1, 0);
        gridKendaraan.add(new Label("Plat Nomor:"), 0, 1);
        gridKendaraan.add(tfPlat, 1, 1);
        gridKendaraan.add(new Label("Nama Pemilik:"), 0, 2);
        gridKendaraan.add(tfPemilik, 1, 2);
        gridKendaraan.add(new Label("Jam Masuk:"), 0, 3);
        gridKendaraan.add(tfJam, 1, 3);
        gridKendaraan.add(lblKhusus, 0, 4);
        gridKendaraan.add(tfKhusus, 1, 4);
        gridKendaraan.add(btnTambah, 1, 5);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Cari plat nomor atau pemilik (Live Search)...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari:"), tfCari);

        taDaftarKendaraan = new TextArea();
        taDaftarKendaraan.setEditable(false);
        taDaftarKendaraan.setPrefRowCount(8);
        taDaftarKendaraan.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarKendaraan, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridKendaraan, new Separator(), barCari, taDaftarKendaraan);
        rootDashboard.setCenter(kontenUtama);

        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Sistem siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        cbJenis.setOnAction(e -> {
            String pilihan = cbJenis.getValue();
            if (pilihan.contains("Roda Dua")) {
                lblKhusus.setText("Helm SNI (true/false):");
                tfKhusus.setPromptText("true / false");
            } else if (pilihan.contains("Roda Empat")) {
                lblKhusus.setText("Jenis Mobil:");
                tfKhusus.setPromptText("Sedan / SUV / Minibus");
            } else {
                lblKhusus.setText("Kapasitas Baterai (kWh):");
                tfKhusus.setPromptText("Contoh: 75");
            }
        });

        btnTambah.setOnAction(e -> {
            try {
                String jenis = cbJenis.getValue();
                String plat = tfPlat.getText().trim();
                String pemilik = tfPemilik.getText().trim();
                int jam = Integer.parseInt(tfJam.getText().trim());

                if (plat.isEmpty() || pemilik.isEmpty()) {
                    lblStatusBar.setText("Gagal: Kolom plat nomor dan pemilik wajib diisi!");
                    return;
                }

                if (jenis.contains("Roda Dua")) {
                    boolean sni = Boolean.parseBoolean(tfKhusus.getText().trim());
                    areaUnila.tambahKendaraan(new KendaraanRodaDua(plat, pemilik, jam, sni));
                } else if (jenis.contains("Roda Empat")) {
                    String jMobil = tfKhusus.getText().trim();
                    areaUnila.tambahKendaraan(new KendaraanRodaEmpat(plat, pemilik, jam, jMobil));
                } else {
                    int kwh = Integer.parseInt(tfKhusus.getText().trim());
                    areaUnila.tambahKendaraan(new KendaraanListrik(plat, pemilik, jam, kwh));
                }

                tfPlat.clear();
                tfPemilik.clear();
                tfJam.clear();
                tfKhusus.clear();
                perbaruiTampilanKendaraan();
                lblStatusBar.setText("Sukses: Kendaraan " + plat + " berhasil didaftarkan.");
            } catch (NumberFormatException ex) {
                lblStatusBar.setText("Error: Jam masuk atau nilai atribut khusus harus berupa angka/boolean yang valid!");
            } catch (Exception ex) {
                lblStatusBar.setText("Error: " + ex.getMessage());
            }
        });

        btnSimpanFile.setOnAction(e -> {
            areaUnila.simpanDataKeFile();
            lblStatusBar.setText("Data berhasil disimpan ke 'data_parkir.dat'.");
        });

        btnRefresh.setOnAction(e -> {
            tfCari.clear();
            perbaruiTampilanKendaraan();
            lblStatusBar.setText("Daftar kendaraan dimuat ulang.");
        });

        btnLogout.setOnAction(e -> {
            areaUnila.simpanDataKeFile();
            primaryStage.setTitle("Sistem Parkir Kampus - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(e -> {
            String keyword = tfCari.getText();
            taDaftarKendaraan.setText(areaUnila.cariKendaraanLiveTeks(keyword));
            lblStatusBar.setText("Filter pencarian aktif untuk: \"" + keyword + "\"");
        });

        taDaftarKendaraan.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanKendaraan();
                lblStatusBar.setText("Double-click terdeteksi: Daftar kendaraan disegarkan.");
            }
        });

        return new Scene(rootDashboard, 840, 540);
    }

    private void perbaruiTampilanKendaraan() {
        taDaftarKendaraan.setText(areaUnila.getSemuaKendaraanTeks());
        lblStatistik.setText("Area Parkir: " + areaUnila.getNamaArea() + "\n" +
                             "Total Kendaraan : " + areaUnila.getJumlahKendaraan() + "\n" +
                             "Total Member    : " + areaUnila.getJumlahPemilik());
    }

    public static void main(String[] args) {
        launch(args);
    }
}