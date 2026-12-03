package com.mycompany.cloudgaming.model;

import java.io.Serializable;

public class Game implements Serializable {
    private static final long serialVersionUID = 1L;

    private String kode;
    private String judul;
    private String genre;
    private int totalSesi;

    public Game(String kode, String judul, String genre) throws DataTidakValidException {
        if (kode == null || kode.trim().isEmpty() || judul == null || judul.trim().isEmpty()
                || genre == null || genre.trim().isEmpty()) {
            throw new DataTidakValidException("Kode, judul, dan genre game tidak boleh kosong.");
        }
        this.kode = kode.trim().toUpperCase();
        this.judul = judul.trim();
        this.genre = genre.trim();
        this.totalSesi = 0;
    }

    public String getKode() {
        return kode;
    }

    public String getJudul() {
        return judul;
    }

    public String getGenre() {
        return genre;
    }

    public int getTotalSesi() {
        return totalSesi;
    }

    public void tambahSesi() {
        totalSesi++;
    }

    public String getInfoTeks() {
        return kode + " | " + judul + " | " + genre + " | Total sesi: " + totalSesi;
    }

    @Override
    public String toString() {
        return kode + " - " + judul;
    }

    public void tampilkanInfo() {
        System.out.println("   Kode: " + kode + " | Judul: " + judul + " | Genre: " + genre
                + " | Total sesi: " + totalSesi);
    }
}