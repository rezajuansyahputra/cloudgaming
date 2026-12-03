package com.mycompany.cloudgaming.controller;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;

public class DialogHelper {

    public static void info(String judul, String pesan) {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle(judul);
        dialog.setHeaderText(judul);
        dialog.setContentText(pesan);
        dialog.showAndWait();
    }

    public static void peringatan(String judul, String pesan) {
        Alert dialog = new Alert(Alert.AlertType.WARNING);
        dialog.setTitle(judul);
        dialog.setHeaderText(judul);
        dialog.setContentText(pesan);
        dialog.showAndWait();
    }

    public static void error(String judul, String pesan) {
        Alert dialog = new Alert(Alert.AlertType.ERROR);
        dialog.setTitle(judul);
        dialog.setHeaderText(judul);
        dialog.setContentText(pesan);
        dialog.showAndWait();
    }

    public static boolean konfirmasi(String judul, String pesan) {
        Alert dialog = new Alert(Alert.AlertType.CONFIRMATION);
        dialog.setTitle(judul);
        dialog.setHeaderText(judul);
        dialog.setContentText(pesan);
        Optional<ButtonType> hasil = dialog.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    public static Optional<String> inputTeks(String judul, String pesan, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(judul);
        dialog.setContentText(pesan);
        return dialog.showAndWait();
    }

    public static Optional<String> pilih(String judul, String pesan, List<String> pilihan, String nilaiAwal) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(nilaiAwal, pilihan);
        dialog.setTitle(judul);
        dialog.setHeaderText(judul);
        dialog.setContentText(pesan);
        return dialog.showAndWait();
    }

    public static void teksPanjang(String judul, String isi) {
        Alert dialog = new Alert(Alert.AlertType.INFORMATION);
        dialog.setTitle(judul);
        dialog.setHeaderText(judul);
        TextArea area = new TextArea(isi);
        area.setEditable(false);
        area.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        area.setPrefSize(640, 300);
        dialog.getDialogPane().setContent(area);
        dialog.showAndWait();
    }
}