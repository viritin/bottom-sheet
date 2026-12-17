# Bottom Sheet for Vaadin

<img width="370" height="744" alt="Screenshot 2026-12-17 at 21 22 14" src="https://github.com/user-attachments/assets/489a0a91-b059-4f7f-815f-49ff3010b959" />


A Vaadin Flow wrapper for [pure-web-bottom-sheet](https://github.com/viliket/pure-web-bottom-sheet),
a bottom sheet web component that moves with native CSS scroll snapping and
uses the native `<dialog>` element and Popover API.

## Installation

```xml
<dependency>
    <groupId>in.virit</groupId>
    <artifactId>bottom-sheet</artifactId>
    <version>1.0.0</version>
</dependency>
```

Requires Vaadin 25.4+ and Java 21. Snapshot builds are in the Central
snapshot repository:

```xml
<repository>
    <id>central-snapshots</id>
    <url>https://central.sonatype.com/repository/maven-snapshots/</url>
    <releases><enabled>false</enabled></releases>
    <snapshots><enabled>true</enabled></snapshots>
</repository>
```

## Usage

### ResponsiveDetailLayout

The easy way for responsive apps: a main component (Grid, chart, map...) and
a detail. On a wide landscape screen the detail is next to the main component,
on a portrait or narrow one (phones) it rises from the bottom in a resizable
bottom sheet. The mode follows the size of the layout, observed with
Viritin's `ResizeObserver`.

```java
var layout = new ResponsiveDetailLayout(grid, form);
layout.closeDetail();
grid.asSingleSelect().addValueChangeListener(e -> {
    if (e.getValue() == null) {
        layout.closeDetail();
    } else {
        form.setPerson(e.getValue());
        layout.setDetailTitle(e.getValue().name());
        layout.openDetail();
    }
});
layout.addDetailDismissListener(e -> grid.deselectAll()); // X button or swiped away
layout.addModeChangeListener(e -> /* e.g. hide grid columns on phones */);
```

The detail has a header with a title, an optional subtitle
(`setDetailSubtitle`), your own components (`setDetailHeaderComponents`) and a
close (X) button. It stays on top of the detail, also in the bottom sheet when
the content scrolls. For a detail that is always there, like the info panel of
a map, use `setDetailDismissible(false)`: no X button and no swipe to close.
`setDetailPosition(DetailPosition.START)` puts the detail on the left. Tune with `setSideBySideMinWidth(px)`
(default 800), `setDetailWidth("400px")`, `setSnapPoints(...)` and
`setInitialSnapPoint(...)`.

### Low level components

An always visible sheet, e.g. over a map:

```java
BottomSheet sheet = new BottomSheet(new Paragraph("Content"));
sheet.setSnapPoints("75%", "50%", "25%"); // top to bottom
sheet.setInitialSnapPoint("50%");
sheet.setHeader(new H2("Header"));
add(sheet);
```

A modal sheet, closed by swiping down, clicking the backdrop or Escape.
Like Vaadin's Dialog, it attaches itself to the UI when opened:

```java
BottomSheetDialog dialog = new BottomSheetDialog(new Paragraph("Content"));
dialog.setSnapPoints("50%");
dialog.setInitialSnapPoint("50%");
dialog.addCloseListener(e -> Notification.show("Closed"));
dialog.open(); // or openNonModal()
```

A light-dismiss sheet using the Popover API:

```java
BottomSheet sheet = new BottomSheet(content);
sheet.setPopover(true);
sheet.setSwipeToDismiss(true);
add(sheet);
button.addClickListener(e -> sheet.showPopover());
```

The web component moves the sheet by scrolling: touch drags it natively,
a mouse wheel or trackpad scrolls it. This add-on also lets the user drag it
with a mouse, from the header and footer by default
(`setMouseDrag(MouseDrag.HEADER | SHEET)`, `null` to disable). This follows
the not yet merged [pure-web-bottom-sheet#18](https://github.com/viliket/pure-web-bottom-sheet/pull/18).

Other features: `snapToPoint(index)`, `addSnapPositionChangeListener`,
nested scroll (`setNestedScroll`, `setExpandToScroll`), `setContentHeight`,
and `setSheetMaxHeight` / `setSheetBackground` / `setSheetBorderRadius`.

Browser support follows the web component: Chrome/Edge 121+, Firefox 123+,
Safari 18.2+.

### Styling

The appearance comes from the add-on's stylesheets, not from inline styles, so it can be
overridden in the application theme. The default rules are wrapped in `:where()` (zero
specificity): any plain selector wins, no `!important` needed. For example:

```css
.responsive-detail-layout-side { width: 30%; border: none; }
.responsive-detail-layout-title { font-size: 1.25rem; }
bottom-sheet::part(content) { padding: 0; }
```

`ResponsiveDetailLayout` parts have the class names `responsive-detail-layout` (with the
attributes `mode="side-by-side|bottom-sheet"` and `detail-position="start|end"`),
`responsive-detail-layout-main`, `-side`, `-side-content`, `-sheet`, `-header`, `-title`,
`-subtitle`, `-header-components` and `-close`. `BottomSheet` and `BottomSheetDialog` implement
`HasStyle`, so you can add your own class names, and the web component exposes the shadow parts
`sheet`, `header`, `handle`, `content` and `footer`.

These CSS custom properties tune the defaults:

| Property | Default | Purpose |
| --- | --- | --- |
| `--bottom-sheet-padding` | `var(--vaadin-padding-m)` | Inline padding of the sheet header, content and footer (also the side panel of `ResponsiveDetailLayout`) |
| `--responsive-detail-layout-detail-width` | `400px` | Width of the detail in side-by-side mode (also `setDetailWidth`) |
| `--bottom-sheet-z-index` | `10` | Stacking of sheets that are not in the top layer (inline sheets, non-modal dialogs). Puts the sheet over the `AppLayout` navbar and drawer; an opened overlay drawer (phones) still covers the sheet |
| `--bottom-sheet-inset-start`, `--bottom-sheet-inset-top`, `--bottom-sheet-inset-bottom` | `AppLayout` offsets | Keeps non-modal sheets in the content area: next to a docked drawer, below the top navbar and above a touch-optimized bottom navbar. Inside `vaadin-app-layout` they follow its `--vaadin-app-layout-drawer-offset-left` and `--vaadin-app-layout-navbar-offset-top/bottom`; set them for other layouts |
| `--sheet-background`, `--sheet-max-height`, `--sheet-border-radius` | | Properties of the web component itself, also settable from Java |

Modal sheets and popover sheets live in the browser's top layer and need no z-index.
A `BottomSheetDialog` opened without a parent is attached to the UI, outside the `AppLayout`,
so a non-modal one spans the whole viewport. Add it to the view (e.g. `add(dialog)`) to keep it
in the content area. `ResponsiveDetailLayout` does this for its sheet.

## Development

Run `TestServer` from the IDE and open http://localhost:8080/ for the demos,
Java versions of the web component's own examples. The same demos are also
inside an AppLayout with a menu at http://localhost:8080/app/non-dismissible.

Tests: `mvn test` runs the unit tests. The browser tests (`*IT`) run headed
by default: `mvn test -Dtest='*Test,*IT'`, add `-Dheadless=true` for CI.

Snapshots: `mvn deploy` (needs Central Portal credentials for server id
`central` in `~/.m2/settings.xml`). Releases: `mvn release:prepare release:perform`,
which signs and publishes using the `release` profile of the parent pom.

## License

Apache 2.0. The wrapped web component, installed from npm,
[pure-web-bottom-sheet](https://github.com/viliket/pure-web-bottom-sheet) by
Vili Ketonen, is MIT licensed.
