package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.vaadin.addons.bottomsheet.ResponsiveDetailLayout;

/**
 * A Grid and the details of the selected row: next to the grid on a wide
 * landscape screen, in a bottom sheet on a phone.
 */
@Route("grid-detail")
@RouteAlias(value = "app/grid-detail", layout = DemoAppLayout.class)
public class GridDetailView extends ResponsiveDetailLayout {

    private final PersonGrid grid = new PersonGrid();
    private final PersonForm form = new PersonForm();

    public GridDetailView() {
        setMain(grid);
        setDetail(form);
        closeDetail();

        grid.asSingleSelect().addValueChangeListener(e -> {
            if (e.getValue() == null) {
                closeDetail();
            } else {
                form.setPerson(e.getValue());
                setDetailTitle(e.getValue().name());
                setDetailSubtitle(e.getValue().role() + " · " + e.getValue().country());
                openDetail();
            }
        });
        // closed with the X button or swiped away on a phone
        addDetailDismissListener(e -> grid.deselectAll());
        // fewer columns on a phone
        addModeChangeListener(e -> grid.setCompact(e.getMode() == Mode.BOTTOM_SHEET));
    }

    static class PersonGrid extends Grid<Person> {
        private final Column<Person> email;
        private final Column<Person> country;

        PersonGrid() {
            addColumn(Person::name).setHeader("Name");
            email = addColumn(Person::email).setHeader("Email");
            country = addColumn(Person::country).setHeader("Country");
            setItems(Person.generate(200));
        }

        void setCompact(boolean compact) {
            email.setVisible(!compact);
            country.setVisible(!compact);
        }
    }

    class PersonForm extends VerticalLayout {
        private final TextField name = new TextField("Name");
        private final TextField email = new TextField("Email");
        private final TextField country = new TextField("Country");
        private final TextField role = new TextField("Role");
        private final DatePicker birthDate = new DatePicker("Birth date");

        PersonForm() {
            add(new FormLayout(name, email, country, role, birthDate));
            setPadding(false);
        }

        void setPerson(Person person) {
            name.setValue(person.name());
            email.setValue(person.email());
            country.setValue(person.country());
            role.setValue(person.role());
            birthDate.setValue(person.birthDate());
        }
    }
}
