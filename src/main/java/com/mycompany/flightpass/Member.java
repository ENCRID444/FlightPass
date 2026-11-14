package com.mycompany.flightpass;

import java.io.Serializable; // Tambahan Modul 11

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String idMember;
    private String nama;

    public Member(String idMember, String nama) {
        this.idMember = idMember;
        this.nama = nama;
    }

    public String getIdMember() { return idMember; }
    public String getNama() { return nama; }
}