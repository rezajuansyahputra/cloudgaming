package com.mycompany.cloudgaming.model;

public class ServerGame {
    private String nama;
    private String lokasi;
    private int kapasitasSlot;

    public ServerGame(String nama, String lokasi, int kapasitasSlot) {
        this.nama = nama;
        this.lokasi = lokasi;
        this.kapasitasSlot = kapasitasSlot;
    }

    public String getNama() {
        return nama;
    }

    public String getLokasi() {
        return lokasi;
    }

    public int getKapasitasSlot() {
        return kapasitasSlot;
    }

    public void tampilkanInfoServer() {
        System.out.println("   " + nama + " | Lokasi: " + lokasi + " | Kapasitas: " + kapasitasSlot + " slot");
    }
}