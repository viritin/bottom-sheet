package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;

/**
 * Lorem ipsum to make the page and the sheets scrollable.
 */
public class DummyContent extends Div {

    private static final String LOREM = """
            Lorem ipsum dolor sit amet, consectetur adipiscing elit. Duis eget nisi ut \
            velit fermentum ornare. Ut ullamcorper mi id orci malesuada, sed fringilla \
            orci pharetra. Sed nec iaculis felis. Sed in auctor enim. Aenean rhoncus, \
            nulla nec finibus auctor, lacus magna placerat arcu, pellentesque \
            consectetur lacus lectus ut quam. Donec eget suscipit ligula. Mauris vel \
            bibendum sapien. Praesent varius magna lacinia sapien facilisis tristique.""";

    public DummyContent() {
        add(new H3("Dummy text to make the content scrollable"));
        for (int i = 0; i < 6; i++) {
            add(new Paragraph(LOREM));
        }
    }
}
