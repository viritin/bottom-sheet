package org.vaadin.addons.bottomsheet;

import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Composite;
import com.vaadin.flow.component.DetachEvent;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.shared.Registration;
import org.vaadin.firitin.util.ResizeObserver;

import java.util.Objects;

/**
 * A main component, such as a Grid, a chart or a map, with a detail
 * component that adapts to the available space:
 * <ul>
 *     <li>on a wide landscape area, the detail is shown next to the main
 *     component ({@link Mode#SIDE_BY_SIDE})</li>
 *     <li>on a portrait or narrow area, typically a phone, the detail rises
 *     from the bottom in a resizable {@link BottomSheet} over the main
 *     component ({@link Mode#BOTTOM_SHEET})</li>
 * </ul>
 * The mode follows the size of this layout, not the window, and changes when
 * the size changes, e.g. when a tablet is rotated. The detail component keeps
 * its state when moved between the modes.
 * <p>
 * The detail has a header with a title ({@link #setDetailTitle(String)}) and a
 * close button. The header stays visible on top of the detail, in the bottom
 * sheet also when the content scrolls. The user closes the detail with the
 * close button or by swiping the sheet down, see
 * {@link #addDetailDismissListener(ComponentEventListener)}. For a detail that
 * is always there, like the info panel of a map, call
 * {@code setDetailDismissible(false)}. For a Grid and the selected item:
 * <pre>{@code
 * var layout = new ResponsiveDetailLayout(grid, form);
 * layout.closeDetail();
 * grid.asSingleSelect().addValueChangeListener(e -> {
 *     if (e.getValue() == null) {
 *         layout.closeDetail();
 *     } else {
 *         form.setPerson(e.getValue());
 *         layout.setDetailTitle(e.getValue().name());
 *         layout.openDetail();
 *     }
 * });
 * layout.addDetailDismissListener(e -> grid.deselectAll());
 * }</pre>
 * The layout is full size by default.
 * <p>
 * The appearance comes from a stylesheet with low specificity, so plain
 * selectors in the application theme override it. The parts have these class
 * names:
 * <ul>
 *     <li>{@code responsive-detail-layout}: the layout, with the attributes
 *     {@code mode} ({@code side-by-side} or {@code bottom-sheet}) and
 *     {@code detail-position} ({@code start} or {@code end})</li>
 *     <li>{@code responsive-detail-layout-main}: the area of the main
 *     component, which fills it unless it has a size of its own</li>
 *     <li>{@code responsive-detail-layout-side}: the detail area in
 *     side-by-side mode, and {@code responsive-detail-layout-side-content}
 *     the scrolling area in it below the header</li>
 *     <li>{@code responsive-detail-layout-sheet}: the bottom sheet dialog</li>
 *     <li>{@code responsive-detail-layout-header}, with
 *     {@code responsive-detail-layout-title},
 *     {@code responsive-detail-layout-subtitle},
 *     {@code responsive-detail-layout-header-components} and
 *     {@code responsive-detail-layout-close}: the detail header, in the side
 *     area or in the header of the sheet</li>
 * </ul>
 * The CSS custom properties {@code --responsive-detail-layout-detail-width}
 * (also {@link #setDetailWidth(String)}) and {@code --bottom-sheet-padding}
 * tune the side area.
 *
 * @serial exclude
 */
@CssImport("./bottom-sheet/responsive-detail-layout.css")
public class ResponsiveDetailLayout extends Composite<Div> implements HasSize {

    /**
     * How the detail is shown.
     */
    public enum Mode {
        /** The detail is next to the main component. */
        SIDE_BY_SIDE,
        /** The detail is in a bottom sheet over the main component. */
        BOTTOM_SHEET
    }

    /**
     * Which side the detail is on in side-by-side mode.
     */
    public enum DetailPosition {
        /** Before the main component, on the left in left-to-right languages. */
        START,
        /** After the main component, on the right in left-to-right languages. */
        END
    }

    /** The default of {@link #setSideBySideMinWidth(int)}. */
    public static final int DEFAULT_SIDE_BY_SIDE_MIN_WIDTH = 800;

    private final MainArea mainArea = new MainArea();
    private final SideArea sideArea = new SideArea();
    private final DetailHeader header = new DetailHeader();
    private final DetailSheet sheet = new DetailSheet();

    private Component main;
    private Component detail;
    private Mode mode;
    private DetailPosition detailPosition;
    private boolean detailOpen = true;
    private int sideBySideMinWidth = DEFAULT_SIDE_BY_SIDE_MIN_WIDTH;
    private ResizeObserver resizeObserver;
    private final ResizeObserver.SizeChangeListener sizeListener = this::sizeChanged;

    /**
     * Creates an empty layout. Set the content with {@link #setMain(Component)}
     * and {@link #setDetail(Component)}.
     */
    public ResponsiveDetailLayout() {
        getContent().addClassName("responsive-detail-layout");
        getContent().add(mainArea, sideArea, sheet);
        setDetailPosition(DetailPosition.END);
    }

    /**
     * Creates a layout with the given main and detail components.
     *
     * @param main   the main component, sized to fill its area
     * @param detail the detail component
     */
    public ResponsiveDetailLayout(Component main, Component detail) {
        this();
        setMain(main);
        setDetail(detail);
    }

    /**
     * Sets the main component. The stylesheet sizes it to fill its area;
     * a size set on the component itself takes precedence.
     *
     * @param main the main component, or null for none
     */
    public void setMain(Component main) {
        mainArea.removeAll();
        this.main = main;
        if (main != null) {
            mainArea.add(main);
        }
    }

    /**
     * Returns the main component.
     *
     * @return the main component
     */
    public Component getMain() {
        return main;
    }

    /**
     * Sets the detail component, shown next to the main component or in the
     * bottom sheet, below the detail header.
     *
     * @param detail the detail component, or null for none
     */
    public void setDetail(Component detail) {
        if (this.detail != null) {
            this.detail.removeFromParent();
        }
        this.detail = detail;
        placeDetail();
    }

    /**
     * Returns the detail component.
     *
     * @return the detail component
     */
    public Component getDetail() {
        return detail;
    }

    /**
     * Sets the title in the detail header.
     *
     * @param title the title, or null for none
     */
    public void setDetailTitle(String title) {
        header.title.setText(title);
        header.title.setVisible(title != null);
    }

    /**
     * Sets a smaller line of text below the detail title, e.g. a summary.
     *
     * @param subtitle the subtitle, or null for none
     */
    public void setDetailSubtitle(String subtitle) {
        header.subtitle.setText(subtitle);
        header.subtitle.setVisible(subtitle != null);
    }

    /**
     * Sets components to the detail header, after the title and subtitle and
     * before the close button, e.g. actions for the shown item.
     *
     * @param components the components, none to clear
     */
    public void setDetailHeaderComponents(Component... components) {
        header.extra.removeAll();
        header.extra.add(components);
    }

    /**
     * Shows the detail: next to the main component, or by raising the
     * bottom sheet.
     */
    public void openDetail() {
        detailOpen = true;
        placeDetail();
    }

    /**
     * Hides the detail. Dismiss listeners are not notified.
     */
    public void closeDetail() {
        detailOpen = false;
        placeDetail();
    }

    /**
     * Returns true if the detail is shown, or will be shown once the size
     * of the layout is known.
     *
     * @return true if the detail is shown, or will be shown once the size
     * of the layout is known
     */
    public boolean isDetailOpen() {
        return detailOpen;
    }

    /**
     * Sets whether the user can close the detail, with the close button in
     * the header or by swiping the bottom sheet down. Notified to
     * {@link #addDetailDismissListener(ComponentEventListener)}. True by default.
     *
     * @param dismissible true to let the user close the detail
     */
    public void setDetailDismissible(boolean dismissible) {
        sheet.getSheet().setSwipeToDismiss(dismissible);
        header.close.setVisible(dismissible);
    }

    /**
     * Returns true if the user can close the detail.
     *
     * @return true if the user can close the detail
     * @see #setDetailDismissible(boolean)
     */
    public boolean isDetailDismissible() {
        return sheet.getSheet().isSwipeToDismiss();
    }

    /**
     * Sets the width of the detail in side-by-side mode. Default "400px",
     * also settable with the CSS custom property
     * {@code --responsive-detail-layout-detail-width}.
     *
     * @param width a CSS width, e.g. "30%" or "400px", or null for the default
     */
    public void setDetailWidth(String width) {
        if (width == null) {
            getContent().getStyle().remove("--responsive-detail-layout-detail-width");
        } else {
            getContent().getStyle().set("--responsive-detail-layout-detail-width", width);
        }
    }

    /**
     * Sets which side of the main component the detail is on in
     * side-by-side mode. Default {@link DetailPosition#END}.
     *
     * @param position the side of the detail
     */
    public void setDetailPosition(DetailPosition position) {
        detailPosition = Objects.requireNonNull(position);
        getContent().getElement().setAttribute("detail-position", position.name().toLowerCase());
        getContent().addComponentAtIndex(position == DetailPosition.START ? 0 : 1, sideArea);
    }

    /**
     * Returns the side of the detail in side-by-side mode.
     *
     * @return the side of the detail in side-by-side mode
     */
    public DetailPosition getDetailPosition() {
        return detailPosition;
    }

    /**
     * Sets the minimum width of this layout for side-by-side mode; on a
     * narrower or a portrait area the detail is in a bottom sheet.
     *
     * @param minWidth in CSS pixels, default {@value #DEFAULT_SIDE_BY_SIDE_MIN_WIDTH}
     */
    public void setSideBySideMinWidth(int minWidth) {
        sideBySideMinWidth = minWidth;
    }

    /**
     * Returns the minimum width for side-by-side mode, in CSS pixels.
     *
     * @return the minimum width for side-by-side mode, in CSS pixels
     */
    public int getSideBySideMinWidth() {
        return sideBySideMinWidth;
    }

    /**
     * Sets where the bottom sheet snaps, top to bottom. By default "50%" is
     * the only one besides fully expanded, and the sheet opens to it.
     *
     * @param snapPoints CSS lengths, top to bottom
     * @see BottomSheet#setSnapPoints(String...)
     */
    public void setSnapPoints(String... snapPoints) {
        sheet.setSnapPoints(snapPoints);
    }

    /**
     * Sets the snap point the bottom sheet opens to.
     *
     * @param snapPoint one of the snap points, or null to open fully expanded
     * @see BottomSheet#setInitialSnapPoint(String)
     */
    public void setInitialSnapPoint(String snapPoint) {
        sheet.setInitialSnapPoint(snapPoint);
    }

    /**
     * Gets the bottom sheet used in {@link Mode#BOTTOM_SHEET}.
     *
     * @return the bottom sheet, for settings without a shortcut here
     */
    public BottomSheet getSheet() {
        return sheet.getSheet();
    }

    /**
     * Gets how the detail is shown.
     *
     * @return the current mode, null until the size of the layout is known
     */
    public Mode getMode() {
        return mode;
    }

    /**
     * Listens to the mode changing, including the initial mode when the
     * size of the layout is first known. Handy to e.g. hide Grid columns
     * on a phone.
     *
     * @param listener the listener
     * @return a registration for removing the listener
     */
    public Registration addModeChangeListener(ComponentEventListener<ModeChangeEvent> listener) {
        return addListener(ModeChangeEvent.class, listener);
    }

    /**
     * Listens to the user closing the detail, with the close button or by
     * swiping the sheet down.
     *
     * @param listener the listener
     * @return a registration for removing the listener
     */
    public Registration addDetailDismissListener(ComponentEventListener<DetailDismissEvent> listener) {
        return addListener(DetailDismissEvent.class, listener);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        resizeObserver = ResizeObserver.of(attachEvent.getUI());
        resizeObserver.observe(this, sizeListener);
    }

    @Override
    protected void onDetach(DetachEvent detachEvent) {
        resizeObserver.unobserve(this, sizeListener);
        resizeObserver = null;
    }

    private void sizeChanged(ResizeObserver.Dimensions dimensions) {
        Mode newMode = dimensions.width() >= sideBySideMinWidth && dimensions.width() >= dimensions.height()
                ? Mode.SIDE_BY_SIDE
                : Mode.BOTTOM_SHEET;
        setMode(newMode);
    }

    /**
     * Sets the mode, as if the layout was resized. For tests and for
     * applications with their own rules.
     *
     * @param mode the mode
     */
    protected void setMode(Mode mode) {
        if (Objects.equals(this.mode, mode)) {
            return;
        }
        this.mode = mode;
        getContent().getElement().setAttribute("mode", mode.name().toLowerCase().replace('_', '-'));
        placeDetail();
        fireEvent(new ModeChangeEvent(this, mode));
    }

    private void dismissByUser() {
        detailOpen = false;
        placeDetail();
        fireEvent(new DetailDismissEvent(this));
    }

    private void placeDetail() {
        if (mode == Mode.SIDE_BY_SIDE) {
            sheet.close();
            sideArea.show(header, detail);
            sideArea.setVisible(detailOpen && detail != null);
        } else {
            sideArea.setVisible(false);
            if (mode == null) {
                // size not known yet, wait before showing the detail anywhere
                return;
            }
            sheet.show(header, detail);
            if (detailOpen && detail != null) {
                sheet.openNonModal();
            } else {
                sheet.close();
            }
        }
    }

    /**
     * Fired when the detail moves between side-by-side and bottom sheet.
     *
     * @serial exclude
     */
    public static class ModeChangeEvent extends ComponentEvent<ResponsiveDetailLayout> {
        private final Mode mode;

        /**
         * Creates the event.
         *
         * @param source the layout
         * @param mode   the new mode
         */
        public ModeChangeEvent(ResponsiveDetailLayout source, Mode mode) {
            super(source, true);
            this.mode = mode;
        }

        /**
         * Returns the new mode.
         *
         * @return the new mode
         */
        public Mode getMode() {
            return mode;
        }
    }

    /**
     * Fired when the user has closed the detail, with the close button or
     * by swiping the sheet down.
     */
    public static class DetailDismissEvent extends ComponentEvent<ResponsiveDetailLayout> {
        /**
         * Creates the event.
         *
         * @param source the layout
         */
        public DetailDismissEvent(ResponsiveDetailLayout source) {
            super(source, true);
        }
    }

    private static class MainArea extends Div {
        MainArea() {
            addClassName("responsive-detail-layout-main");
        }
    }

    /**
     * The title, subtitle, extra components and the close button. Moves
     * between the side area and the header slot of the sheet.
     */
    private class DetailHeader extends Div {
        private final H2 title = new DetailTitle();
        private final Span subtitle = new DetailSubtitle();
        private final Div extra = new HeaderComponents();
        private final Button close = new CloseButton();

        DetailHeader() {
            addClassName("responsive-detail-layout-header");
            add(new HeaderText(), extra, close);
        }

        private class HeaderText extends Div {
            HeaderText() {
                addClassName("responsive-detail-layout-header-text");
                add(title, subtitle);
            }
        }

        private static class DetailTitle extends H2 {
            DetailTitle() {
                addClassName("responsive-detail-layout-title");
                setVisible(false);
            }
        }

        private static class DetailSubtitle extends Span {
            DetailSubtitle() {
                addClassName("responsive-detail-layout-subtitle");
                setVisible(false);
            }
        }

        private static class HeaderComponents extends Div {
            HeaderComponents() {
                addClassName("responsive-detail-layout-header-components");
            }
        }

        private class CloseButton extends Button {
            CloseButton() {
                super(VaadinIcon.CLOSE.create(), e -> dismissByUser());
                addThemeVariants(ButtonVariant.TERTIARY);
                setAriaLabel("Close");
                addClassName("responsive-detail-layout-close");
            }
        }
    }

    private static class SideArea extends Div {
        private final Div scroller = new Div();

        SideArea() {
            addClassName("responsive-detail-layout-side");
            scroller.addClassName("responsive-detail-layout-side-content");
            setVisible(false);
            add(scroller);
        }

        void show(DetailHeader header, Component detail) {
            if (header.getParent().orElse(null) != this) {
                header.getElement().removeAttribute("slot");
                addComponentAsFirst(header);
            }
            if (detail != null && detail.getParent().orElse(null) != scroller) {
                scroller.add(detail);
            }
        }
    }

    private class DetailSheet extends BottomSheetDialog {
        DetailSheet() {
            addClassName("responsive-detail-layout-sheet");
            getSheet().setNestedScroll(true);
            setSnapPoints("50%");
            setInitialSnapPoint("50%");
            addCloseListener(e -> {
                // a close by the user, not by a mode change or closeDetail()
                if (mode == Mode.BOTTOM_SHEET && detailOpen) {
                    dismissByUser();
                }
            });
        }

        void show(DetailHeader header, Component detail) {
            if (header.getParent().orElse(null) != getSheet()) {
                setHeader(header);
            }
            if (detail != null && detail.getParent().orElse(null) != getSheet()) {
                removeAll();
                add(detail);
            }
        }
    }
}
