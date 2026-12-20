package com.kartik.frames.screen;

import com.kartik.frames.Frame;
import com.kartik.frames.Replay;
import com.kartik.frames.Storage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;

import java.util.ArrayList;
import java.util.List;

public class PickerScreen extends Screen {
    private final Screen parent;
    private final Frame frame;
    private EditBox box;
    private final List<Button> sugg = new ArrayList<>();

    public PickerScreen(Screen parent, Frame frame) {
        super(Component.literal("Pick a mob or username"));
        this.parent = parent;
        this.frame = frame;
    }

    @Override
    protected void init() {
        box = new EditBox(font, width / 2 - 100, 34, 200, 20, Component.literal("search"));
        box.setResponder(s -> refresh());
        addRenderableWidget(box);
        setInitialFocus(box);
        addRenderableWidget(Button.builder(Component.literal("Pick"), b -> pick())
                .bounds(width / 2 - 100, height - 30, 95, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
                .bounds(width / 2 + 5, height - 30, 95, 20).build());
        refresh();
    }

    private void refresh() {
        for (Button b : sugg) removeWidget(b);
        sugg.clear();
        String q = box.getValue().trim().toLowerCase();
        if (q.startsWith("@")) return;
        int y = 60, n = 0;
        for (EntityType<?> t : BuiltInRegistries.ENTITY_TYPE) {
            if (t == EntityType.PLAYER || !t.canSummon()) continue;
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(t).getPath();
            if (!q.isEmpty() && !id.contains(q)) continue;
            Button b = Button.builder(Component.literal(id), x -> box.setValue(id))
                    .bounds(width / 2 - 100, y, 200, 20).build();
            addRenderableWidget(b);
            sugg.add(b);
            y += 22;
            if (++n >= 7) break;
        }
    }

    private void pick() {
        String text = box.getValue().trim();
        if (text.isEmpty()) return;
        Replay r = new Replay();
        boolean forceUser = text.startsWith("@");
        if (forceUser) text = text.substring(1);
        var mob = forceUser ? java.util.Optional.<EntityType<?>>empty() : EntityType.byString(text);
        if (mob.isPresent()) {
            r.player = false;
            r.target = BuiltInRegistries.ENTITY_TYPE.getKey(mob.get()).toString();
        } else if (text.matches("[A-Za-z0-9_]{1,16}")) {
            r.player = true;
            r.target = text;
            com.kartik.frames.SkinSpoof.load(text);
        } else return;
        frame.replays.add(r);
        Storage.selReplay = frame.replays.size() - 1;
        Storage.save();
        minecraft.setScreen(parent);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.drawCenteredString(font, title, width / 2, 12, 0xFFFFFFFF);
        g.drawCenteredString(font, Component.literal("Type a mob (creeper) or a username (Notch). Use @name to force a username."),
                width / 2, 22, 0xFFAAAAAA);
    }
}
