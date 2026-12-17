package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IPadanRepository;

import java.util.List;
import java.util.Locale;

/** Daftar ikatan padan antarmarga, bisa dicari lewat nama marga. */
@Route(value = "padan", layout = MainLayout.class)
@PageTitle("Padan - TuturToba AI")
public class PadanView extends VerticalLayout {

    private final transient IPadanRepository padanRepo;
    private final TextField cari = new TextField();
    private final Span jumlah = new Span();
    private final Grid<Padan> grid = new Grid<>();

    public PadanView(IPadanRepository padanRepo) {
        this.padanRepo = padanRepo;
        setMaxWidth("980px");
        getStyle().set("margin", "0 auto");

        cari.setLabel("Cari marga");
        cari.setPlaceholder("Contoh: Hutabarat");
        cari.setPrefixComponent(VaadinIcon.SEARCH.create());
        cari.setClearButtonVisible(true);
        cari.setValueChangeMode(ValueChangeMode.LAZY);
        cari.addValueChangeListener(e -> muat());

        grid.addColumn(Padan::margaA).setHeader("Marga").setFlexGrow(1);
        grid.addColumn(Padan::margaB).setHeader("Berpadan dengan").setFlexGrow(1);
        grid.addColumn(Padan::cakupan).setHeader("Cakupan").setFlexGrow(1);
        grid.addColumn(p -> p.mencakupSeluruh() == null ? "" : p.mencakupSeluruh())
                .setHeader("Keturunan yang terikat").setFlexGrow(1);
        grid.addColumn(p -> p.keterangan() == null ? "" : p.keterangan()).setHeader("Keterangan").setFlexGrow(3);
        GridStyles.apply(grid);
        grid.addThemeVariants(GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.setAllRowsVisible(true);
        grid.setWidthFull();

        Div saring = new Div(cari);
        saring.addClassName("baris-form");
        jumlah.addClassName("jumlah-data");

        PageCard daftar = new PageCard();
        daftar.add(Bagian.judul("Daftar padan", "Ikatan antarmarga"), saring, jumlah, grid);

        add(Bagian.pengantar(Teks.MENU_PADAN, "Ikatan janji antarmarga",
                        "Padan adalah janji leluhur antara dua marga atau lebih untuk saling menganggap saudara. "
                                + "Karena itu, marga yang berpadan saling menyapa seperti dongan tubu. Cakupan padan "
                                + "bisa seluruh keturunan atau hanya cabang tertentu, jadi periksa kolom cakupannya."),
                daftar);
        muat();
    }

    private void muat() {
        String k = cari.getValue() == null ? "" : cari.getValue().trim().toLowerCase(Locale.ROOT);
        List<Padan> data = padanRepo.findAll().stream()
                .filter(p -> k.isEmpty()
                        || p.margaA().toLowerCase(Locale.ROOT).contains(k)
                        || p.margaB().toLowerCase(Locale.ROOT).contains(k))
                .toList();
        grid.setItems(data);
        jumlah.setText(data.size() + " ikatan padan");
    }
}