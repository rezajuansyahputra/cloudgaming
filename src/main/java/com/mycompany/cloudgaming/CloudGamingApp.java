package com.mycompany.cloudgaming;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class CloudGamingApp extends Application {

    private static final String USERNAME_ADMIN = "admin";
    private static final String PASSWORD_ADMIN = "cloud123";
    private static final int BATAS_PERCOBAAN = 3;

    private static final String GAYA_TOMBOL = "-fx-background-color: #1565c0; -fx-text-fill: white; "
            + "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;";
    private static final String GAYA_TOMBOL_HOVER = "-fx-background-color: #0d47a1; -fx-text-fill: white; "
            + "-fx-font-weight: bold; -fx-background-radius: 6; -fx-cursor: hand;";
    private static final String GAYA_ERROR = "-fx-border-color: #c62828; -fx-border-width: 1.5; -fx-border-radius: 3;";

    private final PlatformCloudGaming platform = new PlatformCloudGaming("Cloud Gaming Nusantara");

    private Stage stage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private DashboardController dashboardController;

    private TextField tfUsername;
    private PasswordField pfPassword;
    private Label lblPesanLogin;
    private int percobaanGagal = 0;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        siapkanData();
        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();
        stage.setOnCloseRequest(this::tanganiPenutupan);
        tampilkanLogin();
        stage.show();
    }

    private void tanganiPenutupan(WindowEvent event) {
        if (DialogHelper.konfirmasi("Keluar Aplikasi", "Data akan disimpan otomatis.\nTutup aplikasi sekarang?")) {
            platform.simpanDataKeFile();
        } else {
            event.consume();
        }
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
        if (sceneDashboard == null) {
            DialogHelper.error("Dashboard Tidak Tersedia",
                    "Tampilan dashboard (DashboardView.fxml) gagal dimuat.\nPeriksa lokasi file FXML pada folder resources.");
            return;
        }
        stage.setScene(sceneDashboard);
        stage.setTitle("Cloud Gaming - Dashboard Admin");
        stage.setResizable(true);
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        stage.sizeToScene();
        stage.centerOnScreen();
        dashboardController.setPengguna(USERNAME_ADMIN);
        dashboardController.segarkanSemua();
    }

    private Scene buatSceneDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DashboardView.fxml"));
            Parent root = loader.load();
            dashboardController = loader.getController();
            dashboardController.setPlatform(platform);
            dashboardController.setAksiLogout(this::tampilkanLogin);
            return new Scene(root, 1000, 680);
        } catch (IOException | RuntimeException e) {
            System.out.println("[ERROR] Gagal memuat DashboardView.fxml: " + e);
            DialogHelper.error("Gagal Memuat Tampilan", "File DashboardView.fxml tidak dapat dimuat.\n" + e.getMessage());
            return null;
        }
    }

    private Scene buatSceneLogin() {
        Label lblJudul = new Label("CLOUD GAMING NUSANTARA");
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
            if (DialogHelper.konfirmasi("Keluar Aplikasi", "Data akan disimpan otomatis.\nTutup aplikasi sekarang?")) {
                platform.simpanDataKeFile();
                stage.close();
            }
        });

        VBox root = new VBox(16, lblJudul, lblSub, form, lblPesanLogin, barisTombol, lblPetunjuk);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #e3f2fd;");
        return new Scene(root, 460, 400);
    }

    private void prosesLogin() {
        tfUsername.setStyle("");
        pfPassword.setStyle("");
        String username = tfUsername.getText().trim();
        String password = pfPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            if (username.isEmpty()) {
                tfUsername.setStyle(GAYA_ERROR);
            }
            if (password.isEmpty()) {
                pfPassword.setStyle(GAYA_ERROR);
            }
            lblPesanLogin.setText("Username dan password wajib diisi.");
            return;
        }
        if (username.equals(USERNAME_ADMIN) && password.equals(PASSWORD_ADMIN)) {
            percobaanGagal = 0;
            lblPesanLogin.setText("");
            pfPassword.clear();
            tampilkanDashboard();
        } else {
            percobaanGagal++;
            tfUsername.setStyle(GAYA_ERROR);
            pfPassword.setStyle(GAYA_ERROR);
            pfPassword.clear();
            lblPesanLogin.setText("Username atau password salah (percobaan " + percobaanGagal + " dari " + BATAS_PERCOBAAN + ").");
            if (percobaanGagal >= BATAS_PERCOBAAN) {
                percobaanGagal = 0;
                DialogHelper.peringatan("Terlalu Banyak Percobaan",
                        "Login gagal " + BATAS_PERCOBAAN + " kali berturut-turut.\nPeriksa kembali akun admin Anda.");
            }
        }
    }

    private Button buatTombol(String teks) {
        Button tombol = new Button(teks);
        tombol.setStyle(GAYA_TOMBOL);
        tombol.setOnMouseEntered(e -> tombol.setStyle(GAYA_TOMBOL_HOVER));
        tombol.setOnMouseExited(e -> tombol.setStyle(GAYA_TOMBOL));
        return tombol;
    }

    public static void main(String[] args) {
        launch(args);
    }
}