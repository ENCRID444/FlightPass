package com.mycompany.flightpass;

import java.util.InputMismatchException;
import java.util.Scanner;

public class MainApp {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        FlightPassManager sistemPenerbangan = new FlightPassManager();
        
        // Memanggil fasilitas Composition
        sistemPenerbangan.bukaSistem();

        // Inisialisasi Data Awal (Aggregation Member)
        sistemPenerbangan.tambahMember(new Member("MEM01", "Budi Santoso"));
        sistemPenerbangan.tambahMember(new Member("MEM02", "Siti Aminah"));
        sistemPenerbangan.tambahMember(new Member("MEM03", "Andi Sultan"));

        // Inisialisasi Data Awal (Koleksi Tiket)
        sistemPenerbangan.tambahEntryTiket(new TiketEkonomi("ECO01", "Budi Santoso", "CGK - DPS", 850000, 5));
        sistemPenerbangan.tambahEntryTiket(new TiketBisnis("BIZ01", "Siti Aminah", "CGK - SUB", 2500000, true));
        sistemPenerbangan.tambahEntryTiket(new TiketFirstClass("FST01", "Andi Sultan", "CGK - SIN", 8000000, "B 1 VIP"));

        boolean aplikasiJalan = true;

        while (aplikasiJalan) {
            System.out.println("\n--- MAIN MENU FLIGHTPASS ---");
            System.out.println("1. Entry Tiket Baru");
            System.out.println("2. Tampilkan Seluruh Manifest");
            System.out.println("3. Terapkan Diskon Khusus");
            System.out.println("4. Cari Tiket Boarding");
            System.out.println("5. Kelola Member Maskapai");
            System.out.println("6. Layanan Priority Boarding (Demo Association)");
            System.out.println("0. Keluar");
            System.out.print("Pilih Menu (0-6): ");

            try {
                int pilihan = input.nextInt();
                input.nextLine();

                switch (pilihan) {
                    case 1 -> {
                        System.out.println("\n[ ENTRY TIKET BARU ]");
                        System.out.print("Pilih Kelas (1.Ekonomi/2.Bisnis/3.First): ");
                        int kelas = input.nextInt();
                        input.nextLine();

                        System.out.print("Kode Booking: ");
                        String kode = input.nextLine();
                        System.out.print("Nama        : ");
                        String nama = input.nextLine();
                        System.out.print("Rute        : ");
                        String rute = input.nextLine();
                        System.out.print("Harga       : ");
                        double harga = input.nextDouble();
                        input.nextLine();

                        if (kelas == 1) {
                            System.out.print("Bagasi (Kg) : ");
                            sistemPenerbangan.tambahEntryTiket(new TiketEkonomi(kode, nama, rute, harga, input.nextInt()));
                        } else if (kelas == 2) {
                            System.out.print("Lounge (true/false): ");
                            sistemPenerbangan.tambahEntryTiket(new TiketBisnis(kode, nama, rute, harga, input.nextBoolean()));
                        } else if (kelas == 3) {
                            System.out.print("Plat Limo   : ");
                            sistemPenerbangan.tambahEntryTiket(new TiketFirstClass(kode, nama, rute, harga, input.nextLine()));
                        } else {
                            System.out.println("Kelas tidak valid.");
                        }
                    }
                    case 2 -> sistemPenerbangan.tampilkanSemuaManifest();
                    case 3 -> {
                        System.out.print("Masukkan Kode Booking: ");
                        Tiket t = sistemPenerbangan.cariTiket(input.nextLine());
                        System.out.print("Diskon (1.Persen/2.Voucher): ");
                        int jns = input.nextInt();
                        if(jns == 1) {
                            System.out.print("Persen: ");
                            t.terapkanDiskon(input.nextDouble());
                        } else {
                            input.nextLine();
                            System.out.print("Kode Voucher: ");
                            String v = input.nextLine();
                            System.out.print("Nominal Rp: ");
                            t.terapkanDiskon(input.nextDouble(), v);
                        }
                    }
                    case 4 -> {
                        System.out.print("Masukkan Kode Booking: ");
                        Tiket t = sistemPenerbangan.cariTiket(input.nextLine());
                        System.out.println("Tiket Ditemukan: " + t.getNamaPenumpang() + " (" + t.getRute() + ")");
                    }
                    case 5 -> {
                        System.out.println("\n-- Kelola Member --");
                        System.out.println("1. Tambah Member");
                        System.out.println("2. Cari Member");
                        System.out.println("3. Lihat Semua");
                        System.out.print("Pilih: ");
                        int menuA = input.nextInt();
                        input.nextLine();

                        if (menuA == 1) {
                            System.out.print("ID Member : ");
                            String id = input.nextLine();
                            System.out.print("Nama      : ");
                            sistemPenerbangan.tambahMember(new Member(id, input.nextLine()));
                        } else if (menuA == 2) {
                            System.out.print("ID yg dicari: ");
                            sistemPenerbangan.cariMember(input.nextLine());
                        } else if (menuA == 3) {
                            sistemPenerbangan.lihatSemuaMember();
                        }
                    }
                    case 6 -> {
                        System.out.println("\n-- Simulasi Layanan Priority Boarding (Asosiasi) --");
                        System.out.print("Masukkan ID Member: ");
                        String inputId = input.nextLine();
                        
                        Member peminjam = sistemPenerbangan.getMember(inputId);
                        
                        if (peminjam == null) {
                            System.out.println("Gagal: Member belum terdaftar!");
                        } else if (sistemPenerbangan.getJumlahTiket() == 0) {
                            System.out.println("Gagal: Belum ada tiket di sistem.");
                        } else {
                            sistemPenerbangan.tampilkanSemuaManifest();
                            System.out.print("Pilih Nomor Tiket dari daftar (1-" + sistemPenerbangan.getJumlahTiket() + "): ");
                            int noTiket = input.nextInt() - 1;
                            input.nextLine();
                            
                            if (noTiket >= 0 && noTiket < sistemPenerbangan.getJumlahTiket()) {
                                Tiket itemTiket = sistemPenerbangan.getTiketInt(noTiket);
                                
                                // Memanggil Relasi Asosiasi antar objek
                                LayananBoarding.prosesBoardingMember(peminjam, itemTiket);
                            } else {
                                System.out.println("Nomor tiket tidak valid!");
                            }
                        }
                    }
                    case 0 -> {
                        aplikasiJalan = false;
                        System.out.println("Menutup sistem. Terima kasih!");
                    }
                    default -> System.out.println("Pilihan tidak valid.");
                }
            } catch (InputMismatchException e) {
                System.out.println("\n[FATAL ERROR] Input harus angka.");
                input.nextLine(); 
            } catch (TiketTidakDitemukanException e) {
                System.out.println("\n[PERINGATAN] " + e.getMessage());
            } catch (Exception e) {
                System.out.println("\n[ERROR SISTEM] " + e.getMessage());
            }
        }
        input.close();
    }
}