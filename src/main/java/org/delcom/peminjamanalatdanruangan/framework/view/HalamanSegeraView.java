package org.delcom.peminjamanalatdanruangan.framework.view;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/** SEMENTARA: pengganti halaman Manungkun AI yang belum dibuat. */
@Route(value = "manungkun", layout = MainLayout.class)
@PageTitle("Segera hadir - TuturToba AI")
public class HalamanSegeraView extends VerticalLayout implements BeforeEnterObserver {

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        removeAll();
        PageCard kartu = new PageCard();
        kartu.add(new H2(Teks.judulHalaman(event.getLocation().getFirstSegment())),
                new Paragraph("Halaman ini sedang disiapkan dan akan hadir di tahap berikutnya."));
        add(kartu);
    }
}