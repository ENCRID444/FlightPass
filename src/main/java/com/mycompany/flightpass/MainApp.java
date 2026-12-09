package com.mycompany.flightpass;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MainApp extends Application {

    // Model utama dari tahap sebelumnya (tetap dipakai ulang)
    private FlightPassManager sistemPenerbangan;

    // Referensi Stage & 2 Scene untuk perpindahan halaman
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    // Komponen Dashboard yang diperbarui secara dinamis
    private Label lblPetugasAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taDaftarTiket;
    private TextField tfCari;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        // Inisialisasi backend & muat data dari file biner (Deserialization Modul 11)
        sistemPenerbangan = new FlightPassManager();
        sistemPenerbangan.bukaSistem();
        sistemPenerbangan.muatDataDariFile();

        // Membangun dua Scene berbeda
        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // === 1. PENGATURAN STAGE (WINDOW) ===
        primaryStage.setTitle("FlightPass - Login Petugas");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        // Otomatis simpan data (Serialization) saat jendela ditutup lewat tombol [X]
        primaryStage.setOnCloseRequest(event -> {
            sistemPenerbangan.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data otomatis tersimpan.");
        });

        primaryStage.show();
    }

    // =========================================================================
    // SCENE 1: HALAMAN LOGIN (VBox, GridPane, dan HBox)
    // =========================================================================
    private Scene buatSceneLogin() {
        // LAYOUT 1: VBox sebagai wadah utama halaman Login
        VBox rootLogin = new VBox(15);
        rootLogin.setPadding(new Insets(25));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #f4f6f9;");

        // CONTROL 1: Label
        Label lblJudul = new Label("FLIGHTPASS AIRLINES SYSTEM");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");
        Label lblSubjudul = new Label("Silakan login menggunakan akun petugas (admin / 1234)");
        lblSubjudul.setStyle("-fx-font-size: 12px; -fx-text-fill: #555555;");

        // LAYOUT 2: GridPane untuk menyusun form input berpasangan
        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        // CONTROL 2: TextField
        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Masukkan username...");
        tfUsername.setPrefWidth(210);

        Label lblPass = new Label("Password:");
        // CONTROL 3: PasswordField
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Masukkan password...");
        pfPassword.setPrefWidth(210);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUsername, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPassword, 1, 1);

        Label lblInfoLogin = new Label("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
        lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");

        // CONTROL 4: Button
        Button btnLogin = new Button("Masuk");
        btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;");
        btnLogin.setPrefWidth(100);

        Button btnReset = new Button("Reset");
        btnReset.setStyle("-fx-background-color: #e2e8f0; -fx-text-fill: #1e293b;");
        btnReset.setPrefWidth(100);

        // LAYOUT 3: HBox untuk menyusun tombol secara horizontal
        HBox boxTombol = new HBox(10, btnLogin, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSubjudul, gridForm, boxTombol, lblInfoLogin);
        Scene scene = new Scene(rootLogin, 420, 310);

        // --- VARIASI EVENT DASAR DI SCENE LOGIN ---
        Runnable aksiLogin = () -> {
            String user = tfUsername.getText().trim();
            String pass = pfPassword.getText();

            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblPetugasAktif.setText("Petugas: " + user);
                perbaruiTampilanManifest();
                lblStatusBar.setText("Berhasil login sebagai " + user + ".");

                // BERPINDAH SCENE pada Stage yang sama
                primaryStage.setTitle("FlightPass - Dashboard Manajemen Tiket");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(860);
                primaryStage.setMinHeight(560);
                primaryStage.centerOnScreen();

                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Tips: Tekan Enter untuk masuk, atau ESC untuk reset form.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
            } else {
                lblInfoLogin.setText("Login gagal! Gunakan username 'admin' dan password '1234'.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        // 1. ActionEvent (Klik tombol & tekan Enter pada PasswordField)
        btnLogin.setOnAction(event -> aksiLogin.run());
        pfPassword.setOnAction(event -> aksiLogin.run());
        btnReset.setOnAction(event -> {
            tfUsername.clear();
            pfPassword.clear();
            lblInfoLogin.setText("Form login telah dibersihkan.");
            lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #666666;");
        });

        // 2. MouseEvent (Efek Hover saat kursor masuk & keluar tombol)
        btnLogin.setOnMouseEntered(event ->
                btnLogin.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnLogin.setOnMouseExited(event ->
                btnLogin.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold;"));

        // 3. KeyEvent (Shortcut tombol ESC pada keyboard untuk mereset input)
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tfUsername.clear();
                pfPassword.clear();
                lblInfoLogin.setText("Shortcut [ESC] ditekan: Form direset.");
                lblInfoLogin.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    // =========================================================================
    // SCENE 2: DASHBOARD UTAMA (BorderPane, HBox, VBox, GridPane)
    // =========================================================================
    private Scene buatSceneDashboard() {
        // LAYOUT 4: BorderPane sebagai kerangka utama aplikasi
        BorderPane rootDashboard = new BorderPane();

        // --- ZONA TOP: Header / Navbar (HBox) ---
        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        Label lblAppTitle = new Label("FLIGHTPASS - DASHBOARD MANAJEMEN TIKET");
        lblAppTitle.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugasAktif = new Label("Petugas: -");
        lblPetugasAktif.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblAppTitle, spacer, lblPetugasAktif, btnLogout);
        rootDashboard.setTop(navbar);

        // --- ZONA LEFT: Sidebar Ringkasan & Aksi Cepat (VBox) ---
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

        Button btnRefresh = new Button("Muat Ulang Daftar");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHintMouse = new Label("Tip: Klik ganda area daftar manifest untuk refresh cepat.");
        lblHintMouse.setWrapText(true);
        lblHintMouse.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        sidebar.getChildren().addAll(lblMenu, lblStatistik, btnSimpanFile, btnRefresh, lblHintMouse);
        rootDashboard.setLeft(sidebar);

        // --- ZONA CENTER: Form Entry Tiket & Daftar Manifest (VBox + GridPane) ---
        VBox kontenUtama = new VBox(12);
        kontenUtama.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Entry Tiket Penerbangan Baru");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1f3a5f;");

        GridPane gridTiket = new GridPane();
        gridTiket.setHgap(10);
        gridTiket.setVgap(8);

        // CONTROL 5: ComboBox untuk memilih kelas tiket
        ComboBox<String> cbKelas = new ComboBox<>();
        cbKelas.getItems().addAll("Ekonomi", "Bisnis", "First Class");
        cbKelas.setValue("Ekonomi");
        cbKelas.setPrefWidth(230);

        TextField tfKode = new TextField();
        tfKode.setPromptText("Contoh: ECO02");
        tfKode.setPrefWidth(230);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Nama lengkap penumpang");

        TextField tfRute = new TextField();
        tfRute.setPromptText("Contoh: CGK - DPS");

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 850000");

        Label lblKhusus = new Label("Bagasi (Kg):");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: 20");

        Button btnTambah = new Button("Tambah Tiket");
        btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;");

        gridTiket.add(new Label("Kelas Tiket:"), 0, 0);
        gridTiket.add(cbKelas, 1, 0);
        gridTiket.add(new Label("Kode Booking:"), 0, 1);
        gridTiket.add(tfKode, 1, 1);
        gridTiket.add(new Label("Nama Penumpang:"), 0, 2);
        gridTiket.add(tfNama, 1, 2);
        gridTiket.add(new Label("Rute Penerbangan:"), 2, 0);
        gridTiket.add(tfRute, 3, 0);
        gridTiket.add(new Label("Harga Dasar (Rp):"), 2, 1);
        gridTiket.add(tfHarga, 3, 1);
        gridTiket.add(lblKhusus, 2, 2);
        gridTiket.add(tfKhusus, 3, 2);
        gridTiket.add(btnTambah, 1, 3);

        // Bar Pencarian (HBox)
        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Ketik kode booking, nama, atau rute untuk Live Search...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        barCari.getChildren().addAll(new Label("Cari Tiket:"), tfCari);

        // CONTROL 6: TextArea untuk menampilkan daftar manifest tiket
        taDaftarTiket = new TextArea();
        taDaftarTiket.setEditable(false);
        taDaftarTiket.setPrefRowCount(8);
        taDaftarTiket.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taDaftarTiket, Priority.ALWAYS);

        kontenUtama.getChildren().addAll(lblFormHeader, gridTiket, barCari, taDaftarTiket);
        rootDashboard.setCenter(kontenUtama);

        // --- ZONA BOTTOM: Status Bar (HBox) ---
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f1f5f9; -fx-border-color: #cbd5e1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #334155;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        // --- VARIASI EVENT DASAR DI SCENE DASHBOARD ---

        // 1. ActionEvent: Mengubah label atribut khusus saat kelas tiket dipilih
        cbKelas.setOnAction(event -> {
            String kelas = cbKelas.getValue();
            if ("Ekonomi".equals(kelas)) {
                lblKhusus.setText("Bagasi (Kg):");
                tfKhusus.setPromptText("Contoh: 20");
            } else if ("Bisnis".equals(kelas)) {
                lblKhusus.setText("Akses Lounge:");
                tfKhusus.setPromptText("true atau false");
            } else {
                lblKhusus.setText("Plat Limousine:");
                tfKhusus.setPromptText("Contoh: B 1 VIP");
            }
        });

        // 2. ActionEvent: Menambahkan objek Tiket ke FlightPassManager
        btnTambah.setOnAction(event -> {
            try {
                String kelas = cbKelas.getValue();
                String kode = tfKode.getText().trim();
                String nama = tfNama.getText().trim();
                String rute = tfRute.getText().trim();
                double harga = Double.parseDouble(tfHarga.getText().trim());
                String khusus = tfKhusus.getText().trim();

                if (kode.isEmpty() || nama.isEmpty() || rute.isEmpty() || khusus.isEmpty()) {
                    lblStatusBar.setText("Gagal: Semua kolom wajib diisi!");
                    return;
                }

                if ("Ekonomi".equals(kelas)) {
                    int bagasi = Integer.parseInt(khusus);
                    sistemPenerbangan.tambahEntryTiket(new TiketEkonomi(kode, nama, rute, harga, bagasi));
                } else if ("Bisnis".equals(kelas)) {
                    if (!khusus.equalsIgnoreCase("true") && !khusus.equalsIgnoreCase("false")) {
                        lblStatusBar.setText("Error: Akses Lounge harus diisi 'true' atau 'false'!");
                        return;
                    }
                    boolean lounge = Boolean.parseBoolean(khusus);
                    sistemPenerbangan.tambahEntryTiket(new TiketBisnis(kode, nama, rute, harga, lounge));
                } else {
                    sistemPenerbangan.tambahEntryTiket(new TiketFirstClass(kode, nama, rute, harga, khusus));
                }

                tfKode.clear();
                tfNama.clear();
                tfRute.clear();
                tfHarga.clear();
                tfKhusus.clear();
                perbaruiTampilanManifest();
                lblStatusBar.setText("Sukses: Tiket \"" + kode + "\" berhasil ditambahkan ke manifest.");
            } catch (NumberFormatException e) {
                lblStatusBar.setText("Error: Harga dasar dan bagasi harus berupa angka!");
            } catch (Exception e) {
                lblStatusBar.setText("Error: " + e.getMessage());
            }
        });

        // 3. ActionEvent: Simpan data ke file .dat (Serialization) & Refresh
        btnSimpanFile.setOnAction(event -> {
            sistemPenerbangan.simpanDataKeFile();
            lblStatusBar.setText("Data tiket & member berhasil disimpan ke data_flightpass.dat.");
        });

        btnRefresh.setOnAction(event -> {
            tfCari.clear();
            perbaruiTampilanManifest();
            lblStatusBar.setText("Daftar manifest tiket berhasil dimuat ulang.");
        });

        // 4. ActionEvent: Logout -> Kembali ke Scene 1 (Login)
        btnLogout.setOnAction(event -> {
            sistemPenerbangan.simpanDataKeFile();
            primaryStage.setTitle("FlightPass - Login Petugas");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(320);
            primaryStage.setWidth(420);
            primaryStage.setHeight(330);
            primaryStage.centerOnScreen();
        });

        // 5. KeyEvent: Live Search setiap kali pengguna mengetik di kolom pencarian
        tfCari.setOnKeyReleased(event -> {
            String kataKunci = tfCari.getText();
            taDaftarTiket.setText(sistemPenerbangan.cariTiketLiveTeks(kataKunci));
            lblStatusBar.setText("Filter pencarian aktif: \"" + kataKunci + "\"");
        });

        // 6. MouseEvent: Efek Hover pada tombol & Double-Click pada daftar manifest
        btnTambah.setOnMouseEntered(event -> {
            btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");
            lblStatusBar.setText("Klik untuk menambahkan data tiket baru ke sistem.");
        });
        btnTambah.setOnMouseExited(event ->
                btnTambah.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white; -fx-font-weight: bold;"));

        taDaftarTiket.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanManifest();
                lblStatusBar.setText("Double-click terdeteksi: Daftar manifest disegarkan.");
            }
        });

        return new Scene(rootDashboard, 880, 560);
    }

    private void perbaruiTampilanManifest() {
        taDaftarTiket.setText(sistemPenerbangan.getSemuaManifestTeks());
        lblStatistik.setText(
                "Lounge : Executive Lounge\n"
                + "Total Tiket  : " + sistemPenerbangan.getJumlahTiket() + "\n"
                + "Total Member : " + sistemPenerbangan.getJumlahMember()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}