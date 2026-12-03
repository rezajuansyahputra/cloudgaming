package com.mycompany.cloudgaming.model;

public class GameTidakDitemukanException extends Exception {

    public GameTidakDitemukanException(String pesan) {
        super(pesan);
    }
}