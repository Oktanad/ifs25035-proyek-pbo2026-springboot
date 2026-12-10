package org.delcom.peminjamanalatdanruangan.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import org.delcom.peminjamanalatdanruangan.domain.entity.Marga;
import org.delcom.peminjamanalatdanruangan.domain.entity.Padan;
import org.delcom.peminjamanalatdanruangan.domain.repository.IMargaRepository;
import org.delcom.peminjamanalatdanruangan.domain.repository.IPadanRepository;

import java.util.List;

/** Rincian satu marga: asal, keturunan langsung, dan ikatan padannya. */
public class MargaRincianDialog extends Dialog {

    public MargaRincianDialog(Marga marga, IMargaRepository margaRepo, IPadanRepository padanRepo) {
        setHeaderTitle(marga.nama());
        setWidth("560px");
        setMaxWidth("95vw");

        String asal = margaRepo.findBy(m -> m.idMarga().equals(marga.parentId())).stream()
                .findFirst().map(Marga::nama).orElse(null);
        List<Marga> anak = margaRepo.findAnak(marga.idMarga());
        List<Padan> padan = padanRepo.findAll().stream()
                .filter(p -> marga.punyaNama(p.margaA()) || marga.punyaNama(p.margaB()))
                .toList();

        Div isi = new Div();
        isi.addClassName("rincian");
        baris(isi, "Tingkat", labelTingkat(marga.level()));
        baris(isi, "Berasal dari", asal);
        baris(isi, "Garis besar", marga.golonganBesar());
        baris(isi, "Rumpun", marga.rumpunUtama());
        baris(isi, "Marga induk", marga.margaInduk());
        baris(isi, "Catatan", marga.catatan());

        Div daftarAnak = new Div();
        anak.forEach(a -> daftarAnak.add(chip(a.nama())));
        barisKomponen(isi, "Keturunan", anak.isEmpty() ? chip("Tidak ada cabang di data") : daftarAnak);

        Div daftarPadan = new Div();
        for (Padan p : padan) {
            String lain = marga.punyaNama(p.margaA()) ? p.margaB() : p.margaA();
            daftarPadan.add(chip(lain + " (" + p.cakupan() + ")"));
        }
        barisKomponen(isi, "Berpadan dengan", padan.isEmpty() ? chip("Tidak ada di data") : daftarPadan);

        add(isi);

        Button tutup = new Button("Tutup", e -> close());
        tutup.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(tutup);
    }

    private static void baris(Div isi, String label, String nilai) {
        barisKomponen(isi, label, new Span(nilai == null || nilai.isBlank() ? "-" : nilai));
    }

    private static void barisKomponen(Div isi, String label, com.vaadin.flow.component.Component nilai) {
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

    private static String labelTingkat(int level) {
        return switch (level) {
            case 1 -> "Marga puncak";
            case 2 -> "Cabang";
            case 3 -> "Sub-cabang";
            default -> "Tingkat " + level;
        };
    }
}