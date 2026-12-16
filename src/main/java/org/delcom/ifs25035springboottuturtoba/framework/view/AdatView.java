package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.tabs.TabSheet;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;


import java.time.LocalDate;
import java.util.List;
import java.time.ZoneId;

/** Adat Batak Toba: Dalihan Na Tolu, cara martarombo, sapaan sehari-hari, ulos, dan upacara adat. */
@Route(value = "adat", layout = MainLayout.class)
@PageTitle("Adat - TuturToba AI")
public class AdatView extends VerticalLayout {

    private static final List<String> FAKTA = List.of(
            "Marga diwariskan lewat garis ayah, jadi anak laki-laki dan perempuan sama-sama memakai marga ayahnya.",
            "Warna dominan ulos adalah merah, hitam, dan putih. Ketiganya juga dipakai di aplikasi ini.",
            "Panggilan Ito atau Iboto hanya dipakai antara laki-laki dan perempuan.",
            "Lae dipakai secara luas oleh sesama laki-laki yang berbeda marga, dan Eda oleh sesama perempuan.",
            "Bere adalah panggilan laki-laki kepada anak dari saudari kandungnya.",
            "Pariban bisa berarti sepupu silang: bagi laki-laki, anak perempuan tulangnya.",
            "Dalihan Na Tolu berarti tiga tungku, seperti periuk yang berdiri di atas tiga batu.");

    private final Span faktaTeks = new Span();
    private int faktaKe = LocalDate.now(ZoneId.of("Asia/Jakarta")).getDayOfYear() % FAKTA.size();

    public AdatView() {
        setWidthFull();
        setMaxWidth("980px");
        getStyle().set("margin", "0 auto");
        add(Bagian.pengantar("Adat", "Dalihan Na Tolu dan tata krama",
                        "Adat Batak Toba mengatur siapa memanggil siapa dan bagaimana bersikap. "
                                + "Jelajahi tiap bagian di bawah."),
                buatFakta(), buatTab(), buatCatatan());
    }

    // ---------- Tahukah kamu ----------

    private Component buatFakta() {
        faktaTeks.setText(FAKTA.get(faktaKe));
        faktaTeks.addClassName("fakta-teks");
        Span label = new Span("Tahukah kamu?");
        label.addClassName("fakta-label");
        Div isi = new Div(label, faktaTeks);
        isi.addClassName("fakta-isi");

        Button lain = new Button("Fakta lain", VaadinIcon.REFRESH.create(), e -> {
            faktaKe = (faktaKe + 1) % FAKTA.size();
            faktaTeks.setText(FAKTA.get(faktaKe));
        });

        Div kartu = new Div(isi, lain);
        kartu.addClassName("fakta-kartu");
        return kartu;
    }

    // ---------- Tab ----------

    private Component buatTab() {
        TabSheet tab = new TabSheet();
        tab.setWidthFull();
        tab.add("Dalihan Na Tolu", tabDalihan());
        tab.add("Cara martarombo", tabMartarombo());
        tab.add("Sapaan sehari-hari", tabSapaan());
        tab.add("Ulos", tabUlos());
        tab.add("Upacara adat", tabUpacara());

        PageCard kartu = new PageCard();
        kartu.add(Bagian.judul("Jelajahi adat", "Pilih topik"), tab);
        return kartu;
    }

    private Component tabDalihan() {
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

        Paragraph contoh = new Paragraph("Satu orang bisa berada di ketiga posisi. Seorang laki-laki adalah "
                + "dongan tubu bagi saudara semarganya, hula-hula bagi keluarga istrinya, dan hula-hula juga "
                + "bagi keluarga yang menerima anak perempuannya sebagai istri. Sebaliknya, ia menjadi boru "
                + "bagi keluarga ibunya.");
        return new Div(new Paragraph("Dalihan Na Tolu berarti tiga tungku. Seperti periuk yang tegak di atas tiga "
                + "batu, kehidupan adat bertumpu pada tiga pihak yang saling menopang."), grid, contoh);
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

    private Component tabMartarombo() {
        Div grid = new Div(
                langkah(1, "Saling bertanya marga",
                        "Mulai dengan menyebut margamu dan menanyakan marga lawan bicara. "
                                + "Dari sini terlihat apakah kalian semarga (dongan tubu)."),
                langkah(2, "Tanyakan marga ibu",
                        "Marga ibu menentukan hubungan hula-hula. Kalau marganya sama dengan marga ibumu, "
                                + "ia adalah tulang atau anak tulang bagimu."),
                langkah(3, "Cari titik temu",
                        "Periksa juga apakah marga kalian terikat padan, atau ibu kalian bermarga sama. "
                                + "Titik temu itulah yang menentukan panggilannya."),
                langkah(4, "Pilih sapaan",
                        "Pakai istilah partuturan sesuai usia dan generasi. Kalau masih ragu, gunakan "
                                + "sapaan umum: Lae, Ito, atau Eda."));
        grid.addClassName("langkah-grid");

        Button cek = new Button("Cek panggilan", VaadinIcon.CHAT.create(),
                e -> UI.getCurrent().navigate("partuturan"));
        cek.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        Button tarombo = new Button("Lihat tarombo", VaadinIcon.ARROW_RIGHT.create(),
                e -> UI.getCurrent().navigate("tarombo"));
        Div aksi = new Div(cek, tarombo);
        aksi.addClassName("aksi-baris");

        return new Div(new Paragraph("Martarombo adalah menelusuri silsilah untuk mengetahui hubungan kekerabatan. "
                + "Empat langkah sederhana ini biasanya cukup:"), grid, aksi);
    }

    private static Div langkah(int nomor, String judul, String isi) {
        Span no = new Span(String.valueOf(nomor));
        no.addClassName("langkah-no");
        Span j = new Span(judul);
        j.addClassName("langkah-judul");
        Div d = new Div(no, j, new Paragraph(isi));
        d.addClassName("langkah");
        return d;
    }

    private Component tabSapaan() {
        Div grid = new Div(
                kartuKecil("Horas", "Salam pembuka dan penutup, doa semoga sehat dan sejahtera."),
                kartuKecil("Horas jala gabe", "Doa agar sejahtera dan diberkati. Biasa diucapkan sebagai penutup."),
                kartuKecil(Teks.TERIMA_KASIH, "Terima kasih. Untuk lebih sopan, tambahkan kata godang di belakangnya."),
                kartuKecil(Teks.PERMISI, "Permisi, atau mohon maaf sebelum lewat atau berbicara di depan orang."),
                kartuKecil("Lae", "Sapaan umum untuk sesama laki-laki yang berbeda marga."),
                kartuKecil("Ito", "Sapaan antara laki-laki dan perempuan, dipakai juga untuk lawan jenis yang semarga."),
                kartuKecil("Eda", "Sapaan umum untuk sesama perempuan yang berbeda marga."));
        grid.addClassName("kamus-grid");
        return grid;
    }

    private Component tabUlos() {
        Div warna = new Div(swatch("swatch-merah", "Merah"), swatch("swatch-hitam", "Hitam"),
                swatch("swatch-putih", "Putih"));
        warna.addClassName("swatch-baris");

        Div galeri = new Div(
                fotoUlos("/img/ulos/ulos-1.jpg", "Contoh ulos Batak Toba berwarna merah tua"),
                fotoUlos("/img/ulos/ulos-2.webp", "Contoh ulos Batak Toba dengan motif tenun"),
                fotoUlos("/img/ulos/ulos-3.jpeg", "Contoh ulos Batak Toba dengan benang berwarna"));
        galeri.addClassName("galeri-ulos");

        return new Div(
                new Paragraph("Ulos adalah kain tenun tradisional Batak Toba. Warna dominannya merah, hitam, dan "
                        + "putih, sering dihiasi benang emas atau perak."),
                warna,
                galeri,
                new Paragraph("Ulos dikenakan pada perhelatan resmi dan upacara adat. Dalam adat, ulos umumnya "
                        + "diberikan (mangulosi) sebagai tanda kasih dan restu, misalnya dari hula-hula kepada boru."),
                new Paragraph("Tiga warna itu juga dipakai pada tampilan aplikasi ini."));
    }

    private static Image fotoUlos(String alamat, String keterangan) {
        Image foto = new Image(alamat, keterangan);
        foto.addClassName("foto-ulos");
        return foto;
    }

    private static Div swatch(String kelas, String nama) {
        Span bulat = new Span();
        bulat.addClassName("swatch");
        bulat.addClassName(kelas);
        Span label = new Span(nama);
        Div d = new Div(bulat, label);
        d.addClassName("swatch-item");
        return d;
    }

    private Component tabUpacara() {
        Div grid = new Div(
                kartuKecil("Martumpol", "Peneguhan janji sepasang calon pengantin sebelum pernikahan."),
                kartuKecil("Perkawinan adat", "Pernikahan yang melibatkan ketiga unsur Dalihan Na Tolu."),
                kartuKecil("Tonggo raja", "Musyawarah keluarga untuk membicarakan pelaksanaan acara adat."),
                kartuKecil("Manulangi natuatua", "Memberi makan orang tua yang sudah lanjut usia sebagai bentuk bakti."),
                kartuKecil("Mangongkal holi", "Menggali dan memindahkan tulang-belulang leluhur ke tempat peristirahatan keluarga."));
        grid.addClassName("kamus-grid");
        return new Div(new Paragraph("Beberapa upacara adat yang dikenal luas. Tata caranya berbeda antarkampung "
                + "dan antarkeluarga, jadi ini hanya gambaran umum."), grid);
    }

    private static Div kartuKecil(String judul, String isi) {
        Span j = new Span(judul);
        j.addClassName("tutur-nama");
        Div d = new Div(j, new Paragraph(isi));
        d.addClassName("tutur-kartu");
        return d;
    }

    // ---------- Catatan ----------

    private Component buatCatatan() {
        PageCard kartu = new PageCard();
        kartu.add(Bagian.judul("Catatan", "Sebelum dipakai"),
                Bagian.info("Aturan adat bisa berbeda antarkampung dan antarkeluarga. Isi halaman ini adalah "
                        + "gambaran umum untuk belajar. Untuk acara adat yang sebenarnya, tanyakan kepada "
                        + "tetua atau pengetua adat di keluargamu."));
        return kartu;
    }
}