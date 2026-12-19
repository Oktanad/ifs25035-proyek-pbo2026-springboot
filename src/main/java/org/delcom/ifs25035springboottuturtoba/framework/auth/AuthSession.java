package org.delcom.ifs25035springboottuturtoba.framework.auth;

import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.VaadinSession;
import jakarta.servlet.http.HttpSession;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;

/** Menyimpan siapa yang sedang masuk, di sesi Vaadin dan sesi HTTP agar tahan refresh halaman. */
public final class AuthSession {

    private static final String USER_KEY = "tuturtoba_user_id";
    private static final String LOGGED_OUT_KEY = "tuturtoba_logged_out";

    private AuthSession() {
    }

    public static void login(User user) {
        VaadinSession vaadinSession = VaadinSession.getCurrent();
        if (vaadinSession != null) {
            vaadinSession.setAttribute(USER_KEY, user.id());
            vaadinSession.setAttribute(LOGGED_OUT_KEY, Boolean.FALSE);
        }

        HttpSession http = httpSession(true);
        if (http != null) {
            http.setAttribute(USER_KEY, user.id());
            http.removeAttribute(LOGGED_OUT_KEY);
        }
    }

    public static void logout() {
        VaadinSession vaadinSession = VaadinSession.getCurrent();
        if (vaadinSession != null) {
            vaadinSession.setAttribute(USER_KEY, null);
            vaadinSession.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        }

        HttpSession http = httpSession(true);
        if (http != null) {
            http.removeAttribute(USER_KEY);
            http.setAttribute(LOGGED_OUT_KEY, Boolean.TRUE);
        }
    }

    /** Memulihkan sesi setelah refresh. Mengembalikan null bila belum masuk. */
    public static User currentUser(IUserRepository repository) {
        VaadinSession vaadinSession = VaadinSession.getCurrent();
        if (vaadinSession == null || Boolean.TRUE.equals(vaadinSession.getAttribute(LOGGED_OUT_KEY))) {
            return null;
        }
        Integer id = (Integer) vaadinSession.getAttribute(USER_KEY);
        if (id == null) {
            id = pulihkanDariHttp(vaadinSession);
        }
        return id == null ? null : cariPengguna(repository, id);
    }

    private static Integer pulihkanDariHttp(VaadinSession vaadinSession) {
        HttpSession http = httpSession(false);
        if (http == null || Boolean.TRUE.equals(http.getAttribute(LOGGED_OUT_KEY))) {
            return null;
        }
        Integer id = (Integer) http.getAttribute(USER_KEY);
        if (id != null) {
            vaadinSession.setAttribute(USER_KEY, id);
        }
        return id;
    }

    private static User cariPengguna(IUserRepository repository, int id) {
        try {
            return repository.findById(id);
        } catch (EntityNotFoundException _) {
            return null;
        }
    }

    /** Sesi HTTP saat ini, atau null bila tidak ada request servlet yang aktif. */
    private static HttpSession httpSession(boolean buatBaru) {
        if (VaadinService.getCurrentRequest() instanceof VaadinServletRequest request) {
            return request.getHttpServletRequest().getSession(buatBaru);
        }
        return null;
    }
}
