package com.mycompany.cloudgaming.model;

public class TransaksiSesiBermain {
    private static int jumlahTransaksi = 0;

    public static void prosesSesi(Member member, Game game, int menit) {
        jumlahTransaksi++;
        int durasiSebelum = member.getDurasiBermainHariIni();
        System.out.println("\n--------- TRANSAKSI SESI BERMAIN #" + jumlahTransaksi + " ---------");
        System.out.println("Member   : " + member.getUsername() + " (ID " + member.getIdMember() + ", " + member.getTipe() + ")");
        System.out.println("Game     : " + game.getKode() + " - " + game.getJudul() + " (" + game.getGenre() + ")");
        System.out.println("Resolusi : " + member.getResolusi());
        System.out.println("Durasi   : " + menit + " menit");
        member.mulaiSesi(game.getJudul(), menit);
        if (member.getDurasiBermainHariIni() > durasiSebelum) {
            game.tambahSesi();
            System.out.println("Status   : BERHASIL (total main hari ini " + member.getDurasiBermainHariIni()
                    + " menit, total sesi game ini " + game.getTotalSesi() + ")");
            LogAktivitas.catat("TRANSAKSI #" + jumlahTransaksi + " | " + member.getUsername() + " (ID "
                    + member.getIdMember() + ", " + member.getTipe() + ") | " + game.getKode() + " - "
                    + game.getJudul() + " | " + menit + " menit | BERHASIL");
        } else {
            System.out.println("Status   : DITOLAK (melebihi batas waktu harian member " + member.getTipe() + ")");
            LogAktivitas.catat("TRANSAKSI #" + jumlahTransaksi + " | " + member.getUsername() + " (ID "
                    + member.getIdMember() + ", " + member.getTipe() + ") | " + game.getKode() + " - "
                    + game.getJudul() + " | " + menit + " menit | DITOLAK");
        }
    }

    public static String prosesSesiTeks(Member member, Game game, int menit) {
        jumlahTransaksi++;
        int durasiSebelum = member.getDurasiBermainHariIni();
        member.mulaiSesi(game.getJudul(), menit);
        boolean berhasil = member.getDurasiBermainHariIni() > durasiSebelum;
        String status;
        if (berhasil) {
            game.tambahSesi();
            status = "BERHASIL (total main hari ini " + member.getDurasiBermainHariIni() + " menit)";
        } else {
            status = "DITOLAK (melebihi batas waktu harian member " + member.getTipe() + ")";
        }
        LogAktivitas.catat("TRANSAKSI #" + jumlahTransaksi + " | " + member.getUsername() + " (ID "
                + member.getIdMember() + ", " + member.getTipe() + ") | " + game.getKode() + " - "
                + game.getJudul() + " | " + menit + " menit | " + (berhasil ? "BERHASIL" : "DITOLAK"));
        return "TRANSAKSI #" + jumlahTransaksi + "\n"
                + "Member   : " + member.getUsername() + " (ID " + member.getIdMember() + ", " + member.getTipe() + ")\n"
                + "Game     : " + game.getKode() + " - " + game.getJudul() + " (" + game.getGenre() + ")\n"
                + "Resolusi : " + member.getResolusi() + "\n"
                + "Durasi   : " + menit + " menit\n"
                + "Status   : " + status;
    }

    public static int getJumlahTransaksi() {
        return jumlahTransaksi;
    }

    public static void setJumlahTransaksi(int jumlah) {
        jumlahTransaksi = jumlah;
    }
}