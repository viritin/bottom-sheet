package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.dom.Style;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.vaadin.addons.bottomsheet.ResponsiveDetailLayout;

/**
 * A large visualization, like a map, with the details of the shown item, in
 * the style of the Kosan hiking app: the details are on the left on a wide
 * screen and in a bottom sheet on a phone. The X button closes them.
 */
@Route("visualization-detail")
@RouteAlias(value = "app/visualization-detail", layout = DemoAppLayout.class)
public class VisualizationDetailView extends ResponsiveDetailLayout {

    public VisualizationDetailView() {
        setMain(new Map());
        setDetail(new HikeDetails());
        setDetailTitle("Hike 1");
        setDetailSubtitle("16.0 km · ↑ 173 m · 1 day");
        setDetailPosition(DetailPosition.START);
        setSnapPoints("75%", "40%", "15%");
        setInitialSnapPoint("40%");
    }

    /**
     * A stand-in for a map: paper colored land, water and a route.
     */
    class Map extends Div {
        Map() {
            add(new MapImage());
            add(new ShowDetailsButton());
            getStyle().setPosition(Style.Position.RELATIVE);
        }

        static class MapImage extends Div {
            MapImage() {
                setSizeFull();
                getStyle().setBackground(svgUrl("""
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 400 300">
                      <rect width="400" height="300" fill="#f3eedf"/>
                      <path d="M0 210 C60 190 90 240 150 230 S260 260 300 240 400 250 400 250 V300 H0Z" fill="#bcd9ea"/>
                      <circle cx="240" cy="60" r="30" fill="#f6efb5"/>
                      <circle cx="160" cy="200" r="22" fill="#e3ddd0"/>
                      <path d="M40 120 C120 110 160 150 230 130 S340 110 380 140" stroke="#fff" stroke-width="5" fill="none"/>
                      <path d="M165 110 L235 170" stroke="#c0553a" stroke-width="3" stroke-dasharray="2 5" stroke-linecap="round" fill="none"/>
                      <circle cx="165" cy="110" r="9" fill="#3f6b4a"/>
                      <rect x="227" y="162" width="16" height="16" rx="3" fill="#a8322a"/>
                    </svg>""") + " center / cover no-repeat");
            }
        }

        class ShowDetailsButton extends Button {
            ShowDetailsButton() {
                super("Show hike details", e -> openDetail());
                getStyle().setPosition(Style.Position.ABSOLUTE).setTop("1rem").setRight("1rem");
                // shown only when the details are closed
                addDetailDismissListener(e -> setVisible(true));
                setVisible(false);
                addClickListener(e -> setVisible(false));
            }
        }
    }

    static class HikeDetails extends VerticalLayout {
        HikeDetails() {
            add(new StatTiles(), new ElevationProfile(), new H3("Day 1 → Loppu"),
                    new Span("16.0 km   ↑ 173 m   ↓ 167 m   4 h 18 min"));
            setPadding(false);
        }
    }

    static class StatTiles extends Div {
        StatTiles() {
            add(tile("16.0 km", "Distance"), tile("↑ 173 m", "Ascent"), tile("↓ 167 m", "Descent"),
                    tile("1", "Day"), tile("4 h 18 min", "Planned"), tile("2", "Straight"));
            setWidthFull();
            getStyle().setDisplay(Style.Display.GRID)
                    .set("grid-template-columns", "repeat(auto-fill, minmax(100px, 1fr))")
                    .setGap("0.5rem");
        }

        private static Div tile(String value, String label) {
            Div tile = new Div(new Div(value) {{
                getStyle().setFontSize("1.25rem").setFontWeight(Style.FontWeight.BOLD);
            }}, new Div(label) {{
                getStyle().setColor("var(--vaadin-text-color-secondary)");
            }});
            tile.getStyle().setBackground("var(--demo-tile)").setBorderRadius("10px").setPadding("0.75rem");
            return tile;
        }
    }

    static class ElevationProfile extends Div {
        ElevationProfile() {
            setWidthFull();
            setHeight("100px");
            getStyle().setBackground(svgUrl("""
                    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 300 80" preserveAspectRatio="none">
                      <path d="M0 60 L15 40 L40 45 L60 30 L75 42 L100 35 L120 22 L140 38 L170 30 L190 15 L210 40 L230 58 L260 60 L280 48 L300 50 V80 H0Z" fill="#e7e4da"/>
                      <path d="M0 60 L15 40 L40 45 L60 30 L75 42 L100 35 L120 22 L140 38 L170 30 L190 15 L210 40 L230 58 L260 60 L280 48 L300 50" stroke="#3f6b4a" stroke-width="2" fill="none" vector-effect="non-scaling-stroke"/>
                    </svg>""") + " center / 100% 100% no-repeat");
        }
    }

    /**
     * @return a CSS url() of the SVG markup, for a background image
     */
    static String svgUrl(String svg) {
        String encoded = svg.replaceAll("\\s*\n\\s*", " ").replace("\"", "'").replace("#", "%23");
        return "url(\"data:image/svg+xml;utf8," + encoded + "\")";
    }
}
