package org.delcom.ifs25035springboottuturtoba.framework.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;

/** Pindah halaman dengan aman: tidak melakukan apa-apa bila tidak ada UI aktif (mis. sesi sudah berakhir). */
final class Navigasi {

    private Navigasi() {
    }

    static void ke(String rute) {
        UI ui = UI.getCurrent();
        if (ui != null) {
            ui.navigate(rute);
        }
    }

    static void ke(Class<? extends Component> tampilan) {
        UI ui = UI.getCurrent();
        if (ui != null) {
            ui.navigate(tampilan);
        }
    }
}
