package com.mycompany.flightpass;

public class LayananBoarding {
    // Parameter menerima objek Member dan objek Tiket untuk mendemonstrasikan Association
    public static void prosesBoardingMember(Member member, Tiket tiket) {
        System.out.println("\n===== BOARDING PASS KHUSUS MEMBER =====");
        System.out.println("Penumpang VIP : " + member.getNama() + " (ID: " + member.getIdMember() + ")");
        System.out.println("Item Tiket    : " + tiket.getKodeBooking() + " (" + tiket.getRute() + ")");
        System.out.println("Status        : Berhasil dicatat di sistem keberangkatan.");
        
        // Memanggil perilaku dari objek tiket
        tiket.prosesBoarding();
        System.out.println("=======================================");
    }
}