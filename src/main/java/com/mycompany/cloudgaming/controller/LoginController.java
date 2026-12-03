package com.mycompany.cloudgaming.controller;

import com.mycompany.cloudgaming.model.CloudGamingModel;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    private static final int BATAS_PERCOBAAN = 3;
    private static final String GAYA_ERROR = "-fx-border-color: #c62828; -fx-border-width: 1.5; -fx-border-radius: 3;";

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Label lblPesanLogin;

    private CloudGamingModel model;
    private Runnable aksiLoginSukses;
    private Runnable aksiKeluar;
    private int percobaanGagal = 0;

    public void setModel(CloudGamingModel model) {
        this.model = model;
    }

    public void setAksiLoginSukses(Runnable aksiLoginSukses) {
        this.aksiLoginSukses = aksiLoginSukses;
    }

    public void setAksiKeluar(Runnable aksiKeluar) {
        this.aksiKeluar = aksiKeluar;
    }

    public void fokusAwal() {
        tfUsername.requestFocus();
    }

    @FXML
    private void handleMasuk(ActionEvent event) {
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
        if (model.autentikasiAdmin(username, password)) {
            percobaanGagal = 0;
            lblPesanLogin.setText("");
            pfPassword.clear();
            if (aksiLoginSukses != null) {
                aksiLoginSukses.run();
            }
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

    @FXML
    private void handleKeluar(ActionEvent event) {
        if (aksiKeluar != null) {
            aksiKeluar.run();
        }
    }
}