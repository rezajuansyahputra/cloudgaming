package com.mycompany.cloudgaming.model;

public class MemberTidakDitemukanException extends Exception {
    public MemberTidakDitemukanException(String pesan) {
        super(pesan);
    }
}