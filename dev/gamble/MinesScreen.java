package dev.gamble;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.Arrays;

final class MinesScreen extends GameScreen {
    private static final int N = 25;
    private final ItemStack tnt = new ItemStack(Items.TNT), gem = new ItemStack(Items.DIAMOND);
    private final boolean[] mine = new boolean[N], open = new boolean[N];
    private int mines = 3, safe;
    private boolean active, over;

    MinesScreen() {
        super("MINES", 400, 260, 0xFF140A0A, 0xFF2B1410, 0xFF2B1D22, 0xFF140C10, 0xFFFF7043);
    }

    private double mult(int k) {
        double p = 0.97; // 3% house edge
        for (int i = 0; i < k; i++) p *= (double) (N - i) / (N - mines - i);
        return p;
    }

    private int tileCol(int i) {
        if (open[i] && mine[i]) return 0xFF9A2323;
        if (open[i]) return 0xFF1E7A4A;
        if (over && mine[i]) return 0xFF5A2A2A;
        if (over) return 0xFF1D4A3A;
        return 0xFF3A2F55;
    }

    private ItemStack tileIcon(int i) {
        if (open[i] || over) return mine[i] ? tnt : gem;
        return null;
    }

    @Override
    void build() {
        for (int i = 0; i < N; i++) {
            final int idx = i;
            int gx = px + 14 + (i % 5) * 40, gy = py + 32 + (i / 5) * 40;
            btns.add(new Btn(gx, gy, 36, 36, "", 0xFF3A2F55, () -> pick(idx))
                    .on(() -> active && !open[idx]).col(() -> tileCol(idx)).icon(() -> tileIcon(idx)));
        }
        int rx = px + 240;
        btns.add(new Btn(rx, py + 46, 24, 18, "-", 0xFF55405F, () -> mines = Math.max(1, mines - 1)).on(() -> !active));
        btns.add(new Btn(rx + 126, py + 46, 24, 18, "+", 0xFF55405F, () -> mines = Math.min(24, mines + 1)).on(() -> !active));
        btns.add(new Btn(rx, py + 84, 150, 28, "", 0xFF2E7A5A, () -> {
            if (active) cash();
            else start();
        }).label(() -> active ? "Cash out" : "Start")
                .col(() -> active ? 0xFFB8860B : 0xFF2E7A5A)
                .on(() -> !active || safe > 0));
    }

    private void start() {
        active = true;
        over = false;
        safe = 0;
        Arrays.fill(open, false);
        Arrays.fill(mine, false);
        int placed = 0;
        while (placed < mines) {
            int r = RND.nextInt(N);
            if (!mine[r]) {
                mine[r] = true;
                placed++;
            }
        }
        say("Find the diamonds, avoid the TNT.", Ui.WHITE);
    }

    private void pick(int i) {
        open[i] = true;
        if (mine[i]) {
            active = false;
            over = true;
            say("BOOM! They hit a mine and lose.", Ui.RED);
        } else {
            safe++;
            if (safe == N - mines) cash();
            else say("Safe! Now x" + Ui.f2(mult(safe)), Ui.GREEN);
        }
    }

    private void cash() {
        active = false;
        over = true;
        say("Cashed out at x" + Ui.f2(mult(safe)) + ". Pay them stake x " + Ui.f2(mult(safe)), Ui.GREEN);
    }

    @Override
    void draw(DrawContext c, int mx, int my) {
        int rx = px + 240;
        c.drawCenteredTextWithShadow(textRenderer, "Mines: " + mines, rx + 75, py + 51, Ui.WHITE);
        c.drawTextWithShadow(textRenderer, "Multiplier: x" + Ui.f2(active ? mult(safe) : 1.0), rx, py + 126, Ui.GOLD);
        boolean hasNext = safe + 1 <= N - mines;
        c.drawTextWithShadow(textRenderer, "Next: " + (hasNext ? "x" + Ui.f2(mult(safe + 1)) : "-"), rx, py + 140, Ui.GRAY);
        c.drawTextWithShadow(textRenderer, "Safe tiles: " + safe + " / " + (N - mines), rx, py + 154, Ui.GRAY);
    }
}
