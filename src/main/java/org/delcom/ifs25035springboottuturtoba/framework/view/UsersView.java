package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.delcom.ifs25035springboottuturtoba.domain.entity.Role;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;
import org.delcom.ifs25035springboottuturtoba.framework.auth.AuthSession;
import org.delcom.ifs25035springboottuturtoba.usecase.UserUseCase;

/** Daftar pengguna, hanya untuk admin. */
@Route(value = "users", layout = MainLayout.class)
@PageTitle("TuturToba AI - Pengguna")
public class UsersView extends VerticalLayout implements BeforeEnterObserver {

    private final transient IUserRepository userRepository;

    public UsersView(UserUseCase userUseCase, IUserRepository userRepository) {
        this.userRepository = userRepository;
        setSizeFull();

        Grid<User> grid = new Grid<>();
        grid.addColumn(User::id).setHeader("ID").setSortable(true);
        grid.addColumn(User::username).setHeader("Username").setSortable(true);
        grid.addColumn(User::fullName).setHeader("Nama").setSortable(true);
        grid.addColumn(u -> u.role().name()).setHeader("Role");
        GridStyles.apply(grid);
        grid.setItems(userUseCase.list());

        add(new H2("Daftar Pengguna"), grid);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        User user = AuthSession.currentUser(userRepository);
        if (user == null || user.role() != Role.ADMIN) {
            event.forwardTo("");
        }
    }
}