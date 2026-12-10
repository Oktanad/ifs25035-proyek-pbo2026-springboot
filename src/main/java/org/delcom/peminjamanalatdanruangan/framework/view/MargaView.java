package org.delcom.peminjamanalatdanruangan.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.peminjamanalatdanruangan.domain.entity.Marga;
import org.delcom.peminjamanalatdanruangan.domain.repository.IMargaRepository;
import org.delcom.peminjamanalatdanruangan.domain.repository.IPadanRepository;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Daftar seluruh marga, bisa dicari dan disaring menurut garis besar dan rumpun. */
@Route(value = "marga", layout = MainLayout.class)
@PageTitle("Marga - TuturToba AI")
public class MargaView extends VerticalLayout {

    private final IMargaRepository margaRepo;
    private final IPadanRepository padanRepo;
    private final TextField cari = new TextField();
    private final Select<String> garis = new Select<>();
    private final ComboBox<String> rumpun = new ComboBox<>();
    private final Span jumlah = new Span();
    private final Grid<Marga> grid = new Grid<>();

    public MargaView(IMargaRepository margaRepo, IPadanRepository padanRepo) {
        this.margaRepo = margaRepo;
        this.padanRepo = padanRepo;
        setMaxWidth("1200px");
        getStyle().set("margin", "0 auto");

        cari.setLabel("Cari marga");
        cari.setPlaceholder("Contoh: Simanjuntak");
        cari.setPrefixComponent(VaadinIcon.SEARCH.create());
        cari.setClearButtonVisible(true);
        cari.setValueChangeMode(ValueChangeMode.LAZY);
        cari.addValueChangeListener(e -> muat());

        List<String> daftarGaris = margaRepo.findAll().stream()
                .map(Marga::golonganBesar).filter(Objects::nonNull).distinct().sorted().toList();
        garis.setLabel("Garis besar");
        garis.setItems(daftarGaris);
        garis.setItemLabelGenerator(g -> g == null ? "Semua" : g);
        garis.setEmptySelectionAllowed(true);
        garis.setEmptySelectionCaption("Semua");
        garis.setWidth("240px");
        garis.addValueChangeListener(e -> muat());

        List<String> daftarRumpun = margaRepo.findAll().stream()
                .map(Marga::rumpunUtama).filter(Objects::nonNull).distinct().sorted().toList();
        rumpun.setLabel("Rumpun");
        rumpun.setPlaceholder("Semua rumpun");
        rumpun.setItems(daftarRumpun);
        rumpun.setClearButtonVisible(true);
        rumpun.setWidth("260px");
        rumpun.addValueChangeListener(e -> muat());

        grid.addColumn(Marga::nama).setHeader("Marga").setSortable(true).setWidth("200px").setFlexGrow(1);
        grid.addColumn(Marga::golonganBesar).setHeader("Garis besar").setWidth("160px").setFlexGrow(1);
        grid.addColumn(Marga::rumpunUtama).setHeader("Rumpun").setWidth("160px").setFlexGrow(1);
        grid.addColumn(Marga::margaInduk).setHeader("Marga induk").setWidth("160px").setFlexGrow(1);
        grid.addColumn(m -> m.catatan() == null ? "" : m.catatan())
                .setHeader("Catatan").setWidth("240px").setFlexGrow(2);
        grid.addComponentColumn(m -> {
            Button rincian = new Button(VaadinIcon.INFO_CIRCLE_O.create(),
                    e -> new MargaRincianDialog(m, margaRepo, padanRepo).open());
            rincian.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
            rincian.setAriaLabel("Rincian " + m.nama());
            return rincian;
        }).setHeader("Rincian").setWidth("100px").setFlexGrow(0);
        GridStyles.apply(grid);
        grid.addThemeVariants(GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.setAllRowsVisible(true);
        grid.setWidthFull();

        Div saring = new Div(cari, garis, rumpun);
        saring.addClassName("baris-form");
        jumlah.addClassName("jumlah-data");

        PageCard daftar = new PageCard();
        daftar.add(Bagian.judul("Daftar marga", "Seluruh marga dan rumpunnya"), saring, jumlah, grid);

        add(Bagian.pengantar(Teks.MENU_MARGA, "Daftar marga",
                        "Marga adalah identitas keluarga yang diturunkan dari ayah. Cari marga, saring menurut garis "
                                + "besar atau rumpun, lalu tekan tombol Rincian untuk melihat asal, cabang, dan ikatan "
                                + "padannya."),
                daftar);
        muat();
    }

    private void muat() {
        List<Marga> data = margaRepo.cari(cari.getValue()).stream()
                .filter(m -> garis.getValue() == null || garis.getValue().equals(m.golonganBesar()))
                .filter(m -> rumpun.getValue() == null || rumpun.getValue().equals(m.rumpunUtama()))
                .sorted(Comparator.comparing(Marga::nama, String.CASE_INSENSITIVE_ORDER))
                .toList();
        grid.setItems(data);
        jumlah.setText(data.size() + " dari " + margaRepo.count() + " marga");
    }
}