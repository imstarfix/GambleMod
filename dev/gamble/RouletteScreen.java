package dev.gamble;

import net.minecraft.client.gui.DrawContext;

import java.util.Arrays;

/** Russian Roulette as a luck game: each safe pull raises the multiplier, cash out before the bullet. */
final class RouletteScreen extends GameScreen {
    private static final int CH = 6;
    private final boolean[] bullet = new boolean[CH];
    private int bullets = 1, pulls;
    private boolean active, over, dead;

    RouletteScreen() {
        super("RUSSIAN ROULETTE", 400, 260, 0xFF1A0508, 0xFF2A0A10, 0xFF3A1218, 0xFF1C080C, 0xFFC9A227);
    }

    private double mult(int k) {
        double p = 1;
        for (int i = 0; i < k; i++) p *= (double) (CH - bullets - i) / (CH - i);
        return 0.97 / p; // 3% house edge
    }

    @Override
    void build() {
        int rx = px + 240;
        btns.add(new Btn(rx, py + 46, 24, 18, "-", 0xFF5A2A30, () -> bullets = Math.max(1, bullets - 1)).on(() -> !active));
        btns.add(new Btn(rx + 126, py + 46, 24, 18, "+", 0xFF5A2A30, () -> bullets = Math.min(5, bullets + 1)).on(() -> !active));
        btns.add(new Btn(rx, py + 84, 150, 28, "", 0xFF8A2E4A, () -> {
            if (active) pull();
            else start();
        }).label(() -> active ? "Pull trigger" : "Start"));
        btns.add(new Btn(rx, py + 120, 150, 28, "Cash out", 0xFFB8860B, this::cash).on(() -> active && pulls > 0));
    }

    private void start() {
        Arrays.fill(bullet, false);
        int placed = 0;
        while (placed < bullets) {
            int r = RND.nextInt(CH);
            if (!bullet[r]) {
                bullet[r] = true;
                placed++;
            }
        }
        pulls = 0;
        active = true;
        over = false;
        dead = false;
        say("Pull the trigger. Cash out whenever you like.", Ui.WHITE);
    }

    private void pull() {
        if (bullet[pulls]) {
            active = false;
            over = true;
            dead = true;
            say("BANG! They lose.", Ui.RED);
            return;
        }
        pulls++;
        if (pulls >= CH - bullets) {
            cash();
        } else {
            say("Click. Safe. Now x" + Ui.f2(mult(pulls)), Ui.GREEN);
        }
    }

    private void cash() {
        active = false;
        over = true;
        dead = false;
        say("Cashed out at x" + Ui.f2(mult(pulls)) + ". Pay them stake x " + Ui.f2(mult(pulls)), Ui.GREEN);
    }

    @Override
    void draw(DrawContext c, int mx, int my) {
        int cx = px + 110, cy = py + 136;
        c.fill(cx - 16, cy - 16, cx + 16, cy + 16, 0xFF000000);
        c.fillGradient(cx - 15, cy - 15, cx + 15, cy + 15, 0xFF5A4630, 0xFF2A1E12);
        for (int i = 0; i < CH; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 3;
            int x = cx + (int) Math.round(Math.cos(a) * 56) - 12;
            int y = cy + (int) Math.round(Math.sin(a) * 56) - 12;
            int col = 0xFF4A3F3A;
            if (i < pulls) col = 0xFF2E8B57;
            if (over && bullet[i]) col = (dead && i == pulls) ? 0xFFE53935 : 0xFF9C6B1E;
            c.fill(x - 1, y - 1, x + 25, y + 25, (active && i == pulls) ? Ui.GOLD : 0xFF000000);
            c.fillGradient(x, y, x + 24, y + 24, Ui.shade(col, 1.25f), Ui.shade(col, 0.75f));
        }
        int rx = px + 240, k = active ? pulls : 0;
        c.drawCenteredTextWithShadow(textRenderer, "Bullets: " + bullets, rx + 75, py + 51, Ui.WHITE);
        c.drawTextWithShadow(textRenderer, "Multiplier: x" + Ui.f2(active ? mult(k) : 1.0), rx, py + 160, Ui.GOLD);
        boolean hasNext = k + 1 <= CH - bullets;
        c.drawTextWithShadow(textRenderer, "Next pull: " + (hasNext ? "x" + Ui.f2(mult(k + 1)) : "-"), rx, py + 174, Ui.GRAY);
        c.drawTextWithShadow(textRenderer, "Danger: " + Ui.f2(100.0 * bullets / (CH - k)) + "%", rx, py + 188, Ui.RED);
    }
}
