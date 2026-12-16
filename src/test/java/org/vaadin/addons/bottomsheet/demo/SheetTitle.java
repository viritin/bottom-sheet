package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.dom.Style;

/**
 * A centered title for sheet headers and footers, like in the web component's examples.
 */
public class SheetTitle extends H2 {

    public SheetTitle(String text) {
        super(text);
        getStyle().setMargin("0.5em 0").setTextAlign(Style.TextAlign.CENTER);
    }
}
