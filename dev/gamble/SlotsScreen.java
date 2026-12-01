package dev.gamble;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

/** Just spin. Three matching symbols = win. The payout multiplier is shown so you know what to pay. */
final class SlotsScreen extends GameScreen {
    private static final String[] NAMES = {"Apple", "Gold", "Emerald", "Diamond", "Star"};
    private static final int[] WEIGHT = {35, 28, 20, 12, 5};
    private static final int[] PAY = {3, 3, 3, 3, 3}; // flat x3 for any 3 matching
    private static final int[] STOP = {16, 26, 36};

    private final ItemStack[] sym = {
            new ItemStack(Items.APPLE), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.EMERALD),
            new ItemStack(Items.DIAMOND), new ItemStack(Items.NETHER_STAR)
    };
    private final int[] shown = {0, 1, 2}, result = new int[3];
    private boolean spinning, won;

    SlotsScreen() {
        super("SLOTS", 400, 235, 0xFF06140C, 0xFF0E2A18, 0xFF123524, 0xFF08170F, 0xFFFFD54A);
    }

    private int roll() {
        int r = RND.nextInt(100), acc = 0;
        for (int i = 0; i < WEIGHT.length; i++) {
            acc += WEIGHT[i];
            if (r < acc) return i;
        }
        return 0;
    }

    @Override
    void build() {
        btns.add(new Btn(px + 140, py + 118, 120, 30, "SPIN", 0xFFB8860B, this::spin).on(() -> !spinning));
    }

    private int spinT;

    private void spin() {
        for (int i = 0; i < 3; i++) result[i] = roll();
        spinT = 0;
        spinning = true;
        won = false;
        say("", Ui.WHITE);
    }

    @Override
    public void tick() {
        if (!spinning) return;
        spinT++;
        for (int i = 0; i < 3; i++) {
            if (spinT < STOP[i]) {
                if (spinT % 2 == 0) shown[i] = roll();
            } else {
                shown[i] = result[i];
            }
        }
        if (spinT >= STOP[2]) {
            spinning = false;
            settle();
        }
    }

    private void settle() {
        int a = result[0];
        if (a == result[1] && a == result[2]) {
            won = true;
            say("JACKPOT! 3x " + NAMES[a] + ". Pay them stake x " + PAY[a], Ui.GREEN);
        } else {
            say("No match.", Ui.RED);
        }
    }

    @Override
    void draw(DrawContext c, int mx, int my) {
        for (int i = 0; i < 3; i++) {
            int x = px + 104 + i * 68, y = py + 40;
            c.fill(x - 3, y - 3, x + 59, y + 59, won ? Ui.GREEN : 0xFFB8860B);
            c.fill(x - 1, y - 1, x + 57, y + 57, 0xFF000000);
            c.fillGradient(x, y, x + 56, y + 56, 0xFF2A3157, 0xFF11152B);
            c.drawItem(sym[shown[i]], x + 20, y + 20);
        }
        c.fill(px + 90, py + 69, px + 310, py + 71, 0x80FFD54A);
        c.drawCenteredTextWithShadow(textRenderer, "3 matching symbols pays x3", width / 2, py + 170, Ui.GRAY);
    }
}
