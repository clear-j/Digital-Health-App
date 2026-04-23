package ac.uk.southampton.sddp.group45.application.services;

import javafx.scene.Scene;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

// ThemeManager - applies the user's accessibility settings to every Scene
// in the app. Main registers each Scene here when it's created.
public class ThemeManager {

    private static final ThemeManager INSTANCE = new ThemeManager();

    public static ThemeManager getInstance() {
        return INSTANCE;
    }

    private static final String CSS_PATH = "/ac/uk/southampton/sddp/group45/application/css/";

    private final List<Scene> scenes = new ArrayList<>();
    private final AccessibilitySettings settings = AccessibilitySettings.getInstance();

    private ThemeManager() {}

    public void register(Scene scene) {
        if (scene != null && !scenes.contains(scene)) {
            scenes.add(scene);
            apply(scene);
        }
    }

    public void setFontScale(AccessibilitySettings.FontScale scale) {
        settings.setFontScale(scale);
        applyAll();
    }

    public void setSpacing(AccessibilitySettings.Spacing spacing) {
        settings.setSpacing(spacing);
        applyAll();
    }

    public void setTheme(AccessibilitySettings.Theme theme) {
        settings.setTheme(theme);
        applyAll();
    }

    public void setDyslexiaFont(boolean on) {
        settings.setDyslexiaFont(on);
        applyAll();
    }

    public void setEnhancedFocus(boolean on) {
        settings.setEnhancedFocus(on);
        applyAll();
    }

    public void setReduceMotion(boolean on) {
        settings.setReduceMotion(on);
    }

    public boolean isReduceMotion() {
        return settings.isReduceMotion();
    }

    public void applyAll() {
        for (Scene scene : scenes) {
            apply(scene);
        }
    }

    private void apply(Scene scene) {
        List<String> sheets = scene.getStylesheets();

        // clear out the CSS files we added last time so they don't pile up
        sheets.removeIf(url -> url.contains("/css/"));

        addSheet(sheets, "theme-base.css");
        addSheet(sheets, settings.getTheme().cssFile);
        addSheet(sheets, settings.getFontScale().cssFile);
        addSheet(sheets, settings.getSpacing().cssFile);
        if (settings.isDyslexiaFont()) {
            addSheet(sheets, "a11y-dyslexia.css");
        }
        if (settings.isEnhancedFocus()) {
            addSheet(sheets, "a11y-enhanced-focus.css");
        }

        // without this, other pages keep their old font size until you
        // navigate to them - this forces the update immediately
        if (scene.getRoot() != null) {
            scene.getRoot().applyCss();
            scene.getRoot().requestLayout();
        }
    }

    private void addSheet(List<String> sheets, String filename) {
        URL url = getClass().getResource(CSS_PATH + filename);
        if (url != null) {
            sheets.add(url.toExternalForm());
        } else {
            System.err.println("Missing CSS file: " + filename);
        }
    }
}
