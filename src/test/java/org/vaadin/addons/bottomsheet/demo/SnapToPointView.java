package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Code;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.vaadin.addons.bottomsheet.BottomSheet;
import org.vaadin.addons.bottomsheet.BottomSheet.ScrollBehavior;

/**
 * Moves the sheet from the server with snapToPoint().
 */
@Route("snap-to-point")
@RouteAlias(value = "app/snap-to-point", layout = DemoAppLayout.class)
public class SnapToPointView extends VerticalLayout {

    private final Select<ScrollBehavior> behavior = new Select<>("Scroll behavior", e -> {}, ScrollBehavior.values());
    private final Code currentState = new Code("unknown");
    private final Sheet sheet = new Sheet();

    public SnapToPointView() {
        behavior.setValue(ScrollBehavior.AUTO);
        currentState.setId("current-state");
        add(new H1("Programmatic snapping with snapToPoint()"));
        add(new Paragraph("Index 0 is collapsed and the highest index is fully expanded. With three snap points, the fully expanded index is 4."));
        add(behavior);
        add(new Paragraph(new Text("Current state: "), currentState));
        add(new DummyContent());
        add(sheet);
    }

    class Sheet extends BottomSheet {
        Sheet() {
            setSnapPoints("75%", "50%", "25%");
            setInitialSnapPoint("50%");
            setHeader(new SheetTitle("snapToPoint example"));
            setFooter(new SnapButtons());
            add(new Paragraph("Use the buttons in the footer to move the sheet to a snap point."));
            add(new DummyContent());
            addSnapPositionChangeListener(e -> currentState.setText(
                    "snapIndex=%d state=%s".formatted(e.getSnapIndex(), e.getSheetState())));
        }

        class SnapButtons extends HorizontalLayout {
            SnapButtons() {
                String[] titles = {"25%", "50%", "75%", "fully expanded"};
                for (int i = 1; i <= 4; i++) {
                    int index = i;
                    Button button = new Button(String.valueOf(index), e -> snapToPoint(index, behavior.getValue()));
                    button.setTooltipText(titles[i - 1]);
                    add(button);
                }
                setWidthFull();
                setJustifyContentMode(FlexComponent.JustifyContentMode.CENTER);
                setPadding(true);
            }
        }
    }
}
