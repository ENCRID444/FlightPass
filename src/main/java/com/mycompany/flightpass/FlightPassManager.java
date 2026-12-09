package com.mycompany.flightpass;

import java.io.*; // Import untuk File I/O dan Stream
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner; // Import untuk membaca log

public class FlightPassManager {
    private ArrayList<Tiket> manifest;
    private HashMap<String, Member> dataMember; 
    private RuangTunggu ruangTungguUtama; 
    private String namaMaskapai = "FlightPass Airlines";

    public FlightPassManager() {
        this.manifest = new ArrayList<>();
        this.dataMember = new HashMap<>();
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

    // ==== METHOD MANAJEMEN MEMBER ====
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

    // ==== HELPER METHOD ====
    public Member getMember(String id) { return dataMember.get(id); }
    public Tiket getTiketInt(int index) { return manifest.get(index); }
    public int getJumlahTiket() { return manifest.size(); }

 
    // FITUR SERIALIZATION
    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_flightpass.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);
            
            // Membekukan seluruh struktur data ArrayList & HashMap sekaligus
            mesinPembeku.writeObject(this.manifest);
            mesinPembeku.writeObject(this.dataMember);
            
            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan (Serialization) ke dalam Harddisk!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    // FITUR DESERIALIZATION
    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            File cekFile = new File("data_flightpass.dat");
            if (!cekFile.exists()) return; 

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);
            
            this.manifest = (ArrayList<Tiket>) mesinPembangkit.readObject();
            this.dataMember = (HashMap<String, Member>) mesinPembangkit.readObject();
            
            //Mengatur kembali nilai counter static
            Tiket.setTotalTiketDibuat(this.manifest.size());
            
            mesinPembangkit.close();
            System.out.println("-> [SYSTEM LOG] Data sistem berhasil dimuat ulang dari penyimpanan.");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }
    }

    // FITUR MEMBACA FILE TEKS (READ)
    public void bacaLogBoarding() {
        System.out.println("\n--- Riwayat Log Boarding Member ---");
        try {
            File fileLog = new File("log_boarding.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada log boarding.");
                return;
            }
            
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log.");
        }
    }
    
    public int getJumlahMember() {
        return this.dataMember.size();
    }

    public String getSemuaManifestTeks() {
        if (manifest.isEmpty()) {
            return "Belum ada data tiket yang tersimpan di sistem.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < manifest.size(); i++) {
            sb.append(i + 1).append(". ")
              .append(manifest.get(i).getInfoTeks())
              .append("\n");
        }
        return sb.toString();
    }

    public String cariTiketLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaManifestTeks();
        }
        StringBuilder sb = new StringBuilder();
        String key = kataKunci.trim().toLowerCase();
        int nomor = 1;
        for (Tiket t : manifest) {
            if (t.getKodeBooking().toLowerCase().contains(key)
                    || t.getNamaPenumpang().toLowerCase().contains(key)
                    || t.getRute().toLowerCase().contains(key)) {
                sb.append(nomor++).append(". ")
                  .append(t.getInfoTeks())
                  .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ditemukan tiket dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }
    
// TAMBAHAN MODUL 14: METHOD HELPER VALIDASI, HAPUS & DIALOG GUI ======

    public String getNamaMaskapai() { return namaMaskapai; }
    public void setNamaMaskapai(String namaMaskapai) { this.namaMaskapai = namaMaskapai; }

    public boolean isKodeTerdaftar(String kode) {
        for (Tiket t : manifest) {
            if (t.getKodeBooking().equalsIgnoreCase(kode.trim())) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<Tiket> getDaftarManifest() {
        return this.manifest;
    }

    public void hapusTiket(int index) {
        if (index < 0 || index >= manifest.size()) {
            throw new IndexOutOfBoundsException("Indeks tiket tidak valid.");
        }
        manifest.remove(index);
        Tiket.setTotalTiketDibuat(manifest.size());
    }
}