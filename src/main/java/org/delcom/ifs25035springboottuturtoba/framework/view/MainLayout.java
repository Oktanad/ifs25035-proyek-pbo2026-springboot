package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.HasElement;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.contextmenu.MenuItem;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Header;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.menubar.MenuBar;
import com.vaadin.flow.component.menubar.MenuBarVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;
import org.delcom.ifs25035springboottuturtoba.framework.auth.AuthSession;

/** Kerangka semua halaman: bilah atas, menu samping, dan penjaga agar yang belum masuk dialihkan. */
public class MainLayout extends AppLayout implements BeforeEnterObserver {

    private final transient IUserRepository userRepository;
    private boolean built = false;

    public MainLayout(IUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.currentUser(userRepository);
        if (user == null) {
            event.forwardTo(LoginView.class);
            return;
        }
        if (!built) {
            build(user);
            built = true;
        }
    }

    private void build(User user) {
        addToNavbar(new Header(buatHeader(user)));
        addToDrawer(buatMenuUtama(), buatMenuPelengkap(), buatMenuAkun(user));
    }

    private HorizontalLayout buatHeader(User user) {
        DrawerToggle toggle = new DrawerToggle();
        toggle.getElement().setAttribute("aria-label", "Buka menu navigasi");

        H1 title = new H1(Teks.NAMA_APLIKASI);
        title.getStyle().set("margin", "0");
        title.getStyle().set("font-size", "var(--lumo-font-size-xl)");

        HorizontalLayout header = new HorizontalLayout(toggle, title, buatMenuPengguna(user));
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.expand(title);
        header.setPadding(true);
        return header;
    }

    private static MenuBar buatMenuPengguna(User user) {
        Avatar avatar = new Avatar(user.fullName());
        if (user.photoPath() != null) {
            avatar.setImage(user.photoPath());
        }

        MenuBar menu = new MenuBar();
        menu.getElement().setAttribute("aria-label", "Menu pengguna");
        menu.addThemeVariants(MenuBarVariant.LUMO_TERTIARY_INLINE);
        MenuItem root = menu.addItem(avatar);
        root.getSubMenu().addItem("Profil", e -> UI.getCurrent().navigate("profile"));
        root.getSubMenu().addItem("Keluar", e -> {
            AuthSession.logout();
            UI.getCurrent().navigate(LoginView.class);
        });
        return menu;
    }

    private static SideNav buatMenuUtama() {
        SideNav utama = new SideNav();
        utama.addItem(new SideNavItem(Teks.MENU_BERANDA, "", VaadinIcon.HOME.create()));
        utama.addItem(new SideNavItem(Teks.MENU_PARTUTURAN, "partuturan", VaadinIcon.CHAT.create()));
        utama.addItem(new SideNavItem(Teks.MENU_TANYA_AI, "manungkun", VaadinIcon.LIGHTBULB.create()));
        utama.addItem(new SideNavItem(Teks.MENU_ADAT, "adat", VaadinIcon.BOOK.create()));
        return utama;
    }

    private static SideNav buatMenuPelengkap() {
        SideNav pelengkap = new SideNav(Teks.GRUP_PELENGKAP);
        pelengkap.addItem(new SideNavItem(Teks.MENU_TAROMBO, "tarombo", VaadinIcon.CLUSTER.create()));
        pelengkap.addItem(new SideNavItem(Teks.MENU_PADAN, "padan", VaadinIcon.LINK.create()));
        pelengkap.addItem(new SideNavItem(Teks.MENU_MARGA, "marga", VaadinIcon.LIST.create()));
        return pelengkap;
    }

    private static SideNav buatMenuAkun(User user) {
        SideNav akun = new SideNav(Teks.GRUP_AKUN);
        akun.addItem(new SideNavItem("Profil", "profile", VaadinIcon.USER.create()));
        if (user.role() == Role.ADMIN) {
            akun.addItem(new SideNavItem("Pengguna", "users", VaadinIcon.USERS.create()));
        }
        return akun;
    }

    @Override
    public void showRouterLayoutContent(HasElement content) {
        super.showRouterLayoutContent(content);
        if (content != null) {
            content.getElement().setAttribute("role", "main");
        }
    }
}