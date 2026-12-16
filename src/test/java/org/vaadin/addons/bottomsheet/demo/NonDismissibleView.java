package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.vaadin.addons.bottomsheet.BottomSheet;

/**
 * A non-dismissible, non-modal bottom sheet with multiple snap points.
 */
@Route("non-dismissible")
@RouteAlias(value = "app/non-dismissible", layout = DemoAppLayout.class)
public class NonDismissibleView extends VerticalLayout {

    public NonDismissibleView() {
        add(new H1("Non-dismissible bottom sheet"));
        add(new Paragraph("A non-dismissible, non-modal bottom sheet with multiple snap points."));
        add(new DummyContent());
        add(new Sheet());
    }

    static class Sheet extends BottomSheet {
        Sheet() {
            setSnapPoints("75%", "50%", "25%");
            setInitialSnapPoint("50%");
            setHeader(new SheetTitle("Custom header"));
            setFooter(new SheetTitle("Custom footer"));
            add(
                    new Paragraph("This bottom sheet is non-dismissible, meaning it will not close when you click outside of it or swipe down."),
                    new Paragraph("This bottom sheet has the following snap points:"),
                    new UnorderedList(
                            new ListItem("maximum height, based on --sheet-max-height"),
                            new ListItem("75% of the maximum height"),
                            new ListItem("50% of the maximum height (set as the initial snap point)"),
                            new ListItem("25% of the maximum height")
                    ),
                    new Details("Dummy content", new DummyContent()) {{
                        setOpened(true);
                    }}
            );
        }
    }
}
