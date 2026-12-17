package org.vaadin.addons.bottomsheet.it;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Mouse;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import org.vaadin.addons.bottomsheet.demo.Demos;
import in.virit.mopo.Mopo;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Browser tests against the demo views. Headed by default, run with
 * -Dheadless=true for CI.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class BottomSheetIT {

    @Value("${local.server.port}")
    private int port;

    static Playwright playwright = Playwright.create();

    private Browser browser;
    private Page page;
    private Mopo mopo;

    @BeforeEach
    public void setup() {
        browser = playwright.chromium()
                .launch(new BrowserType.LaunchOptions()
                        .setHeadless(Boolean.getBoolean("headless"))
                );
        page = browser.newPage();
        page.setDefaultTimeout(10000); // die faster if needed
        mopo = new Mopo(page);
    }

    @AfterEach
    public void closePlaywright() {
        page.close();
        browser.close();
    }

    private void open(String view) {
        open(view, "h1");
    }

    private void open(String view, String readySelector) {
        page.navigate("http://localhost:" + port + "/" + view);
        // the first visit in dev mode may wait for the frontend build
        page.locator(readySelector).waitFor(new Locator.WaitForOptions().setTimeout(60000));
        mopo.waitForConnectionToSettle();
    }

    /**
     * Waits for the open transition of the dialog sheet. Clicking while the
     * sheet moves can scroll the sheet itself, which may swipe-dismiss it.
     */
    private void waitForSheetDialogOpen() {
        page.waitForFunction("""
                () => {
                  const d = document.querySelector('bottom-sheet-dialog-manager dialog[open]');
                  return d && getComputedStyle(d).getPropertyValue('translate') === '0px';
                }""");
    }

    @Test
    public void smokeTestAllTestUIs() {
        String rootUrl = "http://localhost:" + port + "/";
        mopo.getViewsReportedByDevMode(browser, rootUrl).forEach(viewName -> {
            page.navigate(rootUrl + viewName);
            mopo.assertNoJsErrors();
            System.out.println("Checked %s and it contained no JS errors.".formatted(viewName));
        });
    }

    @Test
    public void smokeTestAppLayoutViews() {
        Demos.ALL.forEach(demo -> {
            open(demo.appPath(), "vaadin-side-nav-item[current]");
            assertThat(page.locator("vaadin-side-nav-item[current]")).hasAttribute("path", demo.appPath());
            mopo.assertNoJsErrors();
        });
    }

    @Test
    public void elementsAreRegistered() {
        open("non-dismissible");
        assertThat(page.locator("bottom-sheet")).isVisible();
        assertThat(page.locator("bottom-sheet").getByText("Custom header")).isVisible();
        Object defined = page.evaluate("() => !!customElements.get('bottom-sheet') && !!customElements.get('bottom-sheet-dialog-manager')");
        assertEquals(Boolean.TRUE, defined);
    }

    @Test
    public void modalOpensAndClosesFromServer() {
        open("dialog");
        page.locator("vaadin-button", new Page.LocatorOptions().setHasText("Open sheet")).first().click();
        Locator dialog = page.locator("bottom-sheet-dialog-manager dialog");
        assertThat(dialog).hasAttribute("open", "");
        waitForSheetDialogOpen();
        assertThat(page.locator("dialog bottom-sheet").getByText("Custom header")).isVisible();

        page.locator("vaadin-button", new Page.LocatorOptions().setHasText("Close from the server")).click();
        assertThat(page.locator("vaadin-notification-card").getByText("Sheet closed")).isVisible();
        // auto attached dialog is removed after the close transition
        assertThat(page.locator("bottom-sheet-dialog-manager")).hasCount(0);
    }

    @Test
    public void escapeClosesModalAndNotifiesServer() {
        open("dialog");
        page.locator("vaadin-button", new Page.LocatorOptions().setHasText("Open sheet")).first().click();
        assertThat(page.locator("bottom-sheet-dialog-manager dialog")).hasAttribute("open", "");
        page.keyboard().press("Escape");
        assertThat(page.locator("vaadin-notification-card").getByText("Sheet closed")).isVisible();
    }

    /**
     * Safari matches :focus-visible when showModal() focuses the sheet after
     * a mouse click, which drew a ring around the handle. Needs the WebKit
     * system dependencies (playwright install --with-deps webkit) on Linux.
     */
    @Test
    public void handleFocusRingOnlyForKeyboardInWebKit() {
        assertHandleFocusRingOnlyForKeyboard(playwright.webkit());
    }

    @Test
    public void handleFocusRingOnlyForKeyboardInChromium() {
        assertHandleFocusRingOnlyForKeyboard(playwright.chromium());
    }

    private void assertHandleFocusRingOnlyForKeyboard(BrowserType type) {
        try (Browser b = type.launch(new BrowserType.LaunchOptions().setHeadless(Boolean.getBoolean("headless")))) {
            Page p = b.newPage();
            p.navigate("http://localhost:" + port + "/dialog");
            p.locator("h1").waitFor(new Locator.WaitForOptions().setTimeout(60000));
            Locator openButton = p.locator("vaadin-button", new Page.LocatorOptions().setHasText("Open sheet")).first();
            String focusedSheetState = """
                    () => {
                      const sheet = document.querySelector('bottom-sheet-dialog-manager dialog[open] bottom-sheet');
                      return sheet && document.activeElement === sheet
                        ? sheet.hasAttribute('focus-ring') + ' '
                          + getComputedStyle(sheet.shadowRoot.querySelector('.handle')).outlineStyle
                        : null;
                    }""";

            // opened with the mouse: no ring
            openButton.click();
            p.waitForFunction(focusedSheetState);
            assertEquals("false none", p.evaluate(focusedSheetState), type.name() + " after a mouse click");
            p.keyboard().press("Escape");
            assertThat(p.locator("bottom-sheet-dialog-manager dialog[open]")).hasCount(0);

            // opened with the keyboard: the ring shows where the focus is
            openButton.focus();
            p.keyboard().press("Enter");
            p.waitForFunction(focusedSheetState);
            assertEquals("true auto", p.evaluate(focusedSheetState), type.name() + " after Enter");
        }
    }

    /**
     * In WebKit the web component sets :host { display: inherit }, which
     * made a sheet slotted directly into a VerticalLayout display: contents,
     * i.e. invisible. Needs the WebKit system dependencies on Linux.
     */
    @Test
    public void inlineSheetInLayoutIsRenderedInWebKit() {
        assertInlineSheetInLayoutIsRendered(playwright.webkit());
    }

    @Test
    public void inlineSheetInLayoutIsRenderedInChromium() {
        assertInlineSheetInLayoutIsRendered(playwright.chromium());
    }

    private void assertInlineSheetInLayoutIsRendered(BrowserType type) {
        try (Browser b = type.launch(new BrowserType.LaunchOptions().setHeadless(Boolean.getBoolean("headless")))) {
            Page p = b.newPage();
            p.navigate("http://localhost:" + port + "/non-dismissible");
            p.locator("h1").waitFor(new Locator.WaitForOptions().setTimeout(60000));
            // the sheet is slotted directly into the vaadin-vertical-layout
            assertEquals("VAADIN-VERTICAL-LAYOUT", p.evaluate("document.querySelector('bottom-sheet').parentElement.tagName"));
            assertEquals("block", p.evaluate("getComputedStyle(document.querySelector('bottom-sheet')).display"), type.name());
            assertThat(p.locator("bottom-sheet h2").first()).isInViewport();
        }
    }

    @Test
    public void snapToPointReportsSnapPosition() {
        open("snap-to-point");
        page.locator("bottom-sheet vaadin-button", new Page.LocatorOptions().setHasText("4")).click();
        assertThat(page.locator("#current-state")).hasText("snapIndex=4 state=EXPANDED");
        page.locator("bottom-sheet vaadin-button", new Page.LocatorOptions().setHasText("1")).click();
        assertThat(page.locator("#current-state")).hasText("snapIndex=1 state=PARTIALLY_EXPANDED");
    }

    @Test
    public void mouseDragFromHeaderResizesSheet() {
        open("snap-to-point");
        Locator sheet = page.locator("bottom-sheet");
        Locator title = sheet.getByText("snapToPoint example");
        double sheetTopBefore = title.boundingBox().y;

        // drag the header up by 200px with the mouse
        var box = title.boundingBox();
        double x = box.x + box.width / 2;
        double y = box.y + box.height / 2;
        page.mouse().move(x, y);
        page.mouse().down();
        page.mouse().move(x, y - 100, new Mouse.MoveOptions().setSteps(5));
        page.mouse().move(x, y - 200, new Mouse.MoveOptions().setSteps(5));
        page.mouse().up();

        assertThat(page.locator("#current-state")).not().hasText("snapIndex=2 state=PARTIALLY_EXPANDED");
        assertTrue(title.boundingBox().y < sheetTopBefore - 50,
                "sheet should have moved up");
    }

    @Test
    public void mouseDragDownDismissesModal() {
        open("dialog");
        page.locator("vaadin-button", new Page.LocatorOptions().setHasText("Open sheet")).first().click();
        waitForSheetDialogOpen();

        var box = page.locator("dialog bottom-sheet").getByText("Custom header").boundingBox();
        double x = box.x + box.width / 2;
        double y = box.y + box.height / 2;
        page.mouse().move(x, y);
        page.mouse().down();
        page.mouse().move(x, y + 600, new Mouse.MoveOptions().setSteps(20));
        page.mouse().up();

        assertThat(page.locator("vaadin-notification-card").getByText("Sheet closed")).isVisible();
    }

    @Test
    public void responsiveDetailLayoutFollowsSize() {
        page.setViewportSize(1280, 720);
        open("grid-detail", "vaadin-grid");
        Locator form = page.locator("vaadin-text-field").first();
        assertThat(page.locator("vaadin-grid")).isVisible();
        assertThat(form).isHidden();

        page.locator("vaadin-grid-cell-content").getByText("Aino Korhonen").first().click();
        assertThat(form).isVisible();
        // beside the grid, not in a sheet
        assertThat(page.locator("dialog[open]")).hasCount(0);

        // rotate to a phone in portrait
        page.setViewportSize(400, 800);
        assertThat(page.locator("bottom-sheet-dialog-manager dialog")).hasAttribute("open", "");
        waitForSheetDialogOpen();
        assertThat(page.locator("dialog bottom-sheet vaadin-text-field").first()).isVisible();

        // swipe the sheet away with a mouse drag, the grid selection is cleared
        var box = page.locator("dialog bottom-sheet .responsive-detail-layout-title").boundingBox();
        page.mouse().move(box.x + 10, box.y - 20);
        page.mouse().down();
        page.mouse().move(box.x + 10, box.y + 700, new Mouse.MoveOptions().setSteps(20));
        page.mouse().up();
        assertThat(page.locator("bottom-sheet-dialog-manager dialog")).not().hasAttribute("open", "");
        assertThat(page.locator("vaadin-grid-row[selected]")).hasCount(0);

        // back to landscape: detail stays closed
        page.setViewportSize(1280, 720);
        assertThat(form).isHidden();

        // the X button in the detail header closes it and clears the selection
        page.locator("vaadin-grid-cell-content").getByText("Helmi Korhonen").first().click();
        assertThat(page.locator(".responsive-detail-layout-title")).hasText("Helmi Korhonen");
        page.locator(".responsive-detail-layout-close").click();
        assertThat(form).isHidden();
        assertThat(page.locator("vaadin-grid-row[selected]")).hasCount(0);
    }

    @Test
    public void worksInsideAppLayoutOnPhone() {
        page.setViewportSize(400, 800);
        open("app/grid-detail", "vaadin-grid");
        page.locator("vaadin-grid-cell-content").getByText("Eero Korhonen").first().click();
        assertThat(page.locator("bottom-sheet-dialog-manager dialog")).hasAttribute("open", "");
        waitForSheetDialogOpen();

        // the menu opens over the sheet and navigating away removes the sheet
        page.locator("vaadin-drawer-toggle").click();
        page.locator("vaadin-side-nav-item", new Page.LocatorOptions().setHasText("Modal bottom sheet (using dialog)")).click();
        assertThat(page.locator("h1")).hasText("Modal bottom sheet (using dialog)");
        assertThat(page.locator("bottom-sheet-dialog-manager")).hasCount(0);

        // a modal sheet opened in the app shell
        page.locator("vaadin-button", new Page.LocatorOptions().setHasText("Open sheet")).first().click();
        waitForSheetDialogOpen();
        page.keyboard().press("Escape");
        assertThat(page.locator("vaadin-notification-card").getByText("Sheet closed")).isVisible();
    }

    /**
     * The z-index values of the AppLayout parts vary between Vaadin versions
     * and themes; e.g. in some the drawer has 3 also on desktop.
     */
    private static final String APP_LAYOUT_HIGHER_Z_INDEX = """
            vaadin-app-layout::part(navbar), vaadin-app-layout::part(drawer) { z-index: 3; }
            """;

    @Test
    public void nonModalSheetStacksOverNavbarButUnderOverlayDrawer() {
        assertSheetOverNavbarButUnderOverlayDrawer(null);
    }

    @Test
    public void nonModalSheetStacksOverNavbarButUnderOverlayDrawerWithHigherZIndex() {
        assertSheetOverNavbarButUnderOverlayDrawer(APP_LAYOUT_HIGHER_Z_INDEX);
    }

    private void assertSheetOverNavbarButUnderOverlayDrawer(String appCss) {
        page.setViewportSize(400, 800);
        open("app/grid-detail", "vaadin-grid");
        if (appCss != null) {
            page.addStyleTag(new Page.AddStyleTagOptions().setContent(appCss));
        }
        page.locator("vaadin-grid-cell-content").getByText("Eero Korhonen").first().click();
        waitForSheetDialogOpen();

        // expand fully: the sheet must cover the navbar (sheet top is ~24px)
        page.evaluate("document.querySelector('bottom-sheet-dialog-manager bottom-sheet').snapToPoint(2, {behavior: 'instant'})");
        page.waitForFunction("""
                () => {
                  const hit = document.elementFromPoint(200, 40);
                  return hit && hit.closest('bottom-sheet') !== null;
                }""");

        // the overlay drawer still opens over the sheet
        page.locator("vaadin-side-nav-item").first().evaluate("e => e.closest('vaadin-app-layout').drawerOpened = true");
        page.waitForFunction("""
                () => {
                  const hit = document.elementFromPoint(100, 700);
                  return hit && hit.closest('bottom-sheet') === null;
                }""");
    }

    @Test
    public void nonModalSheetCoversDesktopDrawer() {
        assertNonModalSheetCoversDesktopDrawer(null);
    }

    @Test
    public void nonModalSheetCoversDesktopDrawerWithHigherZIndex() {
        assertNonModalSheetCoversDesktopDrawer(APP_LAYOUT_HIGHER_Z_INDEX);
    }

    /** On desktop the drawer is always there, with a transparent background in Aura. */
    private void assertNonModalSheetCoversDesktopDrawer(String appCss) {
        page.setViewportSize(1280, 720);
        open("app/chat");
        if (appCss != null) {
            page.addStyleTag(new Page.AddStyleTagOptions().setContent(appCss));
        }
        assertThat(page.locator("vaadin-side-nav")).isVisible();
        page.locator("vaadin-button", new Page.LocatorOptions().setHasText("Open sheet as non-modal")).click();
        waitForSheetDialogOpen();
        page.evaluate("document.querySelector('bottom-sheet-dialog-manager bottom-sheet').snapToPoint(2, {behavior: 'instant'})");
        // a point in the drawer, over its menu items
        page.waitForFunction("""
                () => {
                  const item = document.querySelector('vaadin-side-nav-item').getBoundingClientRect();
                  const hit = document.elementFromPoint(item.left + 20, item.top + item.height / 2);
                  return hit && hit.closest('bottom-sheet') !== null;
                }""");
    }

    @Test
    public void responsiveDetailLayoutIsSideBySideInAppLayoutOnDesktop() {
        page.setViewportSize(1280, 720);
        open("app/grid-detail", "vaadin-grid");
        page.locator("vaadin-grid-cell-content").getByText("Eero Korhonen").first().click();
        assertThat(page.locator("vaadin-text-field").first()).isVisible();
        assertThat(page.locator("dialog[open]")).hasCount(0);
    }

    @Test
    public void responsiveDetailLayoutDefaultsAndAppCssOverrides() {
        page.setViewportSize(1280, 720);
        open("app/grid-detail", "vaadin-grid");
        page.locator("vaadin-grid-cell-content").getByText("Eero Korhonen").first().click();
        Locator side = page.locator(".responsive-detail-layout-side");
        assertThat(side).isVisible();

        // defaults from the add-on stylesheet: the main component fills its area
        assertEquals(400, side.boundingBox().width, 1);
        double mainWidth = page.locator(".responsive-detail-layout-main").boundingBox().width;
        assertEquals(mainWidth, page.locator("vaadin-grid").boundingBox().width, 1);

        // a plain selector in the application CSS wins over the defaults
        page.addStyleTag(new Page.AddStyleTagOptions().setContent("""
                .responsive-detail-layout-side { width: 300px; border: none; }
                .responsive-detail-layout-title { font-size: 40px; }
                """));
        assertEquals(300, side.boundingBox().width, 1);
        assertEquals("40px", page.locator(".responsive-detail-layout-title")
                .evaluate("e => getComputedStyle(e).fontSize"));
        assertEquals("0px", side.evaluate("e => getComputedStyle(e).borderInlineStartWidth"));
    }

    @Test
    public void popoverOpensAndLightDismisses() {
        open("popover");
        Locator first = page.locator("bottom-sheet[aria-label='Bottom sheet 1']");
        assertThat(first).isHidden();
        page.locator("vaadin-button", new Page.LocatorOptions().setHasText("Open popover")).click();
        assertThat(first).isVisible();
        page.keyboard().press("Escape");
        assertThat(first).isHidden();
    }

    @Test
    public void overlayComponentsWorkInModalSheet() {
        open("form");
        page.locator("vaadin-button", new Page.LocatorOptions().setHasText("Edit person")).click();
        waitForSheetDialogOpen();

        page.locator("vaadin-text-field input").fill("Jorma");
        page.locator("vaadin-combo-box input").click();
        page.locator("vaadin-combo-box-item", new Page.LocatorOptions().setHasText("Germany")).click();
        assertThat(page.locator("vaadin-combo-box input")).hasValue("Germany");

        page.locator("vaadin-button", new Page.LocatorOptions().setHasText("Save")).click();
        assertThat(page.locator("vaadin-notification-card").getByText("Saved Jorma from Germany")).isVisible();
    }
}
