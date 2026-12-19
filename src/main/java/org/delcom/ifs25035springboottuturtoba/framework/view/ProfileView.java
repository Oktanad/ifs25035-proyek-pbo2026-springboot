package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.avatar.Avatar;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;
import java.io.IOException;
import org.delcom.ifs25035springboottuturtoba.adapter.storage.FileStorage;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.DomainException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;
import org.delcom.ifs25035springboottuturtoba.framework.auth.AuthSession;
import org.delcom.ifs25035springboottuturtoba.usecase.UserUseCase;

/** Ubah nama, kata sandi, dan foto profil milik pengguna yang sedang masuk. */
@Route(value = "profile", layout = MainLayout.class)
@PageTitle("TuturToba AI - Profil")
public class ProfileView extends VerticalLayout {

    public ProfileView(UserUseCase userUseCase, FileStorage storage, IUserRepository userRepository) {
        User user = AuthSession.currentUser(userRepository);
        if (user == null) {
            return;
        }

        TextField fullName = new TextField("Nama Lengkap");
        fullName.setValue(user.fullName());
        fullName.setWidthFull();
        PasswordField newPassword = new PasswordField("Password Baru (kosongkan jika tidak diubah)");
        newPassword.setWidthFull();

        ProgressBar progress = new ProgressBar();
        progress.setIndeterminate(true);
        progress.setVisible(false);

        Avatar avatar = new Avatar(user.fullName());
        if (user.photoPath() != null) {
            avatar.setImage(user.photoPath());
        }
        avatar.setHeight("96px");
        avatar.setWidth("96px");

        Upload upload = new Upload(UploadHandler.inMemory((metadata, data) -> {
            progress.setVisible(true);
            try {
                String path = storage.save(metadata.fileName(), data);
                userUseCase.updatePhoto(user.id(), path);
                avatar.setImage(path);
                Toast.info("Foto profil diperbarui. Muat ulang halaman untuk memperbarui sidebar.");
            } catch (DomainException | IOException ex) {
                Toast.error(ex.getMessage());
            } finally {
                progress.setVisible(false);
            }
        }));
        upload.setAcceptedFileTypes("image/*");
        upload.setMaxFiles(1);

        Button save = new Button("Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            progress.setVisible(true);
            save.setEnabled(false);
            try {
                userUseCase.updateProfile(user.id(), fullName.getValue(), newPassword.getValue());
                Toast.info("Profil berhasil disimpan");
                newPassword.clear();
            } catch (DomainException ex) {
                Toast.error(ex.getMessage());
            } finally {
                progress.setVisible(false);
                save.setEnabled(true);
            }
        });

        PageCard card = new PageCard();
        card.setMaxWidth("520px");
        card.add(new H2("Profil Saya"), avatar, upload, fullName, newPassword, progress, save);
        add(card);
    }
}