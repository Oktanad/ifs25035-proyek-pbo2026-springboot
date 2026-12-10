package org.delcom.peminjamanalatdanruangan.domain.entity;

public class AturanSapaan {

    private int id;
    private String kondisi;
    private SyaratGender penutur;
    private SyaratGender lawanBicara;
    private String sapaan;
    private PilarDalihan pilar;

    public AturanSapaan(int id, String kondisi, SyaratGender penutur, SyaratGender lawanBicara,
                        String sapaan, PilarDalihan pilar) {
        this.id = id;
        this.kondisi = kondisi;
        this.penutur = penutur;
        this.lawanBicara = lawanBicara;
        this.sapaan = sapaan;
        this.pilar = pilar;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getKondisi() { return kondisi; }
    public void setKondisi(String kondisi) { this.kondisi = kondisi; }

    public SyaratGender getPenutur() { return penutur; }
    public void setPenutur(SyaratGender penutur) { this.penutur = penutur; }

    public SyaratGender getLawanBicara() { return lawanBicara; }
    public void setLawanBicara(SyaratGender lawanBicara) { this.lawanBicara = lawanBicara; }

    public String getSapaan() { return sapaan; }
    public void setSapaan(String sapaan) { this.sapaan = sapaan; }

    public PilarDalihan getPilar() { return pilar; }
    public void setPilar(PilarDalihan pilar) { this.pilar = pilar; }

    /** True bila aturan ini berlaku untuk kombinasi jenis kelamin penutur dan lawan bicara. */
    public boolean cocok(JenisKelamin jkPenutur, JenisKelamin jkLawan) {
        return penutur.cocokUntukPenutur(jkPenutur)
                && lawanBicara.cocokUntukLawanBicara(jkPenutur, jkLawan);
    }
}