package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;

/** Notifikasi singkat agar view tidak mengulang kode yang sama. */
public final class Toast {

    private Toast() {
    }

    public static void info(String message) {
        Notification.show(message);
    }

    public static void error(String message) {
        Notification.show(message).addThemeVariants(NotificationVariant.LUMO_ERROR);
    }
}