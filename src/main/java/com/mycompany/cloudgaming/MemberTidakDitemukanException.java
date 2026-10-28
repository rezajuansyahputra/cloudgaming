package com.mycompany.cloudgaming;

public class MemberTidakDitemukanException extends Exception {
    public MemberTidakDitemukanException(String pesan) {
        super(pesan);
    }
}