package org.delcom.peminjamanalatdanruangan.adapter.importer;

import org.delcom.peminjamanalatdanruangan.domain.entity.Marga;
import org.delcom.peminjamanalatdanruangan.domain.entity.Padan;
import org.delcom.peminjamanalatdanruangan.domain.entity.Partuturan;
import org.delcom.peminjamanalatdanruangan.domain.entity.RulePartuturan;

import java.util.ArrayList;
import java.util.List;

/** Hasil pemetaan keempat CSV, ditambah peringatan tentang data yang janggal. */
public class DataTuturToba {

    public final List<Marga> marga = new ArrayList<>();
    public final List<Partuturan> partuturan = new ArrayList<>();
    public final List<RulePartuturan> rules = new ArrayList<>();
    public final List<Padan> padan = new ArrayList<>();
    public final List<String> peringatan = new ArrayList<>();

    public String ringkas() {
        return "marga=" + marga.size() + ", partuturan=" + partuturan.size()
                + ", rule=" + rules.size() + ", padan=" + padan.size()
                + ", peringatan=" + peringatan.size();
    }
}