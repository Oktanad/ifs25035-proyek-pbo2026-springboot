package org.delcom.peminjamanalatdanruangan.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** Dalihan Na Tolu dan tata krama menyapa. */
@Route(value = "adat", layout = MainLayout.class)
@PageTitle("Adat - TuturToba AI")
public class AdatView extends VerticalLayout {

    public AdatView() {
        setMaxWidth("980px");
        getStyle().set("margin", "0 auto");
        add(buatDalihan(), buatTataKrama(), buatCatatan());
    }

    private Component buatDalihan() {
        Div grid = new Div(
                pilar("Hula-hula", "Somba marhula-hula",
                        "Pihak keluarga pemberi istri, misalnya keluarga ibu (tulang dan nantulang). "
                                + "Dihormati sebagai sumber berkat, karena itu sikap kita kepadanya adalah hormat."),
                pilar("Dongan Tubu", "Manat mardongan tubu",
                        "Saudara semarga yang berbagi leluhur. Hubungan dijaga dengan hati-hati supaya "
                                + "tetap rukun dan tidak saling menyakiti."),
                pilar("Boru", "Elek marboru",
                        "Pihak penerima istri: anak perempuan dan keluarga suaminya (namboru, bere, hela). "
                                + "Disayangi dan dirangkul dengan kasih."));
        grid.addClassName("pilar-grid");

        PageCard kartu = new PageCard();
        kartu.add(Bagian.judul("Dalihan Na Tolu", "Tiga tungku adat"),
                new Paragraph("Dalihan Na Tolu berarti tiga tungku. Seperti periuk yang tegak di atas tiga "
                        + "batu, kehidupan adat Batak Toba bertumpu pada tiga pihak yang saling menopang. "
                        + "Satu orang bisa berada di ketiga posisi itu, tergantung dengan siapa ia berhubungan."),
                grid);
        return kartu;
    }

    private static Div pilar(String nama, String falsafah, String isi) {
        Span n = new Span(nama);
        n.addClassName("pilar-nama");
        Span f = new Span(falsafah);
        f.addClassName("pilar-falsafah");
        Div d = new Div(n, f, new Paragraph(isi));
        d.addClassName("pilar-kartu");
        return d;
    }

    private Component buatTataKrama() {
        UnorderedList daftar = new UnorderedList(
                new ListItem("Telusuri hubungan dulu. Saat bertemu sesama orang Batak, saling tanya marga "
                        + "dan silsilah (martarombo) untuk tahu harus menyapa dengan istilah apa."),
                new ListItem("Sapa dengan istilah partuturan, bukan dengan nama, terutama kepada yang lebih tua."),
                new ListItem("Kalau hubungan belum jelas, pakai sapaan umum yang sopan: Lae untuk laki-laki "
                        + "sebaya, Ito untuk lawan jenis, dan Eda untuk sesama perempuan."),
                new ListItem("Antara laki-laki dan perempuan semarga, sapaannya Ito atau Iboto, seperti saudara."),
                new ListItem("Hormati hula-hula, jaga dongan tubu, sayangi boru. Itulah dasar semua sikap di adat."),
                new ListItem("Salam sehari-hari: Horas. Terima kasih: " + Teks.TERIMA_KASIH
                        + ". Permisi: " + Teks.PERMISI + "."));

        Button cek = new Button("Cek panggilan", VaadinIcon.CHAT.create(),
                e -> UI.getCurrent().navigate("partuturan"));
        cek.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        PageCard kartu = new PageCard();
        kartu.add(Bagian.judul("Tata krama martutur", "Etika menyapa"), daftar, cek);
        return kartu;
    }

    private Component buatCatatan() {
        PageCard kartu = new PageCard();
        kartu.add(Bagian.judul("Catatan", "Sebelum dipakai"),
                Bagian.info("Aturan adat bisa berbeda antarkampung dan antarkeluarga. Isi halaman ini adalah "
                        + "gambaran umum untuk belajar. Untuk acara adat yang sebenarnya, tanyakan kepada "
                        + "tetua atau pengetua adat di keluargamu."));
        return kartu;
    }
}