package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.vaadin.addons.bottomsheet.BottomSheetDialog;

/**
 * A modal bottom sheet using the native dialog element. Opened from the
 * server, closed by swiping down, clicking the backdrop or pressing Escape.
 */
@Route("dialog")
@RouteAlias(value = "app/dialog", layout = DemoAppLayout.class)
public class DialogView extends VerticalLayout {

    public DialogView() {
        add(new H1("Modal bottom sheet (using dialog)"));
        add(new Paragraph("A modal bottom sheet that uses the native <dialog> element and the <bottom-sheet-dialog-manager>."));
        add(new HorizontalLayout(
                new Button("Open sheet", e -> new Sheet().open()),
                new Button("Open as non-modal", e -> new Sheet().openNonModal())
        ));
        add(new DummyContent());
    }

    static class Sheet extends BottomSheetDialog {
        Sheet() {
            getSheet().setNestedScroll(true);
            setSnapPoints("50%");
            setInitialSnapPoint("50%");
            setHeader(new SheetTitle("Custom header"));
            setFooter(new SheetTitle("Custom footer"));
            add(
                    new Paragraph("This bottom sheet is dismissible, meaning it will close when you click outside of it or swipe down."),
                    new Button("Close from the server", e -> close()),
                    new Details("Dummy content", new DummyContent()) {{
                        setOpened(true);
                    }}
            );
            addCloseListener(e -> Notification.show("Sheet closed"));
        }
    }
}
