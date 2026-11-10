package com.mycompany.flightpass;

import java.util.ArrayList;
import java.util.HashMap;

public class FlightPassManager {
    private ArrayList<Tiket> manifest;
    
    // AGGREGATION: Induk menampung objek Member yang dibuat dari luar
    private HashMap<String, Member> dataMember; 
    
    // COMPOSITION: Induk memiliki komponen internal yang bergantung mutlak
    private RuangTunggu ruangTungguUtama; 

    public FlightPassManager() {
        this.manifest = new ArrayList<>();
        this.dataMember = new HashMap<>();
        
        // Instansiasi Composition dilakukan secara langsung (menggunakan keyword new) di dalam constructor
        this.ruangTungguUtama = new RuangTunggu("Executive Boarding Lounge", 150); 
    }

    public void bukaSistem() {
        System.out.println("\n*** Menginisialisasi Sistem FlightPass ***");
        ruangTungguUtama.bukaRuangan();
    }

    // ==== METHOD MANAJEMEN TIKET ====
    public void tambahEntryTiket(Tiket tiketBaru) {
        for (int i = 0; i < manifest.size(); i++) {
            if (manifest.get(i).getKodeBooking().equalsIgnoreCase(tiketBaru.getKodeBooking())) {
                System.out.println("Gagal! Tiket dengan kode '" + tiketBaru.getKodeBooking() + "' sudah ada.");
                return;
            }
        }
        manifest.add(tiketBaru);
        System.out.println("Sukses! Tiket " + tiketBaru.getKodeBooking() + " ditambahkan. (Total: " + manifest.size() + ")");
    }

    public void tampilkanSemuaManifest() {
        System.out.println("\n--- Manifest Penumpang & Informasi Layanan ---");
        if (manifest.isEmpty()) {
            System.out.println("Belum ada tiket terjual.");
            return;
        }
        for (int i = 0; i < manifest.size(); i++) {
            System.out.print((i + 1) + ". ");
            manifest.get(i).tampilkanInfoTiket(); 
            manifest.get(i).prosesBoarding();

            if (manifest.get(i) instanceof DapatDiRefund) {
                ((DapatDiRefund) manifest.get(i)).prosesRefund();
            }
            if (manifest.get(i) instanceof DapatFasilitasVIP) {
                ((DapatFasilitasVIP) manifest.get(i)).nikmatiFasilitas();
            }
            System.out.println();
        }
    }

    public Tiket cariTiket(String kode) throws TiketTidakDitemukanException {
        for (int i = 0; i < manifest.size(); i++) {
            if (manifest.get(i).getKodeBooking().equalsIgnoreCase(kode)) {
                return manifest.get(i);
            }
        }
        throw new TiketTidakDitemukanException("Gagal: Tiket dengan kode '" + kode + "' tidak terdaftar.");
    }

    // ==== METHOD MANAJEMEN MEMBER (AGGREGATION) ====
    public void tambahMember(Member m) {
        dataMember.put(m.getIdMember(), m);
        System.out.println("Berhasil menambahkan member!");
    }

    public void cariMember(String id) {
        if (dataMember.containsKey(id)) {
            System.out.println("Ditemukan! Nama: " + dataMember.get(id).getNama());
        } else {
            System.out.println("Member dengan ID tersebut tidak terdaftar.");
        }
    }

    public void lihatSemuaMember() {
        System.out.println("Total Member Terdaftar: " + dataMember.size());
        for (Member m : dataMember.values()) {
            System.out.println("- ID: " + m.getIdMember() + " | Nama: " + m.getNama());
        }
    }

    // ==== HELPER METHOD UNTUK ASSOCIATION ====
    public Member getMember(String id) { return dataMember.get(id); }
    public Tiket getTiketInt(int index) { return manifest.get(index); }
    public int getJumlahTiket() { return manifest.size(); }
}