package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25035springboottuturtoba.domain.entity.PesanChat;
import org.delcom.ifs25035springboottuturtoba.domain.exception.DomainException;
import org.delcom.ifs25035springboottuturtoba.usecase.ManungkunUseCase;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/** Obrolan dengan Manungkun AI. Jawaban datang di latar belakang, jadi halaman tidak membeku. */
@Route(value = "manungkun", layout = MainLayout.class)
@PageTitle("Manungkun AI - TuturToba AI")
public class ManungkunView extends VerticalLayout {

    private static final String WARNA_TEKS = "color";
    private static final List<String> CONTOH = List.of(
            "Apa arti Tulang dan kapan dipakai?",
            "Siapa saja yang marpadan dengan Panjaitan?",
            "Aku laki-laki, lawan bicaraku perempuan yang lebih tua dan satu marga denganku. Panggil apa?",
            "Apa bedanya Namboru dan Amangboru?");

    private record Hasil(String teks, boolean gagal) {
    }

    private final transient ManungkunUseCase useCase;
    private final List<PesanChat> riwayat = new ArrayList<>();
    private final Div percakapan = new Div();
    private final Div barisContoh = new Div();
    private final TextField isian = new TextField();
    private final Button kirim = new Button("Kirim", VaadinIcon.PAPERPLANE.create());
    private boolean sibuk;

    public ManungkunView(ManungkunUseCase useCase) {
        this.useCase = useCase;
        setWidthFull();
        setMaxWidth("980px");
        getStyle().set("margin", "0 auto");

        add(Bagian.pengantar(Teks.MENU_TANYA_AI, "Tanya seputar adat",
                "Tanyakan arti panggilan, hubungan antar marga, padan, atau tarombo. Jawabannya disusun "
                        + "dari data TuturToba, bukan tebakan."));
        add(buatObrolan());
        aturKetersediaan();
    }

    private PageCard buatObrolan() {
        percakapan.getStyle().set("height", "52vh").set("overflow-y", "auto").set("display", "flex")
                .set("flex-direction", "column").set("gap", "var(--lumo-space-s)")
                .set("padding", "var(--lumo-space-s)").set("box-sizing", "border-box")
                .set("border", "1px solid var(--lumo-contrast-10pct)")
                .set("border-radius", "var(--lumo-border-radius-l)");
        percakapan.setWidthFull();
        percakapan.add(gelembung("Horas! Tanyakan apa saja tentang marga, padan, tarombo, atau cara "
                + "saling memanggil. Pilih contoh di bawah atau tulis pertanyaanmu sendiri.", false));

        barisContoh.getStyle().set("display", "flex").set("flex-wrap", "wrap").set("gap", "var(--lumo-space-xs)");
        for (String c : CONTOH) {
            Button b = new Button(c, e -> kirim(c));
            b.addThemeVariants(ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_CONTRAST);
            barisContoh.add(b);
        }

        isian.setPlaceholder("Tulis pertanyaanmu...");
        isian.setMaxLength(ManungkunUseCase.MAKS_PANJANG_PERTANYAAN);
        isian.setClearButtonVisible(true);
        isian.setAriaLabel("Pertanyaan untuk Manungkun AI");
        isian.addKeyPressListener(Key.ENTER, e -> kirim(isian.getValue()));
        kirim.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        kirim.addClickListener(e -> kirim(isian.getValue()));
        HorizontalLayout baris = new HorizontalLayout(isian, kirim);
        baris.setWidthFull();
        baris.expand(isian);

        Button hapus = new Button("Mulai percakapan baru", VaadinIcon.TRASH.create(), e -> mulaiBaru());
        hapus.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);

        Paragraph catatan = Bagian.info("AI bisa keliru. Untuk urusan adat yang penting, tetap tanyakan "
                + "kepada tetua adat atau parhata.");

        PageCard kartu = new PageCard();
        kartu.add(percakapan, barisContoh, baris, hapus, catatan);
        return kartu;
    }

    /** Bila AI belum diatur di .env, tampilkan petunjuk dan matikan kolom tulis. */
    private void aturKetersediaan() {
        if (!useCase.tersedia()) {
            Div peringatan = gelembung("AI belum diatur. Isi OPENAI_ENDPOINT, OPENAI_KEY, dan OPENAI_MODEL "
                    + "di file .env, lalu jalankan ulang aplikasi.", false);
            peringatan.getStyle().set(WARNA_TEKS, "var(--lumo-error-text-color)");
            percakapan.add(peringatan);
            isian.setEnabled(false);
            kirim.setEnabled(false);
            barisContoh.setEnabled(false);
        }
    }

    private void kirim(String teks) {
        if (sibuk || !useCase.tersedia()) {
            return;
        }
        String tanya = teks == null ? "" : teks.trim();
        if (tanya.isEmpty()) {
            return;
        }

        barisContoh.setVisible(false);
        percakapan.add(gelembung(tanya, true));
        Div menunggu = gelembung("Sedang berpikir...", false);
        ProgressBar bar = new ProgressBar();
        bar.setIndeterminate(true);
        bar.setWidth("220px");
        menunggu.add(bar);
        menunggu.getStyle().set("opacity", "0.6");
        percakapan.add(menunggu);
        isian.clear();
        aturSibuk(true);
        gulir();

        List<PesanChat> salinan = List.copyOf(riwayat);
        UI ui = UI.getCurrent();
        if (ui == null) {
            return;
        }
        CompletableFuture.supplyAsync(() -> jawab(salinan, tanya)).thenAccept(hasil -> {
            try {
                ui.access(() -> tampilkan(menunggu, tanya, hasil));
            } catch (RuntimeException _) {
                // halaman sudah ditutup sebelum jawaban datang
            }
        });
    }

    /** Berjalan di thread latar belakang; semua kegagalan diubah jadi pesan untuk pengguna. */
    private Hasil jawab(List<PesanChat> salinan, String tanya) {
        try {
            return new Hasil(useCase.tanya(salinan, tanya), false);
        } catch (DomainException e) {
            return new Hasil(e.getMessage(), true);
        } catch (RuntimeException _) {
            return new Hasil("Terjadi kesalahan tak terduga. Coba kirim ulang.", true);
        }
    }

    private void tampilkan(Div menunggu, String tanya, Hasil hasil) {
        percakapan.remove(menunggu);
        Div balasan = gelembung(hasil.teks(), false);
        if (hasil.gagal()) {
            balasan.getStyle().set(WARNA_TEKS, "var(--lumo-error-text-color)");
        } else {
            riwayat.add(PesanChat.pengguna(tanya));
            riwayat.add(PesanChat.asisten(hasil.teks()));
            while (riwayat.size() > 40) {
                riwayat.remove(0);
                riwayat.remove(0);
            }
        }
        percakapan.add(balasan);
        aturSibuk(false);
        gulir();
        isian.focus();
    }

    private void mulaiBaru() {
        if (sibuk) {
            return;
        }
        riwayat.clear();
        percakapan.removeAll();
        percakapan.add(gelembung("Percakapan baru dimulai. Silakan bertanya.", false));
        barisContoh.setVisible(true);
        aturKetersediaan();
    }

    private void aturSibuk(boolean nilai) {
        sibuk = nilai;
        isian.setEnabled(!nilai);
        kirim.setEnabled(!nilai);
    }

    private void gulir() {
        percakapan.getElement().executeJs("this.scrollTop = this.scrollHeight");
    }

    private static Div gelembung(String teks, boolean pengguna) {
        Div d = new Div();
        d.setText(teks);
        d.getStyle().set("max-width", "85%").set("padding", "var(--lumo-space-s) var(--lumo-space-m)")
                .set("border-radius", "var(--lumo-border-radius-l)").set("white-space", "pre-wrap")
                .set("overflow-wrap", "anywhere");
        if (pengguna) {
            d.getStyle().set("align-self", "flex-end").set("background", "var(--lumo-primary-color)")
                    .set(WARNA_TEKS, "var(--lumo-primary-contrast-color)");
        } else {
            d.getStyle().set("align-self", "flex-start").set("background", "var(--lumo-contrast-5pct)");
        }
        return d;
    }
}