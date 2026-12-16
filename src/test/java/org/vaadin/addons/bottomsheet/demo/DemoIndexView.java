package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

/**
 * Lists the demos, Java versions of the pure-web-bottom-sheet examples and
 * the higher level layout.
 */
@Route("")
public class DemoIndexView extends VerticalLayout {

    public DemoIndexView() {
        add(new H1("Bottom sheet examples"));
        add(new Paragraph("Vaadin versions of the pure-web-bottom-sheet examples, as plain pages:"));
        add(new DemoList());
        add(new Paragraph(new Anchor(Demos.ALL.getFirst().appPath(), "The same demos inside an AppLayout with a menu")));
    }

    static class DemoList extends UnorderedList {
        DemoList() {
            Demos.ALL.forEach(demo -> add(new ListItem(new RouterLink(demo.title(), demo.view()))));
        }
    }
}
