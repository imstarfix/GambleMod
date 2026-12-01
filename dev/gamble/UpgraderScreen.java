package dev.gamble;

import net.minecraft.client.gui.DrawContext;

final class UpgraderScreen extends GameScreen {
    private static final double[] MULTS = {1.5, 2, 3, 5, 10};
    private static final int ANIM = 50;

    private int sel = 1, anim = -1;
    private double roll, usedMult;
    private boolean hasRoll, win;

    UpgraderScreen() {
        super("UPGRADER", 400, 240, 0xFF0A0820, 0xFF1A0E3A, 0xFF241A4F, 0xFF120C2C, 0xFF4DD0E1);
    }

    private double chance() {
        return 0.97 / MULTS[sel]; // 3% house edge
    }

    private static String label(double m) {
        return (m == Math.floor(m) ? Integer.toString((int) m) : Ui.f2(m).replaceAll("0$", "")) + "x";
    }

    @Override
    void build() {
        for (int i = 0; i < MULTS.length; i++) {
            final int idx = i;
            btns.add(new Btn(px + 40 + i * 64, py + 40, 60, 22, label(MULTS[i]), 0xFF3A4366, () -> sel = idx)
                    .col(() -> sel == idx ? 0xFF2E8FA0 : 0xFF3A4366).on(() -> anim < 0));
        }
        btns.add(new Btn(px + 130, py + 158, 140, 28, "UPGRADE", 0xFF2E8FA0, this::go).on(() -> anim < 0));
    }

    private void go() {
        usedMult = MULTS[sel];
        roll = RND.nextDouble();
        win = roll < 0.97 / usedMult;
        hasRoll = true;
        anim = 0;
        say("", Ui.WHITE);
    }

    @Override
    public void tick() {
        if (anim < 0) return;
        anim++;
        if (anim >= ANIM) {
            anim = -1;
            if (win) say("UPGRADED! Pay them stake x " + label(usedMult).replace("x", ""), Ui.GREEN);
            else say("Failed. They lose.", Ui.RED);
        }
    }

    @Override
    void draw(DrawContext c, int mx, int my) {
        int bx = px + 40, by = py + 90, bw = 320, bh = 26;
        int gw = (int) Math.round(chance() * bw);
        c.fill(bx - 2, by - 2, bx + bw + 2, by + bh + 2, 0xFF4DD0E1);
        c.fill(bx - 1, by - 1, bx + bw + 1, by + bh + 1, 0xFF000000);
        c.fillGradient(bx, by, bx + gw, by + bh, 0xFF3FD07F, 0xFF1E7A4A);
        c.fillGradient(bx + gw, by, bx + bw, by + bh, 0xFF8A2E2E, 0xFF4A1818);
        if (hasRoll) {
            double p = anim >= 0 ? Math.min(1.0, anim / (double) ANIM) : 1.0;
            double e = 1 - Math.pow(1 - p, 3);
            double pos = Math.max(0, Math.min(1, roll + (1 - e) * 0.5 * Math.cos(p * 20)));
            int m = bx + (int) Math.round(pos * (bw - 1));
            c.fill(m - 1, by - 8, m + 2, by + bh + 8, 0xFFFFFFFF);
            c.fill(m - 4, by - 10, m + 5, by - 7, 0xFFFFFFFF);
        }
        c.drawCenteredTextWithShadow(textRenderer, "Win zone", bx + gw / 2, by + 9, Ui.WHITE);
        c.drawCenteredTextWithShadow(textRenderer,
                "Chance: " + Ui.f2(chance() * 100) + "%   |   Pays stake x " + label(MULTS[sel]).replace("x", ""),
                width / 2, py + 128, Ui.GOLD);
        c.drawCenteredTextWithShadow(textRenderer, "Pick a multiplier. Higher means lower chance.", width / 2, py + 196, Ui.GRAY);
    }
}
