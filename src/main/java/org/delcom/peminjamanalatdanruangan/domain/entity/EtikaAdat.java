package org.delcom.peminjamanalatdanruangan.domain.entity;

public class EtikaAdat {

    private int id;
    private KategoriEtika kategori;
    private String judul;
    private String isi;
    private String sumber;

    public EtikaAdat(int id, KategoriEtika kategori, String judul, String isi, String sumber) {
        this.id = id;
        this.kategori = kategori;
        this.judul = judul;
        this.isi = isi;
        this.sumber = sumber;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public KategoriEtika getKategori() { return kategori; }
    public void setKategori(KategoriEtika kategori) { this.kategori = kategori; }

    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }

    public String getIsi() { return isi; }
    public void setIsi(String isi) { this.isi = isi; }

    public String getSumber() { return sumber; }
    public void setSumber(String sumber) { this.sumber = sumber; }
}