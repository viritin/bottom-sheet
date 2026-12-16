package org.vaadin.addons.bottomsheet;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.page.AppShellConfigurator;
import com.vaadin.flow.theme.aura.Aura;

// Aura theme in the test UIs
@StyleSheet(Aura.STYLESHEET)
// warm colors for the demos, see the file
@StyleSheet("styles/demo-theme.css")
public class AppShell implements AppShellConfigurator {
}
