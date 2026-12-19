package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.treegrid.TreeGrid;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Silsilah;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IMargaRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;
import org.delcom.ifs25035springboottuturtoba.domain.repository.ISilsilahRepository;

/**
 * Tarombo sebagai pohon. Pohon disusun dari kolom jalur silsilah: setiap langkah
 * ("Si Raja Batak", "Guru Tatea Bulan", ...) menjadi satu simpul, dan marga menempel di simpul terakhirnya.
 */
@Route(value = "tarombo", layout = MainLayout.class)
@PageTitle("Tarombo - TuturToba AI")
public class TaromboView extends VerticalLayout {

    /** Satu simpul pohon. silsilah terisi bila simpul ini adalah sebuah marga. */
    private static final class Simpul {
        private final String nama;
        private final int generasi;
        private final List<Simpul> anak = new ArrayList<>();
        private Silsilah silsilah;

        Simpul(String nama, int generasi) {
            this.nama = nama;
            this.generasi = generasi;
        }
    }

    private final transient ISilsilahRepository silsilahRepo;
    private final TreeGrid<Simpul> pohon = new TreeGrid<>();
    private final TextField cari = new TextField();
    private final ComboBox<String> rumpun = new ComboBox<>();
    private final Span jumlah = new Span();
    private transient List<Simpul> akarPohon = List.of();

    public TaromboView(ISilsilahRepository silsilahRepo, IMargaRepository margaRepo, IPadanRepository padanRepo) {
        this.silsilahRepo = silsilahRepo;
        setMaxWidth("1200px");
        getStyle().set("margin", "0 auto");

        cari.setLabel("Cari leluhur atau marga");
        cari.setPlaceholder("Contoh: Sibagot Ni Pohan");
        cari.setPrefixComponent(VaadinIcon.SEARCH.create());
        cari.setClearButtonVisible(true);
        cari.setValueChangeMode(ValueChangeMode.LAZY);
        cari.addValueChangeListener(e -> muat());

        List<String> daftarRumpun = silsilahRepo.findAll().stream()
                .map(Silsilah::rumpunUtama).filter(Objects::nonNull).distinct().sorted().toList();
        rumpun.setLabel("Rumpun");
        rumpun.setPlaceholder("Semua rumpun");
        rumpun.setItems(daftarRumpun);
        rumpun.setClearButtonVisible(true);
        rumpun.setWidth("300px");
        rumpun.addValueChangeListener(e -> muat());

        Button bukaSemua = new Button("Buka semua", VaadinIcon.ANGLE_DOUBLE_DOWN.create(),
                e -> pohon.expand(semuaSimpul()));
        Button tutupSemua = new Button("Tutup semua", VaadinIcon.ANGLE_DOUBLE_UP.create(),
                e -> pohon.collapse(semuaSimpul()));

        susunKolom(margaRepo, padanRepo);

        Div saring = new Div(cari, rumpun, bukaSemua, tutupSemua);
        saring.addClassName("baris-form");
        jumlah.addClassName("jumlah-data");

        PageCard kartu = new PageCard();
        kartu.add(Bagian.judul(Teks.MENU_TAROMBO, "Garis keturunan marga"), saring, jumlah, pohon);

        add(Bagian.pengantar(Teks.MENU_TAROMBO, "Silsilah marga",
                        "Menurut tarombo, orang Batak Toba menelusuri leluhurnya ke Si Raja Batak, yang memiliki "
                                + "dua putra utama: Guru Tatea Bulan dan Raja Isumbaon. Klik panah di sebelah leluhur "
                                + "untuk membuka keturunannya, atau pakai tombol Buka semua. Tombol Rincian muncul "
                                + "pada baris yang berupa marga. Versi tarombo bisa berbeda antarkampung."),
                kartu);
        muat();
    }

    private void susunKolom(IMargaRepository margaRepo, IPadanRepository padanRepo) {
        pohon.addHierarchyColumn(s -> s.nama).setHeader("Leluhur / marga").setWidth("340px").setFlexGrow(0);
        pohon.addColumn(s -> s.silsilah == null ? "" : s.silsilah.nama())
                .setHeader("Marga").setWidth("200px").setFlexGrow(1);
        pohon.addColumn(s -> s.generasi).setHeader("Generasi").setWidth("110px").setFlexGrow(0);
        pohon.addComponentColumn(s -> {
            if (s.silsilah == null) {
                return new Span();
            }
            Button rincian = new Button(VaadinIcon.INFO_CIRCLE_O.create(),
                    e -> MargaRincianDialog.untukSilsilah(s.silsilah, margaRepo, padanRepo).open());
            rincian.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            rincian.setAriaLabel("Rincian " + s.silsilah.nama());
            return rincian;
        }).setHeader("Rincian").setWidth("100px").setFlexGrow(0);
        GridStyles.apply(pohon);
        pohon.addThemeVariants(GridVariant.LUMO_WRAP_CELL_CONTENT);
        pohon.setAllRowsVisible(true);
        pohon.setWidthFull();
    }

    private void muat() {
        String kata = cari.getValue() == null ? "" : cari.getValue().trim().toLowerCase(Locale.ROOT);
        String pilihanRumpun = rumpun.getValue();
        List<Silsilah> data = silsilahRepo.findAll().stream()
                .filter(s -> pilihanRumpun == null || pilihanRumpun.equals(s.rumpunUtama()))
                .filter(s -> kata.isEmpty() || s.jalurSilsilah().toLowerCase(Locale.ROOT).contains(kata))
                .toList();

        List<Simpul> akar = new ArrayList<>();
        susunPohon(data, akar);
        akarPohon = akar;
        pohon.setItems(akar, s -> s.anak);
        pohon.expand(kata.isEmpty() ? akar : semuaSimpul());
        jumlah.setText(data.size() + " marga dari " + silsilahRepo.count() + " dalam silsilah");
    }

    /** Semua simpul pohon saat ini, dari akar sampai daun. */
    private List<Simpul> semuaSimpul() {
        List<Simpul> hasil = new ArrayList<>();
        kumpulkan(akarPohon, hasil);
        return hasil;
    }

    private static void kumpulkan(List<Simpul> daftar, List<Simpul> hasil) {
        for (Simpul s : daftar) {
            hasil.add(s);
            kumpulkan(s.anak, hasil);
        }
    }

    private static void susunPohon(List<Silsilah> data, List<Simpul> akar) {
        Map<String, Simpul> peta = new LinkedHashMap<>();
        for (Silsilah s : data) {
            Simpul terakhir = tempatkan(s.langkahJalur(), peta, akar);
            if (terakhir != null && terakhir.silsilah == null) {
                terakhir.silsilah = s;
            }
        }
    }

    /** Menelusuri satu jalur dari leluhur pertama, membuat simpul yang belum ada, lalu mengembalikan simpul akhirnya. */
    private static Simpul tempatkan(List<String> langkah, Map<String, Simpul> peta, List<Simpul> akar) {
        Simpul induk = null;
        String kunci = "";
        for (int i = 0; i < langkah.size(); i++) {
            kunci = i == 0 ? langkah.get(0) : kunci + "→" + langkah.get(i);
            List<Simpul> tujuan = induk == null ? akar : induk.anak;
            String nama = langkah.get(i);
            int generasi = i + 1;
            induk = peta.computeIfAbsent(kunci, k -> {
                Simpul baru = new Simpul(nama, generasi);
                tujuan.add(baru);
                return baru;
            });
        }
        return induk;
    }
}