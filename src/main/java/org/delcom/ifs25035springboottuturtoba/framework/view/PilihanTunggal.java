package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

/** Sekelompok tombol berbentuk pil: satu yang terpilih. Kalau boleh kosong, klik lagi untuk melepas. */
public class PilihanTunggal<T> extends Div {

    private final Map<T, Button> tombol = new LinkedHashMap<>();
    private final List<Consumer<T>> pendengar = new ArrayList<>();
    private final boolean bolehKosong;
    private transient T nilai;

    public PilihanTunggal(String label, List<T> daftar, Function<T, String> teks, boolean bolehKosong) {
        this.bolehKosong = bolehKosong;
        addClassName("pilihan-tunggal");

        Span judul = new Span(label);
        judul.addClassName("pilihan-tunggal-label");
        Div baris = new Div();
        baris.addClassName("pilihan-tunggal-baris");

        for (T item : daftar) {
            Button b = new Button(teks.apply(item), e -> pilih(item));
            b.addClassName("pilihan-chip");
            b.getElement().setAttribute("aria-pressed", "false");
            tombol.put(item, b);
            baris.add(b);
        }
        add(judul, baris);
    }

    private void pilih(T item) {
        setValue(bolehKosong && item.equals(nilai) ? null : item);
    }

    public T getValue() {
        return nilai;
    }

    public void setValue(T baru) {
        nilai = baru;
        tombol.forEach((item, b) -> {
            boolean aktif = item.equals(baru);
            if (aktif) {
                b.addClassName("terpilih");
            } else {
                b.removeClassName("terpilih");
            }
            b.getElement().setAttribute("aria-pressed", String.valueOf(aktif));
        });
        pendengar.forEach(p -> p.accept(baru));
    }

    public void addPerubahanListener(Consumer<T> pendengarBaru) {
        pendengar.add(pendengarBaru);
    }
}