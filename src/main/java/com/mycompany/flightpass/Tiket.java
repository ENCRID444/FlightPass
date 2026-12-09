package com.mycompany.flightpass;

import java.io.Serializable;

public abstract class Tiket implements Serializable { 
    private static final long serialVersionUID = 1L; 

    private String kodeBooking;
    private String namaPenumpang;
    private String rute;
    private double hargaDasar;

    private static int totalTiketDibuat = 0; 

    public Tiket(String kodeBooking, String namaPenumpang, String rute, double hargaDasar) {
        this.kodeBooking = kodeBooking;
        this.namaPenumpang = namaPenumpang;
        this.rute = rute;
        this.setHargaDasar(hargaDasar);

        totalTiketDibuat++;
    }

    public String getKodeBooking() { return this.kodeBooking; }
    public String getNamaPenumpang() { return this.namaPenumpang; }
    public String getRute() { return this.rute; }
    public double getHargaDasar() { return this.hargaDasar; }
    
    //Setter
    public void setHargaDasar(double hargaDasar) {
        if (hargaDasar >= 0) {
            this.hargaDasar = hargaDasar;
        } else {
            System.out.println("Error: Harga tiket tidak boleh bernilai negatif!");
        }
    }
    
    public static int getTotalTiketDibuat() { return totalTiketDibuat; }
    public static void setTotalTiketDibuat(int total) { totalTiketDibuat = total; } // Method baru untuk reset counter saat deserialize

    public void terapkanDiskon(double persen) {
        if (persen > 0 && persen <= 100) {
            double potongan = this.hargaDasar * (persen / 100);
            this.hargaDasar -= potongan;
            System.out.println("Diskon " + persen + "% berhasil diterapkan.");
        }
    }

    public void terapkanDiskon(double nominal, String kodeVoucher) {
        if (nominal > 0 && this.hargaDasar >= nominal) {
            this.hargaDasar -= nominal;
            System.out.println("Voucher '" + kodeVoucher + "' berhasil! Potongan: Rp" + nominal);
        } else {
            System.out.println("Gagal! Nominal diskon tidak valid.");
        }
    }

    public abstract void tampilkanInfoTiket();
    public abstract void prosesBoarding();
    
    public String getInfoTeks() {
        return String.format("Kode: %-6s | Penumpang: %-15s | Rute: %-10s | Harga: Rp%.0f",
                this.kodeBooking, this.namaPenumpang, this.rute, this.hargaDasar);
    }
}