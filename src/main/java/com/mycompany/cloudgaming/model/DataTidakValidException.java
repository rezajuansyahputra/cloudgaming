package com.mycompany.cloudgaming.model;

public class DataTidakValidException extends Exception {
    public DataTidakValidException(String pesan) {
        super(pesan);
    }
}