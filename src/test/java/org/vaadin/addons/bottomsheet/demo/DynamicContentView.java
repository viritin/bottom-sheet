package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.details.Details;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.vaadin.addons.bottomsheet.BottomSheet;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * A sheet whose header changes every second, to show that layout changes
 * do not make the sheet re-snap.
 */
@Route("dynamic-content")
@RouteAlias(value = "app/dynamic-content", layout = DemoAppLayout.class)
public class DynamicContentView extends VerticalLayout {

    private final SheetTitle clock = new SheetTitle("");

    public DynamicContentView() {
        add(new H1("Dynamic content"));
        add(new Paragraph("The header of the sheet is updated from the server every second."));
        add(new DummyContent());
        add(new Sheet());
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        updateTime();
        attachEvent.getUI().setPollInterval(1000);
        attachEvent.getUI().addPollListener(e -> updateTime());
    }

    @Override
    protected void onDetach(DetachEvent detachEvent) {
        detachEvent.getUI().setPollInterval(-1);
    }

    private void updateTime() {
        LocalTime now = LocalTime.now();
        clock.setText("Dynamic content: " + now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        // like the original, change the layout too: bold on even seconds
        clock.getStyle().setFontWeight(now.getSecond() % 2 == 0 ? "normal" : "bold");
    }

    class Sheet extends BottomSheet {
        Sheet() {
            setSnapPoints("75%", "50%", "25%");
            setInitialSnapPoint("50%");
            setHeader(clock);
            setFooter(new SheetTitle("Custom footer"));
            add(
                    new Paragraph("The bottom sheet remains stable and does not unexpectedly re-snap its position, even as the time updates every second and the layout changes."),
                    new Details("Dummy content", new DummyContent()) {{
                        setOpened(true);
                    }}
            );
        }
    }
}
