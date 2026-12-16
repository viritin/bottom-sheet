package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.vaadin.addons.bottomsheet.BottomSheetDialog;

/**
 * A modal bottom sheet whose maximum height is half of the viewport.
 */
@Route("dialog-half-viewport-height-max")
@RouteAlias(value = "app/dialog-half-viewport-height-max", layout = DemoAppLayout.class)
public class DialogHalfViewportHeightView extends VerticalLayout {

    public DialogHalfViewportHeightView() {
        add(new H1("Modal bottom sheet (maximum height half of viewport)"));
        add(new Paragraph("The maximum height of this sheet is set with setSheetMaxHeight(\"50vh\")."));
        add(new Button("Open sheet", e -> new Sheet().open()));
        add(new DummyContent());
    }

    static class Sheet extends BottomSheetDialog {
        Sheet() {
            getSheet().setNestedScroll(true);
            setSheetMaxHeight("50vh");
            setHeader(new SheetTitle("Custom header"));
            setFooter(new SheetTitle("Custom footer"));
            add(
                    new Paragraph("This sheet has a single snap point at its maximum height, half of the viewport."),
                    new DummyContent()
            );
        }
    }
}
