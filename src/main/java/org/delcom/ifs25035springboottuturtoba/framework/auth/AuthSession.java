package org.delcom.ifs25035springboottuturtoba.framework.auth;

import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinServletRequest;
import com.vaadin.flow.server.VaadinSession;
import jakarta.servlet.http.HttpSession;
import org.delcom.ifs25035springboottuturtoba.domain.entity.User;
import org.delcom.ifs25035springboottuturtoba.domain.exception.EntityNotFoundException;
import org.delcom.ifs25035springboottuturtoba.domain.repository.IUserRepository;

public final class AuthSession {

    private static final String USER_KEY = "peminjaman_user_id";
    private static final String LOGGED_OUT_KEY = "peminjaman_logged_out";

    private AuthSession() {
    }

    public static void login(User user) {
        VaadinSession vaadinSession = VaadinSession.getCurrent();
        if (vaadinSession != null) {
            vaadinSession.setAttribute(USER_KEY, user.getId());
            vaadinSession.setAttribute(LOGGED_OUT_KEY, Boolean.FALSE);
        }

        HttpSession http = httpSession(true);
        if (http != null) {
            http.setAttribute(USER_KEY, user.getId());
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

    /** Memulihkan sesi setelah refresh. Mengembalikan null bila belum login. */
    public static User currentUser(IUserRepository repository) {
        VaadinSession vaadinSession = VaadinSession.getCurrent();
        if (vaadinSession == null || Boolean.TRUE.equals(vaadinSession.getAttribute(LOGGED_OUT_KEY))) {
            return null;
        }

        Integer id = (Integer) vaadinSession.getAttribute(USER_KEY);
        if (id == null) {
            id = pulihkanDariHttp(vaadinSession);
        }
        if (id == null) {
            return null;
        }
        try {
            return repository.findById(id);
        } catch (EntityNotFoundException _) {
            return null;
        }
    }

    /** Mengambil id user dari sesi HTTP; null bila tidak ada sesi, sudah logout, atau belum login. */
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

    /** Sesi HTTP saat ini, atau null bila tidak ada request servlet yang aktif. */
    private static HttpSession httpSession(boolean buatBaru) {
        if (VaadinService.getCurrentRequest() instanceof VaadinServletRequest request) {
            return request.getHttpServletRequest().getSession(buatBaru);
        }
        return null;
    }
}
