package dev.gamble;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

import java.util.Locale;

final class Ui {
    static final int GOLD = 0xFFFFD54A, GREEN = 0xFF7CFFB2, RED = 0xFFFF6B6B,
            WHITE = 0xFFFFFFFF, GRAY = 0xFFB4BCD8;

    static final String[] RANKS = {"A", "2", "3", "4", "5", "6", "7", "8", "9", "10", "J", "Q", "K"};
    static final String[] SUITS = {"♠", "♥", "♦", "♣"};

    private Ui() {
    }

    static String f2(double v) {
        return String.format(Locale.ROOT, "%.2f", v);
    }

    static int shade(int argb, float f) {
        int a = (argb >>> 24) & 255;
        int r = Math.min(255, (int) (((argb >> 16) & 255) * f));
        int g = Math.min(255, (int) (((argb >> 8) & 255) * f));
        int b = Math.min(255, (int) ((argb & 255) * f));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    static void panel(DrawContext c, int x, int y, int w, int h, int top, int bot, int accent) {
        c.fill(x - 3, y - 3, x + w + 3, y + h + 3, accent);
        c.fill(x - 2, y - 2, x + w + 2, y + h + 2, 0xFF000000);
        c.fillGradient(x, y, x + w, y + h, top, bot);
        c.fill(x + 6, y + 24, x + w - 6, y + 25, shade(accent, 0.6f));
    }

    static void card(DrawContext c, TextRenderer tr, int x, int y, int card, boolean hidden) {
        c.fill(x, y, x + 30, y + 42, 0xFF000000);
        if (hidden) {
            c.fillGradient(x + 1, y + 1, x + 29, y + 41, 0xFF8A2346, 0xFF4A1024);
            c.fill(x + 4, y + 4, x + 26, y + 38, 0x33FFFFFF);
            c.drawCenteredTextWithShadow(tr, "?", x + 15, y + 17, 0xFFFFFFFF);
            return;
        }
        c.fill(x + 1, y + 1, x + 29, y + 41, 0xFFF4F1E8);
        int s = card / 13;
        int col = (s == 1 || s == 2) ? 0xFFC62828 : 0xFF1A1A1A;
        c.drawText(tr, RANKS[card % 13], x + 4, y + 4, col, false);
        c.drawText(tr, SUITS[s], x + 12, y + 22, col, false);
    }
}
