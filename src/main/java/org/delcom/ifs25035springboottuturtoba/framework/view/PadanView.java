package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import java.util.List;
import java.util.Locale;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Padan;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.DomainException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;
import org.delcom.ifs25035springboottuturtoba.framework.auth.AuthSession;
import org.delcom.ifs25035springboottuturtoba.usecase.PadanUseCase;

/** Daftar ikatan padan antarmarga, bisa dicari. Admin juga bisa menambah, mengubah, dan menghapus. */
@Route(value = "padan", layout = MainLayout.class)
@PageTitle("Padan - TuturToba AI")
public class PadanView extends VerticalLayout {

    private final transient PadanUseCase useCase;
    private final TextField cari = new TextField();
    private final Span jumlah = new Span();
    private final Grid<Padan> grid = new Grid<>();

    public PadanView(PadanUseCase useCase, IUserRepository userRepository) {
        this.useCase = useCase;
        User user = AuthSession.currentUser(userRepository);
        boolean admin = user != null && user.role() == Role.ADMIN;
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
        if (admin) {
            grid.addComponentColumn(this::tombolAksi).setHeader("Aksi").setFlexGrow(0).setAutoWidth(true);
        }
        GridStyles.apply(grid);
        grid.addThemeVariants(GridVariant.LUMO_WRAP_CELL_CONTENT);
        grid.setAllRowsVisible(true);
        grid.setWidthFull();

        Div saring = new Div(cari);
        saring.addClassName("baris-form");
        if (admin) {
            Button tambah = new Button("Tambah padan", VaadinIcon.PLUS.create(), e -> bukaForm(null));
            tambah.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
            saring.add(tambah);
        }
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

    private HorizontalLayout tombolAksi(Padan padan) {
        Button ubah = new Button("Ubah", VaadinIcon.EDIT.create(), e -> bukaForm(padan));
        ubah.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL);
        Button hapus = new Button("Hapus", VaadinIcon.TRASH.create(), e -> konfirmasiHapus(padan));
        hapus.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_ERROR);
        return new HorizontalLayout(ubah, hapus);
    }

    private void bukaForm(Padan lama) {
        new PadanFormDialog(useCase, lama, this::muat).open();
    }

    private void konfirmasiHapus(Padan padan) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Hapus padan?");
        dialog.add(new Span("Padan " + padan.margaA() + " dan " + padan.margaB()
                + " akan dihapus dan tidak bisa dikembalikan."));
        Button ya = new Button("Hapus", e -> {
            try {
                useCase.hapus(padan.idPadan());
                Toast.info("Padan dihapus");
            } catch (DomainException ex) {
                Toast.error(ex.getMessage());
            }
            dialog.close();
            muat();
        });
        ya.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_ERROR);
        dialog.getFooter().add(new Button("Batal", e -> dialog.close()), ya);
        dialog.open();
    }

    private void muat() {
        String k = cari.getValue() == null ? "" : cari.getValue().trim().toLowerCase(Locale.ROOT);
        List<Padan> data = useCase.daftar().stream()
                .filter(p -> k.isEmpty()
                        || p.margaA().toLowerCase(Locale.ROOT).contains(k)
                        || p.margaB().toLowerCase(Locale.ROOT).contains(k))
                .toList();
        grid.setItems(data);
        jumlah.setText(data.size() + " ikatan padan");
    }
}
