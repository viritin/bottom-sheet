package org.vaadin.addons.bottomsheet;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.DomEvent;
import com.vaadin.flow.component.EventData;
import com.vaadin.flow.component.Focusable;
import com.vaadin.flow.component.HasComponents;
import com.vaadin.flow.component.HasStyle;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.dependency.NpmPackage;
import com.vaadin.flow.component.shared.SlotUtils;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.shared.Registration;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * A bottom sheet, a Vaadin wrapper for the
 * <a href="https://github.com/viliket/pure-web-bottom-sheet">pure-web-bottom-sheet</a>
 * web component.
 * <p>
 * The sheet moves with native CSS scroll snapping, so dragging it feels like
 * scrolling. Added to a layout as such, the sheet is always visible and
 * cannot be dismissed (e.g. a sheet over a map). Use {@link #setPopover(boolean)}
 * for a light-dismiss sheet that is shown with {@link #showPopover()}, or
 * {@link BottomSheetDialog} for a modal sheet.
 * <p>
 * Components added with {@link #add(Component...)} go to the scrollable content
 * area; {@link #setHeader(Component...)} and {@link #setFooter(Component...)}
 * stay visible at the top and bottom of the sheet.
 *
 * @serial exclude
 */
@Tag("bottom-sheet")
@NpmPackage(value = "pure-web-bottom-sheet", version = "1.1.1")
@JsModule("./bottom-sheet/bottom-sheet.js")
@CssImport("./bottom-sheet/bottom-sheet.css")
public class BottomSheet extends Component implements HasComponents, HasStyle, Focusable<BottomSheet> {

    /**
     * The state of the sheet, as reported by {@link SnapPositionChangeEvent}.
     */
    public enum SheetState {
        /** Snapped to the bottom (closed or minimized). */
        COLLAPSED,
        /** Snapped to one of the intermediate snap points. */
        PARTIALLY_EXPANDED,
        /** Fully expanded to the sheet's maximum height. */
        EXPANDED;

        static SheetState fromClient(String value) {
            return value == null ? null : valueOf(value.toUpperCase().replace('-', '_'));
        }
    }

    /**
     * How {@link #snapToPoint(int, ScrollBehavior)} moves the sheet.
     */
    public enum ScrollBehavior {
        /** The browser's default. */
        AUTO,
        /** Jumps to the snap point. */
        INSTANT,
        /** Animates to the snap point. */
        SMOOTH;

        String toClient() {
            return name().toLowerCase();
        }
    }

    /**
     * Where the sheet can be dragged with a mouse, see {@link #setMouseDrag(MouseDrag)}.
     */
    public enum MouseDrag {
        /** The header (with the drag handle) and the footer. */
        HEADER_AND_FOOTER(""),
        /** Only the header. */
        HEADER("header"),
        /** Anywhere in the sheet. Prevents selecting text in the sheet with a mouse. */
        SHEET("sheet");

        private final String attributeValue;

        MouseDrag(String attributeValue) {
            this.attributeValue = attributeValue;
        }
    }

    private final List<Element> snapPointElements = new ArrayList<>();
    private List<String> snapPoints = List.of();
    private String initialSnapPoint;

    /**
     * Creates an empty sheet. Add content with {@link #add(Component...)}.
     */
    public BottomSheet() {
        setTabIndex(0);
        setMouseDrag(MouseDrag.HEADER_AND_FOOTER);
    }

    /**
     * Creates a sheet with the given components in its content area.
     *
     * @param components the content
     */
    public BottomSheet(Component... components) {
        this();
        add(components);
    }

    /**
     * Sets the components shown at the top of the sheet, below the drag handle.
     * Replaces the previous header.
     *
     * @param components the header content, none to clear
     */
    public void setHeader(Component... components) {
        SlotUtils.clearSlot(this, "header");
        SlotUtils.addToSlot(this, "header", components);
    }

    /**
     * Sets the components shown at the bottom of the sheet. Replaces the
     * previous footer.
     *
     * @param components the footer content, none to clear
     */
    public void setFooter(Component... components) {
        SlotUtils.clearSlot(this, "footer");
        SlotUtils.addToSlot(this, "footer", components);
    }

    /**
     * Removes the content area components; header, footer and snap points stay.
     */
    @Override
    public void removeAll() {
        getElement().getChildren()
                .filter(child -> !child.hasAttribute("slot"))
                .toList()
                .forEach(Element::removeFromParent);
    }

    /**
     * Sets the positions the sheet snaps to, in addition to the fully
     * expanded position. Give them from top to bottom, e.g.
     * {@code setSnapPoints("75%", "50%", "25%")}. Any CSS length works:
     * {@code %} is relative to the sheet's maximum height, {@code vh} and
     * {@code px} are measured from the bottom of the viewport.
     * <p>
     * A first point of {@code "100%"} is marked as the fully expanded state.
     * <p>
     * With no snap points the sheet only has the fully expanded position
     * (and the closed position with swipe-to-dismiss).
     *
     * @param snapPoints CSS lengths, top to bottom
     */
    public void setSnapPoints(String... snapPoints) {
        snapPointElements.forEach(Element::removeFromParent);
        snapPointElements.clear();
        this.snapPoints = List.copyOf(Arrays.asList(snapPoints));
        if (initialSnapPoint != null && !this.snapPoints.contains(initialSnapPoint)) {
            initialSnapPoint = null;
        }
        for (int i = 0; i < snapPoints.length; i++) {
            Element snap = new Element("div");
            snap.setAttribute("slot", "snap");
            snap.getStyle().set("--snap", snapPoints[i]);
            if (i == 0 && "100%".equals(snapPoints[i].trim())) {
                snap.getClassList().add("top");
            }
            snap.getClassList().set("initial", snapPoints[i].equals(initialSnapPoint));
            snapPointElements.add(snap);
            getElement().insertChild(i, snap);
        }
    }

    /**
     * Gets the snap points, top to bottom.
     *
     * @return the snap points set with {@link #setSnapPoints(String...)}
     */
    public List<String> getSnapPoints() {
        return snapPoints;
    }

    /**
     * Sets the snap point the sheet moves to when it is shown. Without one,
     * the sheet opens fully expanded.
     *
     * @param snapPoint one of the values given to {@link #setSnapPoints(String...)}, or null
     * @throws IllegalArgumentException if the value is not a snap point of this sheet
     */
    public void setInitialSnapPoint(String snapPoint) {
        if (snapPoint != null && !snapPoints.contains(snapPoint)) {
            throw new IllegalArgumentException(
                    "'%s' is not one of the snap points %s".formatted(snapPoint, snapPoints));
        }
        initialSnapPoint = snapPoint;
        for (int i = 0; i < snapPointElements.size(); i++) {
            snapPointElements.get(i).getClassList()
                    .set("initial", snapPoints.get(i).equals(snapPoint));
        }
    }

    /**
     * Gets the snap point the sheet moves to when it is shown.
     *
     * @return the initial snap point, or null if the sheet opens fully expanded
     */
    public String getInitialSnapPoint() {
        return initialSnapPoint;
    }

    /**
     * Moves the sheet to a snap point. Index 0 is the collapsed position,
     * the next ones are the snap points from bottom to top, and the highest
     * is fully expanded; the same numbering as
     * {@link SnapPositionChangeEvent#getSnapIndex()}. With three snap points
     * the fully expanded index is 4, unless the first snap point is "100%".
     *
     * @param index the snap index
     */
    public void snapToPoint(int index) {
        getElement().callJsFunction("snapToPoint", index);
    }

    /**
     * Like {@link #snapToPoint(int)}, with the given scroll behavior.
     *
     * @param index    the snap index
     * @param behavior how to move there
     */
    public void snapToPoint(int index, ScrollBehavior behavior) {
        getElement().executeJs("this.snapToPoint($0, {behavior: $1})", index, behavior.toClient());
    }

    /**
     * Limits the sheet's maximum height to its content. Has no effect with
     * nested scroll.
     *
     * @param contentHeight true to follow the height of the content
     */
    public void setContentHeight(boolean contentHeight) {
        getElement().setAttribute("content-height", contentHeight);
    }

    /**
     * Returns true if the maximum height follows the content.
     *
     * @return true if the maximum height follows the content
     * @see #setContentHeight(boolean)
     */
    public boolean isContentHeight() {
        return getElement().hasAttribute("content-height");
    }

    /**
     * Makes the content area scroll independently of the sheet's snap
     * position, keeping header and footer in place.
     *
     * @param nestedScroll true to scroll the content area separately
     */
    public void setNestedScroll(boolean nestedScroll) {
        getElement().setAttribute("nested-scroll", nestedScroll);
    }

    /**
     * Returns true if the content area scrolls separately.
     *
     * @return true if the content area scrolls separately
     * @see #setNestedScroll(boolean)
     */
    public boolean isNestedScroll() {
        return getElement().hasAttribute("nested-scroll");
    }

    /**
     * Avoids reflows while the sheet resizes in nested scroll mode.
     * Experimental in the web component.
     *
     * @param optimization true to enable the optimization
     */
    public void setNestedScrollOptimization(boolean optimization) {
        getElement().setAttribute("nested-scroll-optimization", optimization);
    }

    /**
     * Returns true if the nested scroll resize optimization is enabled.
     *
     * @return true if the nested scroll resize optimization is enabled
     * @see #setNestedScrollOptimization(boolean)
     */
    public boolean isNestedScrollOptimization() {
        return getElement().hasAttribute("nested-scroll-optimization");
    }

    /**
     * With nested scroll, the content scrolls only once the sheet is fully
     * expanded.
     *
     * @param expandToScroll true to scroll the content only when fully expanded
     */
    public void setExpandToScroll(boolean expandToScroll) {
        getElement().setAttribute("expand-to-scroll", expandToScroll);
    }

    /**
     * Returns true if the content scrolls only when the sheet is fully expanded.
     *
     * @return true if the content scrolls only when the sheet is fully expanded
     * @see #setExpandToScroll(boolean)
     */
    public boolean isExpandToScroll() {
        return getElement().hasAttribute("expand-to-scroll");
    }

    /**
     * Sets where the sheet can be resized by dragging it with a mouse. Touch
     * always drags the sheet, as it scrolls natively; with a mouse the sheet
     * otherwise only moves with the wheel or trackpad.
     * <p>
     * The default is {@link MouseDrag#HEADER_AND_FOOTER}. Content components
     * there still get their clicks, a drag starts after 10px of movement.
     * <p>
     * Implemented by this add-on, as in
     * <a href="https://github.com/viliket/pure-web-bottom-sheet/pull/18">pure-web-bottom-sheet#18</a>.
     * In Safari the sheet snaps without animation after a drag.
     *
     * @param mouseDrag where to allow dragging, or null to disable mouse dragging
     */
    public void setMouseDrag(MouseDrag mouseDrag) {
        if (mouseDrag == null) {
            getElement().removeAttribute("mouse-drag");
        } else {
            getElement().setAttribute("mouse-drag", mouseDrag.attributeValue);
        }
    }

    /**
     * Gets where the sheet can be dragged with a mouse.
     *
     * @return where the sheet can be dragged with a mouse, null if nowhere
     */
    public MouseDrag getMouseDrag() {
        String value = getElement().getAttribute("mouse-drag");
        if (value == null) {
            return null;
        }
        for (MouseDrag mouseDrag : MouseDrag.values()) {
            if (mouseDrag.attributeValue.equals(value)) {
                return mouseDrag;
            }
        }
        return MouseDrag.HEADER_AND_FOOTER;
    }

    /**
     * Lets the user close the sheet by swiping it down. Works in a
     * {@link BottomSheetDialog} and in popover mode.
     *
     * @param swipeToDismiss true to close the sheet when swiped down
     */
    public void setSwipeToDismiss(boolean swipeToDismiss) {
        getElement().setAttribute("swipe-to-dismiss", swipeToDismiss);
    }

    /**
     * Returns true if the sheet closes when swiped down.
     *
     * @return true if the sheet closes when swiped down
     * @see #setSwipeToDismiss(boolean)
     */
    public boolean isSwipeToDismiss() {
        return getElement().hasAttribute("swipe-to-dismiss");
    }

    /**
     * Sets the maximum height of the sheet, e.g. "50dvh". The default is the
     * viewport height minus 24px.
     *
     * @param maxHeight a CSS length, or null for the default
     */
    public void setSheetMaxHeight(String maxHeight) {
        getStyle().set("--sheet-max-height", maxHeight);
    }

    /**
     * Sets the background of the sheet.
     *
     * @param background a CSS background, or null for the theme's background color
     */
    public void setSheetBackground(String background) {
        getStyle().set("--sheet-background", background);
    }

    /**
     * Sets the radius of the sheet's top corners.
     *
     * @param borderRadius a CSS length, or null for the default 12px
     */
    public void setSheetBorderRadius(String borderRadius) {
        getStyle().set("--sheet-border-radius", borderRadius);
    }

    /**
     * Turns the sheet into a popover: hidden until {@link #showPopover()},
     * closed by clicking outside, Escape, or (with swipe-to-dismiss) swiping
     * down. The sheet must be attached, e.g. added to the view.
     *
     * @param popover true for popover mode
     */
    public void setPopover(boolean popover) {
        if (popover) {
            getElement().setAttribute("popover", "auto");
        } else {
            getElement().removeAttribute("popover");
        }
    }

    /**
     * Returns true if the sheet is in popover mode.
     *
     * @return true if the sheet is in popover mode
     * @see #setPopover(boolean)
     */
    public boolean isPopover() {
        return getElement().hasAttribute("popover");
    }

    /**
     * Shows the sheet in popover mode.
     */
    public void showPopover() {
        requirePopover();
        getElement().executeJs("if (!this.matches(':popover-open')) this.showPopover()");
    }

    /**
     * Hides the sheet in popover mode.
     */
    public void hidePopover() {
        requirePopover();
        getElement().executeJs("if (this.matches(':popover-open')) this.hidePopover()");
    }

    private void requirePopover() {
        if (!isPopover()) {
            throw new IllegalStateException("Call setPopover(true) first");
        }
    }

    /**
     * Listens to the sheet moving to another snap point.
     *
     * @param listener the listener
     * @return a registration for removing the listener
     */
    public Registration addSnapPositionChangeListener(ComponentEventListener<SnapPositionChangeEvent> listener) {
        return addListener(SnapPositionChangeEvent.class, listener);
    }

    /**
     * Listens to the popover being shown or hidden, by the user or the server.
     *
     * @param listener the listener
     * @return a registration for removing the listener
     */
    public Registration addPopoverToggleListener(ComponentEventListener<PopoverToggleEvent> listener) {
        return addListener(PopoverToggleEvent.class, listener);
    }

    /**
     * Fired when the sheet has moved to another snap point.
     *
     * @serial exclude
     */
    @DomEvent(value = "snap-position-change", filter = "event.target === element")
    public static class SnapPositionChangeEvent extends ComponentEvent<BottomSheet> {
        private final int snapIndex;
        private final SheetState sheetState;

        /**
         * Creates the event, with the data from the browser.
         *
         * @param source     the sheet
         * @param fromClient true if the event originated from the browser
         * @param snapIndex  the snap index
         * @param sheetState the state, as the web component reports it
         */
        public SnapPositionChangeEvent(BottomSheet source, boolean fromClient,
                                       @EventData("event.detail.snapIndex") int snapIndex,
                                       @EventData("event.detail.sheetState") String sheetState) {
            super(source, fromClient);
            this.snapIndex = snapIndex;
            this.sheetState = SheetState.fromClient(sheetState);
        }

        /**
         * Gets the snap point the sheet is at.
         *
         * @return the snap index, 0 is collapsed, see {@link BottomSheet#snapToPoint(int)}
         */
        public int getSnapIndex() {
            return snapIndex;
        }

        /**
         * Returns whether the sheet is collapsed, partially or fully expanded.
         *
         * @return whether the sheet is collapsed, partially or fully expanded
         */
        public SheetState getSheetState() {
            return sheetState;
        }
    }

    /**
     * Fired when a popover mode sheet is shown or hidden.
     *
     * @serial exclude
     */
    @DomEvent(value = "toggle", filter = "event.target === element")
    public static class PopoverToggleEvent extends ComponentEvent<BottomSheet> {
        private final boolean open;

        /**
         * Creates the event, with the data from the browser.
         *
         * @param source     the sheet
         * @param fromClient true if the event originated from the browser
         * @param newState   "open" or "closed"
         */
        public PopoverToggleEvent(BottomSheet source, boolean fromClient,
                                  @EventData("event.newState") String newState) {
            super(source, fromClient);
            this.open = Objects.equals("open", newState);
        }

        /**
         * Returns true if the popover was shown, false if hidden.
         *
         * @return true if the popover was shown, false if hidden
         */
        public boolean isOpen() {
            return open;
        }
    }
}
