package com.fakefps;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.function.IntConsumer;

public class ClickerScreen extends Screen {
    private int waiting = 0;
    private ButtonWidget onBtn;
    private ButtonWidget offBtn;

    public ClickerScreen() {
        super(Text.literal("CrittPvP"));
    }

    private static Text keyText(String name, int key) {
        String k = key < 0 ? "None" : InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
        return Text.literal(name + ": " + k);
    }

    @Override
    protected void init() {
        ClickerConfig cfg = ClickerMod.cfg;
        int cx = this.width / 2;

        onBtn = ButtonWidget.builder(keyText("On key", cfg.onKey), b -> {
            waiting = 1;
            b.setMessage(Text.literal("On key: press a key..."));
        }).dimensions(cx - 100, 60, 200, 20).build();
        addDrawableChild(onBtn);

        offBtn = ButtonWidget.builder(keyText("Off key", cfg.offKey), b -> {
            waiting = 2;
            b.setMessage(Text.literal("Off key: press a key..."));
        }).dimensions(cx - 100, 85, 200, 20).build();
        addDrawableChild(offBtn);

        addDrawableChild(new ValueSlider(cx - 100, 115, 200, 20, "Delay", cfg.delay, v -> cfg.delay = v));
        addDrawableChild(new ValueSlider(cx - 100, 140, 200, 20, "Aim Strength", cfg.aim, v -> cfg.aim = v));
        addDrawableChild(new ValueSlider(cx - 100, 165, 200, 20, "Hitbox Expand", cfg.hitbox, v -> cfg.hitbox = v));

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> {
            cfg.save();
            this.close();
        }).dimensions(cx - 100, 200, 200, 20).build());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waiting != 0) {
            int k = keyCode == GLFW.GLFW_KEY_ESCAPE ? -1 : keyCode;
            if (waiting == 1) ClickerMod.cfg.onKey = k;
            else ClickerMod.cfg.offKey = k;
            waiting = 0;
            onBtn.setMessage(keyText("On key", ClickerMod.cfg.onKey));
            offBtn.setMessage(keyText("Off key", ClickerMod.cfg.offKey));
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 30, 0xFFFFFF);
    }

    private static class ValueSlider extends SliderWidget {
        private final String label;
        private final IntConsumer setter;

        ValueSlider(int x, int y, int w, int h, String label, int value, IntConsumer setter) {
            super(x, y, w, h, Text.empty(), (value - 1) / 999.0);
            this.label = label;
            this.setter = setter;
            updateMessage();
        }

        private int val() {
            return 1 + (int) Math.round(this.value * 999);
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(label + ": " + val()));
        }

        @Override
        protected void applyValue() {
            setter.accept(val());
        }
    }
  }
