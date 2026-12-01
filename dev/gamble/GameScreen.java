package dev.gamble;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Base for every game. Each game passes its own size and colour theme, so each one gets its own look. */
abstract class GameScreen extends Screen {
    static final Random RND = new Random();

    final List<Btn> btns = new ArrayList<>();
    final int pw, ph, bgTop, bgBot, panTop, panBot, accent;
    int px, py;
    String msg = "";
    int msgCol = Ui.WHITE;

    GameScreen(String title, int pw, int ph, int bgTop, int bgBot, int panTop, int panBot, int accent) {
        super(Text.literal(title));
        this.pw = pw;
        this.ph = ph;
        this.bgTop = bgTop;
        this.bgBot = bgBot;
        this.panTop = panTop;
        this.panBot = panBot;
        this.accent = accent;
    }

    abstract void build();

    abstract void draw(DrawContext c, int mx, int my);

    boolean hasBack() {
        return true;
    }

    void say(String m, int col) {
        msg = m;
        msgCol = col;
    }

    @Override
    protected void init() {
        btns.clear();
        px = (width - pw) / 2;
        py = (height - ph) / 2;
        build();
        if (hasBack()) {
            btns.add(new Btn(px + pw - 62, py + 5, 54, 16, "Back", Ui.shade(accent, 0.5f),
                    () -> client.setScreen(new HubScreen())));
        }
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        c.fillGradient(0, 0, width, height, bgTop, bgBot);
        Ui.panel(c, px, py, pw, ph, panTop, panBot, accent);
        c.drawCenteredTextWithShadow(textRenderer, title.getString(), width / 2, py + 9, accent);
        for (Btn b : btns) b.render(c, textRenderer, mx, my);
        draw(c, mx, my);
        if (!msg.isEmpty()) c.drawCenteredTextWithShadow(textRenderer, msg, width / 2, py + ph - 16, msgCol);
    }

    // NOTE: 1.21.9+ passes a Click object here. If this fails to compile, see README.
    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() == 0) {
            for (Btn b : btns) {
                if (b.on.getAsBoolean() && b.hit(click.x(), click.y())) {
                    b.act.run();
                    return true;
                }
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
