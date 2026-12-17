package org.vaadin.addons.bottomsheet;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Paragraph;
import org.vaadin.addons.bottomsheet.ResponsiveDetailLayout.Mode;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ResponsiveDetailLayoutTest {

    @Test
    void detailMovesBetweenSideAndSheet() {
        Paragraph detail = new Paragraph("detail");
        ResponsiveDetailLayout layout = new ResponsiveDetailLayout(new Div(), detail);
        List<Mode> modes = new ArrayList<>();
        layout.addModeChangeListener(e -> modes.add(e.getMode()));

        // not placed until the size is known
        assertTrue(detail.getParent().isEmpty());

        layout.setMode(Mode.SIDE_BY_SIDE);
        assertTrue(sideArea(detail).isVisible());
        assertNotEquals(layout.getSheet(), detail.getParent().orElseThrow());

        layout.setMode(Mode.BOTTOM_SHEET);
        assertEquals(layout.getSheet(), detail.getParent().orElseThrow());

        layout.setMode(Mode.BOTTOM_SHEET);
        assertEquals(List.of(Mode.SIDE_BY_SIDE, Mode.BOTTOM_SHEET), modes);
    }

    @Test
    void closedDetailIsHiddenInSideMode() {
        Paragraph detail = new Paragraph("detail");
        ResponsiveDetailLayout layout = new ResponsiveDetailLayout(new Div(), detail);
        layout.closeDetail();
        layout.setMode(Mode.SIDE_BY_SIDE);
        assertFalse(sideArea(detail).isVisible());

        layout.openDetail();
        assertTrue(sideArea(detail).isVisible());
        assertTrue(layout.isDetailOpen());
    }

    @Test
    void headerMovesWithDetail() {
        Paragraph detail = new Paragraph("detail");
        ResponsiveDetailLayout layout = new ResponsiveDetailLayout(new Div(), detail);
        layout.setDetailTitle("Title");
        layout.setMode(Mode.BOTTOM_SHEET);
        assertTrue(layout.getSheet().getElement().getChildren()
                .anyMatch(e -> "header".equals(e.getAttribute("slot")) && e.getClassList().contains("responsive-detail-layout-header")));

        layout.setMode(Mode.SIDE_BY_SIDE);
        assertTrue(layout.getSheet().getElement().getChildren().noneMatch(e -> e.getClassList().contains("responsive-detail-layout-header")));
        assertTrue(sideArea(detail).getElement().getChildren()
                .anyMatch(e -> e.getClassList().contains("responsive-detail-layout-header") && !e.hasAttribute("slot")));
    }

    @Test
    void detailPositionStartPutsSideAreaFirst() {
        Div main = new Div();
        Paragraph detail = new Paragraph("detail");
        ResponsiveDetailLayout layout = new ResponsiveDetailLayout(main, detail);
        layout.setMode(Mode.SIDE_BY_SIDE);
        layout.setDetailPosition(ResponsiveDetailLayout.DetailPosition.START);
        assertEquals(sideArea(detail).getElement(), layout.getElement().getChild(0));
    }

    /** The side area: detail is in its scroller. */
    private static Component sideArea(Paragraph detail) {
        return detail.getParent().orElseThrow().getParent().orElseThrow();
    }

    @Test
    void sizesComeFromTheStylesheetNotInlineStyles() {
        Div main = new Div();
        ResponsiveDetailLayout layout = new ResponsiveDetailLayout(main, new Div());
        assertNull(main.getWidth());
        assertNull(main.getHeight());
        assertNull(layout.getWidth());
        assertNull(layout.getHeight());

        layout.setDetailWidth("30%");
        assertEquals("30%", layout.getElement().getStyle().get("--responsive-detail-layout-detail-width"));
        layout.setDetailPosition(ResponsiveDetailLayout.DetailPosition.START);
        assertEquals("start", layout.getElement().getAttribute("detail-position"));
    }
}
