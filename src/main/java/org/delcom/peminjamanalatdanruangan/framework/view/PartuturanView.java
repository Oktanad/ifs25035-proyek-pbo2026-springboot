package org.delcom.peminjamanalatdanruangan.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.peminjamanalatdanruangan.domain.entity.JenisKelamin;
import org.delcom.peminjamanalatdanruangan.domain.entity.Partuturan;
import org.delcom.peminjamanalatdanruangan.domain.entity.RelasiUsia;
import org.delcom.peminjamanalatdanruangan.domain.entity.RulePartuturan;
import org.delcom.peminjamanalatdanruangan.domain.exception.DomainException;
import org.delcom.peminjamanalatdanruangan.usecase.PartuturanUseCase;

import java.util.List;

/** Kamus sapaan dan pengecek panggilan berdasarkan aturan partuturan. */
@Route(value = "partuturan", layout = MainLayout.class)
@PageTitle("Partuturan - TuturToba AI")
public class PartuturanView extends VerticalLayout {

    private static final List<String> KATEGORI = List.of("Dongan Tubu", "Hula-hula", "Boru", "Umum");
    private static final List<RelasiUsia> URUTAN_USIA = List.of(
            RelasiUsia.BEDA_1_GENERASI_ATAS, RelasiUsia.LEBIH_TUA, RelasiUsia.SEBAYA,
            RelasiUsia.LEBIH_MUDA, RelasiUsia.BEDA_1_GENERASI_BAWAH);

    private final PartuturanUseCase useCase;

    private final Select<JenisKelamin> kamu = new Select<>();
    private final Select<JenisKelamin> lawan = new Select<>();
    private final Select<String> hubungan = new Select<>();
    private final Select<RelasiUsia> usia = new Select<>();
    private final Div hasilCek = new Div();

    private final TextField cari = new TextField();
    private final Select<String> kategori = new Select<>();
    private final Select<JenisKelamin> untuk = new Select<>();
    private final Span jumlah = new Span();
    private final Div kamus = new Div();

    public PartuturanView(PartuturanUseCase useCase) {
        this.useCase = useCase;
        setMaxWidth("980px");
        getStyle().set("margin", "0 auto");
        add(Bagian.pengantar(Teks.MENU_PARTUTURAN, "Sistem panggilan kekerabatan",
                        "Di Batak Toba, orang saling menyapa dengan istilah kekerabatan, bukan nama. "
                                + "Cek panggilan yang tepat untuk lawan bicaramu, atau telusuri kamus istilahnya."),
                buatCek(), buatKamus());
        tampilkanKamus();
    }

    // ---------- Cek panggilan ----------

    private Component buatCek() {
        kamu.setLabel("Kamu");
        kamu.setItems(JenisKelamin.values());
        kamu.setItemLabelGenerator(PartuturanView::labelJenis);

        lawan.setLabel("Lawan bicara");
        lawan.setItems(JenisKelamin.values());
        lawan.setItemLabelGenerator(PartuturanView::labelJenis);

        hubungan.setLabel("Hubungan marga");
        hubungan.setItems(useCase.daftarKondisi());
        hubungan.setItemLabelGenerator(k -> k == null ? "Belum tahu" : labelKondisi(k));
        hubungan.setEmptySelectionAllowed(true);
        hubungan.setEmptySelectionCaption("Belum tahu");
        hubungan.setWidth("340px");

        usia.setLabel("Usia lawan bicara");
        usia.setItems(URUTAN_USIA);
        usia.setItemLabelGenerator(u -> u == null ? "Belum tahu" : labelUsia(u));
        usia.setEmptySelectionAllowed(true);
        usia.setEmptySelectionCaption("Belum tahu");
        usia.setWidth("300px");

        Button cek = new Button("Cek panggilan", VaadinIcon.SEARCH.create(), e -> tampilkanCek());
        cek.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Div form = new Div(kamu, lawan, hubungan, usia, cek);
        form.addClassName("baris-form");
        hasilCek.addClassName("hasil-cek");

        PageCard kartu = new PageCard();
        kartu.add(Bagian.judul("Cek panggilan", "Mau menyapa siapa?"),
                new Paragraph("Pilih jenis kelamin kamu dan lawan bicara. Hubungan marga dan usia boleh "
                        + "dikosongkan, nanti semua kemungkinan ditampilkan."),
                form, hasilCek);
        return kartu;
    }

    private void tampilkanCek() {
        hasilCek.removeAll();
        try {
            List<RulePartuturan> cocok = useCase.tentukan(kamu.getValue(), lawan.getValue(),
                    hubungan.getValue(), usia.getValue());
            if (cocok.isEmpty()) {
                hasilCek.add(Bagian.info(Teks.PERMISI + ", belum ada aturan untuk kombinasi itu. "
                        + "Coba ubah hubungan marga atau usianya, atau kosongkan agar semua kemungkinan muncul."));
                return;
            }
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
        cari.setValueChangeMode(ValueChangeMode.LAZY);
        cari.addValueChangeListener(e -> tampilkanKamus());

        kategori.setLabel("Kategori");
        kategori.setItems(KATEGORI);
        kategori.setItemLabelGenerator(k -> k == null ? "Semua kategori" : k);
        kategori.setEmptySelectionAllowed(true);
        kategori.setEmptySelectionCaption("Semua kategori");
        kategori.addValueChangeListener(e -> tampilkanKamus());

        untuk.setLabel("Untuk");
        untuk.setItems(JenisKelamin.values());
        untuk.setItemLabelGenerator(j -> j == null ? "Semua" : j.getLabel());
        untuk.setEmptySelectionAllowed(true);
        untuk.setEmptySelectionCaption("Semua");
        untuk.addValueChangeListener(e -> tampilkanKamus());

        Div saring = new Div(cari, kategori, untuk);
        saring.addClassName("baris-form");
        jumlah.addClassName("jumlah-data");
        kamus.addClassName("kamus-grid");

        PageCard kartu = new PageCard();
        kartu.add(Bagian.judul("Kamus partuturan", "Daftar istilah panggilan"), saring, jumlah, kamus);
        return kartu;
    }

    private void tampilkanKamus() {
        kamus.removeAll();
        List<Partuturan> hasil = useCase.kamus(cari.getValue(), kategori.getValue(), untuk.getValue());
        jumlah.setText(hasil.size() + " istilah");
        if (hasil.isEmpty()) {
            kamus.add(Bagian.info(Teks.PERMISI + ", tidak ada istilah yang cocok dengan pencarianmu."));
            return;
        }
        hasil.forEach(p -> kamus.add(PartuturanKartu.buat(p)));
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
            return "Belum tahu";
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