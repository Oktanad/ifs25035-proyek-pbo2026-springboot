package org.delcom.ifs25035springboottuturtoba.adapter.importer;

import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Rumpun;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;

import java.util.ArrayList;
import java.util.List;

/** Hasil pemetaan keenam CSV, ditambah peringatan tentang data yang janggal. */
public class DataTuturToba {

    public final List<Rumpun> rumpun = new ArrayList<>();
    public final List<Marga> marga = new ArrayList<>();
    public final List<Silsilah> silsilah = new ArrayList<>();
    public final List<Partuturan> partuturan = new ArrayList<>();
    public final List<RulePartuturan> rules = new ArrayList<>();
    public final List<Padan> padan = new ArrayList<>();
    public final List<String> peringatan = new ArrayList<>();

    public String ringkas() {
        return "rumpun=" + rumpun.size() + ", marga=" + marga.size() + ", silsilah=" + silsilah.size()
                + ", partuturan=" + partuturan.size() + ", rule=" + rules.size() + ", padan=" + padan.size()
                + ", peringatan=" + peringatan.size();
    }
}