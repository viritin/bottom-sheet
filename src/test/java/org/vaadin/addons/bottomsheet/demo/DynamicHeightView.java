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
 * A modal sheet whose height follows its content, which can be added and
 * removed while the sheet is open.
 */
@Route("dynamic-height")
@RouteAlias(value = "app/dynamic-height", layout = DemoAppLayout.class)
public class DynamicHeightView extends VerticalLayout {

    public DynamicHeightView() {
        add(new H1("Modal bottom sheet with dynamic height"));
        add(new Paragraph("This sheet uses content-height: its maximum height follows its content. Add or remove content while it is open."));
        add(new Button("Open sheet", e -> new Sheet().open()));
        add(new DummyContent());
    }

    static class Sheet extends BottomSheetDialog {
        private final VerticalLayout blocks = new VerticalLayout();
        private int count;

        Sheet() {
            getSheet().setContentHeight(true);
            setSnapPoints("100%", "75%", "50%", "25%");
            setInitialSnapPoint("50%");
            setHeader(new SheetTitle("Dynamic height"));
            setFooter(new HorizontalLayout(
                    new Button("Add content", e -> addBlock()),
                    new Button("Remove content", e -> removeBlock())
            ));
            add(blocks);
            addBlock();
        }

        private void addBlock() {
            count++;
            blocks.add(new Paragraph("Content block " + count + ". Lorem ipsum dolor sit amet, consectetur adipiscing elit."));
        }

        private void removeBlock() {
            if (blocks.getComponentCount() > 0) {
                blocks.remove(blocks.getComponentAt(blocks.getComponentCount() - 1));
            }
        }
    }
}
