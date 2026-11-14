package com.mycompany.flightpass;

import java.util.InputMismatchException;
import java.util.Scanner;

public class MainApp {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        FlightPassManager sistemPenerbangan = new FlightPassManager();
        
        sistemPenerbangan.bukaSistem();

        // DEMO DESERIALIZATION: Memuat data secara otomatis dari file .dat di awal program berjalan
        sistemPenerbangan.muatDataDariFile();

        boolean aplikasiJalan = true;

        while (aplikasiJalan) {
            System.out.println("\n--- MAIN MENU FLIGHTPASS ---");
            System.out.println("1. Entry Tiket Baru");
            System.out.println("2. Tampilkan Seluruh Manifest");
            System.out.println("3. Terapkan Diskon Khusus");
            System.out.println("4. Kelola Member Maskapai");
            System.out.println("5. Layanan Priority Boarding");
            System.out.println("6. Baca File Log Boarding (Demo File I/O Teks)");
            System.out.println("7. Simpan & Keluar");
            System.out.print("Pilih Menu (1-7): ");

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
                    case 5 -> {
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
                            System.out.print("Pilih Nomor Tiket dari daftar: ");
                            int noTiket = input.nextInt() - 1;
                            input.nextLine();
                            
                            if (noTiket >= 0 && noTiket < sistemPenerbangan.getJumlahTiket()) {
                                Tiket itemTiket = sistemPenerbangan.getTiketInt(noTiket);
                                LayananBoarding.prosesBoardingMember(peminjam, itemTiket);
                            } else {
                                System.out.println("Nomor tiket tidak valid!");
                            }
                        }
                    }
                    case 6 -> {
                        // DEMO MEMBACA FILE TEKS
                        sistemPenerbangan.bacaLogBoarding();
                    }
                    case 7 -> {
                        System.out.println("Menyimpan sesi ke database internal...");
                        // DEMO SERIALIZATION: Membekukan seluruh data memori ke file sebelum keluar
                        sistemPenerbangan.simpanDataKeFile();
                        System.out.println("Terima kasih telah menggunakan FlightPass!");
                        aplikasiJalan = false;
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