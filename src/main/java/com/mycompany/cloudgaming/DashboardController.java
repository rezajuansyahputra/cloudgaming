package com.mycompany.cloudgaming;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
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

    private static final String PATTERN_USERNAME = "^[A-Za-z0-9_]{3,15}$";
    private static final String PATTERN_EMAIL = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";
    private static final String PATTERN_KODE_GAME = "^G\\d{3}$";
    private static final String GAYA_ERROR = "-fx-border-color: #c62828; -fx-border-width: 1.5; -fx-border-radius: 3;";

    @FXML private Label lblPengguna;
    @FXML private Label lblStatus;
    @FXML private Label lblStatistik;

    @FXML private ToggleGroup tgTipe;
    @FXML private RadioButton rbGratis;
    @FXML private RadioButton rbPremium;
    @FXML private RadioButton rbVip;
    @FXML private TextField tfUsername;
    @FXML private TextField tfEmail;
    @FXML private ComboBox<String> cbResolusi;
    @FXML private DatePicker dpTanggal;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkSetuju;
    @FXML private CheckBox chkNewsletter;
    @FXML private Label lblErrUsername;
    @FXML private Label lblErrEmail;
    @FXML private Label lblErrResolusi;
    @FXML private Label lblErrTanggal;
    @FXML private Label lblErrSetuju;

    @FXML private TextField tfCari;
    @FXML private ComboBox<String> cbFilterTipe;
    @FXML private ListView<Member> lvMember;

    @FXML private TextField tfKodeGame;
    @FXML private TextField tfJudulGame;
    @FXML private ComboBox<String> cbGenre;
    @FXML private Label lblErrKode;
    @FXML private Label lblErrJudul;
    @FXML private Label lblErrGenre;
    @FXML private TextArea taGame;

    @FXML private ComboBox<Member> cbMemberTransaksi;
    @FXML private ComboBox<Game> cbGameTransaksi;
    @FXML private TextField tfDurasi;
    @FXML private Label lblErrDurasi;
    @FXML private TextArea taHasilTransaksi;

    @FXML private TextArea taOutput;

    private PlatformCloudGaming platform;
    private Runnable aksiLogout;

    @FXML
    private void initialize() {
        cbResolusi.setItems(FXCollections.observableArrayList(MemberPremium.getPilihanResolusi()));
        cbResolusi.setDisable(true);
        cbFilterTipe.setItems(FXCollections.observableArrayList("Semua", "Gratis", "Premium", "VIP"));
        cbFilterTipe.setValue("Semua");
        cbGenre.setItems(FXCollections.observableArrayList("Action RPG", "Racing", "FPS", "Strategy", "Sports", "Puzzle"));
        dpTanggal.setValue(LocalDate.now());

        lvMember.setCellFactory(lv -> new ListCell<Member>() {
            @Override
            protected void updateItem(Member item, boolean kosong) {
                super.updateItem(item, kosong);
                setText(kosong || item == null ? null : ringkasan(item));
            }
        });

        tfUsername.textProperty().addListener((obs, lama, baru) -> bersihkanError(tfUsername, lblErrUsername));
        tfEmail.textProperty().addListener((obs, lama, baru) -> bersihkanError(tfEmail, lblErrEmail));
        tfKodeGame.textProperty().addListener((obs, lama, baru) -> bersihkanError(tfKodeGame, lblErrKode));
        tfJudulGame.textProperty().addListener((obs, lama, baru) -> bersihkanError(tfJudulGame, lblErrJudul));
        tfDurasi.textProperty().addListener((obs, lama, baru) -> bersihkanError(tfDurasi, lblErrDurasi));
        chkSetuju.selectedProperty().addListener((obs, lama, baru) -> bersihkanError(chkSetuju, lblErrSetuju));
    }

    private String ringkasan(Member m) {
        return "ID " + m.getIdMember() + " | " + m.getUsername() + " | " + m.getTipe() + " | "
                + m.getResolusi() + " | " + m.getEmail();
    }

    public void setPlatform(PlatformCloudGaming platform) {
        this.platform = platform;
        segarkanSemua();
    }

    public void setPengguna(String username) {
        lblPengguna.setText("Masuk sebagai: " + username);
    }

    public void setAksiLogout(Runnable aksiLogout) {
        this.aksiLogout = aksiLogout;
    }

    public void segarkanSemua() {
        if (platform == null) {
            return;
        }
        segarkanDaftarMember();
        segarkanKatalogGame();
        segarkanPilihanTransaksi();
        segarkanStatistik();
        setStatus("Data dimuat: " + platform.getJumlahMember() + " member, " + platform.getJumlahGame() + " game.", false);
    }

    @FXML
    private void handleTipeDipilih(ActionEvent event) {
        RadioButton dipilih = (RadioButton) event.getSource();
        boolean premium = dipilih == rbPremium;
        cbResolusi.setDisable(!premium);
        if (!premium) {
            cbResolusi.setValue(null);
            bersihkanError(cbResolusi, lblErrResolusi);
        }
        setStatus("Tipe member dipilih: " + dipilih.getText() + ".", false);
    }

    @FXML
    private void handleSimpanMember(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if (!validasiFormMember()) {
            setStatus("Tombol '" + sumber.getText() + "' dibatalkan: ada isian yang belum valid.", true);
            DialogHelper.peringatan("Validasi Gagal", "Periksa kembali kolom yang ditandai merah pada form.");
            return;
        }
        try {
            String username = tfUsername.getText().trim();
            String email = tfEmail.getText().trim();
            Member baru;
            if (rbPremium.isSelected()) {
                baru = new MemberPremium(username, email, cbResolusi.getValue());
            } else if (rbVip.isSelected()) {
                baru = new MemberVIP(username, email);
            } else {
                baru = new MemberGratis(username, email);
            }
            baru.setTanggalBergabung(dpTanggal.getValue());
            baru.setCatatan(taCatatan.getText());
            baru.setNewsletter(chkNewsletter.isSelected());
            platform.tambahMember(baru);
            LogAktivitas.catat("MEMBER | Menambahkan " + baru.getUsername() + " (ID " + baru.getIdMember()
                    + ", tipe " + baru.getTipe() + ")");
            resetForm();
            segarkanSemua();
            setStatus("Member " + baru.getTipe() + " '" + baru.getUsername() + "' berhasil disimpan (ID "
                    + baru.getIdMember() + ").", false);
            DialogHelper.info("Berhasil", "Member '" + baru.getUsername() + "' berhasil didaftarkan sebagai "
                    + baru.getTipe() + " dengan ID " + baru.getIdMember() + ".");
        } catch (DataTidakValidException e) {
            setStatus("Gagal menyimpan member: " + e.getMessage(), true);
            DialogHelper.error("Data Tidak Valid", e.getMessage());
        } catch (RuntimeException e) {
            setStatus("Terjadi kesalahan tak terduga saat menyimpan member.", true);
            DialogHelper.error("Kesalahan Sistem", "Terjadi kesalahan: " + e.getMessage());
        }
    }

    @FXML
    private void handleResetForm(ActionEvent event) {
        resetForm();
        setStatus("Form direset melalui tombol '" + ((Button) event.getSource()).getText() + "'.", false);
    }

    @FXML
    private void handleCariKeyPressed(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            tfCari.clear();
            cbFilterTipe.setValue("Semua");
            segarkanDaftarMember();
            setStatus("Pencarian direset (tombol ESC).", false);
            event.consume();
        } else if (event.getCode() == KeyCode.ENTER) {
            setStatus("Hasil pencarian: " + lvMember.getItems().size() + " member (tombol ENTER).", false);
            event.consume();
        }
    }

    @FXML
    private void handleCariKeyReleased(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE || event.getCode() == KeyCode.ENTER) {
            return;
        }
        segarkanDaftarMember();
        setStatus("Menampilkan " + lvMember.getItems().size() + " dari " + platform.getJumlahMember()
                + " member untuk kata kunci '" + tfCari.getText().trim() + "'.", false);
    }

    @FXML
    private void handleFilterTipe(ActionEvent event) {
        if (platform == null) {
            return;
        }
        segarkanDaftarMember();
        ComboBox<?> sumber = (ComboBox<?>) event.getSource();
        setStatus("Filter tipe '" + sumber.getValue() + "': " + lvMember.getItems().size() + " member.", false);
    }

    @FXML
    private void handleDaftarMemberClick(MouseEvent event) {
        Member terpilih = lvMember.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            return;
        }
        if (event.getClickCount() == 2 && event.getButton() == MouseButton.PRIMARY) {
            String tanggal = terpilih.getTanggalBergabung() == null ? "-" : terpilih.getTanggalBergabung().toString();
            String catatan = terpilih.getCatatan().isEmpty() ? "-" : terpilih.getCatatan();
            DialogHelper.info("Detail Member", terpilih.getInfoTeks() + "\n\n" + terpilih.getKeteranganKuota()
                    + "\nBiaya langganan: Rp " + String.format("%,d", terpilih.hitungBiaya()) + " per bulan"
                    + "\nTanggal bergabung: " + tanggal
                    + "\nNewsletter: " + (terpilih.isNewsletter() ? "Ya" : "Tidak")
                    + "\nCatatan: " + catatan);
        } else if (event.getClickCount() == 1) {
            setStatus("Dipilih: " + terpilih + ". Klik dua kali untuk detail.", false);
        }
    }

    @FXML
    private void handleHapusMember(ActionEvent event) {
        Member terpilih = lvMember.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.peringatan("Pilih Member", "Pilih satu member pada daftar terlebih dahulu.");
            return;
        }
        if (!DialogHelper.konfirmasi("Hapus Member", "Hapus member " + terpilih
                + "?\nTindakan ini tidak dapat dibatalkan.")) {
            setStatus("Penghapusan member dibatalkan.", false);
            return;
        }
        try {
            platform.hapusMember(terpilih.getIdMember());
            segarkanSemua();
            setStatus("Member '" + terpilih.getUsername() + "' berhasil dihapus.", false);
            DialogHelper.info("Berhasil", "Member '" + terpilih.getUsername() + "' sudah dihapus.");
        } catch (MemberTidakDitemukanException e) {
            setStatus("Gagal menghapus member.", true);
            DialogHelper.error("Member Tidak Ditemukan", e.getMessage());
        }
    }

    @FXML
    private void handleUbahResolusi(ActionEvent event) {
        Member terpilih = lvMember.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            DialogHelper.peringatan("Pilih Member", "Pilih satu member Premium pada daftar terlebih dahulu.");
            return;
        }
        if (!(terpilih instanceof MemberPremium)) {
            DialogHelper.peringatan("Tidak Dapat Diubah", "Hanya member Premium yang dapat mengubah resolusi.\n"
                    + terpilih.getUsername() + " adalah member " + terpilih.getTipe() + ".");
            return;
        }
        MemberPremium premium = (MemberPremium) terpilih;
        List<String> pilihan = Arrays.asList(MemberPremium.getPilihanResolusi());
        Optional<String> hasil = DialogHelper.pilih("Ubah Resolusi", "Resolusi baru untuk " + premium.getUsername() + ":",
                pilihan, premium.getResolusi());
        if (hasil.isPresent()) {
            try {
                premium.setResolusi(hasil.get());
                LogAktivitas.catat("MEMBER | Resolusi " + premium.getUsername() + " diubah menjadi " + premium.getResolusi());
                segarkanDaftarMember();
                setStatus("Resolusi " + premium.getUsername() + " diubah menjadi " + premium.getResolusi() + ".", false);
            } catch (DataTidakValidException e) {
                DialogHelper.error("Data Tidak Valid", e.getMessage());
            }
        } else {
            setStatus("Perubahan resolusi dibatalkan.", false);
        }
    }

    @FXML
    private void handleCariDialog(ActionEvent event) {
        Optional<String> masukan = DialogHelper.inputTeks("Cari Member", "Masukkan username lengkap:", "");
        if (!masukan.isPresent()) {
            setStatus("Pencarian dibatalkan.", false);
            return;
        }
        String username = masukan.get().trim();
        if (username.isEmpty()) {
            DialogHelper.peringatan("Input Kosong", "Username yang dicari tidak boleh kosong.");
            return;
        }
        try {
            Member ditemukan = platform.cariMember(username);
            tfCari.clear();
            cbFilterTipe.setValue("Semua");
            segarkanDaftarMember();
            lvMember.getSelectionModel().select(ditemukan);
            lvMember.scrollTo(ditemukan);
            setStatus("Member ditemukan: " + ditemukan + ".", false);
            DialogHelper.info("Member Ditemukan", ditemukan.getInfoTeks());
        } catch (MemberTidakDitemukanException e) {
            setStatus("Pencarian gagal.", true);
            DialogHelper.error("Member Tidak Ditemukan", e.getMessage());
        }
    }

    @FXML
    private void handleTambahGame(ActionEvent event) {
        bersihkanError(tfKodeGame, lblErrKode);
        bersihkanError(tfJudulGame, lblErrJudul);
        bersihkanError(cbGenre, lblErrGenre);
        boolean valid = true;

        String kode = tfKodeGame.getText().trim().toUpperCase();
        String judul = tfJudulGame.getText().trim();
        String genre = cbGenre.getValue();

        if (kode.isEmpty()) {
            tandaiError(tfKodeGame, lblErrKode, "Kode game wajib diisi.");
            valid = false;
        } else if (!kode.matches(PATTERN_KODE_GAME)) {
            tandaiError(tfKodeGame, lblErrKode, "Format kode harus G diikuti 3 angka (contoh G004).");
            valid = false;
        }
        if (judul.isEmpty()) {
            tandaiError(tfJudulGame, lblErrJudul, "Judul game wajib diisi.");
            valid = false;
        } else if (judul.length() < 3) {
            tandaiError(tfJudulGame, lblErrJudul, "Judul minimal 3 karakter.");
            valid = false;
        }
        if (genre == null) {
            tandaiError(cbGenre, lblErrGenre, "Pilih salah satu genre.");
            valid = false;
        }
        if (!valid) {
            setStatus("Data game belum valid.", true);
            DialogHelper.peringatan("Validasi Gagal", "Periksa kembali kolom yang ditandai merah pada form game.");
            return;
        }
        try {
            Game baru = new Game(kode, judul, genre);
            platform.tambahGame(baru);
            LogAktivitas.catat("GAME | Menambahkan " + baru.getKode() + " - " + baru.getJudul() + " (" + baru.getGenre() + ")");
            tfKodeGame.clear();
            tfJudulGame.clear();
            cbGenre.setValue(null);
            segarkanKatalogGame();
            segarkanPilihanTransaksi();
            segarkanStatistik();
            setStatus("Game '" + baru.getJudul() + "' berhasil ditambahkan dengan kode " + baru.getKode() + ".", false);
            DialogHelper.info("Berhasil", "Game '" + baru.getJudul() + "' berhasil ditambahkan ke katalog.");
        } catch (DataTidakValidException e) {
            tandaiError(tfKodeGame, lblErrKode, e.getMessage());
            setStatus("Gagal menambahkan game.", true);
            DialogHelper.error("Data Tidak Valid", e.getMessage());
        }
    }

    @FXML
    private void handleProsesTransaksi(ActionEvent event) {
        bersihkanError(tfDurasi, lblErrDurasi);
        Member member = cbMemberTransaksi.getValue();
        Game game = cbGameTransaksi.getValue();
        if (member == null || game == null) {
            setStatus("Pilih member dan game terlebih dahulu.", true);
            DialogHelper.peringatan("Data Belum Lengkap", "Pilih member dan game terlebih dahulu.");
            return;
        }
        int menit;
        try {
            menit = Integer.parseInt(tfDurasi.getText().trim());
            if (menit < 1 || menit > 240) {
                throw new DataTidakValidException("Durasi harus antara 1 sampai 240 menit.");
            }
        } catch (NumberFormatException e) {
            tandaiError(tfDurasi, lblErrDurasi, "Durasi harus berupa angka bulat.");
            setStatus("Durasi bukan angka yang valid.", true);
            return;
        } catch (DataTidakValidException e) {
            tandaiError(tfDurasi, lblErrDurasi, e.getMessage());
            setStatus("Durasi di luar rentang yang diizinkan.", true);
            return;
        }
        if (!DialogHelper.konfirmasi("Konfirmasi Transaksi", "Proses sesi " + menit + " menit untuk "
                + member.getUsername() + " pada game " + game.getJudul() + "?")) {
            setStatus("Transaksi dibatalkan oleh pengguna.", false);
            return;
        }
        int durasiSebelum = member.getDurasiBermainHariIni();
        String hasil = TransaksiSesiBermain.prosesSesiTeks(member, game, menit);
        taHasilTransaksi.appendText(hasil + "\n\n");
        boolean berhasil = member.getDurasiBermainHariIni() > durasiSebelum;
        segarkanDaftarMember();
        segarkanKatalogGame();
        if (berhasil) {
            setStatus("Transaksi berhasil untuk " + member.getUsername() + ".", false);
            DialogHelper.info("Transaksi Berhasil", hasil);
        } else {
            setStatus("Transaksi ditolak untuk " + member.getUsername() + ".", true);
            DialogHelper.peringatan("Transaksi Ditolak", hasil);
        }
    }

    @FXML
    private void handleSimpanData(ActionEvent event) {
        platform.simpanDataKeFile();
        taOutput.setText("Data berhasil disimpan ke data_cloudgaming.dat\n(" + platform.getJumlahMember()
                + " member, " + platform.getJumlahGame() + " game).");
        setStatus("Data berhasil disimpan.", false);
        DialogHelper.info("Data Disimpan", "Seluruh data member dan game berhasil disimpan ke file.");
    }

    @FXML
    private void handleMuatData(ActionEvent event) {
        if (!DialogHelper.konfirmasi("Muat Data", "Memuat data dari file akan menggantikan data yang sedang tampil.\nLanjutkan?")) {
            setStatus("Pemuatan data dibatalkan.", false);
            return;
        }
        if (platform.muatDataDariFile()) {
            segarkanSemua();
            taOutput.setText("Data berhasil dimuat dari data_cloudgaming.dat\n(" + platform.getJumlahMember()
                    + " member, " + platform.getJumlahGame() + " game).");
        } else {
            setStatus("File data belum ada atau gagal dimuat.", true);
            DialogHelper.error("Gagal Memuat", "File data_cloudgaming.dat belum ada atau tidak dapat dibaca.");
        }
    }

    @FXML
    private void handleInfoPlatform(ActionEvent event) {
        taOutput.setText(platform.getInfoPlatformTeks());
        setStatus("Info platform ditampilkan.", false);
    }

    @FXML
    private void handleTampilLog(ActionEvent event) {
        taOutput.setText(LogAktivitas.bacaLogTeks());
        setStatus("Log aktivitas dimuat dari file teks.", false);
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        if (DialogHelper.konfirmasi("Logout", "Keluar dari dashboard dan kembali ke halaman login?")) {
            if (aksiLogout != null) {
                aksiLogout.run();
            }
        }
    }

    private boolean validasiFormMember() {
        bersihkanError(tfUsername, lblErrUsername);
        bersihkanError(tfEmail, lblErrEmail);
        bersihkanError(cbResolusi, lblErrResolusi);
        bersihkanError(dpTanggal, lblErrTanggal);
        bersihkanError(chkSetuju, lblErrSetuju);
        boolean valid = true;

        String username = tfUsername.getText().trim();
        if (username.isEmpty()) {
            tandaiError(tfUsername, lblErrUsername, "Username wajib diisi.");
            valid = false;
        } else if (!username.matches(PATTERN_USERNAME)) {
            tandaiError(tfUsername, lblErrUsername, "Username 3-15 karakter: huruf, angka, atau underscore.");
            valid = false;
        } else if (platform.isUsernameTerdaftar(username)) {
            tandaiError(tfUsername, lblErrUsername, "Username '" + username + "' sudah dipakai member lain.");
            valid = false;
        }

        String email = tfEmail.getText().trim();
        if (email.isEmpty()) {
            tandaiError(tfEmail, lblErrEmail, "Email wajib diisi.");
            valid = false;
        } else if (!email.matches(PATTERN_EMAIL)) {
            tandaiError(tfEmail, lblErrEmail, "Format email tidak valid (contoh: nama@contoh.com).");
            valid = false;
        } else if (platform.isEmailTerdaftar(email)) {
            tandaiError(tfEmail, lblErrEmail, "Email sudah terdaftar pada member lain.");
            valid = false;
        }

        if (rbPremium.isSelected() && cbResolusi.getValue() == null) {
            tandaiError(cbResolusi, lblErrResolusi, "Member Premium wajib memilih resolusi.");
            valid = false;
        }

        LocalDate tanggal = dpTanggal.getValue();
        if (tanggal == null) {
            tandaiError(dpTanggal, lblErrTanggal, "Tanggal bergabung wajib diisi.");
            valid = false;
        } else if (tanggal.isAfter(LocalDate.now())) {
            tandaiError(dpTanggal, lblErrTanggal, "Tanggal tidak boleh melebihi hari ini.");
            valid = false;
        }

        if (!chkSetuju.isSelected()) {
            tandaiError(chkSetuju, lblErrSetuju, "Anda harus menyetujui syarat dan ketentuan.");
            valid = false;
        }
        return valid;
    }

    private void resetForm() {
        rbGratis.setSelected(true);
        tfUsername.clear();
        tfEmail.clear();
        cbResolusi.setValue(null);
        cbResolusi.setDisable(true);
        dpTanggal.setValue(LocalDate.now());
        taCatatan.clear();
        chkSetuju.setSelected(false);
        chkNewsletter.setSelected(false);
        bersihkanError(tfUsername, lblErrUsername);
        bersihkanError(tfEmail, lblErrEmail);
        bersihkanError(cbResolusi, lblErrResolusi);
        bersihkanError(dpTanggal, lblErrTanggal);
        bersihkanError(chkSetuju, lblErrSetuju);
    }

    private void tandaiError(Control kontrol, Label labelError, String pesan) {
        kontrol.setStyle(GAYA_ERROR);
        labelError.setText(pesan);
        labelError.setVisible(true);
        labelError.setManaged(true);
    }

    private void bersihkanError(Control kontrol, Label labelError) {
        kontrol.setStyle("");
        labelError.setText("");
        labelError.setVisible(false);
        labelError.setManaged(false);
    }

    private void setStatus(String pesan, boolean galat) {
        lblStatus.setText(pesan);
        lblStatus.setStyle(galat ? "-fx-text-fill: #c62828; -fx-font-weight: bold;" : "-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
    }

    private void segarkanDaftarMember() {
        if (platform == null) {
            return;
        }
        String kata = tfCari.getText().trim().toLowerCase();
        String tipe = cbFilterTipe.getValue();
        ObservableList<Member> hasil = FXCollections.observableArrayList();
        for (Member m : platform.getDaftarMember()) {
            boolean cocokTipe = tipe == null || tipe.equals("Semua") || m.getTipe().equals(tipe);
            boolean cocokKata = kata.isEmpty()
                    || m.getUsername().toLowerCase().contains(kata)
                    || m.getEmail().toLowerCase().contains(kata)
                    || m.getTipe().toLowerCase().contains(kata);
            if (cocokTipe && cocokKata) {
                hasil.add(m);
            }
        }
        lvMember.setItems(hasil);
    }

    private void segarkanKatalogGame() {
        StringBuilder teks = new StringBuilder();
        teks.append(String.format("%-6s %-20s %-12s %s%n", "Kode", "Judul", "Genre", "Sesi"));
        teks.append("---------------------------------------------\n");
        for (Game g : platform.getDaftarGame()) {
            teks.append(String.format("%-6s %-20s %-12s %d%n", g.getKode(), g.getJudul(), g.getGenre(), g.getTotalSesi()));
        }
        teks.append("---------------------------------------------\n");
        teks.append("Jumlah game pada HashMap: ").append(platform.getJumlahGame());
        taGame.setText(teks.toString());
    }

    private void segarkanPilihanTransaksi() {
        cbMemberTransaksi.setItems(FXCollections.observableArrayList(platform.getDaftarMember()));
        cbGameTransaksi.setItems(FXCollections.observableArrayList(platform.getDaftarGame()));
    }

    private void segarkanStatistik() {
        ArrayList<Member> semua = platform.getDaftarMember();
        int gratis = 0;
        int premium = 0;
        int vip = 0;
        for (Member m : semua) {
            switch (m.getTipe()) {
                case "Gratis":
                    gratis++;
                    break;
                case "Premium":
                    premium++;
                    break;
                default:
                    vip++;
            }
        }
        lblStatistik.setText("Member: " + semua.size() + " (Gratis " + gratis + " | Premium " + premium + " | VIP " + vip
                + ")   Game: " + platform.getJumlahGame());
    }
}