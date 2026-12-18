package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25035springboottuturtoba.domain.entity.JenisKelamin;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RelasiUsia;
import org.delcom.ifs25035springboottuturtoba.domain.entity.RulePartuturan;
import org.delcom.ifs25035springboottuturtoba.domain.exception.DomainException;
import org.delcom.ifs25035springboottuturtoba.usecase.PartuturanUseCase;

import java.util.List;

/** Cek panggilan (hasil langsung muncul) dan kamus istilah (muncul setelah mencari). */
@Route(value = "partuturan", layout = MainLayout.class)
@PageTitle("Partuturan - TuturToba AI")
public class PartuturanView extends VerticalLayout {

    private static final String BARIS_FORM = "baris-form";
    private static final String BELUM_TAHU = "Belum tahu";
    private static final List<String> KATEGORI = List.of("Dongan Tubu", "Hula-hula", "Boru", "Umum");
    private static final List<String> CONTOH = List.of("Tulang", "Namboru", "Pariban", "Lae", "Bere");
    private static final List<RelasiUsia> URUTAN_USIA = List.of(
            RelasiUsia.BEDA_1_GENERASI_ATAS, RelasiUsia.LEBIH_TUA, RelasiUsia.SEBAYA,
            RelasiUsia.LEBIH_MUDA, RelasiUsia.BEDA_1_GENERASI_BAWAH);

    private final transient PartuturanUseCase useCase;

    private final PilihanTunggal<JenisKelamin> kamu = new PilihanTunggal<>(
            "1. Kamu adalah", List.of(JenisKelamin.values()), PartuturanView::labelJenis, false);
    private final PilihanTunggal<JenisKelamin> lawan = new PilihanTunggal<>(
            "2. Lawan bicaramu adalah", List.of(JenisKelamin.values()), PartuturanView::labelJenis, false);
    private final Select<String> hubungan = new Select<>();
    private final PilihanTunggal<RelasiUsia> usia = new PilihanTunggal<>(
            "4. Usia lawan bicara dibanding kamu (boleh dilewati)", URUTAN_USIA, PartuturanView::labelUsia, true);
    private final Div hasilCek = new Div();

    private final TextField cari = new TextField();
    private final PilihanTunggal<String> pilihKategori = new PilihanTunggal<>("Kategori", KATEGORI, k -> k, true);
    private final Span jumlah = new Span();
    private final Div hasilKamus = new Div();
    private final Button sembunyikan = new Button("Sembunyikan daftar", VaadinIcon.ANGLE_UP.create());
    private Div panelAwal;
    private boolean tampilSemua = false;

    public PartuturanView(PartuturanUseCase useCase) {
        this.useCase = useCase;
        setWidthFull();
        setMaxWidth("980px");
        getStyle().set("margin", "0 auto");
        add(Bagian.pengantar(Teks.MENU_PARTUTURAN, "Sistem panggilan kekerabatan",
                        "Di Batak Toba, orang saling menyapa dengan istilah kekerabatan, bukan nama. "
                                + "Cek panggilan yang tepat untuk lawan bicaramu, atau telusuri kamus istilahnya."),
                buatCek(), buatKamus());
        perbaruiCek();
        tampilkanKamus();
    }

    // ---------- Cek panggilan ----------

    private Component buatCek() {
        hubungan.setLabel("3. Hubungan marga (boleh dilewati)");
        hubungan.setItems(useCase.daftarKondisi());
        hubungan.setItemLabelGenerator(k -> k == null ? BELUM_TAHU : labelKondisi(k));
        hubungan.setEmptySelectionAllowed(true);
        hubungan.setEmptySelectionCaption(BELUM_TAHU);
        hubungan.setWidth("380px");
        hubungan.setMaxWidth("100%");
        hubungan.addValueChangeListener(e -> perbaruiCek());

        kamu.addPerubahanListener(v -> perbaruiCek());
        lawan.addPerubahanListener(v -> perbaruiCek());
        usia.addPerubahanListener(v -> perbaruiCek());

        Button ulang = new Button("Atur ulang", VaadinIcon.REFRESH.create(), e -> aturUlang());
        ulang.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        Div atas = new Div(kamu, lawan);
        atas.addClassName(BARIS_FORM);
        Div bawah = new Div(hubungan, ulang);
        bawah.addClassName(BARIS_FORM);
        hasilCek.addClassName("hasil-cek");

        PageCard kartu = new PageCard();
        kartu.add(Bagian.judul("Cek panggilan", "Hasilnya langsung muncul"), atas, usia, bawah, hasilCek);
        return kartu;
    }

    private void aturUlang() {
        kamu.setValue(null);
        lawan.setValue(null);
        usia.setValue(null);
        hubungan.setValue(null);
    }

    private void perbaruiCek() {
        hasilCek.removeAll();
        if (kamu.getValue() == null || lawan.getValue() == null) {
            hasilCek.add(Bagian.info("Pilih jenis kelamin kamu dan lawan bicaramu, hasilnya langsung muncul di sini."));
            return;
        }
        try {
            List<RulePartuturan> cocok = useCase.tentukan(kamu.getValue(), lawan.getValue(),
                    hubungan.getValue(), usia.getValue());
            if (cocok.isEmpty()) {
                hasilCek.add(Bagian.info(Teks.PERMISI + ", belum ada aturan untuk kombinasi itu. "
                        + "Coba ubah hubungan marga atau usianya, atau lepas pilihannya agar semua kemungkinan muncul."));
                return;
            }
            Span banyak = new Span(cocok.size() + " kemungkinan sesuai pilihanmu");
            banyak.addClassName("jumlah-data");
            hasilCek.add(banyak);
            cocok.forEach(r -> hasilCek.add(kartuAturan(r)));
        } catch (DomainException e) {
            hasilCek.add(Bagian.info(e.getMessage()));
        }
    }

    private static Div kartuAturan(RulePartuturan r) {
        Span kondisi = new Span(labelKondisi(r.kodeKondisi()));
        kondisi.addClassName("tutur-nama");
        Div atas = new Div(kondisi);
        atas.addClassName("tutur-atas");
        if (r.kategoriDalihanB() != null) {
            Span lencana = new Span(r.kategoriDalihanB());
            lencana.addClassName("tutur-lencana");
            atas.add(lencana);
        }

        Div panggil = new Div(sisi("Kamu memanggilnya", r.panggilanAKeB()),
                sisi("Dia memanggilmu", r.panggilanBKeA()));
        panggil.addClassName("hasil-panggil");

        Div kartu = new Div(atas, panggil);
        kartu.addClassName("tutur-kartu");
        if (r.deskripsiKondisi() != null) {
            Span ket = new Span(r.deskripsiKondisi());
            ket.addClassName("tutur-meta");
            kartu.add(ket);
        }
        return kartu;
    }

    private static Div sisi(String label, String nilai) {
        Span l = new Span(label);
        l.addClassName("sisi-label");
        Span n = new Span(nilai);
        n.addClassName("sisi-nilai");
        Div d = new Div(l, n);
        d.addClassName("sisi");
        return d;
    }

    // ---------- Kamus ----------

    private Component buatKamus() {
        cari.setLabel("Cari istilah");
        cari.setPlaceholder("Contoh: Tulang");
        cari.setPrefixComponent(VaadinIcon.SEARCH.create());
        cari.setClearButtonVisible(true);
        cari.setWidth("380px");
        cari.setMaxWidth("100%");
        cari.setValueChangeMode(ValueChangeMode.LAZY);
        cari.addValueChangeListener(e -> tampilkanKamus());
        pilihKategori.addPerubahanListener(v -> tampilkanKamus());

        jumlah.addClassName("jumlah-data");
        hasilKamus.addClassName("kamus-grid");
        sembunyikan.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        sembunyikan.addClickListener(e -> {
            tampilSemua = false;
            tampilkanKamus();
        });
        panelAwal = buatPanelAwal();

        Div saring = new Div(cari);
        saring.addClassName(BARIS_FORM);

        PageCard kartu = new PageCard();
        kartu.add(Bagian.judul("Kamus partuturan", "Cari istilah panggilan"), saring, pilihKategori,
                panelAwal, jumlah, hasilKamus, sembunyikan);
        return kartu;
    }

    private Div buatPanelAwal() {
        int total = useCase.kamus("", null, null).size();

        Icon ikon = VaadinIcon.SEARCH.create();
        Span teks = new Span("Ketik istilah atau pilih kategori untuk mulai mencari.");
        teks.addClassName("panel-awal-teks");

        Div contoh = new Div();
        contoh.addClassName("chip-baris");
        for (String c : CONTOH) {
            Button b = new Button(c, e -> cari.setValue(c));
            b.addClassName("pilihan-chip");
            contoh.add(b);
        }

        Button semua = new Button("Tampilkan semua istilah (" + total + ")", VaadinIcon.LIST.create(), e -> {
            tampilSemua = true;
            tampilkanKamus();
        });
        semua.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Div panel = new Div(ikon, teks, contoh, semua);
        panel.addClassName("panel-awal");
        return panel;
    }

    private void tampilkanKamus() {
        String kata = cari.getValue() == null ? "" : cari.getValue();
        boolean mencari = !kata.isBlank() || pilihKategori.getValue() != null;
        boolean tampil = mencari || tampilSemua;

        panelAwal.setVisible(!tampil);
        hasilKamus.setVisible(tampil);
        jumlah.setVisible(tampil);
        sembunyikan.setVisible(tampil && tampilSemua && !mencari);
        hasilKamus.removeAll();
        if (!tampil) {
            return;
        }

        List<Partuturan> hasil = useCase.kamus(kata, pilihKategori.getValue(), null);
        jumlah.setText(hasil.size() + " istilah");
        if (hasil.isEmpty()) {
            hasilKamus.add(Bagian.info(Teks.PERMISI + ", tidak ada istilah yang cocok dengan pencarianmu."));
            return;
        }
        hasil.forEach(p -> hasilKamus.add(PartuturanKartu.buat(p)));
    }

    // ---------- Label ----------

    private static String labelJenis(JenisKelamin j) {
        return j == null ? "" : j.getLabel();
    }

    private static String labelKondisi(String kode) {
        if (kode == null) {
            return "";
        }
        return switch (kode) {
            case "DONGAN_TUBU" -> "Satu marga atau serumpun (dongan tubu)";
            case "MARPADAN" -> "Marga terikat padan";
            case "B_MARGA_IBU_A" -> "Marga dia sama dengan marga ibumu";
            case "A_MARGA_IBU_B" -> "Margamu sama dengan marga ibu dia";
            case "IBU_A_SAMA_IBU_B" -> "Marga ibumu sama dengan marga ibu dia";
            case "B_MARGA_ISTRI_A" -> "Marga dia sama dengan marga istrimu";
            case "B_MARGA_SUAMI_A" -> "Marga dia sama dengan marga suamimu";
            case "UMUM" -> "Beda marga, tanpa hubungan khusus";
            default -> kode;
        };
    }

    private static String labelUsia(RelasiUsia u) {
        if (u == null) {
            return BELUM_TAHU;
        }
        return switch (u) {
            case BEDA_1_GENERASI_ATAS -> "Satu generasi di atasmu";
            case LEBIH_TUA -> "Seangkatan, lebih tua";
            case SEBAYA -> "Sebaya";
            case LEBIH_MUDA -> "Seangkatan, lebih muda";
            case BEDA_1_GENERASI_BAWAH -> "Satu generasi di bawahmu";
            case ANY -> "Berapa pun";
        };
    }
}