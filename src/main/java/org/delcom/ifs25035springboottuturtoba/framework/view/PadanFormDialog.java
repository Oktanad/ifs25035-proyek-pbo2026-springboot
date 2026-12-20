package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import java.util.concurrent.CompletableFuture;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.exception.DomainException;
import org.delcom.ifs25035springboottuturtoba.usecase.PadanUseCase;

/**
 * Formulir tambah atau ubah padan. Keterangan bisa dibuat dengan AI: ProgressBar tampil selama
 * menunggu, hasilnya muncul sebagai preview, dan baru tersimpan setelah admin menekan Simpan.
 */
public class PadanFormDialog extends Dialog {

    private record Hasil(String teks, boolean gagal) {
    }

    private final transient PadanUseCase useCase;
    private final transient Padan lama;
    private final transient Runnable setelahSimpan;

    private final TextField margaA = new TextField("Marga A");
    private final TextField margaB = new TextField("Berpadan dengan (Marga B)");
    private final TextField cakupan = new TextField("Cakupan (contoh: Marga Induk)");
    private final TextField seluruh = new TextField("Keturunan yang terikat (contoh: Ya (Seluruh Keturunan))");
    private final TextArea keterangan = new TextArea("Keterangan");
    private final TextArea preview = new TextArea("Preview dari AI (belum disimpan)");
    private final ProgressBar bar = new ProgressBar();
    private final Span galat = new Span();
    private final Button ai = new Button("Buat keterangan dengan AI", VaadinIcon.LIGHTBULB.create());
    private final Button pakai = new Button("Pakai hasil ini");

    public PadanFormDialog(PadanUseCase useCase, Padan lama, Runnable setelahSimpan) {
        this.useCase = useCase;
        this.lama = lama;
        this.setelahSimpan = setelahSimpan;

        setHeaderTitle(lama == null ? "Tambah padan" : "Ubah padan");
        setWidth("560px");
        setMaxWidth("95vw");

        if (lama != null) {
            margaA.setValue(nilai(lama.margaA()));
            margaB.setValue(nilai(lama.margaB()));
            cakupan.setValue(nilai(lama.cakupan()));
            seluruh.setValue(nilai(lama.mencakupSeluruh()));
            keterangan.setValue(nilai(lama.keterangan()));
        }
        margaA.setWidthFull();
        margaB.setWidthFull();
        cakupan.setWidthFull();
        seluruh.setWidthFull();
        keterangan.setWidthFull();
        preview.setWidthFull();

        bar.setIndeterminate(true);
        bar.setVisible(false);
        preview.setReadOnly(true);
        preview.setVisible(false);
        pakai.setVisible(false);
        galat.getStyle().set("color", "var(--lumo-error-text-color)");
        ai.setEnabled(useCase.aiTersedia());
        ai.addClickListener(e -> usulkan());
        pakai.addClickListener(e -> {
            keterangan.setValue(preview.getValue());
            preview.setVisible(false);
            pakai.setVisible(false);
        });

        VerticalLayout isi = new VerticalLayout(margaA, margaB, cakupan, seluruh, keterangan, ai, bar, preview,
                pakai, galat);
        isi.setPadding(false);
        add(isi);

        Button simpan = new Button("Simpan", e -> proses());
        simpan.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        getFooter().add(new Button("Batal", e -> close()), simpan);
    }

    private static String nilai(String teks) {
        return teks == null ? "" : teks;
    }

    private void proses() {
        galat.setText("");
        try {
            if (lama == null) {
                useCase.tambah(margaA.getValue(), margaB.getValue(), cakupan.getValue(), seluruh.getValue(),
                        keterangan.getValue());
                Toast.info("Padan berhasil ditambahkan");
            } else {
                useCase.ubah(lama.idPadan(), margaA.getValue(), margaB.getValue(), cakupan.getValue(),
                        seluruh.getValue(), keterangan.getValue());
                Toast.info("Padan berhasil diperbarui");
            }
            close();
            setelahSimpan.run();
        } catch (DomainException ex) {
            galat.setText(ex.getMessage());
        }
    }

    /** Memanggil AI di latar belakang supaya halaman tidak membeku. */
    private void usulkan() {
        UI ui = UI.getCurrent();
        if (ui == null) {
            return;
        }
        galat.setText("");
        bar.setVisible(true);
        ai.setEnabled(false);
        preview.setVisible(false);
        pakai.setVisible(false);

        String a = margaA.getValue();
        String b = margaB.getValue();
        String c = cakupan.getValue();
        CompletableFuture.supplyAsync(() -> minta(a, b, c)).thenAccept(hasil -> {
            try {
                ui.access(() -> tampilkan(hasil));
            } catch (RuntimeException _) {
                // dialog sudah ditutup sebelum jawaban datang
            }
        });
    }

    private Hasil minta(String a, String b, String c) {
        try {
            return new Hasil(useCase.usulKeterangan(a, b, c), false);
        } catch (DomainException ex) {
            return new Hasil(ex.getMessage(), true);
        } catch (RuntimeException _) {
            return new Hasil("Terjadi kesalahan tak terduga. Coba lagi.", true);
        }
    }

    private void tampilkan(Hasil hasil) {
        bar.setVisible(false);
        ai.setEnabled(useCase.aiTersedia());
        if (hasil.gagal()) {
            galat.setText(hasil.teks());
            return;
        }
        preview.setValue(hasil.teks());
        preview.setVisible(true);
        pakai.setVisible(true);
    }
}
