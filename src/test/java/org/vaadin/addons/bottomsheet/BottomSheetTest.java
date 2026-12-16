package org.vaadin.addons.bottomsheet;

import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.dom.Element;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BottomSheetTest {

    private static List<Element> snapElements(BottomSheet sheet) {
        return sheet.getElement().getChildren()
                .filter(e -> "snap".equals(e.getAttribute("slot")))
                .toList();
    }

    @Test
    void snapPointsAreSlottedDivsInGivenOrder() {
        BottomSheet sheet = new BottomSheet(new Paragraph("content"));
        sheet.setSnapPoints("75%", "50%", "25%");

        List<Element> snaps = snapElements(sheet);
        assertEquals(3, snaps.size());
        assertEquals("75%", snaps.get(0).getStyle().get("--snap"));
        assertEquals("25%", snaps.get(2).getStyle().get("--snap"));
        assertEquals(List.of("75%", "50%", "25%"), sheet.getSnapPoints());
    }

    @Test
    void initialSnapPointGetsClass() {
        BottomSheet sheet = new BottomSheet();
        sheet.setSnapPoints("75%", "50%");
        sheet.setInitialSnapPoint("50%");

        List<Element> snaps = snapElements(sheet);
        assertFalse(snaps.get(0).getClassList().contains("initial"));
        assertTrue(snaps.get(1).getClassList().contains("initial"));

        // kept when snap points are replaced, if still present
        sheet.setSnapPoints("100%", "50%");
        snaps = snapElements(sheet);
        assertTrue(snaps.get(0).getClassList().contains("top"));
        assertTrue(snaps.get(1).getClassList().contains("initial"));

        sheet.setSnapPoints("30%");
        assertNull(sheet.getInitialSnapPoint());
    }

    @Test
    void unknownInitialSnapPointIsRejected() {
        BottomSheet sheet = new BottomSheet();
        sheet.setSnapPoints("50%");
        assertThrows(IllegalArgumentException.class, () -> sheet.setInitialSnapPoint("40%"));
    }

    @Test
    void removeAllKeepsSlottedContent() {
        BottomSheet sheet = new BottomSheet(new Paragraph("content"));
        sheet.setSnapPoints("50%");
        sheet.setHeader(new Span("header"));
        sheet.setFooter(new Span("footer"));

        sheet.removeAll();

        assertEquals(3, sheet.getElement().getChildCount());
        sheet.setHeader();
        assertEquals(2, sheet.getElement().getChildCount());
    }

    @Test
    void booleanSettingsAreAttributes() {
        BottomSheet sheet = new BottomSheet();
        sheet.setNestedScroll(true);
        sheet.setSwipeToDismiss(true);
        sheet.setPopover(true);
        assertTrue(sheet.getElement().hasAttribute("nested-scroll"));
        assertEquals("auto", sheet.getElement().getAttribute("popover"));
        assertEquals("0", sheet.getElement().getAttribute("tabindex"));

        sheet.setNestedScroll(false);
        assertFalse(sheet.isNestedScroll());
        assertTrue(sheet.isSwipeToDismiss());
    }

    @Test
    void dialogWrapsSheetInNativeDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(new Paragraph("content"));
        Element nativeDialog = dialog.getElement().getChild(0);
        assertEquals("dialog", nativeDialog.getTag());
        assertEquals(dialog.getSheet().getElement(), nativeDialog.getChild(0));
        assertTrue(dialog.getSheet().isSwipeToDismiss());
        assertFalse(dialog.isOpened());
    }

    @Test
    void mouseDragDefaultsToHeaderAndFooter() {
        BottomSheet sheet = new BottomSheet();
        assertEquals(BottomSheet.MouseDrag.HEADER_AND_FOOTER, sheet.getMouseDrag());
        assertEquals("", sheet.getElement().getAttribute("mouse-drag"));

        sheet.setMouseDrag(BottomSheet.MouseDrag.SHEET);
        assertEquals("sheet", sheet.getElement().getAttribute("mouse-drag"));

        sheet.setMouseDrag(null);
        assertFalse(sheet.getElement().hasAttribute("mouse-drag"));
        assertNull(sheet.getMouseDrag());
    }

    @Test
    void popoverMethodsRequirePopoverMode() {
        BottomSheet sheet = new BottomSheet();
        assertThrows(IllegalStateException.class, sheet::showPopover);
    }
}
