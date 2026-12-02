package com.mycompany.cloudgaming;

import java.util.ArrayList;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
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

public class CloudGamingApp extends Application {

    private static final String USERNAME_ADMIN = "admin";
    private static final String PASSWORD_ADMIN = "cloud123";

    private static final String GAYA_TOMBOL = "-fx-background-color: #1565c0; -fx-text-fill: white; "
            + "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;";
    private static final String GAYA_TOMBOL_HOVER = "-fx-background-color: #0d47a1; -fx-text-fill: white; "
            + "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;";
    private static final String GAYA_JUDUL_PANEL = "-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #0d47a1;";
    private static final String GAYA_MONO = "-fx-font-family: 'Monospaced'; -fx-font-size: 12px;";

    private final PlatformCloudGaming platform = new PlatformCloudGaming("Cloud Gaming Nusantara");

    private Stage stage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private BorderPane rootDashboard;

    private TextField tfUsername;
    private PasswordField pfPassword;
    private Label lblPesanLogin;

    private Label lblPengguna;
    private Label lblStatistik;
    private Label lblStatus;

    private VBox panelMember;
    private VBox panelGame;
    private VBox panelTransaksi;

    private TextField tfCari;
    private ComboBox<String> cbFilterTipe;
    private ListView<Member> lvMember;
    private TextField tfNamaMember;
    private TextField tfEmailMember;
    private ComboBox<String> cbTipeMember;
    private ComboBox<String> cbResolusi;

    private TextArea taGame;
    private TextField tfKodeGame;
    private TextField tfJudulGame;
    private TextField tfGenreGame;

    private ComboBox<Member> cbMemberTransaksi;
    private ComboBox<Game> cbGameTransaksi;
    private TextField tfDurasi;
    private TextArea taHasilTransaksi;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        siapkanData();
        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();
        stage.setOnCloseRequest(e -> platform.simpanDataKeFile());
        tampilkanLogin();
        stage.show();
    }

    private void siapkanData() {
        if (!platform.muatDataDariFile()) {
            try {
                isiDataAwal();
            } catch (DataTidakValidException e) {
                System.out.println("Gagal memuat data awal: " + e.getMessage());
            }
        }
    }

    private void isiDataAwal() throws DataTidakValidException {
        platform.tambahMember(new MemberGratis("Reza", "reza@gmail.com"));
        platform.tambahMember(new MemberPremium("Farel", "farel@gmail.com", "1080p"));
        platform.tambahMember(new MemberGratis("Reval", "reval@gmail.com"));
        platform.tambahMember(new MemberPremium("Dava", "dava@gmail.com", "4K"));
        platform.tambahMember(new MemberGratis("Aldi", "aldi@gmail.com"));
        platform.tambahMember(new MemberVIP("Rizky", "rizky@gmail.com"));
        platform.tambahMember(new MemberVIP("Salsa", "salsa@gmail.com"));
        platform.tambahGame(new Game("G001", "Cyberpunk 2077", "Action RPG"));
        platform.tambahGame(new Game("G002", "Elden Ring", "Action RPG"));
        platform.tambahGame(new Game("G003", "Forza Horizon 5", "Racing"));
    }

    private void tampilkanLogin() {
        stage.setScene(sceneLogin);
        stage.setTitle("Cloud Gaming - Login Admin");
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.setResizable(false);
        stage.sizeToScene();
        stage.centerOnScreen();
        tfUsername.requestFocus();
    }

    private void tampilkanDashboard() {
        stage.setScene(sceneDashboard);
        stage.setTitle("Cloud Gaming - Dashboard Admin");
        stage.setResizable(true);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.sizeToScene();
        stage.centerOnScreen();
        rootDashboard.setCenter(panelMember);
        perbaruiDaftarMember();
        perbaruiTampilanGame();
        perbaruiPilihanTransaksi();
        setStatus("Selamat datang, " + USERNAME_ADMIN + ". Data dimuat: "
                + platform.getJumlahMember() + " member, " + platform.getJumlahGame() + " game.", false);
    }

    private Scene buatSceneLogin() {
        Label lblJudul = new Label("CLOUD GAMING UJANG");
        lblJudul.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0d47a1;");
        Label lblSub = new Label("Login Admin Platform");
        lblSub.setStyle("-fx-font-size: 14px; -fx-text-fill: #455a64;");

        tfUsername = new TextField();
        tfUsername.setPromptText("Username");
        pfPassword = new PasswordField();
        pfPassword.setPromptText("Password");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("Username"), 0, 0);
        form.add(tfUsername, 1, 0);
        form.add(new Label("Password"), 0, 1);
        form.add(pfPassword, 1, 1);

        lblPesanLogin = new Label();
        lblPesanLogin.setStyle("-fx-text-fill: #c62828;");

        Button btnMasuk = buatTombol("Masuk");
        Button btnKeluar = buatTombol("Keluar");
        btnMasuk.setPrefWidth(110);
        btnKeluar.setPrefWidth(110);
        HBox barisTombol = new HBox(12, btnMasuk, btnKeluar);
        barisTombol.setAlignment(Pos.CENTER);

        Label lblPetunjuk = new Label("Akun demo: admin / cloud123");
        lblPetunjuk.setStyle("-fx-text-fill: #78909c; -fx-font-size: 11px;");

        btnMasuk.setOnAction(e -> prosesLogin());
        pfPassword.setOnAction(e -> prosesLogin());
        btnKeluar.setOnAction(e -> {
            platform.simpanDataKeFile();
            stage.close();
        });

        VBox root = new VBox(16, lblJudul, lblSub, form, lblPesanLogin, barisTombol, lblPetunjuk);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #e3f2fd;");
        return new Scene(root, 460, 400);
    }

    private void prosesLogin() {
        String username = tfUsername.getText().trim();
        String password = pfPassword.getText();
        if (username.isEmpty() || password.isEmpty()) {
            lblPesanLogin.setText("Username dan password wajib diisi.");
            return;
        }
        if (username.equals(USERNAME_ADMIN) && password.equals(PASSWORD_ADMIN)) {
            lblPesanLogin.setText("");
            pfPassword.clear();
            lblPengguna.setText("Masuk sebagai: " + username);
            tampilkanDashboard();
        } else {
            lblPesanLogin.setText("Username atau password salah.");
            pfPassword.clear();
        }
    }

    private Scene buatSceneDashboard() {
        rootDashboard = new BorderPane();
        rootDashboard.setTop(buatNavbar());
        rootDashboard.setLeft(buatSidebar());
        panelMember = buatPanelMember();
        panelGame = buatPanelGame();
        panelTransaksi = buatPanelTransaksi();
        rootDashboard.setCenter(panelMember);
        rootDashboard.setBottom(buatStatusBar());

        Scene scene = new Scene(rootDashboard, 1000, 680);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                tfCari.clear();
                cbFilterTipe.setValue("Semua");
                rootDashboard.setCenter(panelMember);
                perbaruiDaftarMember();
                setStatus("Pencarian direset dengan tombol ESC.", false);
            }
        });
        return scene;
    }

    private HBox buatNavbar() {
        Label lblJudul = new Label("Cloud Gaming Nusantara - Dashboard");
        lblJudul.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");
        lblPengguna = new Label("Masuk sebagai: -");
        lblPengguna.setStyle("-fx-text-fill: #bbdefb;");
        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);
        Button btnLogout = buatTombol("Logout");
        btnLogout.setOnAction(e -> tampilkanLogin());

        HBox navbar = new HBox(14, lblJudul, pengisi, lblPengguna, btnLogout);
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setPadding(new Insets(10, 16, 10, 16));
        navbar.setStyle("-fx-background-color: #0d47a1;");
        return navbar;
    }

    private VBox buatSidebar() {
        Label lblMenu = new Label("MENU");
        lblMenu.setStyle("-fx-font-weight: bold; -fx-text-fill: #455a64;");

        Button btnMember = buatTombolSidebar("Daftar Member");
        Button btnGame = buatTombolSidebar("Katalog Game");
        Button btnTransaksi = buatTombolSidebar("Transaksi Sesi");
        Button btnInfo = buatTombolSidebar("Info Platform & Server");
        Button btnSimpan = buatTombolSidebar("Simpan Data");
        Button btnMuat = buatTombolSidebar("Muat Data");
        Button btnLog = buatTombolSidebar("Log Aktivitas");

        btnMember.setOnAction(e -> {
            rootDashboard.setCenter(panelMember);
            perbaruiDaftarMember();
        });
        btnGame.setOnAction(e -> {
            rootDashboard.setCenter(panelGame);
            perbaruiTampilanGame();
        });
        btnTransaksi.setOnAction(e -> {
            rootDashboard.setCenter(panelTransaksi);
            perbaruiPilihanTransaksi();
        });
        btnInfo.setOnAction(e -> tampilkanDialogTeks("Info Platform & Server", platform.getInfoPlatformTeks()));
        btnSimpan.setOnAction(e -> {
            platform.simpanDataKeFile();
            setStatus("Data berhasil disimpan ke data_cloudgaming.dat.", false);
        });
        btnMuat.setOnAction(e -> {
            if (platform.muatDataDariFile()) {
                perbaruiDaftarMember();
                perbaruiTampilanGame();
                perbaruiPilihanTransaksi();
                setStatus("Data berhasil dimuat: " + platform.getJumlahMember() + " member, "
                        + platform.getJumlahGame() + " game.", false);
            } else {
                setStatus("File data belum ada atau gagal dimuat.", true);
            }
        });
        btnLog.setOnAction(e -> tampilkanDialogTeks("Log Aktivitas", LogAktivitas.bacaLogTeks()));

        lblStatistik = new Label();
        lblStatistik.setStyle("-fx-text-fill: #37474f; -fx-font-size: 12px;");
        lblStatistik.setWrapText(true);

        Region pengisi = new Region();
        VBox.setVgrow(pengisi, Priority.ALWAYS);

        VBox sidebar = new VBox(8, lblMenu, btnMember, btnGame, btnTransaksi, btnInfo, btnSimpan, btnMuat, btnLog,
                pengisi, lblStatistik);
        sidebar.setPadding(new Insets(14));
        sidebar.setPrefWidth(235);
        sidebar.setStyle("-fx-background-color: #eceff1;");
        return sidebar;
    }

    private VBox buatPanelMember() {
        Label lblJudul = new Label("Daftar Member");
        lblJudul.setStyle(GAYA_JUDUL_PANEL);

        tfCari = new TextField();
        tfCari.setPromptText("Ketik username, email, atau tipe...");
        tfCari.setPrefWidth(300);
        cbFilterTipe = new ComboBox<>(FXCollections.observableArrayList("Semua", "Gratis", "Premium", "VIP"));
        cbFilterTipe.setValue("Semua");
        HBox barisCari = new HBox(10, new Label("Cari:"), tfCari, new Label("Tipe:"), cbFilterTipe);
        barisCari.setAlignment(Pos.CENTER_LEFT);

        tfCari.setOnKeyReleased(e -> perbaruiDaftarMember());
        cbFilterTipe.setOnAction(e -> perbaruiDaftarMember());

        lvMember = new ListView<>();
        lvMember.setStyle(GAYA_MONO);
        lvMember.setCellFactory(lv -> new ListCell<Member>() {
            @Override
            protected void updateItem(Member item, boolean kosong) {
                super.updateItem(item, kosong);
                setText(kosong || item == null ? null : item.getInfoTeks());
            }
        });
        lvMember.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                Member terpilih = lvMember.getSelectionModel().getSelectedItem();
                if (terpilih != null) {
                    tampilkanDetailMember(terpilih);
                }
            }
        });
        VBox.setVgrow(lvMember, Priority.ALWAYS);

        Label lblTambah = new Label("Tambah Member Baru");
        lblTambah.setStyle("-fx-font-weight: bold; -fx-text-fill: #37474f;");

        tfNamaMember = new TextField();
        tfNamaMember.setPromptText("Username");
        tfEmailMember = new TextField();
        tfEmailMember.setPromptText("email@contoh.com");
        cbTipeMember = new ComboBox<>(FXCollections.observableArrayList("Gratis", "Premium", "VIP"));
        cbTipeMember.setValue("Gratis");
        cbResolusi = new ComboBox<>(FXCollections.observableArrayList(MemberPremium.getPilihanResolusi()));
        cbResolusi.setValue("1080p");
        cbResolusi.setDisable(true);
        cbTipeMember.setOnAction(e -> cbResolusi.setDisable(!"Premium".equals(cbTipeMember.getValue())));

        Button btnTambah = buatTombol("Tambah Member");
        btnTambah.setOnAction(e -> tambahMember());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Username"), 0, 0);
        form.add(tfNamaMember, 1, 0);
        form.add(new Label("Email"), 2, 0);
        form.add(tfEmailMember, 3, 0);
        form.add(new Label("Tipe"), 0, 1);
        form.add(cbTipeMember, 1, 1);
        form.add(new Label("Resolusi (Premium)"), 2, 1);
        form.add(cbResolusi, 3, 1);
        form.add(btnTambah, 1, 2);

        Label lblPetunjuk = new Label("Klik dua kali pada member untuk melihat detail. Tekan ESC untuk mereset pencarian.");
        lblPetunjuk.setStyle("-fx-text-fill: #78909c; -fx-font-size: 11px;");

        VBox panel = new VBox(12, lblJudul, barisCari, lvMember, lblPetunjuk, lblTambah, form);
        panel.setPadding(new Insets(16));
        return panel;
    }

    private VBox buatPanelGame() {
        Label lblJudul = new Label("Katalog Game");
        lblJudul.setStyle(GAYA_JUDUL_PANEL);

        taGame = new TextArea();
        taGame.setEditable(false);
        taGame.setStyle(GAYA_MONO);
        VBox.setVgrow(taGame, Priority.ALWAYS);

        Label lblTambah = new Label("Tambah Game Baru");
        lblTambah.setStyle("-fx-font-weight: bold; -fx-text-fill: #37474f;");

        tfKodeGame = new TextField();
        tfKodeGame.setPromptText("G004");
        tfJudulGame = new TextField();
        tfJudulGame.setPromptText("Judul game");
        tfGenreGame = new TextField();
        tfGenreGame.setPromptText("Genre");
        Button btnTambah = buatTombol("Tambah Game");
        btnTambah.setOnAction(e -> tambahGame());
        tfGenreGame.setOnAction(e -> tambahGame());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Kode"), 0, 0);
        form.add(tfKodeGame, 1, 0);
        form.add(new Label("Judul"), 2, 0);
        form.add(tfJudulGame, 3, 0);
        form.add(new Label("Genre"), 0, 1);
        form.add(tfGenreGame, 1, 1);
        form.add(btnTambah, 3, 1);

        VBox panel = new VBox(12, lblJudul, taGame, lblTambah, form);
        panel.setPadding(new Insets(16));
        return panel;
    }

    private VBox buatPanelTransaksi() {
        Label lblJudul = new Label("Transaksi Sesi Bermain");
        lblJudul.setStyle(GAYA_JUDUL_PANEL);

        cbMemberTransaksi = new ComboBox<>();
        cbMemberTransaksi.setPromptText("Pilih member");
        cbMemberTransaksi.setPrefWidth(260);
        cbGameTransaksi = new ComboBox<>();
        cbGameTransaksi.setPromptText("Pilih game");
        cbGameTransaksi.setPrefWidth(260);
        tfDurasi = new TextField("30");
        tfDurasi.setPrefWidth(100);
        Button btnProses = buatTombol("Proses Transaksi");
        btnProses.setOnAction(e -> prosesTransaksi());
        tfDurasi.setOnAction(e -> prosesTransaksi());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Member"), 0, 0);
        form.add(cbMemberTransaksi, 1, 0);
        form.add(new Label("Game"), 0, 1);
        form.add(cbGameTransaksi, 1, 1);
        form.add(new Label("Durasi (menit)"), 0, 2);
        form.add(tfDurasi, 1, 2);
        form.add(btnProses, 1, 3);

        Label lblHasil = new Label("Hasil Transaksi");
        lblHasil.setStyle("-fx-font-weight: bold; -fx-text-fill: #37474f;");
        taHasilTransaksi = new TextArea();
        taHasilTransaksi.setEditable(false);
        taHasilTransaksi.setStyle(GAYA_MONO);
        VBox.setVgrow(taHasilTransaksi, Priority.ALWAYS);

        VBox panel = new VBox(12, lblJudul, form, lblHasil, taHasilTransaksi);
        panel.setPadding(new Insets(16));
        return panel;
    }

    private HBox buatStatusBar() {
        lblStatus = new Label("Siap.");
        HBox bar = new HBox(lblStatus);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(6, 16, 6, 16));
        bar.setStyle("-fx-background-color: #cfd8dc;");
        return bar;
    }

    private Button buatTombol(String teks) {
        Button tombol = new Button(teks);
        tombol.setStyle(GAYA_TOMBOL);
        tombol.setOnMouseEntered(e -> tombol.setStyle(GAYA_TOMBOL_HOVER));
        tombol.setOnMouseExited(e -> tombol.setStyle(GAYA_TOMBOL));
        return tombol;
    }

    private Button buatTombolSidebar(String teks) {
        Button tombol = buatTombol(teks);
        tombol.setMaxWidth(Double.MAX_VALUE);
        return tombol;
    }

    private void setStatus(String pesan, boolean galat) {
        lblStatus.setText(pesan);
        lblStatus.setStyle(galat ? "-fx-text-fill: #c62828; -fx-font-weight: bold;" : "-fx-text-fill: #2e7d32; -fx-font-weight: bold;");
    }

    private void perbaruiDaftarMember() {
        String kata = tfCari.getText().trim().toLowerCase();
        String tipe = cbFilterTipe.getValue();
        ObservableList<Member> hasil = FXCollections.observableArrayList();
        ArrayList<Member> semua = platform.getDaftarMember();
        for (Member m : semua) {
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
        perbaruiStatistik(semua);
        if (!kata.isEmpty() || (tipe != null && !tipe.equals("Semua"))) {
            setStatus("Menampilkan " + hasil.size() + " dari " + semua.size() + " member.", false);
        }
    }

    private void perbaruiStatistik(ArrayList<Member> semua) {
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
        lblStatistik.setText("Total member: " + semua.size() + "\nGratis: " + gratis + " | Premium: " + premium
                + " | VIP: " + vip + "\nTotal game: " + platform.getJumlahGame());
    }

    private void perbaruiTampilanGame() {
        StringBuilder teks = new StringBuilder();
        teks.append(String.format("%-6s %-20s %-12s %s%n", "Kode", "Judul", "Genre", "Total Sesi"));
        teks.append("--------------------------------------------------------\n");
        for (Game g : platform.getDaftarGame()) {
            teks.append(String.format("%-6s %-20s %-12s %d%n", g.getKode(), g.getJudul(), g.getGenre(), g.getTotalSesi()));
        }
        teks.append("--------------------------------------------------------\n");
        teks.append("Jumlah game pada HashMap: ").append(platform.getJumlahGame());
        taGame.setText(teks.toString());
    }

    private void perbaruiPilihanTransaksi() {
        cbMemberTransaksi.setItems(FXCollections.observableArrayList(platform.getDaftarMember()));
        cbGameTransaksi.setItems(FXCollections.observableArrayList(platform.getDaftarGame()));
    }

    private void tambahMember() {
        String username = tfNamaMember.getText().trim();
        String email = tfEmailMember.getText().trim();
        String tipe = cbTipeMember.getValue();
        try {
            Member baru;
            switch (tipe) {
                case "Gratis":
                    baru = new MemberGratis(username, email);
                    break;
                case "Premium": {
                    String resolusi = cbResolusi.getValue();
                    if (resolusi == null) {
                        throw new DataTidakValidException("Pilih resolusi untuk member Premium.");
                    }
                    baru = new MemberPremium(username, email, resolusi);
                    break;
                }
                default:
                    baru = new MemberVIP(username, email);
            }
            platform.tambahMember(baru);
            LogAktivitas.catat("MEMBER | Menambahkan " + baru.getUsername() + " (ID " + baru.getIdMember()
                    + ", tipe " + baru.getTipe() + ")");
            tfNamaMember.clear();
            tfEmailMember.clear();
            perbaruiDaftarMember();
            perbaruiPilihanTransaksi();
            setStatus("Member " + baru.getTipe() + " '" + baru.getUsername() + "' berhasil ditambahkan (ID "
                    + baru.getIdMember() + ").", false);
        } catch (DataTidakValidException e) {
            setStatus("Gagal menambahkan member: " + e.getMessage(), true);
        }
    }

    private void tambahGame() {
        try {
            Game baru = new Game(tfKodeGame.getText(), tfJudulGame.getText(), tfGenreGame.getText());
            platform.tambahGame(baru);
            LogAktivitas.catat("GAME | Menambahkan " + baru.getKode() + " - " + baru.getJudul() + " (" + baru.getGenre() + ")");
            tfKodeGame.clear();
            tfJudulGame.clear();
            tfGenreGame.clear();
            perbaruiTampilanGame();
            perbaruiPilihanTransaksi();
            perbaruiStatistik(platform.getDaftarMember());
            setStatus("Game '" + baru.getJudul() + "' berhasil ditambahkan dengan kode " + baru.getKode() + ".", false);
        } catch (DataTidakValidException e) {
            setStatus("Gagal menambahkan game: " + e.getMessage(), true);
        }
    }

    private void prosesTransaksi() {
        Member member = cbMemberTransaksi.getValue();
        Game game = cbGameTransaksi.getValue();
        if (member == null || game == null) {
            setStatus("Pilih member dan game terlebih dahulu.", true);
            return;
        }
        int menit;
        try {
            menit = Integer.parseInt(tfDurasi.getText().trim());
        } catch (NumberFormatException e) {
            setStatus("Durasi harus berupa angka bulat.", true);
            return;
        }
        if (menit <= 0) {
            setStatus("Durasi harus lebih dari 0 menit.", true);
            return;
        }
        String hasil = TransaksiSesiBermain.prosesSesiTeks(member, game, menit);
        taHasilTransaksi.appendText(hasil + "\n\n");
        perbaruiDaftarMember();
        perbaruiTampilanGame();
        setStatus("Transaksi untuk " + member.getUsername() + " pada game " + game.getJudul() + " sudah diproses.", false);
    }

    private void tampilkanDetailMember(Member member) {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle("Detail Member");
        dialog.setHeaderText(member.getUsername() + " (" + member.getTipe() + ")");
        dialog.setContentText(member.getInfoTeks() + "\n\n" + member.getKeteranganKuota()
                + "\nBiaya langganan: Rp " + String.format("%,d", member.hitungBiaya()) + " per bulan");
        dialog.showAndWait();
    }

    private void tampilkanDialogTeks(String judul, String isi) {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle(judul);
        dialog.setHeaderText(judul);
        TextArea area = new TextArea(isi);
        area.setEditable(false);
        area.setStyle(GAYA_MONO);
        area.setPrefSize(640, 300);
        dialog.getDialogPane().setContent(area);
        dialog.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}