package com.mycompany.cloudgaming;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class PlatformCloudGaming {
    private String nama;
    private ServerGame serverUtama;
    private ServerGame serverCadangan;
    private ArrayList<Member> daftarMember;
    private HashMap<String, Game> katalogGame;

    public PlatformCloudGaming(String nama) {
        this.nama = nama;
        this.serverUtama = new ServerGame("Server Utama", "Jakarta", 100);
        this.serverCadangan = new ServerGame("Server Cadangan", "Singapura", 50);
        this.daftarMember = new ArrayList<>();
        this.katalogGame = new HashMap<>();
    }

    public String getNama() {
        return nama;
    }

    public void bukaPlatform() {
        System.out.println("\n============================================");
        System.out.println("Platform " + nama + " resmi dibuka.");
        serverUtama.tampilkanInfoServer();
        serverCadangan.tampilkanInfoServer();
        System.out.println("============================================");
    }

    public void tampilkanInfoPlatform() {
        System.out.println("\n============= INFO PLATFORM =============");
        System.out.println("Nama platform     : " + nama);
        System.out.println("Komponen internal:");
        serverUtama.tampilkanInfoServer();
        serverCadangan.tampilkanInfoServer();
        System.out.println("Total kapasitas   : " + (serverUtama.getKapasitasSlot() + serverCadangan.getKapasitasSlot()) + " slot");
        System.out.println("Data yang dikelola :");
        System.out.println("   Jumlah member : " + daftarMember.size());
        System.out.println("   Jumlah game     : " + katalogGame.size());
        System.out.println("=========================================");
    }

    public void tambahMember(Member member) {
        daftarMember.add(member);
    }

    public Member cariMember(int id) throws MemberTidakDitemukanException {
        for (int i = 0; i < daftarMember.size(); i++) {
            if (daftarMember.get(i).cariMember(id)) {
                return daftarMember.get(i);
            }
        }
        throw new MemberTidakDitemukanException("Member dengan ID " + id + " tidak ditemukan.");
    }

    public Member cariMember(String username) throws MemberTidakDitemukanException {
        for (int i = 0; i < daftarMember.size(); i++) {
            if (daftarMember.get(i).cariMember(username)) {
                return daftarMember.get(i);
            }
        }
        throw new MemberTidakDitemukanException("Member dengan username '" + username + "' tidak ditemukan.");
    }

    public Member getMember(int index) {
        return daftarMember.get(index);
    }

    public int getJumlahMember() {
        return daftarMember.size();
    }

    public void lihatSemuaMember() {
        System.out.println("\n============= SELURUH DATA MEMBER =============");
        if (daftarMember.isEmpty()) {
            System.out.println("Belum ada data member.");
            return;
        }
        int gratis = 0, premium = 0, vip = 0;
        for (int i = 0; i < daftarMember.size(); i++) {
            daftarMember.get(i).tampilkanInfo();
            System.out.println("------------------------------------------------");
            switch (daftarMember.get(i).getTipe()) {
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
        System.out.println("Jumlah data  : " + daftarMember.size());
        System.out.println("Total member terdaftar     : " + Member.getTotalMemberTerdaftar());
        System.out.printf("Komposisi                  : Gratis=%d | Premium=%d | VIP=%d%n", gratis, premium, vip);
    }

    public void tambahGame(Game game) throws DataTidakValidException {
        if (katalogGame.containsKey(game.getKode())) {
            throw new DataTidakValidException("Kode game '" + game.getKode() + "' sudah terdaftar untuk '"
                    + katalogGame.get(game.getKode()).getJudul() + "'.");
        }
        katalogGame.put(game.getKode(), game);
    }

    public Game cariGame(String kode) throws GameTidakDitemukanException {
        String kunci = kode.trim().toUpperCase();
        if (katalogGame.containsKey(kunci)) {
            return katalogGame.get(kunci);
        }
        throw new GameTidakDitemukanException("Game dengan kode '" + kunci + "' tidak terdaftar.");
    }

    public int getJumlahGame() {
        return katalogGame.size();
    }

    public void lihatSemuaGame() {
        System.out.println("\n============== DAFTAR GAME ==============");
        if (katalogGame.isEmpty()) {
            System.out.println("Katalog game masih kosong.");
            return;
        }
        System.out.printf("%-8s %-20s %-12s %6s%n", "Kode", "Judul Game", "Genre", "Sesi");
        System.out.println("-----------------------------------------------");
        ArrayList<String> kodeUrut = new ArrayList<>(katalogGame.keySet());
        Collections.sort(kodeUrut);
        for (String kode : kodeUrut) {
            Game g = katalogGame.get(kode);
            System.out.printf("%-8s %-20s %-12s %6d%n", g.getKode(), g.getJudul(), g.getGenre(), g.getTotalSesi());
        }
        System.out.println("-----------------------------------------------");
        System.out.println("Jumlah game: " + katalogGame.size());
    }
}