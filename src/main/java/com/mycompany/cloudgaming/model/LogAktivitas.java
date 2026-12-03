package com.mycompany.cloudgaming.model;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class LogAktivitas {
    private static final String NAMA_FILE = "log_aktivitas.txt";
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void catat(String aktivitas) {
        FileWriter penulis = null;
        try {
            penulis = new FileWriter(NAMA_FILE, true);
            String waktu = LocalDateTime.now().format(FORMAT_WAKTU);
            penulis.write("[" + waktu + "] " + aktivitas + System.lineSeparator());
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menulis log aktivitas: " + e.getMessage());
        } finally {
            try {
                if (penulis != null) {
                    penulis.close();
                }
            } catch (IOException e) {
                System.out.println("[ERROR] Gagal menutup file log: " + e.getMessage());
            }
        }
    }

    public static String bacaLogTeks() {
        File berkas = new File(NAMA_FILE);
        if (!berkas.exists()) {
            return "Belum ada log aktivitas. File " + NAMA_FILE + " belum dibuat.";
        }
        StringBuilder isi = new StringBuilder();
        try (Scanner pembaca = new Scanner(berkas)) {
            while (pembaca.hasNextLine()) {
                isi.append(pembaca.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "[ERROR] File log tidak ditemukan: " + e.getMessage();
        }
        return isi.toString();
    }

    public static void tampilkanLog() {
        System.out.println("\n============= LOG AKTIVITAS (" + NAMA_FILE + ") =============");
        File berkas = new File(NAMA_FILE);
        if (!berkas.exists()) {
            System.out.println("Belum ada log aktivitas. File " + NAMA_FILE + " belum dibuat.");
            return;
        }
        int jumlahBaris = 0;
        try (Scanner pembaca = new Scanner(berkas)) {
            while (pembaca.hasNextLine()) {
                System.out.println(pembaca.nextLine());
                jumlahBaris++;
            }
            System.out.println("---------------------------------------------------------");
            System.out.println("Total " + jumlahBaris + " baris log berhasil dibaca dari " + NAMA_FILE + ".");
        } catch (FileNotFoundException e) {
            System.out.println("[ERROR] File log tidak ditemukan: " + e.getMessage());
        }
    }
}