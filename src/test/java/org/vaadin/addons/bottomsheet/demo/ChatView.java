package org.vaadin.addons.bottomsheet.demo;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.messages.MessageListItem;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;
import org.vaadin.addons.bottomsheet.BottomSheetDialog;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * A comment thread in a sheet, with the input in the footer. The sheet
 * stays above the on-screen keyboard on mobile.
 */
@Route("chat")
@RouteAlias(value = "app/chat", layout = DemoAppLayout.class)
public class ChatView extends VerticalLayout {

    public ChatView() {
        add(new H1("Chat"));
        add(new Paragraph("A comment thread built with MessageList and MessageInput. On mobile, the sheet stays above the on-screen keyboard."));
        add(new HorizontalLayout(
                new Button("Open sheet as modal", e -> new CommentsSheet().open()),
                new Button("Open sheet as non-modal", e -> new CommentsSheet().openNonModal())
        ));
        add(new DummyContent());
    }

    static class CommentsSheet extends BottomSheetDialog {
        private final List<MessageListItem> comments = new ArrayList<>(List.of(
                new MessageListItem("Looks great!", Instant.now().minus(3, ChronoUnit.HOURS), "Alice"),
                new MessageListItem("Where was this taken?", Instant.now().minus(2, ChronoUnit.HOURS), "Bob"),
                new MessageListItem("Helsinki, last summer.", Instant.now().minus(1, ChronoUnit.HOURS), "Carol")
        ));
        private final MessageList messageList = new MessageList(comments);

        CommentsSheet() {
            getSheet().setNestedScroll(true);
            // 50% of the large viewport height, so the sheet stays tall enough with the keyboard open
            setSnapPoints("50lvh");
            setInitialSnapPoint("50lvh");
            setHeader(new CommentsHeader());
            setFooter(new CommentInput());
            add(messageList);
        }

        class CommentsHeader extends HorizontalLayout {
            CommentsHeader() {
                Button back = new Button(VaadinIcon.ANGLE_LEFT.create(), e -> close());
                back.addThemeVariants(ButtonVariant.TERTIARY);
                back.setAriaLabel("Close");
                add(back, new H2("Comments"));
                setAlignItems(FlexComponent.Alignment.CENTER);
                setPadding(true);
            }
        }

        class CommentInput extends MessageInput {
            CommentInput() {
                setWidthFull();
                addSubmitListener(e -> {
                    comments.add(new MessageListItem(e.getValue(), Instant.now(), "You"));
                    messageList.setItems(comments);
                });
            }
        }
    }
}
