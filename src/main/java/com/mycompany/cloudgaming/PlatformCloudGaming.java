package com.mycompany.cloudgaming;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public class PlatformCloudGaming {
    private static final String NAMA_FILE_DATA = "data_cloudgaming.dat";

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
        System.out.println("Komponen internal yang aktif:");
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
        System.out.println("Data yang dikelola:");
        System.out.println("   Jumlah member pada ArrayList : " + daftarMember.size());
        System.out.println("   Jumlah game pada HashMap     : " + katalogGame.size());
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

    public boolean isUsernameTerdaftar(String username) {
        for (Member m : daftarMember) {
            if (m.getUsername().equalsIgnoreCase(username.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean isEmailTerdaftar(String email) {
        for (Member m : daftarMember) {
            if (m.getEmail().equalsIgnoreCase(email.trim())) {
                return true;
            }
        }
        return false;
    }

    public void hapusMember(int id) throws MemberTidakDitemukanException {
        Member target = cariMember(id);
        daftarMember.remove(target);
        LogAktivitas.catat("MEMBER | Menghapus " + target.getUsername() + " (ID " + target.getIdMember()
                + ", tipe " + target.getTipe() + ")");
    }

    public Member getMember(int index) {
        return daftarMember.get(index);
    }

    public ArrayList<Member> getDaftarMember() {
        return new ArrayList<>(daftarMember);
    }

    public ArrayList<Game> getDaftarGame() {
        ArrayList<String> kodeUrut = new ArrayList<>(katalogGame.keySet());
        Collections.sort(kodeUrut);
        ArrayList<Game> hasil = new ArrayList<>();
        for (String kode : kodeUrut) {
            hasil.add(katalogGame.get(kode));
        }
        return hasil;
    }

    public String getInfoPlatformTeks() {
        return "Nama platform : " + nama + "\n\n"
                + "Komponen internal:\n"
                + "  " + serverUtama.getNama() + " | Lokasi: " + serverUtama.getLokasi()
                + " | Kapasitas: " + serverUtama.getKapasitasSlot() + " slot\n"
                + "  " + serverCadangan.getNama() + " | Lokasi: " + serverCadangan.getLokasi()
                + " | Kapasitas: " + serverCadangan.getKapasitasSlot() + " slot\n"
                + "Total kapasitas : " + (serverUtama.getKapasitasSlot() + serverCadangan.getKapasitasSlot()) + " slot\n\n"
                + "Data yang dikelola:\n"
                + "  Jumlah member pada ArrayList : " + daftarMember.size() + "\n"
                + "  Jumlah game pada HashMap     : " + katalogGame.size();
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
        System.out.println("Jumlah data pada ArrayList : " + daftarMember.size());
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
        System.out.println("Jumlah game pada HashMap: " + katalogGame.size());
    }

    public void simpanDataKeFile() {
        try (ObjectOutputStream keluar = new ObjectOutputStream(new FileOutputStream(NAMA_FILE_DATA))) {
            keluar.writeObject(daftarMember);
            keluar.writeObject(katalogGame);
            keluar.writeInt(Member.getTotalMemberTerdaftar());
            keluar.writeInt(TransaksiSesiBermain.getJumlahTransaksi());
            System.out.println("[OK] Data berhasil disimpan ke " + NAMA_FILE_DATA + " (" + daftarMember.size()
                    + " member, " + katalogGame.size() + " game).");
            LogAktivitas.catat("FILE | Data disimpan ke " + NAMA_FILE_DATA + " (" + daftarMember.size()
                    + " member, " + katalogGame.size() + " game)");
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() {
        File berkas = new File(NAMA_FILE_DATA);
        if (!berkas.exists()) {
            System.out.println("[INFO] File " + NAMA_FILE_DATA + " belum ada, program memakai data awal.");
            return false;
        }
        try (ObjectInputStream masuk = new ObjectInputStream(new FileInputStream(berkas))) {
            ArrayList<Member> memberDimuat = (ArrayList<Member>) masuk.readObject();
            HashMap<String, Game> gameDimuat = (HashMap<String, Game>) masuk.readObject();
            int totalMember = masuk.readInt();
            int totalTransaksi = masuk.readInt();
            daftarMember = memberDimuat;
            katalogGame = gameDimuat;
            Member.setTotalMemberTerdaftar(totalMember);
            TransaksiSesiBermain.setJumlahTransaksi(totalTransaksi);
            System.out.println("[OK] Data berhasil dimuat dari " + NAMA_FILE_DATA + " (" + daftarMember.size()
                    + " member, " + katalogGame.size() + " game).");
            LogAktivitas.catat("FILE | Data dimuat dari " + NAMA_FILE_DATA + " (" + daftarMember.size()
                    + " member, " + katalogGame.size() + " game)");
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[ERROR] Gagal memuat data: " + e.getMessage());
            return false;
        }
    }
}