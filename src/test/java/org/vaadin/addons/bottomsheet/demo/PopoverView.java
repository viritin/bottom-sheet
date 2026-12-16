package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.vaadin.addons.bottomsheet.BottomSheet;

/**
 * Bottom sheets that use the Popover API: closed by clicking outside,
 * Escape or swiping down. The second sheet opens on top of the first one.
 */
@Route("popover")
@RouteAlias(value = "app/popover", layout = DemoAppLayout.class)
public class PopoverView extends VerticalLayout {

    public PopoverView() {
        PopoverSheet second = new PopoverSheet("Bottom sheet 2");
        PopoverSheet first = new PopoverSheet("Bottom sheet 1");
        first.add(new Button("Open another popover", e -> second.showPopover()));
        first.add(new DummyContent());
        second.add(new DummyContent());

        add(new H1("Popover API"));
        add(new Paragraph("This example uses the popover API to toggle the visibility of the bottom sheets. Clicking outside closes them."));
        add(new Button("Open popover", e -> first.showPopover()));
        add(new DummyContent());
        add(first, second);
    }

    static class PopoverSheet extends BottomSheet {
        PopoverSheet(String title) {
            setPopover(true);
            setSwipeToDismiss(true);
            setSnapPoints("50%");
            setInitialSnapPoint("50%");
            setHeader(new SheetTitle(title));
            setFooter(new SheetTitle("Custom footer"));
            getElement().setAttribute("aria-label", title);
            getElement().setAttribute("role", "complementary");
        }
    }
}
