package org.delcom.peminjamanalatdanruangan.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.treegrid.TreeGrid;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.peminjamanalatdanruangan.domain.entity.Marga;
import org.delcom.peminjamanalatdanruangan.domain.repository.IMargaRepository;
import org.delcom.peminjamanalatdanruangan.domain.repository.IPadanRepository;

import java.util.ArrayList;
import java.util.List;

/** Garis keturunan marga sebagai pohon: marga puncak, lalu cabang-cabangnya. */
@Route(value = "tarombo", layout = MainLayout.class)
@PageTitle("Tarombo - TuturToba AI")
public class TaromboView extends VerticalLayout {

    private final IMargaRepository margaRepo;
    private final IPadanRepository padanRepo;
    private final TreeGrid<Marga> pohon = new TreeGrid<>();
    private final Select<String> garis = new Select<>();
    private final Span jumlah = new Span();
    private List<Marga> akar = List.of();

    public TaromboView(IMargaRepository margaRepo, IPadanRepository padanRepo) {
        this.margaRepo = margaRepo;
        this.padanRepo = padanRepo;
        setMaxWidth("1200px");
        getStyle().set("margin", "0 auto");

        garis.setLabel("Garis besar");
        garis.setItems("Guru Tatea Bulan", "Raja Isumbaon");
        garis.setItemLabelGenerator(g -> g == null ? "Semua" : g);
        garis.setEmptySelectionAllowed(true);
        garis.setEmptySelectionCaption("Semua");
        garis.addValueChangeListener(e -> muat());

        Button bukaSemua = new Button("Buka semua", VaadinIcon.ANGLE_DOUBLE_DOWN.create(),
                e -> pohon.expand(semuaMarga()));
        Button tutupSemua = new Button("Tutup semua", VaadinIcon.ANGLE_DOUBLE_UP.create(),
                e -> pohon.collapse(semuaMarga()));

        pohon.addHierarchyColumn(Marga::nama).setHeader("Marga").setWidth("320px").setFlexGrow(0);
        pohon.addColumn(Marga::golonganBesar).setHeader("Garis besar").setWidth("160px").setFlexGrow(0);
        pohon.addColumn(Marga::rumpunUtama).setHeader("Rumpun").setWidth("160px").setFlexGrow(0);
        pohon.addColumn(m -> m.catatan() == null ? "" : m.catatan())
                .setHeader("Catatan").setWidth("240px").setFlexGrow(1);
        pohon.addComponentColumn(m -> {
            Button rincian = new Button(VaadinIcon.INFO_CIRCLE_O.create(),
                    e -> new MargaRincianDialog(m, margaRepo, padanRepo).open());
            rincian.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            rincian.setAriaLabel("Rincian " + m.nama());
            return rincian;
        }).setHeader("Rincian").setWidth("100px").setFlexGrow(0);
        GridStyles.apply(pohon);
        pohon.addThemeVariants(GridVariant.LUMO_WRAP_CELL_CONTENT);
        pohon.setAllRowsVisible(true);
        pohon.setWidthFull();

        Div saring = new Div(garis, bukaSemua, tutupSemua);
        saring.addClassName("baris-form");
        jumlah.addClassName("jumlah-data");

        PageCard kartu = new PageCard();
        kartu.add(Bagian.judul(Teks.MENU_TAROMBO, "Garis keturunan marga"), saring, jumlah, pohon);

        add(Bagian.pengantar(Teks.MENU_TAROMBO, "Silsilah marga",
                        "Menurut tarombo, orang Batak Toba menelusuri leluhurnya ke Si Raja Batak, yang memiliki "
                                + "dua putra utama: Guru Tatea Bulan dan Raja Isumbaon. Klik panah di sebelah marga "
                                + "untuk membuka cabangnya, atau pakai tombol Buka semua. Tombol Rincian menampilkan "
                                + "keterangan lengkap. Versi tarombo bisa berbeda antarkampung."),
                kartu);
        muat();
    }

    private void muat() {
        String pilihan = garis.getValue();
        akar = margaRepo.findBy(m -> m.parentId() == null || m.parentId().isBlank()).stream()
                .filter(m -> pilihan == null
                        || (m.golonganBesar() != null && m.golonganBesar().contains(pilihan)))
                .toList();
        pohon.setItems(akar, m -> margaRepo.findAnak(m.idMarga()));
        pohon.expand(akar);
        jumlah.setText(akar.size() + " marga puncak, " + margaRepo.count() + " marga seluruhnya");
    }

    /** Semua marga yang sedang tampil di pohon: puncak, lalu cabang, sampai tingkat terdalam. */
    private List<Marga> semuaMarga() {
        List<Marga> hasil = new ArrayList<>();
        List<Marga> tingkat = akar;
        while (!tingkat.isEmpty()) {
            hasil.addAll(tingkat);
            tingkat = tingkat.stream()
                    .flatMap(m -> margaRepo.findAnak(m.idMarga()).stream())
                    .toList();
        }
        return hasil;
    }
}