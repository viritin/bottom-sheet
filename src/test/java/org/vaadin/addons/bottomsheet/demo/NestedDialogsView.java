package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.vaadin.addons.bottomsheet.BottomSheetDialog;

/**
 * Bottom sheets opened on top of each other.
 */
@Route("nested-dialogs")
@RouteAlias(value = "app/nested-dialogs", layout = DemoAppLayout.class)
public class NestedDialogsView extends VerticalLayout {

    public NestedDialogsView() {
        add(new H1("Nested dialogs"));
        add(new Paragraph("Multiple nested bottom sheets."));
        add(new HorizontalLayout(
                new Button("Open sheet as modal", e -> new LevelSheet(1).open()),
                new Button("Open sheet as non-modal", e -> new LevelSheet(1).openNonModal())
        ));
        add(new DummyContent());
    }

    static class LevelSheet extends BottomSheetDialog {
        private static final int LEVELS = 4;

        LevelSheet(int level) {
            getSheet().setNestedScroll(true);
            // like in the original example, the second level only scrolls when expanded
            getSheet().setExpandToScroll(level == 2);
            setSnapPoints("50%");
            setInitialSnapPoint("50%");
            setHeader(new SheetTitle("Sheet " + level));
            if (level < LEVELS) {
                add(new Button("Open modal " + (level + 1), e -> new LevelSheet(level + 1).open()));
            }
            add(new Button("Close this modal", e -> close()));
            add(new DummyContent());
        }
    }
}
