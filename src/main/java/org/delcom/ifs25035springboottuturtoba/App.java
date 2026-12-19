package org.delcom.ifs25035springboottuturtoba;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.component.page.Meta;
import com.vaadin.flow.component.page.Push;
import com.vaadin.flow.theme.lumo.Lumo;
import java.io.IOException;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@StyleSheet(Lumo.STYLESHEET)
@StyleSheet("styles.css")
@Meta(name = "description", content = "TuturToba AI: asisten partuturan, marga, dan adat Batak Toba dengan tanya jawab berbasis AI.")
@Push
public class App implements AppShellConfigurator {

    public static void main(String[] args) throws IOException {
        DotEnv.load();
        SpringApplication.run(App.class, args);
    }
}