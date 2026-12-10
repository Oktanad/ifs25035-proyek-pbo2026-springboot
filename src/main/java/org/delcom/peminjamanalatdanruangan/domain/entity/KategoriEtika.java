package org.delcom.peminjamanalatdanruangan.domain.entity;

public enum KategoriEtika {
    PRINSIP_DALIHAN("Dalihan Na Tolu"),
    TATA_KRAMA("Tata krama martutur"),
    CATATAN("Catatan penting");

    private final String label;

    KategoriEtika(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}