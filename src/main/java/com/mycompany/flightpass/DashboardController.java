package com.mycompany.flightpass;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;

public class DashboardController {

    private FlightPassManager sistemPenerbangan;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    // --- KOMPONEN TOP & BOTTOM ---
    @FXML private Label lblJudulMaskapai;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    // --- KOMPONEN FORM INPUT (FXML) ---
    @FXML private ToggleGroup tgKelasTiket;
    @FXML private RadioButton rbEkonomi;
    @FXML private RadioButton rbBisnis;
    @FXML private RadioButton rbFirstClass;

    @FXML private TextField tfKode;
    @FXML private Label lblErrorKode;
    @FXML private TextField tfNama;
    @FXML private Label lblErrorNama;
    @FXML private ComboBox<String> cbRute;
    @FXML private Label lblErrorRute;
    @FXML private DatePicker dpTanggalTerbang;
    @FXML private Label lblErrorTanggal;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkAsuransi;

    // --- KOMPONEN DAFTAR MANIFEST ---
    @FXML private TextField tfCari;
    @FXML private ListView<String> lvManifest;

    // Dipanggil otomatis oleh FXMLLoader setelah injeksi @FXML selesai
    @FXML
    public void initialize() {
        cbRute.getItems().addAll("CGK - DPS", "CGK - SUB", "TKG - CGK", "CGK - SIN", "SUB - KNO");
        dpTanggalTerbang.setValue(LocalDate.now());
    }

    // Disuntikkan dari MainApp.java setelah FXMLLoader.load() selesai
    public void initData(FlightPassManager manager, String namaPetugas, Runnable onLogout) {
        this.sistemPenerbangan = manager;
        this.onLogoutCallback = onLogout;

        lblJudulMaskapai.setText(sistemPenerbangan.getNamaMaskapai().toUpperCase());
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        refreshSemuaTampilan();
    }

    @FXML
    private void handlePilihKelas(ActionEvent event) {
        if (rbEkonomi.isSelected()) {
            lblKhusus.setText("Bagasi (Kg):");
            tfKhusus.setPromptText("Contoh: 20");
        } else if (rbBisnis.isSelected()) {
            lblKhusus.setText("Akses Lounge:");
            tfKhusus.setPromptText("true atau false");
        } else {
            lblKhusus.setText("Plat Limousine:");
            tfKhusus.setPromptText("Contoh: B 1 VIP");
        }
        lblErrorKhusus.setText("");
        tfKhusus.setStyle("");
    }

    // 1. Pemanfaatan Parameter ActionEvent (event.getSource) untuk 2 tombol berbeda
    @FXML
    private void handleAksiTiket(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambahTiket".equals(sumber.getId())) {
            prosesTambahTiket();
        } else if ("btnResetForm".equals(sumber.getId())) {
            resetFormTiket();
            lblStatusBar.setText("Form entry tiket dibersihkan.");
        }
    }

    // 2. Pemanfaatan Parameter KeyEvent (KeyCode.ENTER pada TextField)
    @FXML
    private void handleKeyForm(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahTiket();
        }
    }

    private void prosesTambahTiket() {
        bersihkanErrorForm();
        boolean isValid = true;

        String kode = tfKode.getText().trim().toUpperCase();
        String nama = tfNama.getText().trim();
        String rute = cbRute.getValue();
        LocalDate tanggal = dpTanggalTerbang.getValue();
        String teksHarga = tfHarga.getText().trim();
        String teksKhusus = tfKhusus.getText().trim();

        // VALIDASI 1: Presence, Regex (3 huruf + 2-3 angka) & Uniqueness Check
        if (kode.isEmpty()) {
            setErrorField(tfKode, lblErrorKode, "Kode booking wajib diisi.");
            isValid = false;
        } else if (!kode.matches("^[A-Z]{3}\\d{2,3}$")) {
            setErrorField(tfKode, lblErrorKode, "Format harus 3 huruf kapital + 2-3 angka (cth: ECO01).");
            isValid = false;
        } else if (sistemPenerbangan.isKodeTerdaftar(kode)) {
            setErrorField(tfKode, lblErrorKode, "Kode '" + kode + "' sudah terdaftar (duplikasi ditolak).");
            isValid = false;
        }

        // VALIDASI 2: Presence & Length Check
        if (nama.isEmpty()) {
            setErrorField(tfNama, lblErrorNama, "Nama penumpang wajib diisi.");
            isValid = false;
        } else if (nama.length() < 3) {
            setErrorField(tfNama, lblErrorNama, "Nama penumpang minimal 3 karakter.");
            isValid = false;
        }

        // VALIDASI 3: Null Check pada ComboBox & DatePicker + Boundary Check
        if (rute == null) {
            cbRute.setStyle("-fx-border-color: #dc2626;");
            lblErrorRute.setText("Silakan pilih rute penerbangan.");
            isValid = false;
        }

        if (tanggal == null) {
            dpTanggalTerbang.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal terbang wajib dipilih.");
            isValid = false;
        } else if (tanggal.isBefore(LocalDate.now())) {
            dpTanggalTerbang.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal terbang tidak boleh sebelum hari ini.");
            isValid = false;
        }

        if (teksHarga.isEmpty()) {
            setErrorField(tfHarga, lblErrorHarga, "Harga dasar wajib diisi.");
            isValid = false;
        }

        if (teksKhusus.isEmpty()) {
            setErrorField(tfKhusus, lblErrorKhusus, "Kolom spesifikasi kelas wajib diisi.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Data Tiket Belum Valid",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan.");
            return;
        }

        // ERROR HANDLING BERLAPIS: NumberFormatException, IllegalArgumentException, Exception
        try {
            double harga = Double.parseDouble(teksHarga);
            if (harga <= 0) {
                throw new IllegalArgumentException("Harga tiket harus lebih besar dari Rp 0.");
            }

            Tiket tiketBaru;
            if (rbEkonomi.isSelected()) {
                int bagasi = Integer.parseInt(teksKhusus);
                if (bagasi < 0) {
                    throw new IllegalArgumentException("Kapasitas bagasi tidak boleh negatif.");
                }
                tiketBaru = new TiketEkonomi(kode, nama, rute, harga, bagasi);
            } else if (rbBisnis.isSelected()) {
                if (!teksKhusus.equalsIgnoreCase("true") && !teksKhusus.equalsIgnoreCase("false")) {
                    throw new IllegalArgumentException("Akses Lounge wajib diisi 'true' atau 'false'.");
                }
                boolean lounge = Boolean.parseBoolean(teksKhusus);
                tiketBaru = new TiketBisnis(kode, nama, rute, harga, lounge);
            } else {
                tiketBaru = new TiketFirstClass(kode, nama, rute, harga, teksKhusus);
            }

            // Menyimpan metadata tambahan dari DatePicker, TextArea, dan CheckBox
            tiketBaru.setTanggalTerbang(tanggal);
            tiketBaru.setCatatan(taCatatan.getText().trim());
            tiketBaru.setAsuransi(chkAsuransi.isSelected());

            sistemPenerbangan.tambahEntryTiket(tiketBaru);
            resetFormTiket();
            refreshSemuaTampilan();

            lblStatusBar.setText("Tiket \"" + kode + "\" berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Data tiket berhasil ditambahkan ke manifest penerbangan.");

        } catch (NumberFormatException e) {
            setErrorField(tfHarga, lblErrorHarga, "Pastikan harga dan bagasi berupa angka yang valid.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Harga Dasar dan Bagasi (Kg) hanya boleh diisi dengan angka.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfHarga, lblErrorHarga, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Input Tidak Sesuai Ketentuan", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Gagal Menambahkan Tiket", e.getMessage());
            e.printStackTrace();
        }
    }

    // 3. KeyEvent Live Search
    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListManifest(tfCari.getText());
        lblStatusBar.setText("Filter pencarian aktif: \"" + tfCari.getText() + "\"");
    }

    // 4. MouseEvent: Klik Ganda (getClickCount) & Klik Kanan (MouseButton.SECONDARY + getX/getY)
    @FXML
    private void handleKlikManifest(MouseEvent event) {
        int idxList = lvManifest.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) return;

        Tiket terpilih = sistemPenerbangan.getTiketInt(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Tiket Penerbangan",
                    "Kode Booking: " + terpilih.getKodeBooking(),
                    terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f) — Gunakan tombol di bawah untuk Diskon/Hapus.",
                    terpilih.getKodeBooking(), event.getX(), event.getY()));
        }
    }

    // 5. TextInputDialog + Custom Exception (TiketTidakDitemukanException)
    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Tiket (Exact)", "Pencarian Kode Booking",
                "Masukkan kode booking tiket:", "");

        hasil.ifPresent(kodeCari -> {
            if (kodeCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Kode booking tidak boleh kosong.");
                return;
            }
            try {
                Tiket ditemukan = sistemPenerbangan.cariTiket(kodeCari.trim());
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Tiket Ditemukan",
                        "Kode: " + ditemukan.getKodeBooking(), ditemukan.getDetailLengkap());
            } catch (TiketTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan",
                        "Custom Exception Tertangkap", e.getMessage());
            }
        });
    }

    // 6. ChoiceDialog<String> + Penanganan NullPointerException jika belum memilih item
    @FXML
    private void handleDiskon(ActionEvent event) {
        try {
            int idxList = lvManifest.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu tiket pada daftar sebelum memberi diskon.");
            }
            Tiket terpilih = sistemPenerbangan.getTiketInt(indeksTampil.get(idxList));

            List<String> pilihanDiskon = List.of("5%", "10%", "15%", "20%");
            Optional<String> hasilDiskon = DialogHelper.tampilkanPilihan(
                    "Terapkan Diskon Tiket", "Promo untuk Kode: " + terpilih.getKodeBooking(),
                    "Pilih besaran potongan harga:", "10%", pilihanDiskon);

            hasilDiskon.ifPresent(persenTeks -> {
                double persen = Double.parseDouble(persenTeks.replace("%", ""));
                terpilih.terapkanDiskon(persen);
                refreshSemuaTampilan();
                lblStatusBar.setText("Diskon " + persenTeks + " berhasil diterapkan pada " + terpilih.getKodeBooking());
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Diskon Berhasil",
                        "Harga baru tiket " + terpilih.getKodeBooking() + ": Rp" + String.format("%.0f", terpilih.getHargaDasar()));
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    // 7. AlertType.CONFIRMATION dengan Optional<ButtonType> untuk Hapus Data
    @FXML
    private void handleHapusTiket(ActionEvent event) {
        int idxList = lvManifest.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih tiket yang ingin dihapus dari daftar terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        Tiket target = sistemPenerbangan.getTiketInt(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Tiket: " + target.getKodeBooking() + " (" + target.getNamaPenumpang() + ")",
                "Apakah Anda yakin ingin menghapus data tiket ini secara permanen?");

        if (setuju) {
            sistemPenerbangan.hapusTiket(idxAsli);
            refreshSemuaTampilan();
            lblStatusBar.setText("Tiket \"" + target.getKodeBooking() + "\" telah dihapus.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Terhapus", "Data tiket berhasil dihapus.");
        }
    }

    // 8. TextInputDialog untuk Ubah Nama Maskapai
    @FXML
    private void handleUbahMaskapai(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Maskapai", "Pembaruan Identitas Sistem",
                "Masukkan nama maskapai baru:", sistemPenerbangan.getNamaMaskapai());

        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 3) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek",
                        "Nama maskapai minimal 3 karakter.");
            } else {
                sistemPenerbangan.setNamaMaskapai(namaBaru.trim());
                lblJudulMaskapai.setText(sistemPenerbangan.getNamaMaskapai().toUpperCase());
                lblStatusBar.setText("Nama maskapai diubah menjadi: " + namaBaru.trim());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        sistemPenerbangan.simpanDataKeFile();
        lblStatusBar.setText("Data tiket berhasil disimpan ke data_flightpass.dat.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                "Seluruh data manifest tiket telah diserialisasi ke data_flightpass.dat.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            sistemPenerbangan.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    // --- HELPER INTERNAL PEMBARUAN UI & VALIDASI ---
    private void refreshSemuaTampilan() {
        muatListManifest(tfCari.getText());
        lblStatistik.setText("Total Tiket: " + sistemPenerbangan.getJumlahTiket()
                + " | Total Member: " + sistemPenerbangan.getJumlahMember());
    }

    private void muatListManifest(String filter) {
        lvManifest.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        ArrayList<Tiket> semua = sistemPenerbangan.getDaftarManifest();

        for (int i = 0; i < semua.size(); i++) {
            Tiket t = semua.get(i);
            if (kunci.isEmpty()
                    || t.getKodeBooking().toLowerCase().contains(kunci)
                    || t.getNamaPenumpang().toLowerCase().contains(kunci)
                    || t.getRute().toLowerCase().contains(kunci)) {
                lvManifest.getItems().add((indeksTampil.size() + 1) + ". " + t.getInfoTeks());
                indeksTampil.add(i);
            }
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanErrorForm() {
        tfKode.setStyle("");         lblErrorKode.setText("");
        tfNama.setStyle("");         lblErrorNama.setText("");
        cbRute.setStyle("");         lblErrorRute.setText("");
        dpTanggalTerbang.setStyle(""); lblErrorTanggal.setText("");
        tfHarga.setStyle("");        lblErrorHarga.setText("");
        tfKhusus.setStyle("");       lblErrorKhusus.setText("");
    }

    private void resetFormTiket() {
        bersihkanErrorForm();
        rbEkonomi.setSelected(true);
        handlePilihKelas(null);
        tfKode.clear();
        tfNama.clear();
        cbRute.setValue(null);
        dpTanggalTerbang.setValue(LocalDate.now());
        tfHarga.clear();
        tfKhusus.clear();
        taCatatan.clear();
        chkAsuransi.setSelected(true);
    }
}