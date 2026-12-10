package org.delcom.peminjamanalatdanruangan.domain.entity;

public class Rumpun {

    private int id;
    private String nama;
    private String induk;
    private String keturunan;
    private String keterangan;
    private String kelompok;

    public Rumpun(int id, String nama, String induk, String keturunan, String keterangan, String kelompok) {
        this.id = id;
        this.nama = nama;
        this.induk = induk;
        this.keturunan = keturunan;
        this.keterangan = keterangan;
        this.kelompok = kelompok;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getInduk() { return induk; }
    public void setInduk(String induk) { this.induk = induk; }

    public String getKeturunan() { return keturunan; }
    public void setKeturunan(String keturunan) { this.keturunan = keturunan; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public String getKelompok() { return kelompok; }
    public void setKelompok(String kelompok) { this.kelompok = kelompok; }
}