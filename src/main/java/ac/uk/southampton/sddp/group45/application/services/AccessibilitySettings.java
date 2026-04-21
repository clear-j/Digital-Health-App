package ac.uk.southampton.sddp.group45.application.services;

import java.util.prefs.Preferences;

// AccessibilitySettings - saves the user's accessibility choices (font size,
// spacing, theme, toggles) so they stick around between app restarts.
public class AccessibilitySettings {

    public enum FontScale {
        SMALL("Small", "font-scale-small.css"),
        MEDIUM("Medium", "font-scale-medium.css"),
        LARGE("Large", "font-scale-large.css");

        public final String displayName;
        public final String cssFile;

        FontScale(String displayName, String cssFile) {
            this.displayName = displayName;
            this.cssFile = cssFile;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    public enum Spacing {
        COMPACT("Compact", "spacing-compact.css"),
        COMFORTABLE("Comfortable", "spacing-comfortable.css"),
        SPACIOUS("Spacious", "spacing-spacious.css");

        public final String displayName;
        public final String cssFile;

        Spacing(String displayName, String cssFile) {
            this.displayName = displayName;
            this.cssFile = cssFile;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    public enum Theme {
        LIGHT("Light", "theme-light.css"),
        DARK("Dark", "theme-dark.css");

        public final String displayName;
        public final String cssFile;

        Theme(String displayName, String cssFile) {
            this.displayName = displayName;
            this.cssFile = cssFile;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private static final AccessibilitySettings INSTANCE = new AccessibilitySettings();

    public static AccessibilitySettings getInstance() {
        return INSTANCE;
    }

    private final Preferences prefs = Preferences.userRoot()
            .node("ac/uk/southampton/sddp/group45/application/a11y");

    private static final String KEY_FONT = "fontScale";
    private static final String KEY_SPACING = "spacing";
    private static final String KEY_THEME = "theme";
    private static final String KEY_DYSLEXIA = "dyslexia";
    private static final String KEY_FOCUS = "focus";
    private static final String KEY_MOTION = "motion";

    private AccessibilitySettings() {}

    public FontScale getFontScale() {
        String saved = prefs.get(KEY_FONT, FontScale.MEDIUM.name());
        try {
            return FontScale.valueOf(saved);
        } catch (IllegalArgumentException e) {
            return FontScale.MEDIUM;
        }
    }

    public void setFontScale(FontScale scale) {
        prefs.put(KEY_FONT, scale.name());
    }

    public Spacing getSpacing() {
        String saved = prefs.get(KEY_SPACING, Spacing.COMFORTABLE.name());
        try {
            return Spacing.valueOf(saved);
        } catch (IllegalArgumentException e) {
            return Spacing.COMFORTABLE;
        }
    }

    public void setSpacing(Spacing spacing) {
        prefs.put(KEY_SPACING, spacing.name());
    }

    public Theme getTheme() {
        String saved = prefs.get(KEY_THEME, Theme.LIGHT.name());
        try {
            return Theme.valueOf(saved);
        } catch (IllegalArgumentException e) {
            return Theme.LIGHT;
        }
    }

    public void setTheme(Theme theme) {
        prefs.put(KEY_THEME, theme.name());
    }

    public boolean isDyslexiaFont() {
        return prefs.getBoolean(KEY_DYSLEXIA, false);
    }

    public void setDyslexiaFont(boolean on) {
        prefs.putBoolean(KEY_DYSLEXIA, on);
    }

    public boolean isEnhancedFocus() {
        return prefs.getBoolean(KEY_FOCUS, false);
    }

    public void setEnhancedFocus(boolean on) {
        prefs.putBoolean(KEY_FOCUS, on);
    }

    public boolean isReduceMotion() {
        return prefs.getBoolean(KEY_MOTION, false);
    }

    public void setReduceMotion(boolean on) {
        prefs.putBoolean(KEY_MOTION, on);
    }
}
