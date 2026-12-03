package com.mycompany.cloudgaming;

import com.mycompany.cloudgaming.controller.DashboardController;
import com.mycompany.cloudgaming.controller.DialogHelper;
import com.mycompany.cloudgaming.controller.LoginController;
import com.mycompany.cloudgaming.model.CloudGamingModel;
import com.mycompany.cloudgaming.model.DataTidakValidException;
import java.io.IOException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class MainApp extends Application {

    private static final String FXML_LOGIN = "/com/mycompany/cloudgaming/view/LoginView.fxml";
    private static final String FXML_DASHBOARD = "/com/mycompany/cloudgaming/view/DashboardView.fxml";

    private CloudGamingModel model;
    private Stage stage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private LoginController loginController;
    private DashboardController dashboardController;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        model = new CloudGamingModel("Cloud Gaming Nusantara");
        siapkanModel();

        try {
            sceneLogin = muatSceneLogin();
            sceneDashboard = muatSceneDashboard();
        } catch (IOException | RuntimeException e) {
            System.out.println("[ERROR] Gagal memuat file View (.fxml): " + e);
            DialogHelper.error("Gagal Memuat Tampilan", "File FXML tidak dapat dimuat.\n" + e.getMessage());
            Platform.exit();
            return;
        }

        stage.setOnCloseRequest(this::tanganiPenutupan);
        tampilkanLogin();
        stage.show();
    }

    private void siapkanModel() {
        try {
            if (!model.muatDariFile()) {
                model.isiDataContoh();
            }
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Peringatan: Gagal memuat data awal (" + e.getMessage() + ")");
            try {
                model.isiDataContoh();
            } catch (DataTidakValidException ex) {
                System.out.println("Peringatan: Gagal membuat data contoh (" + ex.getMessage() + ")");
            }
        } catch (DataTidakValidException e) {
            System.out.println("Peringatan: Gagal membuat data contoh (" + e.getMessage() + ")");
        }
    }

    private Scene muatSceneLogin() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(FXML_LOGIN));
        Parent root = loader.load();
        loginController = loader.getController();
        loginController.setModel(model);
        loginController.setAksiLoginSukses(this::tampilkanDashboard);
        loginController.setAksiKeluar(() -> {
            if (konfirmasiDanSimpan()) {
                stage.close();
            }
        });
        return new Scene(root, 460, 400);
    }

    private Scene muatSceneDashboard() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(FXML_DASHBOARD));
        Parent root = loader.load();
        dashboardController = loader.getController();
        dashboardController.setModel(model);
        dashboardController.setAksiLogout(this::tampilkanLogin);
        return new Scene(root, 1000, 680);
    }

    private void tampilkanLogin() {
        stage.setScene(sceneLogin);
        stage.setTitle("Cloud Gaming - Login Admin");
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.setResizable(false);
        stage.sizeToScene();
        stage.centerOnScreen();
        loginController.fokusAwal();
    }

    private void tampilkanDashboard() {
        stage.setScene(sceneDashboard);
        stage.setTitle("Cloud Gaming - Dashboard Admin");
        stage.setResizable(true);
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        stage.sizeToScene();
        stage.centerOnScreen();
        dashboardController.setPengguna("admin");
        dashboardController.segarkanSemua();
    }

    private void tanganiPenutupan(WindowEvent event) {
        if (!konfirmasiDanSimpan()) {
            event.consume();
        }
    }

    private boolean konfirmasiDanSimpan() {
        if (!DialogHelper.konfirmasi("Keluar Aplikasi", "Data akan disimpan otomatis.\nTutup aplikasi sekarang?")) {
            return false;
        }
        try {
            model.simpanDanCatat();
        } catch (IOException e) {
            DialogHelper.error("Gagal Menyimpan", "Data tidak dapat disimpan: " + e.getMessage());
        }
        return true;
    }

    public static void main(String[] args) {
        launch(args);
    }
}