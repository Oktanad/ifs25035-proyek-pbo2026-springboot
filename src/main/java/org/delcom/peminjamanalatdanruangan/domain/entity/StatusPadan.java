package org.delcom.peminjamanalatdanruangan.domain.entity;

public enum StatusPadan {
    UTAMA("Padan utama"),
    PERLU_VERIFIKASI("Perlu verifikasi");

    private final String label;

    StatusPadan(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}