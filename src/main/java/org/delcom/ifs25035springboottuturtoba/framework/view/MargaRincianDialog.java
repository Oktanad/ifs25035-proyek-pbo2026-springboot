package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IMargaRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.ISilsilahRepository;

import java.util.List;

/** Rincian satu marga: rumpun, jalur silsilah, cabang, dan ikatan padannya. */
public class MargaRincianDialog extends Dialog {

    /** Rincian dari baris daftar marga; generasi diambil dari data silsilah bila ada. */
    public static MargaRincianDialog untukMarga(Marga marga, ISilsilahRepository silsilahRepo,
                                                IPadanRepository padanRepo) {
        Integer generasi = silsilahRepo.findUntukMarga(marga).map(Silsilah::generasiKe).orElse(null);
        List<Padan> padan = padanRepo.findBy(p -> p.menyangkut(marga.nama()));
        return new MargaRincianDialog(marga.nama(), marga.rumpunUtama(), marga.margaInduk(),
                marga.daftarCabang(), generasi, marga.jalurSilsilah(), padan);
    }

    /** Rincian dari baris silsilah (pohon tarombo); cabang diambil dari daftar marga bila ada. */
    public static MargaRincianDialog untukSilsilah(Silsilah silsilah, IMargaRepository margaRepo,
                                                   IPadanRepository padanRepo) {
        Marga marga = margaRepo.findBy(m -> m.nama().equalsIgnoreCase(silsilah.nama())).stream().findFirst()
                .or(() -> margaRepo.findBy(m -> m.namaDasar().equalsIgnoreCase(silsilah.namaDasar())
                        && m.rumpunUtama().equalsIgnoreCase(silsilah.rumpunUtama())).stream().findFirst())
                .orElse(null);
        List<String> cabang = marga == null ? List.of() : marga.daftarCabang();
        List<Padan> padan = padanRepo.findBy(p -> p.menyangkut(silsilah.nama()));
        return new MargaRincianDialog(silsilah.nama(), silsilah.rumpunUtama(), silsilah.margaInduk(),
                cabang, silsilah.generasiKe(), silsilah.jalurSilsilah(), padan);
    }

    private MargaRincianDialog(String nama, String rumpun, String margaInduk, List<String> cabang,
                               Integer generasi, String jalur, List<Padan> padan) {
        setHeaderTitle(nama);
        setWidth("560px");
        setMaxWidth("95vw");

        Div isi = new Div();
        isi.addClassName("rincian");
        baris(isi, "Rumpun", rumpun);
        baris(isi, "Marga induk", margaInduk);
        baris(isi, "Generasi", generasi == null ? null : "Generasi ke-" + generasi + " dari Si Raja Batak");
        baris(isi, "Jalur silsilah", jalur);

        Div daftarCabang = new Div();
        cabang.forEach(c -> daftarCabang.add(chip(c)));
        barisKomponen(isi, "Cabang", cabang.isEmpty() ? chip("Tidak ada cabang di data") : daftarCabang);

        Div daftarPadan = new Div();
        for (Padan p : padan) {
            String lain = p.pihakLain(nama);
            String cakupan = p.cakupan() == null ? "" : p.cakupan();
            daftarPadan.add(chip(lain + " (" + cakupan + luasPadan(p) + ")"));
        }
        barisKomponen(isi, "Berpadan dengan", padan.isEmpty() ? chip("Tidak ada di data") : daftarPadan);

        add(isi);

        Button tutup = new Button("Tutup", e -> close());
        tutup.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(tutup);
    }

    /** Keterangan tambahan cakupan padan: seluruh keturunan atau hanya sebagian cabang. */
    private static String luasPadan(Padan p) {
        if (p.mencakupSeluruh() == null) {
            return "";
        }
        return p.seluruhKeturunan() ? ", seluruh keturunan" : ", sebagian cabang";
    }

    private static void baris(Div isi, String label, String nilai) {
        barisKomponen(isi, label, new Span(nilai == null || nilai.isBlank() ? "-" : nilai));
    }

    private static void barisKomponen(Div isi, String label, Component nilai) {
        Span l = new Span(label);
        l.addClassName("rincian-label");
        Div n = new Div(nilai);
        n.addClassName("rincian-nilai");
        isi.add(l, n);
    }

    private static Span chip(String teks) {
        Span s = new Span(teks);
        s.addClassName("chip-kecil");
        return s;
    }
}