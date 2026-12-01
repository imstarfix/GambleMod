package dev.gamble;

import net.minecraft.client.gui.DrawContext;

import java.util.ArrayList;
import java.util.List;

final class BlackjackScreen extends GameScreen {
    private final List<Integer> p = new ArrayList<>(), d = new ArrayList<>();
    private boolean playing, doubled;

    BlackjackScreen() {
        super("BLACKJACK", 420, 250, 0xFF04180F, 0xFF0A3A22, 0xFF0F5233, 0xFF083A24, 0xFFE0C068);
    }

    private static int val(List<Integer> h) {
        int t = 0, aces = 0;
        for (int c : h) {
            int r = c % 13;
            if (r == 0) {
                aces++;
                t += 11;
            } else {
                t += Math.min(10, r + 1);
            }
        }
        while (t > 21 && aces > 0) {
            t -= 10;
            aces--;
        }
        return t;
    }

    private static int card() {
        return RND.nextInt(52);
    }

    @Override
    void build() {
        int y = py + 160;
        btns.add(new Btn(px + 20, y, 90, 24, "Deal", 0xFF2E7A5A, this::deal).on(() -> !playing));
        btns.add(new Btn(px + 120, y, 90, 24, "Hit", 0xFF2E4F8A, this::hit).on(() -> playing));
        btns.add(new Btn(px + 220, y, 90, 24, "Stand", 0xFF8A3B2E, this::stand).on(() -> playing));
        btns.add(new Btn(px + 320, y, 80, 24, "Double", 0xFF6B3A8A, this::dbl).on(() -> playing && p.size() == 2));
    }

    private void deal() {
        p.clear();
        d.clear();
        doubled = false;
        p.add(card());
        d.add(card());
        p.add(card());
        d.add(card());
        playing = true;
        boolean pbj = val(p) == 21, dbj = val(d) == 21;
        if (pbj || dbj) {
            playing = false;
            if (pbj && dbj) say("Both have Blackjack. Push.", Ui.GOLD);
            else if (pbj) say("BLACKJACK! Pay them stake x 2.5", Ui.GREEN);
            else say("Dealer has Blackjack. They lose.", Ui.RED);
        } else {
            say("Hit, Stand or Double.", Ui.WHITE);
        }
    }

    private void hit() {
        p.add(card());
        if (val(p) > 21) {
            playing = false;
            say("Bust! They lose.", Ui.RED);
        } else if (val(p) == 21) {
            stand();
        }
    }

    private void stand() {
        while (val(d) < 17) d.add(card());
        playing = false;
        int pv = val(p), dv = val(d);
        String x = doubled ? " (doubled stake)" : "";
        if (dv > 21 || pv > dv) say("They win! Pay them stake x 2" + x, Ui.GREEN);
        else if (pv == dv) say("Push. Return their stake." + x, Ui.GOLD);
        else say("Dealer wins. They lose." + x, Ui.RED);
    }

    private void dbl() {
        doubled = true;
        p.add(card());
        if (val(p) > 21) {
            playing = false;
            say("Bust on the double! They lose (doubled stake).", Ui.RED);
        } else {
            stand();
        }
    }

    @Override
    void draw(DrawContext c, int mx, int my) {
        boolean hide = playing;
        c.drawTextWithShadow(textRenderer, d.isEmpty() ? "Dealer" : "Dealer  (" + (hide ? val(d.subList(0, 1)) : val(d)) + ")", px + 20, py + 30, Ui.GRAY);
        for (int i = 0; i < d.size(); i++) Ui.card(c, textRenderer, px + 20 + i * 36, py + 42, d.get(i), hide && i == 1);
        c.drawTextWithShadow(textRenderer, p.isEmpty() ? "Player" : "Player  (" + val(p) + ")", px + 20, py + 96, Ui.GOLD);
        for (int i = 0; i < p.size(); i++) Ui.card(c, textRenderer, px + 20 + i * 36, py + 108, p.get(i), false);
        c.drawCenteredTextWithShadow(textRenderer, "Blackjack pays 3:2  |  Dealer stands on 17", width / 2, py + 196, Ui.GRAY);
    }
}
