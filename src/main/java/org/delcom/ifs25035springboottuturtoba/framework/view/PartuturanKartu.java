package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Partuturan;

import java.util.ArrayList;
import java.util.List;

/** Kartu tampilan untuk satu istilah partuturan. */
public final class PartuturanKartu {

    private PartuturanKartu() {
    }

    public static Div buat(Partuturan p) {
        Span nama = new Span(p.namaPanggilan());
        nama.addClassName("tutur-nama");

        Div atas = new Div(nama);
        atas.addClassName("tutur-atas");
        if (p.kategoriDalihan() != null) {
            Span lencana = new Span(p.kategoriDalihan());
            lencana.addClassName("tutur-lencana");
            atas.add(lencana);
        }

        Div kartu = new Div(atas);
        kartu.addClassName("tutur-kartu");
        if (p.penjelasan() != null) {
            kartu.add(new Paragraph(p.penjelasan()));
        }

        List<String> meta = new ArrayList<>();
        String gender = labelGender(p.genderTarget());
        if (gender != null) {
            meta.add("Untuk: " + gender);
        }
        if (p.tingkatGenerasi() != null) {
            meta.add(p.tingkatGenerasi());
        }
        if (!meta.isEmpty()) {
            Span info = new Span(String.join("  ·  ", meta));
            info.addClassName("tutur-meta");
            kartu.add(info);
        }
        return kartu;
    }

    private static String labelGender(String kode) {
        if (kode == null) {
            return null;
        }
        return switch (kode.trim()) {
            case "L" -> "Laki-laki";
            case "P" -> "Perempuan";
            case "L/P" -> "Laki-laki atau perempuan";
            default -> null;
        };
    }
}