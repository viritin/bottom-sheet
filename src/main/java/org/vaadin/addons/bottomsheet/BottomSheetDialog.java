package org.vaadin.addons.bottomsheet;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.HasStyle;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.component.dependency.NpmPackage;
import com.vaadin.flow.dom.Element;
import com.vaadin.flow.shared.Registration;

/**
 * A bottom sheet in a native {@code <dialog>}: hidden until opened, closed by
 * clicking the backdrop, pressing Escape or swiping the sheet down.
 * <p>
 * Like Vaadin's Dialog, it attaches itself to the UI when opened without a
 * parent, and detaches after closing.
 * <p>
 * Common sheet settings have shortcuts here; {@link #getSheet()} gives the
 * rest. Swipe-to-dismiss is on by default.
 *
 * @serial exclude
 */
@Tag("bottom-sheet-dialog-manager")
@NpmPackage(value = "pure-web-bottom-sheet", version = "1.1.1")
@JsModule("./bottom-sheet/bottom-sheet.js")
public class BottomSheetDialog extends Component implements HasStyle {

    // The close transition of the dialog lasts 0.5s, detach after it.
    private static final int DETACH_DELAY_MS = 600;

    private final Element dialog = new Element("dialog");
    private final BottomSheet sheet = new BottomSheet();
    private boolean opened;
    private boolean autoAttached;

    /**
     * Creates an empty, closed dialog. Add content with {@link #add(Component...)}.
     */
    public BottomSheetDialog() {
        getElement().appendChild(dialog);
        dialog.appendChild(sheet.getElement());
        sheet.setSwipeToDismiss(true);

        dialog.addEventListener("close", e -> {
            if (opened) {
                opened = false;
                fireEvent(new CloseEvent(this, true));
            }
            if (autoAttached) {
                // let the close transition finish before detaching
                dialog.executeJs("setTimeout(() => this.dispatchEvent(new CustomEvent('bottom-sheet-detach')), $0)",
                        DETACH_DELAY_MS);
            }
        });
        dialog.addEventListener("bottom-sheet-detach", e -> {
            if (!opened && autoAttached) {
                autoAttached = false;
                getElement().removeFromParent();
            }
        });
    }

    /**
     * Creates a dialog with the given components in the sheet's content area.
     *
     * @param components the content
     */
    public BottomSheetDialog(Component... components) {
        this();
        add(components);
    }

    /**
     * Gets the sheet inside the dialog.
     *
     * @return the sheet, for settings without a shortcut here
     */
    public BottomSheet getSheet() {
        return sheet;
    }

    /**
     * Opens the sheet as a modal: the rest of the page is inert and dimmed
     * until the sheet is closed.
     */
    public void open() {
        show(true);
    }

    /**
     * Opens the sheet without blocking the rest of the page. The focus stays
     * where it was, so e.g. the on-screen keyboard does not pop up.
     */
    public void openNonModal() {
        show(false);
    }

    private void show(boolean modal) {
        if (getElement().getParent() == null) {
            UI ui = UI.getCurrentOrThrow();
            ui.add(this);
            autoAttached = true;
        }
        opened = true;
        if (modal) {
            dialog.executeJs("if (!this.open) this.showModal()");
        } else {
            // show() would focus the sheet, keep the focus on the page instead
            dialog.executeJs("""
                    if (!this.open) {
                      const focused = document.activeElement;
                      this.show();
                      if (focused && focused !== document.body) {
                        focused.focus({preventScroll: true});
                      } else {
                        document.activeElement?.blur();
                      }
                    }""");
        }
    }

    /**
     * Closes the sheet. Close listeners are notified when the browser has
     * closed it.
     */
    public void close() {
        dialog.executeJs("this.close()");
    }

    /**
     * Tells whether the sheet is open. Updated when the browser reports the
     * sheet closed, not yet by {@link #close()}.
     *
     * @return true if the sheet is open, or opening
     */
    public boolean isOpened() {
        return opened;
    }

    /**
     * Listens to the sheet closing, by the user or by {@link #close()}.
     *
     * @param listener the listener
     * @return a registration for removing the listener
     */
    public Registration addCloseListener(ComponentEventListener<CloseEvent> listener) {
        return addListener(CloseEvent.class, listener);
    }

    /**
     * Adds components to the content area of the sheet.
     *
     * @param components the components to add
     */
    public void add(Component... components) {
        sheet.add(components);
    }

    /**
     * Removes components from the content area of the sheet.
     *
     * @param components the components to remove
     */
    public void remove(Component... components) {
        sheet.remove(components);
    }

    /**
     * Removes the content area components; header, footer and snap points stay.
     */
    public void removeAll() {
        sheet.removeAll();
    }

    /**
     * Sets the components shown at the top of the sheet, below the drag handle.
     *
     * @param components the header content, none to clear
     * @see BottomSheet#setHeader(Component...)
     */
    public void setHeader(Component... components) {
        sheet.setHeader(components);
    }

    /**
     * Sets the components shown at the bottom of the sheet.
     *
     * @param components the footer content, none to clear
     * @see BottomSheet#setFooter(Component...)
     */
    public void setFooter(Component... components) {
        sheet.setFooter(components);
    }

    /**
     * Sets the positions the sheet snaps to, top to bottom.
     *
     * @param snapPoints CSS lengths, top to bottom
     * @see BottomSheet#setSnapPoints(String...)
     */
    public void setSnapPoints(String... snapPoints) {
        sheet.setSnapPoints(snapPoints);
    }

    /**
     * Sets the snap point the sheet opens to.
     *
     * @param snapPoint one of the snap points, or null to open fully expanded
     * @see BottomSheet#setInitialSnapPoint(String)
     */
    public void setInitialSnapPoint(String snapPoint) {
        sheet.setInitialSnapPoint(snapPoint);
    }

    /**
     * Sets the maximum height of the sheet.
     *
     * @param maxHeight a CSS length, or null for the default
     * @see BottomSheet#setSheetMaxHeight(String)
     */
    public void setSheetMaxHeight(String maxHeight) {
        sheet.setSheetMaxHeight(maxHeight);
    }

    /**
     * Fired when the sheet has closed.
     */
    public static class CloseEvent extends ComponentEvent<BottomSheetDialog> {
        /**
         * Creates the event.
         *
         * @param source     the dialog
         * @param fromClient true if the event originated from the browser
         */
        public CloseEvent(BottomSheetDialog source, boolean fromClient) {
            super(source, fromClient);
        }
    }
}
