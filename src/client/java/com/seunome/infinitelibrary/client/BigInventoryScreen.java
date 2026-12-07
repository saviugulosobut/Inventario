package com.seunome.infinitelibrary.client;

import com.seunome.infinitelibrary.BigInventoryScreenHandler;
import com.seunome.infinitelibrary.ViewPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

public class BigInventoryScreen extends HandledScreen<BigInventoryScreenHandler> {
    private static final Identifier TEXTURE = Identifier.ofVanilla("textures/gui/container/generic_54.png");
    private static final int ROWS = BigInventoryScreenHandler.ROWS;
    private static final int TRACK_H = ROWS * 18;
    private static final int THUMB_H = 20;

    private TextFieldWidget search;
    private int scroll = 0;
    private boolean dragging = false;

    public BigInventoryScreen(BigInventoryScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundHeight = 114 + ROWS * 18;
        this.playerInventoryTitleY = this.backgroundHeight - 94;
    }

    @Override
    protected void init() {
        super.init();
        String old = search == null ? "" : search.getText();
        search = new TextFieldWidget(this.textRenderer, this.x + 80, this.y + 4, 90, 12, Text.literal("Pesquisar"));
        search.setMaxLength(32);
        search.setText(old);
        search.setSuggestion(old.isEmpty() ? "Pesquisar..." : "");
        search.setChangedListener(s -> {
            search.setSuggestion(s.isEmpty() ? "Pesquisar..." : "");
            scroll = 0;
            sendView();
        });
        addDrawableChild(search);
    }

    private int maxScroll() {
        return Math.max(0, handler.getTotalRows() - ROWS);
    }

    private void sendView() {
        ClientPlayNetworking.send(new ViewPayload(scroll, search.getText()));
    }

    private void setScroll(int value) {
        int n = MathHelper.clamp(value, 0, maxScroll());
        if (n != scroll) {
            scroll = n;
            sendView();
        }
    }

    private int trackX() { return this.x + this.backgroundWidth + 4; }
    private int trackY() { return this.y + 18; }

    private void setScrollFromMouse(double mouseY) {
        int max = maxScroll();
        if (max == 0) return;
        double f = (mouseY - trackY() - THUMB_H / 2.0) / (TRACK_H - THUMB_H);
        setScroll((int) Math.round(MathHelper.clamp(f, 0, 1) * max));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        setScroll(scroll - (int) Math.signum(vertical));
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseX >= trackX() && mouseX < trackX() + 8
                && mouseY >= trackY() && mouseY < trackY() + TRACK_H) {
            dragging = true;
            setScrollFromMouse(mouseY);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging) {
            setScrollFromMouse(mouseY);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
            return true;
        }
        if (search.isFocused()) {
            search.keyPressed(keyCode, scanCode, modifiers);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        context.drawTexture(TEXTURE, this.x, this.y, 0, 0, this.backgroundWidth, ROWS * 18 + 17);
        context.drawTexture(TEXTURE, this.x, this.y + ROWS * 18 + 17, 0, 126, this.backgroundWidth, 96);

        int tx = trackX();
        int ty = trackY();
        context.fill(tx, ty, tx + 8, ty + TRACK_H, 0xFF373737);
        int max = maxScroll();
        int thumbY = ty + (max == 0 ? 0 : (int) ((TRACK_H - THUMB_H) * (scroll / (float) max)));
        context.fill(tx + 1, thumbY, tx + 7, thumbY + THUMB_H, max == 0 ? 0xFF777777 : 0xFFC6C6C6);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
    }
}
