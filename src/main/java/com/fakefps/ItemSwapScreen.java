package com.fakefps;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ItemSwapScreen extends Screen {
    private TextFieldWidget itemField;
    private TextFieldWidget mcField;
    private ButtonWidget imageBtn;
    private List<String> images = new ArrayList<>();
    private int imageIndex = -1;
    private String status = "";

    public ItemSwapScreen() {
        super(Text.literal("CrittPvP Items"));
    }

    private Text imageText() {
        if (images.isEmpty()) return Text.literal("Image: no files in config/crittpvp_images");
        if (imageIndex < 0) return Text.literal("Image: none (" + images.size() + " files)");
        return Text.literal("Image: " + images.get(imageIndex));
    }

    @Override
    protected void init() {
        images = ItemSwapMod.images();
        if (imageIndex >= images.size()) imageIndex = -1;
        int cx = this.width / 2;

        itemField = new TextFieldWidget(this.textRenderer, cx - 100, 36, 200, 20, Text.literal("Item"));
        itemField.setMaxLength(64);
        itemField.setPlaceholder(Text.literal("iron_sword"));
        addDrawableChild(itemField);

        mcField = new TextFieldWidget(this.textRenderer, cx - 100, 76, 200, 20, Text.literal("Minecraft item"));
        mcField.setMaxLength(64);
        mcField.setPlaceholder(Text.literal("stick"));
        addDrawableChild(mcField);

        imageBtn = ButtonWidget.builder(imageText(), b -> {
            if (images.isEmpty()) return;
            imageIndex++;
            if (imageIndex >= images.size()) imageIndex = -1;
            b.setMessage(imageText());
        }).dimensions(cx - 100, 102, 200, 20).build();
        addDrawableChild(imageBtn);

        addDrawableChild(ButtonWidget.builder(Text.literal("Apply"), b -> {
            String item = itemField.getText().trim();
            if (item.isEmpty()) {
                status = "Write the item to change";
                return;
            }
            String source;
            if (imageIndex >= 0) {
                source = "img:" + images.get(imageIndex);
            } else if (!mcField.getText().trim().isEmpty()) {
                source = "mc:" + mcField.getText().trim().toLowerCase();
            } else {
                status = "Pick an image or write a Minecraft item";
                return;
            }
            status = ItemSwapMod.apply(this.client, item, source);
        }).dimensions(cx - 100, 130, 98, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Remove"), b -> {
            String item = itemField.getText().trim();
            if (item.isEmpty()) {
                status = "Write the item to restore";
                return;
            }
            status = ItemSwapMod.remove(this.client, item);
        }).dimensions(cx + 2, 130, 98, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Close"), b -> this.close())
                .dimensions(cx - 100, 154, 200, 20).build());

        setInitialFocus(itemField);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int cx = this.width / 2;
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, 8, 0xFFFFFF);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Item to change"), cx - 100, 25, 0xAAAAAA);
        context.drawTextWithShadow(this.textRenderer, Text.literal("Use Minecraft item (optional)"), cx - 100, 65, 0xAAAAAA);

        if (!status.isEmpty()) {
            context.drawCenteredTextWithShadow(this.textRenderer, Text.literal(status), cx, 180, 0xFFFF55);
        }

        int y = 196;
        int shown = 0;
        for (Map.Entry<String, String> e : ItemSwapMod.swaps().entrySet()) {
            if (shown >= 4) break;
            String v = e.getValue().replaceFirst("^(mc|img):", "");
            context.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal(e.getKey() + " -> " + v), cx, y, 0x88FF88);
            y += 11;
            shown++;
        }
    }
  }
