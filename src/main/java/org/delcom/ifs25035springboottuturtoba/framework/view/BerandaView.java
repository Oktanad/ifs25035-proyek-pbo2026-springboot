package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPartuturanRepository;

import java.util.List;
import java.util.Locale;

/** Halaman awal: banner gorga, asal muasal singkat, pencarian partuturan, dan pintu ke halaman pelengkap. */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Jabu - TuturToba AI")
public class BerandaView extends VerticalLayout {

    private static final int BATAS_HASIL = 6;
    private static final List<String> CONTOH = List.of("Tulang", "Namboru", "Pariban", "Lae", "Amangboru");

    private final transient IPartuturanRepository partuturanRepo;
    private final TextField kolomCari = new TextField();
    private final Div hasil = new Div();

    public BerandaView(IPartuturanRepository partuturanRepo) {
        this.partuturanRepo = partuturanRepo;
        setWidthFull();
        setMaxWidth("980px");
        getStyle().set("margin", "0 auto");
        add(buatHero(), buatAsalMuasal(), buatPencarian(), buatPilihan(), buatPenutup());
    }

    // ---------- Banner ----------

    private Component buatHero() {
        Image tokoh = new Image("/img/gorga-tokoh.webp", "Ornamen gorga Batak Toba");
        tokoh.addClassName("hero-tokoh");

        Paragraph sapa = new Paragraph(Teks.SAPAAN_HERO);
        Paragraph prinsip = new Paragraph(Teks.PRINSIP_HERO);
        prinsip.addClassName("hero-prinsip");
        Div teks = new Div(new H1(Teks.SALAM_PEMBUKA), sapa, prinsip);
        teks.addClassName("hero-teks");

        Div isi = new Div(tokoh, teks);
        isi.addClassName("hero-isi");

        Div hero = new Div(isi);
        hero.addClassName("hero-gorga");
        return hero;
    }

    // ---------- Asal muasal ----------

    private Component buatAsalMuasal() {
        PageCard kartu = new PageCard();
        kartu.add(judulBagian(Teks.JUDUL_ASAL, Teks.ARTI_ASAL),
                new Paragraph("Menurut tarombo, orang Batak Toba menelusuri leluhurnya ke Si Raja Batak, "
                        + "yang memiliki dua putra utama: Guru Tatea Bulan dan Raja Isumbaon. Dari garis "
                        + "keturunan inilah marga-marga dan sistem kekerabatan Dalihan Na Tolu berkembang. "
                        + "Versi tarombo bisa berbeda antarkampung, jadi anggap ini gambaran umum."));
        return kartu;
    }

    // ---------- Pencarian ----------

    private Component buatPencarian() {
        kolomCari.setPlaceholder("Contoh: Tulang, Namboru, Pariban");
        kolomCari.setClearButtonVisible(true);
        kolomCari.setWidthFull();
        kolomCari.setPrefixComponent(VaadinIcon.SEARCH.create());

        Button cari = new Button("Cari", e -> cariPartuturan(kolomCari.getValue()));
        cari.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        cari.addClickShortcut(Key.ENTER).listenOn(kolomCari);

        HorizontalLayout baris = new HorizontalLayout(kolomCari, cari);
        baris.setWidthFull();
        baris.expand(kolomCari);
        baris.setAlignItems(Alignment.CENTER);

        Div chip = new Div();
        chip.addClassName("chip-baris");
        for (String contoh : CONTOH) {
            Button b = new Button(contoh, e -> {
                kolomCari.setValue(contoh);
                cariPartuturan(contoh);
            });
            b.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_CONTRAST);
            chip.add(b);
        }

        PageCard kartu = new PageCard();
        kartu.add(judulBagian(Teks.JUDUL_CARI, Teks.ARTI_CARI), baris, chip, hasil);
        return kartu;
    }

    private void cariPartuturan(String kata) {
        hasil.removeAll();
        if (kata == null || kata.isBlank()) {
            hasil.add(info("Ketik istilah yang ingin dicari, atau pilih salah satu contoh di atas."));
            return;
        }

        List<Partuturan> cocok = partuturanRepo.cari(kata);
        if (cocok.isEmpty()) {
            String k = kata.trim().toLowerCase(Locale.ROOT);
            cocok = partuturanRepo.findBy(p -> p.penjelasan() != null
                    && p.penjelasan().toLowerCase(Locale.ROOT).contains(k));
        }
        if (cocok.isEmpty()) {
            hasil.add(info(Teks.PERMISI + ", belum ada istilah yang cocok dengan \"" + kata.trim()
                    + "\". Pertanyaan berupa kalimat nanti dijawab " + Teks.MENU_TANYA_AI + "."));
            return;
        }

        cocok.stream().limit(BATAS_HASIL).forEach(p -> hasil.add(PartuturanKartu.buat(p)));
        if (cocok.size() > BATAS_HASIL) {
            hasil.add(info("Menampilkan " + BATAS_HASIL + " dari " + cocok.size()
                    + " hasil. Persempit kata kuncimu untuk hasil yang lebih tepat."));
        }
    }

    // ---------- Pilihan lanjutan ----------

    private Component buatPilihan() {
        Span kepala = new Span("Ingin tahu lebih jauh? Pilih salah satu");
        kepala.addClassName("pilihan-kepala");

        Div grid = new Div(
                pilihan(Teks.MENU_TAROMBO, "Garis keturunan", "tarombo"),
                pilihan(Teks.MENU_PADAN, "Ikatan antarmarga", "padan"),
                pilihan(Teks.MENU_MARGA, "Daftar dan rumpun marga", "marga"),
                pilihan("Dalihan Na Tolu", "Tiga tungku adat", "adat"));
        grid.addClassName("pilihan-grid");

        Div blok = new Div(kepala, grid);
        blok.setWidthFull();
        return blok;
    }

    /** Kartu yang bisa diklik atau ditekan Enter untuk pindah ke halaman tujuan. */
    private Div pilihan(String judul, String keterangan, String rute) {
        Span j = new Span(judul);
        j.addClassName("pilihan-judul");
        Span k = new Span(keterangan);
        k.addClassName("pilihan-ket");
        Icon panah = VaadinIcon.ARROW_RIGHT.create();

        Div kartu = new Div(new Div(j, k), panah);
        kartu.addClassName("pilihan-kartu");
        kartu.getElement().setAttribute("role", "link");
        kartu.getElement().setAttribute("tabindex", "0");
        kartu.addClickListener(e -> UI.getCurrent().navigate(rute));
        kartu.getElement().addEventListener("keydown", e -> UI.getCurrent().navigate(rute))
                .setFilter("event.key === 'Enter'");
        return kartu;
    }

    private Component buatPenutup() {
        Div penutup = new Div(new Span(Teks.PENUTUP));
        penutup.addClassName("penutup-horas");
        return penutup;
    }

    // ---------- Pembantu ----------

    private static Component judulBagian(String utama, String arti) {
        Span u = new Span(utama);
        u.addClassName("utama");
        Span a = new Span(arti);
        a.addClassName("arti");
        Div d = new Div(u, a);
        d.addClassName("bagian-judul");
        return d;
    }

    private static Paragraph info(String teks) {
        Paragraph p = new Paragraph(teks);
        p.addClassName("tutur-info");
        return p;
    }
}