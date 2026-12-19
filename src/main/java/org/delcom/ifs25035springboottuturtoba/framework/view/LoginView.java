package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.Autocomplete;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.DomainException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;
import org.delcom.ifs25035springboottuturtoba.framework.auth.AuthSession;
import org.delcom.ifs25035springboottuturtoba.usecase.AuthUseCase;

@Route("login")
@PageTitle("TuturToba AI - Masuk")
public class LoginView extends VerticalLayout implements BeforeEnterObserver {

    private final transient IUserRepository userRepository;

    public LoginView(AuthUseCase authUseCase, IUserRepository userRepository) {
        this.userRepository = userRepository;
        setSizeFull();
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);

        TextField username = new TextField("Username");
        username.setValueChangeMode(com.vaadin.flow.data.value.ValueChangeMode.EAGER); username.setWidthFull();
        username.setAutocomplete(Autocomplete.USERNAME); pasangIdInput(username, "login-username");

        PasswordField password = new PasswordField("Password");
        password.setValueChangeMode(com.vaadin.flow.data.value.ValueChangeMode.EAGER); password.setWidthFull();
        password.setAutocomplete(Autocomplete.CURRENT_PASSWORD); pasangIdInput(password, "login-password");

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);

        Button loginButton = new Button("Masuk");
        loginButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        loginButton.setId("login-submit"); loginButton.setWidthFull();
        loginButton.getStyle().set("margin-top", "0.85rem");
        loginButton.addClickShortcut(Key.ENTER);
        loginButton.addClickListener(e -> {
            progress.setVisible(true);
            loginButton.setEnabled(false);
            try {
                User user = authUseCase.login(username.getValue(), password.getValue());
                AuthSession.login(user);
                Navigasi.ke("");
            } catch (DomainException ex) {
                Toast.error(ex.getMessage());
            } finally {
                progress.setVisible(false);
                loginButton.setEnabled(true);
            }
        });

        H1 heading = new H1("Masuk ke TuturToba AI");
        heading.getStyle().set("font-size", "var(--lumo-font-size-xl)").set("margin", "0");

        PageCard card = new PageCard();
        card.setWidth("380px");
        card.setMaxWidth("100%");
        card.add(heading,
                new Paragraph("Gunakan akun kamu untuk masuk"),
                username, password, progress, loginButton,
                new RouterLink("Belum punya akun? Daftar", RegisterView.class));

        add(new Main(card));
    }

    private static void pasangIdInput(com.vaadin.flow.component.Component field, String id) { field.getElement().executeJs("const el = this; let n = 0; const pasang = () => { const i = el.querySelector('input'); if (i) { i.id = $0; } else if (n++ < 40) { setTimeout(pasang, 50); } }; pasang();", id); }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (AuthSession.currentUser(userRepository) != null) {
            event.forwardTo("");
        }
    }
}