package com.mycompany.flightpass;

public class RuangTunggu {
    private String namaRuangan;
    private int kapasitas;

    public RuangTunggu(String namaRuangan, int kapasitas) {
        this.namaRuangan = namaRuangan;
        this.kapasitas = kapasitas;
    }

    public void bukaRuangan() {
        System.out.println("-> [" + namaRuangan + "] siap beroperasi. Kapasitas: " + kapasitas + " penumpang.");
    }
}