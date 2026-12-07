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
    private static final String[] NAMES = {"On key", "Off key", "Delay key", "Hitbox key"};
    private final ButtonWidget[] buttons = new ButtonWidget[4];
    private int waiting = -1;

    public ClickerScreen() {
        super(Text.literal("CrittPvP"));
    }

    private static int getKey(int i) {
        ClickerConfig c = ClickerMod.cfg;
        return switch (i) {
            case 0 -> c.onKey;
            case 1 -> c.offKey;
            case 2 -> c.delayKey;
            default -> c.hitboxKey;
        };
    }

    private static void setKey(int i, int k) {
        ClickerConfig c = ClickerMod.cfg;
        switch (i) {
            case 0 -> c.onKey = k;
            case 1 -> c.offKey = k;
            case 2 -> c.delayKey = k;
            default -> c.hitboxKey = k;
        }
    }

    private static Text keyText(int i) {
        int key = getKey(i);
        String k = key < 0 ? "None" : InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
        return Text.literal(NAMES[i] + ": " + k);
    }

    @Override
    protected void init() {
        ClickerConfig cfg = ClickerMod.cfg;
        int cx = this.width / 2;
        waiting = -1;

        for (int i = 0; i < 4; i++) {
            final int idx = i;
            buttons[i] = ButtonWidget.builder(keyText(i), b -> {
                waiting = idx;
                b.setMessage(Text.literal(NAMES[idx] + ": press a key..."));
            }).dimensions(cx - 100, 24 + i * 22, 200, 20).build();
            addDrawableChild(buttons[i]);
        }

        addDrawableChild(new ValueSlider(cx - 100, 118, 200, 20, "Delay", cfg.delay, v -> cfg.delay = v));
        addDrawableChild(new ValueSlider(cx - 100, 140, 200, 20, "Aim Strength", cfg.aim, v -> cfg.aim = v));
        addDrawableChild(new ValueSlider(cx - 100, 162, 200, 20, "Hitbox Expand", cfg.hitbox, v -> cfg.hitbox = v));

        addDrawableChild(ButtonWidget.builder(Text.literal("Save"), b -> {
            cfg.save();
            this.close();
        }).dimensions(cx - 100, 190, 200, 20).build());
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (waiting >= 0) {
            setKey(waiting, keyCode == GLFW.GLFW_KEY_ESCAPE ? -1 : keyCode);
            waiting = -1;
            for (int i = 0; i < 4; i++) buttons[i].setMessage(keyText(i));
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 8, 0xFFFFFF);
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
