package dev.gamble;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/** Tiny custom button so every game can restyle itself freely. */
final class Btn {
    final int x, y, w, h;
    Supplier<String> label;
    IntSupplier col;
    Supplier<ItemStack> icon;
    BooleanSupplier on = () -> true;
    final Runnable act;

    Btn(int x, int y, int w, int h, String label, int col, Runnable act) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.label = () -> label;
        this.col = () -> col;
        this.act = act;
    }

    Btn label(Supplier<String> s) {
        label = s;
        return this;
    }

    Btn col(IntSupplier s) {
        col = s;
        return this;
    }

    Btn icon(Supplier<ItemStack> s) {
        icon = s;
        return this;
    }

    Btn on(BooleanSupplier s) {
        on = s;
        return this;
    }

    boolean hit(double mx, double my) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    void render(DrawContext c, TextRenderer tr, int mx, int my) {
        boolean en = on.getAsBoolean();
        int base = col.getAsInt();
        if (!en) base = Ui.shade(base, 0.55f);
        else if (hit(mx, my)) base = Ui.shade(base, 1.3f);
        c.fill(x, y, x + w, y + h, 0xFF000000);
        c.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, Ui.shade(base, 1.2f), Ui.shade(base, 0.8f));
        c.fill(x + 1, y + 1, x + w - 1, y + 2, 0x30FFFFFF);
        if (icon != null) {
            ItemStack s = icon.get();
            if (s != null && !s.isEmpty()) c.drawItem(s, x + w / 2 - 8, y + h / 2 - 8);
        }
        String l = label.get();
        if (!l.isEmpty()) {
            c.drawCenteredTextWithShadow(tr, l, x + w / 2, y + (h - 8) / 2, en ? 0xFFFFFFFF : 0xFF9A9A9A);
        }
    }
}
