package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.vaadin.addons.bottomsheet.BottomSheetDialog;

/**
 * Not in the web component's examples: a form in a modal sheet, with Vaadin
 * components whose dropdowns are overlays of their own.
 */
@Route("form")
@RouteAlias(value = "app/form", layout = DemoAppLayout.class)
public class FormView extends VerticalLayout {

    public FormView() {
        add(new H1("Form in a bottom sheet"));
        add(new Paragraph("The dropdowns of ComboBox, Select and DatePicker are overlays, which must show above the modal sheet."));
        add(new Button("Edit person", e -> new PersonSheet().open()));
    }

    static class PersonSheet extends BottomSheetDialog {
        private final TextField name = new TextField("Name");
        private final ComboBox<String> country = new ComboBox<>("Country", "Finland", "Germany", "Sweden", "United States");
        private final Select<String> role = new Select<>("Role", e -> {}, "Developer", "Designer", "Manager");
        private final DatePicker birthDate = new DatePicker("Birth date");

        PersonSheet() {
            getSheet().setContentHeight(true);
            setHeader(new SheetTitle("Edit person"));
            add(new FormLayout(name, country, role, birthDate));
            setFooter(new Actions());
        }

        class Actions extends HorizontalLayout {
            Actions() {
                Button save = new Button("Save", e -> {
                    Notification.show("Saved %s from %s".formatted(name.getValue(), country.getValue()));
                    close();
                });
                save.addThemeVariants(ButtonVariant.PRIMARY);
                add(save, new Button("Cancel", e -> close()));
                setPadding(true);
            }
        }
    }
}
