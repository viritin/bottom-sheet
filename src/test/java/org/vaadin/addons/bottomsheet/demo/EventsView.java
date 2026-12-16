package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Pre;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.vaadin.addons.bottomsheet.BottomSheetDialog;

/**
 * Logs the snap position changes of a modal sheet on the server.
 */
@Route("events")
@RouteAlias(value = "app/events", layout = DemoAppLayout.class)
public class EventsView extends VerticalLayout {

    private final EventLog log = new EventLog();

    public EventsView() {
        add(new H1("Modal bottom sheet with snap position change event listener"));
        add(new Paragraph("The server logs the snap-position-change events of the sheet."));
        add(new Button("Open sheet", e -> new Sheet().open()));
        add(log);
        add(new DummyContent());
    }

    class Sheet extends BottomSheetDialog {
        private final SheetTitle currentState = new SheetTitle("");

        Sheet() {
            getSheet().setNestedScroll(true);
            setSnapPoints("100%", "75%", "50%", "25%");
            setInitialSnapPoint("50%");
            setHeader(currentState);
            setFooter(new SheetTitle("Custom footer"));
            add(new Paragraph("The current state of the bottom sheet is displayed in the sheet header."));
            add(new DummyContent());

            getSheet().addSnapPositionChangeListener(e -> {
                String state = "Snap index: %d, state: %s".formatted(e.getSnapIndex(), e.getSheetState());
                currentState.setText(state);
                log.log("Snap position changed: " + state);
            });
            addCloseListener(e -> log.log("Sheet closed"));
        }
    }

    static class EventLog extends Pre {
        EventLog() {
            setId("log");
            setHeight("150px");
            setWidthFull();
            getStyle().setOverflow(Style.Overflow.AUTO)
                    .setBorder("1px solid")
                    .setPadding("0.5rem")
                    .setFontSize("0.8rem");
        }

        void log(String message) {
            setText(getText() + message + "\n");
            getElement().executeJs("this.scrollTop = this.scrollHeight");
        }
    }
}
