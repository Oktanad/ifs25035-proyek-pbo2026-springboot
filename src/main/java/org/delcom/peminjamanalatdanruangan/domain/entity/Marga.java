package org.delcom.peminjamanalatdanruangan.domain.entity;

/** Satu simpul pohon marga (master_marga.csv). parentId kosong (null) berarti marga puncak. */
public record Marga(
        String idMarga,
        String nama,
        String parentId,
        int level,
        String golonganBesar,
        String rumpunUtama,
        String margaInduk,
        boolean mandiri,
        String catatan) {

    /**
     * True bila teks cocok dengan nama marga ini. Cocok dengan nama lengkap dan nama sebelum kurung.
     * Khusus marga puncak (level 1), isi kurung juga cocok: "Silalahi" cocok dengan
     * "Silahisabungan (Silalahi)", tetapi tidak dengan "Sidabutar (Silalahi)".
     */
    public boolean punyaNama(String teks) {
        if (teks == null || teks.isBlank()) {
            return false;
        }
        String t = teks.trim();
        if (nama.equalsIgnoreCase(t)) {
            return true;
        }
        int buka = nama.indexOf('(');
        int tutup = nama.lastIndexOf(')');
        if (buka > 0 && tutup > buka) {
            return nama.substring(0, buka).trim().equalsIgnoreCase(t)
                    || (level == 1 && nama.substring(buka + 1, tutup).trim().equalsIgnoreCase(t));
        }
        return false;
    }
}