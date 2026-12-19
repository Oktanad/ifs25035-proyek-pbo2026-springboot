package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import java.util.List;
import org.delcom.ifs25035springboottuturtoba.domain.NamaMarga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Marga;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IMargaRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.ISilsilahRepository;

/** Rincian satu marga: rumpun, jalur silsilah, cabang, dan ikatan padannya. */
public class MargaRincianDialog extends Dialog {

    private static final String TIDAK_ADA = "Tidak ada di data";

    /** Bahan yang ditampilkan dialog, dikumpulkan dulu supaya konstruktor tetap sederhana. */
    private record Isi(String nama, String rumpun, String margaInduk, List<String> cabang,
                       Integer generasi, String jalur, List<Padan> padan) {
    }

    /** Rincian dari baris daftar marga; generasi diambil dari data silsilah bila ada. */
    public static MargaRincianDialog untukMarga(Marga marga, ISilsilahRepository silsilahRepo,
                                                IPadanRepository padanRepo) {
        Integer generasi = silsilahRepo.findUntukMarga(marga).map(Silsilah::generasiKe).orElse(null);
        List<Padan> padan = padanRepo.findBy(p -> p.menyangkut(marga.nama()));
        return new MargaRincianDialog(new Isi(marga.nama(), marga.rumpunUtama(), marga.margaInduk(),
                marga.daftarCabang(), generasi, marga.jalurSilsilah(), padan));
    }

    /** Rincian dari baris silsilah (pohon tarombo); cabang diambil dari daftar marga bila ada. */
    public static MargaRincianDialog untukSilsilah(Silsilah silsilah, IMargaRepository margaRepo,
                                                   IPadanRepository padanRepo) {
        List<String> cabang = cariMarga(silsilah, margaRepo).map(Marga::daftarCabang).orElse(List.of());
        List<Padan> padan = padanRepo.findBy(p -> p.menyangkut(silsilah.nama()));
        return new MargaRincianDialog(new Isi(silsilah.nama(), silsilah.rumpunUtama(), silsilah.margaInduk(),
                cabang, silsilah.generasiKe(), silsilah.jalurSilsilah(), padan));
    }

    private static java.util.Optional<Marga> cariMarga(Silsilah silsilah, IMargaRepository margaRepo) {
        return margaRepo.findBy(m -> NamaMarga.sama(m.nama(), silsilah.nama())).stream().findFirst()
                .or(() -> margaRepo.findBy(m -> NamaMarga.sama(m.namaDasar(), silsilah.namaDasar())
                        && NamaMarga.sama(m.rumpunUtama(), silsilah.rumpunUtama())).stream().findFirst());
    }

    private MargaRincianDialog(Isi isi) {
        setHeaderTitle(isi.nama());
        setWidth("560px");
        setMaxWidth("95vw");

        Div badan = new Div();
        badan.addClassName("rincian");
        baris(badan, "Rumpun", isi.rumpun());
        baris(badan, "Marga induk", isi.margaInduk());
        baris(badan, "Generasi",
                isi.generasi() == null ? null : "Generasi ke-" + isi.generasi() + " dari Si Raja Batak");
        baris(badan, "Jalur silsilah", isi.jalur());
        barisKomponen(badan, "Cabang", daftarChip(isi.cabang(), "Tidak ada cabang di data"));
        barisKomponen(badan, "Berpadan dengan", daftarChip(labelPadan(isi), TIDAK_ADA));
        add(badan);

        Button tutup = new Button("Tutup", e -> close());
        tutup.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(tutup);
    }

    private static List<String> labelPadan(Isi isi) {
        return isi.padan().stream().map(p -> labelPadan(p, isi.nama())).toList();
    }

    private static String labelPadan(Padan p, String nama) {
        String cakupan = p.cakupan() == null ? "" : p.cakupan();
        return p.pihakLain(nama) + " (" + cakupan + luasKeturunan(p) + ")";
    }

    private static String luasKeturunan(Padan p) {
        if (p.mencakupSeluruh() == null) {
            return "";
        }
        return p.seluruhKeturunan() ? ", seluruh keturunan" : ", sebagian cabang";
    }

    private static Component daftarChip(List<String> teks, String kosong) {
        if (teks.isEmpty()) {
            return chip(kosong);
        }
        Div daftar = new Div();
        teks.forEach(t -> daftar.add(chip(t)));
        return daftar;
    }

    private static void baris(Div badan, String label, String nilai) {
        barisKomponen(badan, label, new Span(nilai == null || nilai.isBlank() ? "-" : nilai));
    }

    private static void barisKomponen(Div badan, String label, Component nilai) {
        Span l = new Span(label);
        l.addClassName("rincian-label");
        Div n = new Div(nilai);
        n.addClassName("rincian-nilai");
        badan.add(l, n);
    }

    private static Span chip(String teks) {
        Span s = new Span(teks);
        s.addClassName("chip-kecil");
        return s;
    }
}