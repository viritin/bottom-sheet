package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.sidenav.SideNav;
import com.vaadin.flow.component.sidenav.SideNavItem;
import com.vaadin.flow.dom.Style;

/**
 * The demos inside an AppLayout with a menu, to check that the sheets work
 * in a typical application shell. The same views without it are at the
 * root paths.
 */
public class DemoAppLayout extends AppLayout {

    public DemoAppLayout() {
        addToNavbar(new DrawerToggle(), new Title());
        addToDrawer(new DemoNav());
    }

    static class Title extends Span {
        Title() {
            super("Bottom sheet demos");
            getStyle().setFontSize("1.125rem").setFontWeight(Style.FontWeight.BOLD);
        }
    }

    static class DemoNav extends SideNav {
        DemoNav() {
            Demos.ALL.forEach(demo -> addItem(new SideNavItem(demo.title(), demo.appPath())));
            getStyle().setPadding("var(--vaadin-padding-s, 0.5rem)").setBoxSizing(Style.BoxSizing.BORDER_BOX);
        }
    }
}
