package org.delcom.peminjamanalatdanruangan.domain.entity;

public class IstilahTutur {

    private int id;
    private String istilah;
    private PilarDalihan pilar;
    private String arti;
    private String keterangan;
    private String sumber;

    public IstilahTutur(int id, String istilah, PilarDalihan pilar, String arti,
                        String keterangan, String sumber) {
        this.id = id;
        this.istilah = istilah;
        this.pilar = pilar;
        this.arti = arti;
        this.keterangan = keterangan;
        this.sumber = sumber;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getIstilah() { return istilah; }
    public void setIstilah(String istilah) { this.istilah = istilah; }

    public PilarDalihan getPilar() { return pilar; }
    public void setPilar(PilarDalihan pilar) { this.pilar = pilar; }

    public String getArti() { return arti; }
    public void setArti(String arti) { this.arti = arti; }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) { this.keterangan = keterangan; }

    public String getSumber() { return sumber; }
    public void setSumber(String sumber) { this.sumber = sumber; }
}