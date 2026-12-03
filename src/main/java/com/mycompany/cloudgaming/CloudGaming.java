package com.mycompany.cloudgaming;

import com.mycompany.cloudgaming.model.*;
import java.util.InputMismatchException;
import java.util.Scanner;

public class CloudGaming {
    private static final CloudGamingModel platform = new CloudGamingModel("Cloud Gaming Nusantara");

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        try {
            if (!platform.muatDataDariFile()) {
                isiDataAwal();
            }
            platform.bukaPlatform();
            jalankanMenu();
        } catch (DataTidakValidException e) {
            System.out.println("Gagal memuat data awal: " + e.getMessage());
        } finally {
            System.out.println("Blok finally: menutup scanner untuk mencegah kebocoran memori.");
            scanner.close();
        }
    }

    private static void isiDataAwal() throws DataTidakValidException {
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

    private static void jalankanMenu() {
        int pilihan = 0;
        do {
            try {
                tampilkanMenu();
                pilihan = bacaInteger("Pilih menu: ");
                switch (pilihan) {
                    case 1:
                        tambahDataBaru();
                        break;
                    case 2:
                        platform.lihatSemuaMember();
                        break;
                    case 3:
                        aksiMember();
                        break;
                    case 4:
                        menuLayananStreaming();
                        break;
                    case 5:
                        menuFiturPaket();
                        break;
                    case 6:
                        menuKatalogGame();
                        break;
                    case 7:
                        platform.tampilkanInfoPlatform();
                        break;
                    case 8:
                        menuTransaksi();
                        break;
                    case 9:
                        menuManajemenFile();
                        break;
                    case 10:
                        System.out.println("\nMenyimpan data sebelum keluar...");
                        platform.simpanDataKeFile();
                        System.out.println("Program selesai. Terima kasih.");
                        break;
                    default:
                        System.out.println("Pilihan menu tidak tersedia.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Terjadi Kesalahan: " + e.getMessage());
            } catch (MemberTidakDitemukanException e) {
                System.out.println("Pencarian Gagal: " + e.getMessage());
            } catch (GameTidakDitemukanException e) {
                System.out.println("Pencarian Gagal: " + e.getMessage());
            } catch (DataTidakValidException e) {
                System.out.println("Data Tidak Valid: " + e.getMessage());
            }
        } while (pilihan != 10);
    }

    private static void tampilkanMenu() {
        System.out.println("\n============================================");
        System.out.println("            SISTEM CLOUD GAMING");
        System.out.println("============================================");
        System.out.println("1. Tambah Data Baru");
        System.out.println("2. Tampilkan Seluruh Data");
        System.out.println("3. Pencarian");
        System.out.println("4. Layanan Streaming Game");
        System.out.println("5. Fitur Paket Member");
        System.out.println("6. Katalog Game");
        System.out.println("7. Info Platform & Server");
        System.out.println("8. Transaksi Sesi Bermain");
        System.out.println("9. Manajemen File");
        System.out.println("10. Keluar");
        System.out.println("============================================");
    }

    private static void tambahDataBaru() {
        System.out.println("\n------------- TAMBAH MEMBER ---------------");
        String username = bacaString("Username: ");
        String email = bacaString("Email: ");

        System.out.println("\nPilih tipe member:");
        System.out.println("1. Member Gratis");
        System.out.println("2. Member Premium");
        System.out.println("3. Member VIP");
        int tipe = bacaInteger("Pilihan: ");

        try {
            Member baru;
            switch (tipe) {
                case 1:
                    baru = new MemberGratis(username, email);
                    break;
                case 2:
                    baru = new MemberPremium(username, email, pilihResolusiPremium());
                    break;
                case 3:
                    baru = new MemberVIP(username, email);
                    break;
                default:
                    throw new DataTidakValidException("Tipe member tidak tersedia.");
            }
            platform.tambahMember(baru);
            LogAktivitas.catat("MEMBER | Menambahkan " + baru.getUsername() + " (ID " + baru.getIdMember()
                    + ", tipe " + baru.getTipe() + ")");
            System.out.println("Member " + baru.getTipe() + " berhasil ditambahkan.");
            System.out.println(baru.getKeteranganKuota());
            System.out.println("Resolusi: " + baru.getResolusi());
        } catch (DataTidakValidException e) {
            System.out.println("Gagal menambahkan: " + e.getMessage());
        } finally {
            System.out.println("Blok finally: proses pendaftaran selesai. Jumlah data pada ArrayList: " + platform.getJumlahMember());
        }
    }

    private static String pilihResolusiPremium() throws DataTidakValidException {
        String[] pilihan = MemberPremium.getPilihanResolusi();
        System.out.println("\nPilih resolusi Premium:");
        for (int i = 0; i < pilihan.length; i++) {
            System.out.println((i + 1) + ". " + pilihan[i]);
        }
        int nomor = bacaInteger("Pilihan resolusi: ");
        if (nomor < 1 || nomor > pilihan.length) {
            throw new DataTidakValidException("Pilihan resolusi tidak tersedia.");
        }
        return pilihan[nomor - 1];
    }

    private static void aksiMember() throws MemberTidakDitemukanException, DataTidakValidException {
        System.out.println("\n============= PENCARIAN / AKSI =============");
        System.out.println("1. Cari berdasarkan ID");
        System.out.println("2. Cari berdasarkan Username");
        System.out.println("3. Tambah waktu bermain");
        System.out.println("4. Ubah resolusi Premium");
        int aksi = bacaInteger("Pilih aksi: ");
        switch (aksi) {
            case 1:
                try {
                    tampilkanHasilPencarian(platform.cariMember(bacaInteger("Masukkan ID: ")));
                } catch (MemberTidakDitemukanException e) {
                    System.out.println("Pencarian Gagal: " + e.getMessage());
                } finally {
                    System.out.println("Blok finally: pencarian berdasarkan ID selesai diproses.");
                }
                break;
            case 2:
                try {
                    tampilkanHasilPencarian(platform.cariMember(bacaString("Masukkan username: ")));
                } catch (MemberTidakDitemukanException e) {
                    System.out.println("Pencarian Gagal: " + e.getMessage());
                } finally {
                    System.out.println("Blok finally: pencarian berdasarkan username selesai diproses.");
                }
                break;
            case 3:
                tambahWaktuMember();
                break;
            case 4:
                ubahResolusiPremium();
                break;
            default:
                System.out.println("Pilihan aksi tidak tersedia.");
        }
    }

    private static void tampilkanHasilPencarian(Member member) {
        System.out.println("\nData ditemukan:");
        member.tampilkanInfo();
    }

    private static void tambahWaktuMember() throws MemberTidakDitemukanException, DataTidakValidException {
        Member member = platform.cariMember(bacaInteger("Masukkan ID member: "));
        int menit = bacaInteger("Tambahkan waktu bermain (menit): ");
        if (menit <= 0) {
            throw new DataTidakValidException("Waktu harus lebih dari 0 menit.");
        }
        if (member.tambahWaktuBermain(menit)) {
            System.out.println("Waktu berhasil ditambahkan.");
        } else {
            System.out.println("Gagal menambahkan waktu.");
        }
        System.out.println(member.getKeteranganKuota());
    }

    private static void ubahResolusiPremium() throws MemberTidakDitemukanException, DataTidakValidException {
        Member member = platform.cariMember(bacaInteger("Masukkan ID member Premium: "));
        if (member instanceof MemberPremium) {
            MemberPremium premium = (MemberPremium) member;
            premium.setResolusi(pilihResolusiPremium());
            System.out.println("Resolusi berhasil diubah menjadi " + premium.getResolusi());
        } else if (member instanceof MemberGratis) {
            System.out.println("Member Gratis tidak dapat mengubah resolusi.");
            System.out.println("Resolusi Member Gratis tetap 720p.");
        } else if (member instanceof MemberVIP) {
            System.out.println("Member VIP tidak dapat mengubah resolusi.");
            System.out.println("Resolusi Member VIP tetap " + member.getResolusi() + ".");
        }
    }

    private static void menuLayananStreaming() throws MemberTidakDitemukanException, DataTidakValidException {
        System.out.println("\n========== LAYANAN STREAMING GAME ==========");
        System.out.println("1. Mulai sesi bermain (satu member)");
        System.out.println("2. Mulai sesi bermain (seluruh member)");
        System.out.println("3. Tagihan langganan bulanan (seluruh member)");
        int pilihan = bacaInteger("Pilih layanan: ");
        switch (pilihan) {
            case 1:
                Member member = platform.cariMember(bacaInteger("Masukkan ID member: "));
                String game = bacaString("Nama game: ");
                int menit = bacaInteger("Durasi bermain (menit): ");
                mulaiStreaming(member, game, menit);
                break;
            case 2:
                streamingSemuaMember();
                break;
            case 3:
                tampilkanTagihan();
                break;
            default:
                System.out.println("Pilihan layanan tidak tersedia.");
        }
    }

    private static void mulaiStreaming(Member member, String namaGame, int menit) {
        System.out.println("\n>> Member      : " + member.getUsername() + " (ID " + member.getIdMember() + ")");
        System.out.println("   Tipe referensi (compile-time) : Member");
        System.out.println("   Wujud asli objek (runtime)    : " + member.getClass().getSimpleName());
        member.mulaiSesi(namaGame, menit);
    }

    private static void mulaiStreaming(Member member, String namaGame) {
        mulaiStreaming(member, namaGame, 10);
    }

    private static void streamingSemuaMember() {
        if (platform.getJumlahMember() == 0) {
            System.out.println("Belum ada data member.");
            return;
        }
        String game = bacaString("Nama game yang dimainkan semua member: ");
        int menit = bacaInteger("Durasi bermain tiap member (menit): ");
        System.out.println("\n====== SESI BERMAIN SELURUH MEMBER ======");
        for (int i = 0; i < platform.getJumlahMember(); i++) {
            mulaiStreaming(platform.getMember(i), game, menit);
        }
        System.out.println("\nCatatan: hasil tiap member berbeda karena dynamic binding.");
    }

    private static void tampilkanTagihan() throws DataTidakValidException {
        if (platform.getJumlahMember() == 0) {
            System.out.println("Belum ada data member.");
            return;
        }
        int bulan = bacaInteger("Jumlah bulan langganan: ");
        if (bulan <= 0) {
            throw new DataTidakValidException("Jumlah bulan harus lebih dari 0.");
        }
        System.out.println("\n================ TAGIHAN LANGGANAN ================");
        System.out.printf("%-4s %-10s %-8s %-8s %12s %14s%n",
                "ID", "Username", "Tipe", "Resolusi", "Per Bulan", "Total " + bulan + " bln");
        System.out.println("---------------------------------------------------");
        int totalSemua = 0;
        for (int i = 0; i < platform.getJumlahMember(); i++) {
            Member m = platform.getMember(i);
            int total = m.hitungBiaya(bulan);
            totalSemua += total;
            System.out.printf("%-4d %-10s %-8s %-8s %,12d %,14d%n",
                    m.getIdMember(), m.getUsername(), m.getTipe(), m.getResolusi(),
                    m.hitungBiaya(), total);
        }
        System.out.println("---------------------------------------------------");
        System.out.printf("Total pendapatan %d bulan: Rp %,d%n", bulan, totalSemua);
        Member contoh = platform.getMember(platform.getJumlahMember() - 1);
        System.out.printf("Contoh diskon 10%% untuk %s (%d bulan): Rp %,d%n",
                contoh.getUsername(), bulan, contoh.hitungBiaya(bulan, 10.0));
    }

    private static void menuFiturPaket() throws MemberTidakDitemukanException {
        System.out.println("\n=========== FITUR PAKET MEMBER ===========");
        System.out.println("1. Lihat fitur paket (satu member)");
        System.out.println("2. Lihat fitur paket (seluruh member)");
        System.out.println("3. Simpan progres ke cloud");
        System.out.println("4. Mode live streaming");
        System.out.println("5. Lihat riwayat progres");
        System.out.println("6. Jalankan semua fitur (seluruh member)");
        int pilihan = bacaInteger("Pilih fitur: ");
        switch (pilihan) {
            case 1:
                prosesFiturPaket(platform.cariMember(bacaInteger("Masukkan ID member: ")));
                break;
            case 2:
                for (int i = 0; i < platform.getJumlahMember(); i++) {
                    prosesFiturPaket(platform.getMember(i));
                }
                break;
            case 3:
                Member penyimpan = platform.cariMember(bacaInteger("Masukkan ID member: "));
                prosesSimpanProgres(penyimpan, bacaString("Nama game: "));
                break;
            case 4:
                Member penyiar = platform.cariMember(bacaInteger("Masukkan ID member: "));
                prosesLiveStreaming(penyiar, bacaString("Nama game: "));
                break;
            case 5:
                prosesRiwayatProgres(platform.cariMember(bacaInteger("Masukkan ID member: ")));
                break;
            case 6:
                jalankanSemuaFitur();
                break;
            default:
                System.out.println("Pilihan fitur tidak tersedia.");
        }
    }

    private static void prosesFiturPaket(Member member) {
        System.out.println("\n>> " + member.getUsername() + " (ID " + member.getIdMember() + ", " + member.getTipe() + ")");
        member.tampilkanFiturPaket();
    }

    private static void prosesSimpanProgres(Member member, String namaGame) {
        System.out.println("\n>> " + member.getUsername() + " (ID " + member.getIdMember() + ", " + member.getTipe() + ")");
        if (member instanceof RiwayatProgres) {
            RiwayatProgres penyimpan = (RiwayatProgres) member;
            penyimpan.simpanProgresCloud(namaGame);
        } else {
            System.out.println("   Member " + member.getTipe() + " tidak dapat menyimpan progres ke cloud (belum implements RiwayatProgres).");
        }
    }

    private static void prosesLiveStreaming(Member member, String namaGame) {
        System.out.println("\n>> " + member.getUsername() + " (ID " + member.getIdMember() + ", " + member.getTipe() + ")");
        if (member instanceof ModeLiveStreaming) {
            ModeLiveStreaming penyiar = (ModeLiveStreaming) member;
            penyiar.mulaiLiveStreaming(namaGame);
        } else {
            System.out.println("   Member " + member.getTipe() + " tidak dapat melakukan live streaming (belum implements ModeLiveStreaming).");
        }
    }

    private static void prosesRiwayatProgres(Member member) {
        System.out.println("\n>> " + member.getUsername() + " (ID " + member.getIdMember() + ", " + member.getTipe() + ")");
        if (member instanceof RiwayatProgres) {
            RiwayatProgres penyimpan = (RiwayatProgres) member;
            penyimpan.tampilkanRiwayatProgres();
        } else {
            System.out.println("   Member " + member.getTipe() + " tidak memiliki riwayat progres (belum implements RiwayatProgres).");
        }
    }

    private static void jalankanSemuaFitur() {
        if (platform.getJumlahMember() == 0) {
            System.out.println("Belum ada data member.");
            return;
        }
        String game = bacaString("Nama game: ");
        System.out.println("\n====== FITUR PAKET SELURUH MEMBER ======");
        for (int i = 0; i < platform.getJumlahMember(); i++) {
            prosesFiturPaket(platform.getMember(i));
            prosesSimpanProgres(platform.getMember(i), game);
            prosesRiwayatProgres(platform.getMember(i));
            prosesLiveStreaming(platform.getMember(i), game);
        }
        System.out.println("\nCatatan: abstract method dijalankan semua subclass, sedangkan method interface");
        System.out.println("hanya dijalankan oleh member yang lolos pengecekan instanceof.");
    }

    private static void menuManajemenFile() {
        System.out.println("\n============= MANAJEMEN FILE =============");
        System.out.println("1. Simpan data ke file (Serialization)");
        System.out.println("2. Muat data dari file (Deserialization)");
        System.out.println("3. Tampilkan log aktivitas (file teks)");
        int pilihan = bacaInteger("Pilih menu file: ");
        switch (pilihan) {
            case 1:
                platform.simpanDataKeFile();
                break;
            case 2:
                platform.muatDataDariFile();
                break;
            case 3:
                LogAktivitas.tampilkanLog();
                break;
            default:
                System.out.println("Pilihan menu file tidak tersedia.");
        }
    }

    private static void menuKatalogGame() throws DataTidakValidException {
        System.out.println("\n============= KATALOG GAME =============");
        System.out.println("1. Tambah game baru");
        System.out.println("2. Cari game berdasarkan kode");
        System.out.println("3. Tampilkan semua game");
        int pilihan = bacaInteger("Pilih menu katalog: ");
        switch (pilihan) {
            case 1:
                tambahGame();
                break;
            case 2:
                cariGame();
                break;
            case 3:
                platform.lihatSemuaGame();
                break;
            default:
                System.out.println("Pilihan menu katalog tidak tersedia.");
        }
    }

    private static void tambahGame() throws DataTidakValidException {
        String kode = bacaString("Kode game (contoh G004): ");
        String judul = bacaString("Judul game: ");
        String genre = bacaString("Genre game: ");
        Game baru = new Game(kode, judul, genre);
        platform.tambahGame(baru);
        LogAktivitas.catat("GAME | Menambahkan " + baru.getKode() + " - " + baru.getJudul() + " (" + baru.getGenre() + ")");
        System.out.println("Game '" + baru.getJudul() + "' berhasil ditambahkan dengan kode " + baru.getKode() + ".");
    }

    private static void cariGame() {
        String kode = bacaString("Masukkan kode game: ");
        try {
            Game game = platform.cariGame(kode);
            System.out.println("Game ditemukan:");
            game.tampilkanInfo();
        } catch (GameTidakDitemukanException e) {
            System.out.println("Pencarian Gagal: " + e.getMessage());
        }
    }

    private static void menuTransaksi() throws MemberTidakDitemukanException, GameTidakDitemukanException, DataTidakValidException {
        System.out.println("\n======== TRANSAKSI SESI BERMAIN ========");
        System.out.println("1. Transaksi untuk satu member");
        System.out.println("2. Transaksi untuk seluruh member");
        int pilihan = bacaInteger("Pilih transaksi: ");
        if (pilihan != 1 && pilihan != 2) {
            System.out.println("Pilihan transaksi tidak tersedia.");
            return;
        }
        Member member = null;
        if (pilihan == 1) {
            member = platform.cariMember(bacaInteger("Masukkan ID member: "));
        }
        platform.lihatSemuaGame();
        Game game = platform.cariGame(bacaString("Masukkan kode game: "));
        int menit = bacaInteger("Durasi bermain (menit): ");
        if (menit <= 0) {
            throw new DataTidakValidException("Durasi bermain harus lebih dari 0 menit.");
        }
        if (pilihan == 1) {
            TransaksiSesiBermain.prosesSesi(member, game, menit);
        } else {
            for (int i = 0; i < platform.getJumlahMember(); i++) {
                TransaksiSesiBermain.prosesSesi(platform.getMember(i), game, menit);
            }
            System.out.println("\nTotal transaksi yang sudah diproses: " + TransaksiSesiBermain.getJumlahTransaksi());
        }
    }

    private static String bacaString(String pesan) {
        System.out.print(pesan);
        return scanner.nextLine().trim();
    }

    private static int bacaInteger(String pesan) {
        System.out.print(pesan);
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            throw new InputMismatchException("Input harus berupa angka, bukan '" + input + "'.");
        }
    }
}