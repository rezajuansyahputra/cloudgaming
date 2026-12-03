package com.mycompany.cloudgaming.model;

public class HasilTransaksi {
    private final boolean berhasil;
    private final String ringkasan;

    public HasilTransaksi(boolean berhasil, String ringkasan) {
        this.berhasil = berhasil;
        this.ringkasan = ringkasan;
    }

    public boolean isBerhasil() {
        return berhasil;
    }

    public String getRingkasan() {
        return ringkasan;
    }
}