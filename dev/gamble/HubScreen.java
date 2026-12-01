package dev.gamble;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

import java.util.ArrayList;
import java.util.List;

final class HubScreen extends GameScreen {
    private final ItemStack[] icons = {
            new ItemStack(Items.TNT), new ItemStack(Items.EMERALD), new ItemStack(Items.PAPER),
            new ItemStack(Items.NETHER_STAR), new ItemStack(Items.CROSSBOW)
    };
    private final List<int[]> pos = new ArrayList<>();

    HubScreen() {
        super("GAMBLE", 400, 215, 0xFF080B18, 0xFF1B0E2C, 0xFF1D2547, 0xFF0D1124, 0xFFD4A017);
    }

    @Override
    boolean hasBack() {
        return false;
    }

    private void card(int x, int y, String label, int col, Runnable r) {
        pos.add(new int[]{x, y});
        btns.add(new Btn(x, y, 170, 38, label, col, r));
    }

    @Override
    void build() {
        pos.clear();
        int l = px + 20, r = px + 210, mid = px + (pw - 170) / 2;
        card(l, py + 46, "Mines", 0xFF8A3B2E, () -> client.setScreen(new MinesScreen()));
        card(r, py + 46, "Slots", 0xFF2E7A5A, () -> client.setScreen(new SlotsScreen()));
        card(l, py + 94, "Blackjack", 0xFF2E4F8A, () -> client.setScreen(new BlackjackScreen()));
        card(r, py + 94, "Upgrader", 0xFF6B3A8A, () -> client.setScreen(new UpgraderScreen()));
        card(mid, py + 142, "Russian Roulette", 0xFF8A2E4A, () -> client.setScreen(new RouletteScreen()));
    }

    @Override
    void draw(DrawContext c, int mx, int my) {
        c.drawCenteredTextWithShadow(textRenderer, "Pick a game", width / 2, py + 30, Ui.GRAY);
        for (int i = 0; i < pos.size(); i++) {
            c.drawItem(icons[i], pos.get(i)[0] + 10, pos.get(i)[1] + 11);
        }
        c.drawCenteredTextWithShadow(textRenderer, "You run the game and handle payouts yourself.", width / 2, py + ph - 14, Ui.GRAY);
    }
}
