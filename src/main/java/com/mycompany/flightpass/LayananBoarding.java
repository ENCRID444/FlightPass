package com.mycompany.flightpass;

import java.io.FileWriter;
import java.io.IOException;

public class LayananBoarding {
    public static void prosesBoardingMember(Member member, Tiket tiket) {
        System.out.println("\n===== BOARDING PASS KHUSUS MEMBER =====");
        System.out.println("Penumpang VIP : " + member.getNama() + " (ID: " + member.getIdMember() + ")");
        System.out.println("Item Tiket    : " + tiket.getKodeBooking() + " (" + tiket.getRute() + ")");
        System.out.println("Status        : Berhasil dicatat di sistem keberangkatan.");
        
        tiket.prosesBoarding();
        System.out.println("=======================================");

        try {
            FileWriter pipaTulis = new FileWriter("log_boarding.txt", true);
            String log = "Boarding: " + member.getNama() + " | Tiket: " + tiket.getKodeBooking() + " (" + tiket.getRute() + ")\n";
            pipaTulis.write(log);
            pipaTulis.close();
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log boarding ke file. " + e.getMessage());
        }
    }
}