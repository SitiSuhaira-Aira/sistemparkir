package com.mycompany.sistemparkir;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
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

    private AreaParkir areaUnila;
    private Runnable onLogoutCallback;

    // Menyimpan data record ringan untuk tampilan GUI & pencarian cepat
    private final List<DataParkirGUI> daftarParkirGUI = new ArrayList<>();
    private final List<Integer> indeksTampil = new ArrayList<>();

    // --- KOMPONEN TOP & BOTTOM ---
    @FXML private Label lblJudulArea;
    @FXML private Label lblPetugasAktif;
    @FXML private Label lblStatusBar;
    @FXML private Label lblStatistik;

    // --- KOMPONEN FORM INPUT (TAB 1) ---
    @FXML private ToggleGroup tgJenisKendaraan;
    @FXML private RadioButton rbMotor;
    @FXML private RadioButton rbMobil;

    @FXML private TextField tfPlat;
    @FXML private Label lblErrorPlat;
    @FXML private TextField tfPemilik;
    @FXML private Label lblErrorPemilik;
    @FXML private TextField tfNpm;
    @FXML private Label lblErrorNpm;
    @FXML private ComboBox<String> cbZona;
    @FXML private Label lblErrorZona;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblAtributKhusus;
    @FXML private TextField tfAtributKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkSetuju;
    @FXML private Label lblErrorSetuju;

    // --- KOMPONEN LIST & LOG ---
    @FXML private TextField tfCariPlat;
    @FXML private ListView<String> lvKendaraan;
    @FXML private TextArea taLogParkir;

    // Inner class pembantu tampilan detail lengkap di GUI
    private static class DataParkirGUI {
        String jenis, plat, pemilik, npm, zona, catatan;
        LocalDate tanggal;
        int nilaiKhusus;

        DataParkirGUI(String jenis, String plat, String pemilik, String npm, String zona,
                      LocalDate tanggal, int nilaiKhusus, String catatan) {
            this.jenis = jenis;
            this.plat = plat.toUpperCase();
            this.pemilik = pemilik;
            this.npm = npm;
            this.zona = zona;
            this.tanggal = tanggal;
            this.nilaiKhusus = nilaiKhusus;
            this.catatan = catatan.isEmpty() ? "-" : catatan;
        }

        String getRingkasan() {
            return String.format("[%s] %s — %s (%s) | Zona: %s", jenis, plat, pemilik, npm, zona);
        }

        String getDetailLengkap() {
            String labelKhusus = jenis.equals("Motor") ? "Kapasitas Mesin: " + nilaiKhusus + " CC"
                                                       : "Jumlah Pintu: " + nilaiKhusus + " Pintu";
            return "Jenis Kendaraan : " + jenis
                 + "\nPlat Nomor      : " + plat
                 + "\nNama Pemilik    : " + pemilik
                 + "\nNPM / ID        : " + npm
                 + "\nZona Parkir     : " + zona
                 + "\nTanggal Masuk   : " + tanggal
                 + "\nSpesifikasi     : " + labelKhusus
                 + "\nCatatan Kondisi : " + catatan;
        }
    }

    // Dipanggil otomatis oleh FXMLLoader setelah injeksi @FXML selesai
    @FXML
    public void initialize() {
        cbZona.getItems().addAll("Zona A (Rektorat)", "Zona B (FMIPA)", "Zona C (Teknik)", "Zona D (FEB)");
        dpTanggalMasuk.setValue(LocalDate.now());
    }

    // Dipanggil dari Sistemparkir.java setelah FXML dimuat
    public void initData(AreaParkir area, String namaPetugas, Runnable onLogout) {
        this.areaUnila = area;
        this.onLogoutCallback = onLogout;
        lblPetugasAktif.setText("Petugas: " + namaPetugas);
        catatLog("Petugas '" + namaPetugas + "' masuk ke sistem.");
        refreshTampilan();
    }

    // =========================================================================
    // 1. EVENT HANDLING (ActionEvent, KeyEvent, MouseEvent)
    // =========================================================================

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbMotor.isSelected()) {
            lblAtributKhusus.setText("Kapasitas CC:");
            tfAtributKhusus.setPromptText("Angka bulat (Contoh: 150)");
        } else {
            lblAtributKhusus.setText("Jumlah Pintu:");
            tfAtributKhusus.setPromptText("Angka bulat (Contoh: 4)");
        }
        lblErrorKhusus.setText("");
        tfAtributKhusus.setStyle("");
    }

    // Pemanfaatan Parameter ActionEvent (event.getSource()) untuk 2 tombol
    @FXML
    private void handleAksiFormParkir(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnCatatMasuk".equals(sumber.getId())) {
            prosesCatatKendaraanMasuk();
        } else if ("btnResetForm".equals(sumber.getId())) {
            resetForm();
            lblStatusBar.setText("Formulir input dibersihkan.");
        }
    }

    // Pemanfaatan Parameter KeyEvent (KeyCode.ENTER)
    @FXML
    private void handleKeyFormParkir(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesCatatKendaraanMasuk();
        }
    }

    // Pemanfaatan KeyEvent untuk Live Search
    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatListKendaraan(tfCariPlat.getText());
        lblStatusBar.setText("Pencarian aktif: \"" + tfCariPlat.getText() + "\"");
    }

    // Pemanfaatan Parameter MouseEvent (getClickCount() & getButton() & getX()/getY())
    @FXML
    private void handleKlikDaftarKendaraan(MouseEvent event) {
        int idxList = lvKendaraan.getSelectionModel().getSelectedIndex();
        if (idxList < 0 || idxList >= indeksTampil.size()) return;

        DataParkirGUI terpilih = daftarParkirGUI.get(indeksTampil.get(idxList));

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Kendaraan",
                    terpilih.plat + " (" + terpilih.jenis + ")", terpilih.getDetailLengkap());
        } else if (event.getButton() == MouseButton.SECONDARY) {
            lblStatusBar.setText(String.format(
                    "Klik kanan pada '%s' di koordinat (%.0f, %.0f) — Gunakan tombol di bawah untuk Pindah Zona / Keluar.",
                    terpilih.plat, event.getX(), event.getY()));
        }
    }

    // =========================================================================
    // 2. VALIDASI INPUT BERLAPIS & ERROR HANDLING (TRY-CATCH)
    // =========================================================================

    private void prosesCatatKendaraanMasuk() {
        bersihkanError();
        boolean isValid = true;

        String jenis = rbMotor.isSelected() ? "Motor" : "Mobil";
        String plat = tfPlat.getText().trim().toUpperCase();
        String pemilik = tfPemilik.getText().trim();
        String npm = tfNpm.getText().trim();
        String zona = cbZona.getValue();
        LocalDate tanggal = dpTanggalMasuk.getValue();
        String teksKhusus = tfAtributKhusus.getText().trim();
        String catatan = taCatatan.getText().trim();

        // VALIDASI 1: Presence & Format Regex Plat Nomor Indonesia (misal: BE 1234 AB)
        if (plat.isEmpty()) {
            setErrorField(tfPlat, lblErrorPlat, "Plat nomor wajib diisi.");
            isValid = false;
        } else if (!plat.matches("^[A-Z]{1,2}\\s?\\d{1,4}\\s?[A-Z]{1,3}$")) {
            setErrorField(tfPlat, lblErrorPlat, "Format plat tidak valid (Contoh: BE 1234 AB).");
            isValid = false;
        } else if (isPlatSudahTerparkir(plat)) {
            setErrorField(tfPlat, lblErrorPlat, "Kendaraan dengan plat " + plat + " masih terparkir!");
            isValid = false;
        }

        // VALIDASI 2: Presence & Length Check Nama Pemilik
        if (pemilik.isEmpty()) {
            setErrorField(tfPemilik, lblErrorPemilik, "Nama pemilik wajib diisi.");
            isValid = false;
        } else if (pemilik.length() < 3) {
            setErrorField(tfPemilik, lblErrorPemilik, "Nama pemilik minimal 3 karakter.");
            isValid = false;
        }

        // VALIDASI 3: Regex 10 Digit NPM
        if (npm.isEmpty()) {
            setErrorField(tfNpm, lblErrorNpm, "NPM / ID wajib diisi.");
            isValid = false;
        } else if (!npm.matches("\\d{10}")) {
            setErrorField(tfNpm, lblErrorNpm, "NPM harus terdiri dari tepat 10 digit angka.");
            isValid = false;
        }

        // VALIDASI 4: Null Check ComboBox & DatePicker + Range Check Tanggal
        if (zona == null) {
            cbZona.setStyle("-fx-border-color: #dc2626;");
            lblErrorZona.setText("Silakan pilih zona parkir.");
            isValid = false;
        }

        if (tanggal == null) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk wajib dipilih.");
            isValid = false;
        } else if (tanggal.isAfter(LocalDate.now())) {
            dpTanggalMasuk.setStyle("-fx-border-color: #dc2626;");
            lblErrorTanggal.setText("Tanggal masuk tidak boleh melebihi hari ini.");
            isValid = false;
        }

        if (teksKhusus.isEmpty()) {
            setErrorField(tfAtributKhusus, lblErrorKhusus, "Kolom spesifikasi wajib diisi angka.");
            isValid = false;
        }

        // VALIDASI 5: CheckBox Persetujuan
        if (!chkSetuju.isSelected()) {
            lblErrorSetuju.setText("Wajib mencentang persetujuan aturan parkir.");
            isValid = false;
        }

        if (!isValid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Input Gagal",
                    "Data Formulir Belum Valid",
                    "Periksa kembali kolom yang ditandai warna merah sebelum menyimpan.");
            return;
        }

        // ERROR HANDLING BERLAPIS (NumberFormatException, IllegalArgumentException, Exception)
        try {
            int nilaiKhusus = Integer.parseInt(teksKhusus);

            if (rbMotor.isSelected() && (nilaiKhusus < 50 || nilaiKhusus > 1500)) {
                throw new IllegalArgumentException("Kapasitas CC motor harus antara 50 hingga 1500 CC.");
            }
            if (rbMobil.isSelected() && (nilaiKhusus < 2 || nilaiKhusus > 6)) {
                throw new IllegalArgumentException("Jumlah pintu mobil harus antara 2 hingga 6 pintu.");
            }

            DataParkirGUI dataBaru = new DataParkirGUI(jenis, plat, pemilik, npm, zona, tanggal, nilaiKhusus, catatan);
            daftarParkirGUI.add(dataBaru);

            catatLog("MASUK  | " + dataBaru.getRingkasan());
            resetForm();
            refreshTampilan();

            lblStatusBar.setText("Kendaraan " + plat + " berhasil dicatat masuk.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Kendaraan Terdaftar",
                    "Kendaraan " + plat + " (" + jenis + ") berhasil masuk ke " + zona + ".");

        } catch (NumberFormatException e) {
            setErrorField(tfAtributKhusus, lblErrorKhusus, "Wajib diisi angka bulat (bukan huruf/simbol).");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Tipe Data",
                    "NumberFormatException Terdeteksi",
                    "Kolom Kapasitas CC / Jumlah Pintu hanya boleh diisi dengan angka bulat.");
        } catch (IllegalArgumentException e) {
            setErrorField(tfAtributKhusus, lblErrorKhusus, e.getMessage());
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar",
                    "Nilai Di Luar Batas Wajar", e.getMessage());
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Kesalahan Sistem",
                    "Terjadi kesalahan tak terduga", e.getMessage());
            e.printStackTrace();
        }
    }

    // =========================================================================
    // 3. IMPLEMENTASI ALERT & DIALOG (TextInputDialog, ChoiceDialog, Confirm)
    // =========================================================================

    // TextInputDialog untuk Pencarian Cepat Plat Nomor
    @FXML
    private void handleCariDialog(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Kendaraan", "Pencarian Plat Nomor",
                "Masukkan nomor plat yang dicari (Contoh: BE 1234 AB):", "");

        hasil.ifPresent(platCari -> {
            if (platCari.trim().isEmpty()) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Input Kosong", "Plat nomor pencarian tidak boleh kosong.");
                return;
            }
            for (DataParkirGUI d : daftarParkirGUI) {
                if (d.plat.equalsIgnoreCase(platCari.trim())) {
                    DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Kendaraan Ditemukan",
                            d.plat + " — Terparkir di " + d.zona, d.getDetailLengkap());
                    return;
                }
            }
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Tidak Ditemukan",
                    "Kendaraan Tidak Ada", "Plat nomor '" + platCari.toUpperCase() + "' tidak ditemukan di area parkir.");
        });
    }

    // ChoiceDialog untuk memindahkan Zona Parkir kendaraan terpilih
    @FXML
    private void handleUbahZona(ActionEvent event) {
        try {
            int idxList = lvKendaraan.getSelectionModel().getSelectedIndex();
            if (idxList < 0) {
                throw new NullPointerException("Pilih terlebih dahulu satu kendaraan pada daftar di atas!");
            }

            DataParkirGUI terpilih = daftarParkirGUI.get(indeksTampil.get(idxList));
            List<String> daftarZona = List.of("Zona A (Rektorat)", "Zona B (FMIPA)", "Zona C (Teknik)", "Zona D (FEB)");

            Optional<String> hasilZona = DialogHelper.tampilkanPilihan(
                    "Pindah Zona Parkir", "Pembaruan Lokasi Parkir: " + terpilih.plat,
                    "Pilih zona parkir tujuan:", terpilih.zona, daftarZona);

            hasilZona.ifPresent(zonaBaru -> {
                String zonaLama = terpilih.zona;
                terpilih.zona = zonaBaru;
                catatLog("PINDAH | " + terpilih.plat + " dipindahkan dari " + zonaLama + " ke " + zonaBaru);
                refreshTampilan();
                lblStatusBar.setText("Zona parkir " + terpilih.plat + " diubah ke " + zonaBaru);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Zona Diperbarui",
                        "Kendaraan " + terpilih.plat + " berhasil dipindahkan ke " + zonaBaru + ".");
            });
        } catch (NullPointerException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Ada Pilihan", e.getMessage());
        }
    }

    // AlertType.CONFIRMATION untuk Proses Kendaraan Keluar
    @FXML
    private void handleKendaraanKeluar(ActionEvent event) {
        int idxList = lvKendaraan.getSelectionModel().getSelectedIndex();
        if (idxList < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Belum Dipilih",
                    "Pilih kendaraan pada daftar yang akan diproses keluar terlebih dahulu.");
            return;
        }

        int idxAsli = indeksTampil.get(idxList);
        DataParkirGUI target = daftarParkirGUI.get(idxAsli);

        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Kendaraan Keluar",
                "Proses Keluar: " + target.plat + " (" + target.pemilik + ")",
                "Apakah Anda yakin kendaraan ini telah keluar dari area parkir?");

        if (setuju) {
            daftarParkirGUI.remove(idxAsli);
            catatLog("KELUAR | " + target.getRingkasan());
            refreshTampilan();
            lblStatusBar.setText("Kendaraan " + target.plat + " telah keluar dari area parkir.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Kendaraan Keluar",
                    "Data kendaraan " + target.plat + " telah dihapus dari daftar parkir aktif.");
        }
    }

    // TextInputDialog untuk Mengubah Nama Area Parkir
    @FXML
    private void handleUbahNamaArea(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Area", "Identitas Area Parkir Kampus",
                "Masukkan nama area parkir baru:", lblJudulArea.getText());

        hasil.ifPresent(namaBaru -> {
            if (namaBaru.trim().length() < 4) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Terlalu Pendek",
                        "Nama area parkir minimal terdiri dari 4 karakter.");
            } else {
                lblJudulArea.setText(namaBaru.trim().toUpperCase());
                lblStatusBar.setText("Nama area diperbarui menjadi: " + namaBaru.trim());
            }
        });
    }

    @FXML
    private void handleSimpanData(ActionEvent event) {
        if (areaUnila != null) {
            areaUnila.simpanDataKeFile();
        }
        catatLog("SIMPAN | Data parkir disimpan ke penyimpanan lokal.");
        lblStatusBar.setText("Data parkir berhasil disimpan.");
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Penyimpanan Berhasil",
                "Seluruh data aktivitas parkir telah berhasil disimpan.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout", "Keluar dari Dashboard Utama",
                "Data akan disimpan otomatis sebelum kembali ke halaman Login. Lanjutkan?");
        if (setuju && onLogoutCallback != null) {
            if (areaUnila != null) areaUnila.simpanDataKeFile();
            onLogoutCallback.run();
        }
    }

    // =========================================================================
    // HELPER INTERNAL
    // =========================================================================

    private boolean isPlatSudahTerparkir(String plat) {
        for (DataParkirGUI d : daftarParkirGUI) {
            if (d.plat.equalsIgnoreCase(plat)) return true;
        }
        return false;
    }

    private void refreshTampilan() {
        muatListKendaraan(tfCariPlat.getText());
        lblStatistik.setText("Total Terparkir: " + daftarParkirGUI.size() + " Kendaraan");
    }

    private void muatListKendaraan(String filter) {
        lvKendaraan.getItems().clear();
        indeksTampil.clear();

        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        for (int i = 0; i < daftarParkirGUI.size(); i++) {
            DataParkirGUI d = daftarParkirGUI.get(i);
            if (kunci.isEmpty() || d.plat.toLowerCase().contains(kunci) || d.pemilik.toLowerCase().contains(kunci)) {
                lvKendaraan.getItems().add((indeksTampil.size() + 1) + ". " + d.getRingkasan());
                indeksTampil.add(i);
            }
        }
    }

    private void catatLog(String pesan) {
        String waktu = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        if (taLogParkir != null) {
            taLogParkir.appendText("[" + waktu + "] " + pesan + "\n");
        }
    }

    private void setErrorField(TextField field, Label labelError, String pesan) {
        field.setStyle("-fx-border-color: #dc2626;");
        labelError.setText(pesan);
    }

    private void bersihkanError() {
        tfPlat.setStyle(""); lblErrorPlat.setText("");
        tfPemilik.setStyle(""); lblErrorPemilik.setText("");
        tfNpm.setStyle(""); lblErrorNpm.setText("");
        cbZona.setStyle(""); lblErrorZona.setText("");
        dpTanggalMasuk.setStyle(""); lblErrorTanggal.setText("");
        tfAtributKhusus.setStyle(""); lblErrorKhusus.setText("");
        lblErrorSetuju.setText("");
    }

    private void resetForm() {
        rbMotor.setSelected(true);
        lblAtributKhusus.setText("Kapasitas CC:");
        tfPlat.clear();
        tfPemilik.clear();
        tfNpm.clear();
        cbZona.setValue(null);
        dpTanggalMasuk.setValue(LocalDate.now());
        tfAtributKhusus.clear();
        taCatatan.clear();
        chkSetuju.setSelected(false);
        bersihkanError();
    }
}