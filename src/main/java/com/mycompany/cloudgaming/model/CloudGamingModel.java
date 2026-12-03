package com.mycompany.cloudgaming.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class CloudGamingModel {
    private static final String NAMA_FILE_DATA = "data_cloudgaming.dat";
    private static final String USERNAME_ADMIN = "admin";
    private static final String PASSWORD_ADMIN = "cloud123";
    private static final String PATTERN_USERNAME = "^[A-Za-z0-9_]{3,15}$";
    private static final String PATTERN_EMAIL = "^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$";
    private static final String PATTERN_KODE_GAME = "^G\\d{3}$";
    private static final int DURASI_MIN = 1;
    private static final int DURASI_MAX = 240;

    private String nama;
    private ServerGame serverUtama;
    private ServerGame serverCadangan;
    private ArrayList<Member> daftarMember;
    private HashMap<String, Game> katalogGame;

    public CloudGamingModel(String nama) {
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

    public boolean autentikasiAdmin(String username, String password) {
        return USERNAME_ADMIN.equals(username) && PASSWORD_ADMIN.equals(password);
    }

    public void isiDataContoh() throws DataTidakValidException {
        tambahMember(new MemberGratis("Reza", "reza@gmail.com"));
        tambahMember(new MemberPremium("Farel", "farel@gmail.com", "1080p"));
        tambahMember(new MemberGratis("Reval", "reval@gmail.com"));
        tambahMember(new MemberPremium("Dava", "dava@gmail.com", "4K"));
        tambahMember(new MemberGratis("Aldi", "aldi@gmail.com"));
        tambahMember(new MemberVIP("Rizky", "rizky@gmail.com"));
        tambahMember(new MemberVIP("Salsa", "salsa@gmail.com"));
        tambahGame(new Game("G001", "Cyberpunk 2077", "Action RPG"));
        tambahGame(new Game("G002", "Elden Ring", "Action RPG"));
        tambahGame(new Game("G003", "Forza Horizon 5", "Racing"));
        simpanOtomatis();
    }

    public Map<String, String> validasiMember(String tipe, String username, String email, String resolusi,
            LocalDate tanggal, boolean setuju) {
        Map<String, String> galat = new LinkedHashMap<>();
        String namaBersih = username == null ? "" : username.trim();
        String emailBersih = email == null ? "" : email.trim();

        if (namaBersih.isEmpty()) {
            galat.put("username", "Username wajib diisi.");
        } else if (!namaBersih.matches(PATTERN_USERNAME)) {
            galat.put("username", "Username 3-15 karakter: huruf, angka, atau underscore.");
        } else if (isUsernameTerdaftar(namaBersih)) {
            galat.put("username", "Username '" + namaBersih + "' sudah dipakai member lain.");
        }

        if (emailBersih.isEmpty()) {
            galat.put("email", "Email wajib diisi.");
        } else if (!emailBersih.matches(PATTERN_EMAIL)) {
            galat.put("email", "Format email tidak valid (contoh: nama@contoh.com).");
        } else if (isEmailTerdaftar(emailBersih)) {
            galat.put("email", "Email sudah terdaftar pada member lain.");
        }

        if ("Premium".equals(tipe) && resolusi == null) {
            galat.put("resolusi", "Member Premium wajib memilih resolusi.");
        }

        if (tanggal == null) {
            galat.put("tanggal", "Tanggal bergabung wajib diisi.");
        } else if (tanggal.isAfter(LocalDate.now())) {
            galat.put("tanggal", "Tanggal tidak boleh melebihi hari ini.");
        }

        if (!setuju) {
            galat.put("setuju", "Anda harus menyetujui syarat dan ketentuan.");
        }
        return galat;
    }

    public Member daftarkanMember(String tipe, String username, String email, String resolusi, LocalDate tanggal,
            boolean setuju, String catatan, boolean newsletter) throws DataTidakValidException {
        Map<String, String> galat = validasiMember(tipe, username, email, resolusi, tanggal, setuju);
        if (!galat.isEmpty()) {
            throw new DataTidakValidException(galat.values().iterator().next());
        }
        Member baru;
        if ("Premium".equals(tipe)) {
            baru = new MemberPremium(username.trim(), email.trim(), resolusi);
        } else if ("VIP".equals(tipe)) {
            baru = new MemberVIP(username.trim(), email.trim());
        } else {
            baru = new MemberGratis(username.trim(), email.trim());
        }
        baru.setTanggalBergabung(tanggal);
        baru.setCatatan(catatan);
        baru.setNewsletter(newsletter);
        tambahMember(baru);
        LogAktivitas.catat("MEMBER | Menambahkan " + baru.getUsername() + " (ID " + baru.getIdMember()
                + ", tipe " + baru.getTipe() + ")");
        simpanOtomatis();
        return baru;
    }

    public void hapusMemberTersimpan(int id) throws MemberTidakDitemukanException {
        hapusMember(id);
        simpanOtomatis();
    }

    public void ubahResolusi(Member member, String resolusiBaru) throws DataTidakValidException {
        if (!(member instanceof MemberPremium)) {
            throw new DataTidakValidException("Hanya member Premium yang dapat mengubah resolusi. "
                    + member.getUsername() + " adalah member " + member.getTipe() + ".");
        }
        MemberPremium premium = (MemberPremium) member;
        premium.setResolusi(resolusiBaru);
        LogAktivitas.catat("MEMBER | Resolusi " + premium.getUsername() + " diubah menjadi " + premium.getResolusi());
        simpanOtomatis();
    }

    public ArrayList<Member> filterMember(String kata, String tipe) {
        String kunci = kata == null ? "" : kata.trim().toLowerCase();
        ArrayList<Member> hasil = new ArrayList<>();
        for (Member m : daftarMember) {
            boolean cocokTipe = tipe == null || tipe.equals("Semua") || m.getTipe().equals(tipe);
            boolean cocokKata = kunci.isEmpty()
                    || m.getUsername().toLowerCase().contains(kunci)
                    || m.getEmail().toLowerCase().contains(kunci)
                    || m.getTipe().toLowerCase().contains(kunci);
            if (cocokTipe && cocokKata) {
                hasil.add(m);
            }
        }
        return hasil;
    }

    public int getJumlahMemberPerTipe(String tipe) {
        int jumlah = 0;
        for (Member m : daftarMember) {
            if (m.getTipe().equals(tipe)) {
                jumlah++;
            }
        }
        return jumlah;
    }

    public Map<String, String> validasiGame(String kode, String judul, String genre) {
        Map<String, String> galat = new LinkedHashMap<>();
        String kodeBersih = kode == null ? "" : kode.trim().toUpperCase();
        String judulBersih = judul == null ? "" : judul.trim();

        if (kodeBersih.isEmpty()) {
            galat.put("kode", "Kode game wajib diisi.");
        } else if (!kodeBersih.matches(PATTERN_KODE_GAME)) {
            galat.put("kode", "Format kode harus G diikuti 3 angka (contoh G004).");
        } else if (katalogGame.containsKey(kodeBersih)) {
            galat.put("kode", "Kode game '" + kodeBersih + "' sudah terdaftar untuk '"
                    + katalogGame.get(kodeBersih).getJudul() + "'.");
        }
        if (judulBersih.isEmpty()) {
            galat.put("judul", "Judul game wajib diisi.");
        } else if (judulBersih.length() < 3) {
            galat.put("judul", "Judul minimal 3 karakter.");
        }
        if (genre == null) {
            galat.put("genre", "Pilih salah satu genre.");
        }
        return galat;
    }

    public Game daftarkanGame(String kode, String judul, String genre) throws DataTidakValidException {
        Map<String, String> galat = validasiGame(kode, judul, genre);
        if (!galat.isEmpty()) {
            throw new DataTidakValidException(galat.values().iterator().next());
        }
        Game baru = new Game(kode, judul, genre);
        tambahGame(baru);
        LogAktivitas.catat("GAME | Menambahkan " + baru.getKode() + " - " + baru.getJudul() + " (" + baru.getGenre() + ")");
        simpanOtomatis();
        return baru;
    }

    public void periksaDurasi(int menit) throws DataTidakValidException {
        if (menit < DURASI_MIN || menit > DURASI_MAX) {
            throw new DataTidakValidException("Durasi harus antara " + DURASI_MIN + " sampai " + DURASI_MAX + " menit.");
        }
    }

    public HasilTransaksi prosesTransaksi(Member member, Game game, int menit) throws DataTidakValidException {
        if (member == null || game == null) {
            throw new DataTidakValidException("Pilih member dan game terlebih dahulu.");
        }
        periksaDurasi(menit);
        int durasiSebelum = member.getDurasiBermainHariIni();
        String ringkasan = TransaksiSesiBermain.prosesSesiTeks(member, game, menit);
        boolean berhasil = member.getDurasiBermainHariIni() > durasiSebelum;
        simpanOtomatis();
        return new HasilTransaksi(berhasil, ringkasan);
    }

    public String getLogAktivitasTeks() {
        return LogAktivitas.bacaLogTeks();
    }

    public void simpanKeFile() throws IOException {
        try (ObjectOutputStream keluar = new ObjectOutputStream(new FileOutputStream(NAMA_FILE_DATA))) {
            keluar.writeObject(daftarMember);
            keluar.writeObject(katalogGame);
            keluar.writeInt(Member.getTotalMemberTerdaftar());
            keluar.writeInt(TransaksiSesiBermain.getJumlahTransaksi());
        }
    }

    public void simpanDanCatat() throws IOException {
        simpanKeFile();
        LogAktivitas.catat("FILE | Data disimpan ke " + NAMA_FILE_DATA + " (" + daftarMember.size()
                + " member, " + katalogGame.size() + " game)");
    }

    @SuppressWarnings("unchecked")
    public boolean muatDariFile() throws IOException, ClassNotFoundException {
        File berkas = new File(NAMA_FILE_DATA);
        if (!berkas.exists()) {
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
        }
        LogAktivitas.catat("FILE | Data dimuat dari " + NAMA_FILE_DATA + " (" + daftarMember.size()
                + " member, " + katalogGame.size() + " game)");
        return true;
    }

    private void simpanOtomatis() {
        try {
            simpanKeFile();
        } catch (IOException e) {
            System.out.println("[ERROR] Penyimpanan otomatis gagal: " + e.getMessage());
        }
    }

    public void simpanDataKeFile() {
        try {
            simpanDanCatat();
            System.out.println("[OK] Data berhasil disimpan ke " + NAMA_FILE_DATA + " (" + daftarMember.size()
                    + " member, " + katalogGame.size() + " game).");
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    public boolean muatDataDariFile() {
        try {
            boolean dimuat = muatDariFile();
            if (dimuat) {
                System.out.println("[OK] Data berhasil dimuat dari " + NAMA_FILE_DATA + " (" + daftarMember.size()
                        + " member, " + katalogGame.size() + " game).");
            } else {
                System.out.println("[INFO] File " + NAMA_FILE_DATA + " belum ada, program memakai data awal.");
            }
            return dimuat;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("[ERROR] Gagal memuat data: " + e.getMessage());
            return false;
        }
    }
}