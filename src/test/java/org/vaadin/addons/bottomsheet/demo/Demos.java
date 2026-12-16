package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.router.Route;

import java.util.List;

/**
 * The demo views, for the index page and the AppLayout menu.
 */
public record Demos(String title, Class<? extends Component> view) {

    public static final List<Demos> ALL = List.of(
            new Demos("Non-dismissible bottom sheet (with multiple snap points)", NonDismissibleView.class),
            new Demos("Modal bottom sheet (using dialog)", DialogView.class),
            new Demos("Modal bottom sheet (maximum height half of viewport)", DialogHalfViewportHeightView.class),
            new Demos("Nested dialogs", NestedDialogsView.class),
            new Demos("Non-modal bottom sheet with Popover API", PopoverView.class),
            new Demos("Chat (MessageList and MessageInput)", ChatView.class),
            new Demos("Non-dismissible bottom sheet with dynamic content", DynamicContentView.class),
            new Demos("Modal bottom sheet with snap position change event listener", EventsView.class),
            new Demos("Modal bottom sheet with content height", DynamicHeightView.class),
            new Demos("Programmatic snapping with snapToPoint()", SnapToPointView.class),
            new Demos("Form with Vaadin overlay components in a sheet", FormView.class),
            new Demos("ResponsiveDetailLayout: Grid and the selected row", GridDetailView.class),
            new Demos("ResponsiveDetailLayout: visualization with an info panel", VisualizationDetailView.class)
    );

    /**
     * @return the path of the demo inside {@link DemoAppLayout}
     */
    public String appPath() {
        return "app/" + view.getAnnotation(Route.class).value();
    }
}
