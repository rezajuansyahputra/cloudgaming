package com.mycompany.cloudgaming.model;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class Member implements Serializable {
    private static final long serialVersionUID = 1L;

    private int idMember;
    private String username;
    private String email;
    private int durasiBermainHariIni;
    private LocalDate tanggalBergabung = LocalDate.now();
    private String catatan = "";
    private boolean newsletter;

    private static int totalMemberTerdaftar = 0;

    public Member(String username, String email) throws DataTidakValidException {
        setUsername(username);
        setEmail(email);
        this.durasiBermainHariIni = 0;
        totalMemberTerdaftar++;
        this.idMember = totalMemberTerdaftar;
    }

    public int getIdMember() {
        return idMember;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public int getDurasiBermainHariIni() {
        return durasiBermainHariIni;
    }

    public LocalDate getTanggalBergabung() {
        return tanggalBergabung;
    }

    public void setTanggalBergabung(LocalDate tanggalBergabung) {
        this.tanggalBergabung = tanggalBergabung;
    }

    public String getCatatan() {
        return catatan == null ? "" : catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan == null ? "" : catatan.trim();
    }

    public boolean isNewsletter() {
        return newsletter;
    }

    public void setNewsletter(boolean newsletter) {
        this.newsletter = newsletter;
    }

    public static int getTotalMemberTerdaftar() {
        return totalMemberTerdaftar;
    }

    public static void setTotalMemberTerdaftar(int total) {
        totalMemberTerdaftar = total;
    }

    public void setUsername(String username) throws DataTidakValidException {
        if (username != null && !username.trim().isEmpty()) {
            this.username = username.trim();
        } else {
            throw new DataTidakValidException("Username tidak boleh kosong.");
        }
    }

    public void setEmail(String email) throws DataTidakValidException {
        if (email != null && email.trim().contains("@")) {
            this.email = email.trim();
        } else {
            throw new DataTidakValidException("Email harus memiliki format yang benar (mengandung '@').");
        }
    }

    public void setDurasiBermainHariIni(int durasiBermainHariIni) {
        if (durasiBermainHariIni >= 0) {
            this.durasiBermainHariIni = durasiBermainHariIni;
        } else {
            throw new IllegalArgumentException("Durasi bermain tidak boleh negatif.");
        }
    }

    public void tambahDurasiBermain(int menit) {
        this.durasiBermainHariIni += menit;
    }

    public abstract void tampilkanFiturPaket();

    public String getTipe() {
        return "Umum";
    }

    public String getInfoTeks() {
        return "ID " + idMember + " | " + username + " | " + email + " | " + getTipe() + " | "
                + getResolusi() + " | Main hari ini: " + durasiBermainHariIni + " menit";
    }

    @Override
    public String toString() {
        return username + " (ID " + idMember + ", " + getTipe() + ")";
    }

    public String getResolusi() {
        return "-";
    }

    public boolean tambahWaktuBermain(int menit) {
        tambahDurasiBermain(menit);
        return true;
    }

    public String getKeteranganKuota() {
        return "Tidak ada informasi kuota.";
    }

    public int hitungBiaya() {
        return 0;
    }

    public void mulaiSesi(String namaGame) {
        System.out.printf("   [Umum] %s memulai sesi game '%s'.%n", username, namaGame);
    }

    public void tampilkanInfo() {
        System.out.printf("ID: %-3d | Username: %-10s | Email: %-22s | Main hari ini: %d menit%n",
                idMember, username, email, durasiBermainHariIni);
    }

    public boolean cariMember(int id) {
        return this.idMember == id;
    }

    public boolean cariMember(String username) {
        return this.username.equalsIgnoreCase(username);
    }

    public int hitungBiaya(int jumlahBulan) {
        return hitungBiaya() * jumlahBulan;
    }

    public int hitungBiaya(int jumlahBulan, double diskonPersen) {
        double total = hitungBiaya(jumlahBulan);
        return (int) (total - (total * diskonPersen / 100));
    }

    public void mulaiSesi(String namaGame, int menit) {
        mulaiSesi(namaGame);
        boolean berhasil = tambahWaktuBermain(menit);
        if (berhasil) {
            System.out.printf("   Sesi %d menit tercatat. Total main hari ini: %d menit.%n",
                    menit, durasiBermainHariIni);
        } else {
            System.out.printf("   Sesi %d menit DITOLAK (melebihi batas waktu harian).%n", menit);
        }
    }
}