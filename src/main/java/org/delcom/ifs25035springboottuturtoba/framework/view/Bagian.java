package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;

/** Potongan tampilan yang dipakai berulang oleh banyak halaman. */
public final class Bagian {

    private Bagian() {
    }

    /** Judul bagian: istilah Batak di atas, artinya di bawah. */
    public static Component judul(String utama, String arti) {
        Span u = new Span(utama);
        u.addClassName("utama");
        Span a = new Span(arti);
        a.addClassName("arti");
        Div d = new Div(u, a);
        d.addClassName("bagian-judul");
        return d;
    }

    public static Paragraph info(String teks) {
        Paragraph p = new Paragraph(teks);
        p.addClassName("tutur-info");
        return p;
    }

    /** Kartu pembuka halaman: judul bagian dan satu paragraf pengantar. */
    public static PageCard pengantar(String utama, String arti, String teks) {
        PageCard kartu = new PageCard();
        kartu.add(judul(utama, arti), new Paragraph(teks));
        return kartu;
    }
}