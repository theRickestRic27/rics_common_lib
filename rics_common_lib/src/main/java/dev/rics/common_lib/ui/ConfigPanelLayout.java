package dev.rics.common_lib.ui;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/**
 * Dark bevel panel + autosize helpers for Ric's config screens
 * ({@code mod-config-screen-style.mdc}). Prefer this shared class over pasting
 * {@code scripts/config-screen/ConfigPanelLayout.java} into each mod.
 *
 * <p>Measures labels and button text, grows the panel with the screen / GUI scale when possible,
 * wraps notes inside the panel, and sizes buttons so labels are not clipped.
 */
public final class ConfigPanelLayout {
    public static final int DEFAULT_CONTENT_WIDTH = 260;
    public static final int INPUT_WIDTH = 70;
    public static final int BUTTON_MIN_WIDTH = 80;
    public static final int BUTTON_HEIGHT = 20;
    public static final int BUTTON_PAD = 10;
    public static final int PANEL_PAD_X = 10;
    public static final int PANEL_PAD_Y = 8;
    public static final int NOTE_LINE = 11;
    public static final int MARGIN = 40;
    /** Soft ceiling for preferred width as a fraction of the screen. */
    public static final double MAX_WIDTH_FRACTION = 0.92;

    private ConfigPanelLayout() {}

    /** Pixel metrics for a centred dark panel. */
    public record Metrics(int left, int top, int contentW, int contentH, int panelX, int panelY, int panelW, int panelH) {}

    /**
     * Places a panel of {@code preferredContentW} x {@code preferredContentH} on the screen.
     * Width and height shrink to leave {@link #MARGIN} around the panel when the window is small.
     */
    public static Metrics layout(int screenW, int screenH, int preferredContentW, int preferredContentH) {
        int maxW = Math.max(160, (int) Math.floor(screenW * MAX_WIDTH_FRACTION) - 2 * PANEL_PAD_X);
        int contentW = Math.min(preferredContentW, Math.max(160, screenW - MARGIN - 2 * PANEL_PAD_X));
        contentW = Math.min(contentW, maxW);
        int maxH = Math.max(80, screenH - MARGIN - 2 * PANEL_PAD_Y);
        int contentH = Math.min(preferredContentH, maxH);
        int left = (screenW - contentW) / 2;
        int top = Math.max(8, (screenH - contentH) / 2);
        int panelX = left - PANEL_PAD_X;
        int panelY = top - PANEL_PAD_Y;
        int panelW = contentW + 2 * PANEL_PAD_X;
        int panelH = contentH + 2 * PANEL_PAD_Y - 6;
        return new Metrics(left, top, contentW, contentH, panelX, panelY, panelW, panelH);
    }

    /** Dark bevelled panel: black border, light bevel, fill, inner shadow. */
    public static void drawBevelledPanel(GuiGraphicsExtractor g, Metrics m) {
        int x = m.panelX(), y = m.panelY(), w = m.panelW(), h = m.panelH();
        g.fill(x, y, x + w, y + h, 0xff000000);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xff3c3c44);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xff1c1c21);
        g.fill(x + w - 3, y + 2, x + w - 2, y + h - 2, 0xff101013);
        g.fill(x + 2, y + h - 3, x + w - 2, y + h - 2, 0xff101013);
    }

    /** Button width that fits {@code label}; at least {@code minWidth}. */
    public static int buttonWidth(Font font, String label, int minWidth) {
        return Math.max(minWidth, font.width(label) + BUTTON_PAD);
    }

    public static int buttonWidth(Font font, String label) {
        return buttonWidth(font, label, BUTTON_MIN_WIDTH);
    }

    /** Right edge for a standard 70 px input column. */
    public static int inputX(int left, int contentW) {
        return left + contentW - INPUT_WIDTH;
    }

    /**
     * Preferred content width so the longest label clears the input column with {@code gap} px,
     * and so optional extra trailing controls (for example a wider bottom button) fit.
     */
    public static int fitContentWidth(Font font, Iterable<String> labels, int inputWidth, int gap, int minW, int extraTrailing) {
        int longest = 0;
        for (String label : labels) longest = Math.max(longest, font.width(label));
        int fromLabels = longest + gap + inputWidth;
        return Math.max(minW, Math.max(fromLabels, extraTrailing));
    }

    /** Wraps note text to {@code maxWidth}; never draw outside the panel. */
    public static List<FormattedCharSequence> wrap(Font font, String text, int maxWidth) {
        return font.split(Component.literal(text), Math.max(8, maxWidth));
    }

    /** Height of wrapped note lines at {@link #NOTE_LINE} pitch. */
    public static int noteHeight(int lineCount) {
        return lineCount <= 0 ? 0 : lineCount * NOTE_LINE;
    }

    /**
     * Lays out a bottom row of buttons left-to-right with 10 px gaps.
     * Returns the x after the last button (for chaining) or the total width needed.
     */
    public static int rowWidth(int... buttonWidths) {
        int total = 0;
        for (int i = 0; i < buttonWidths.length; i++) {
            total += buttonWidths[i];
            if (i + 1 < buttonWidths.length) total += 10;
        }
        return total;
    }
}
