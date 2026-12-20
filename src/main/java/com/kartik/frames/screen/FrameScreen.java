package com.kartik.frames.screen;

import com.kartik.frames.Frame;
import com.kartik.frames.Replay;
import com.kartik.frames.Storage;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class FrameScreen extends Screen {
    public FrameScreen() { super(Component.literal("Kartik Frames")); }

    @Override
    protected void init() { rebuild(); }

    private void rebuild() {
        clearWidgets();
        int y = 34;
        for (int i = 0; i < Storage.frames.size() && i < 9; i++) {
            final int idx = i;
            Frame f = Storage.frames.get(i);
            addRenderableWidget(Button.builder(
                    Component.literal((idx == Storage.selFrame ? "> " : "") + f.name),
                    b -> { Storage.selFrame = idx; Storage.selReplay = -1; rebuild(); })
                    .bounds(20, y, 140, 20).build());
            y += 22;
        }
        addRenderableWidget(Button.builder(Component.literal("+ Create Frame"), b -> {
            Frame f = new Frame();
            f.name = "Frame " + (Storage.frames.size() + 1);
            Storage.frames.add(f);
            Storage.selFrame = Storage.frames.size() - 1;
            Storage.selReplay = -1;
            Storage.save();
            rebuild();
        }).bounds(20, height - 30, 140, 20).build());

        Frame cur = Storage.current();
        if (cur != null) {
            int ry = 34;
            for (int i = 0; i < cur.replays.size() && i < 9; i++) {
                final int idx = i;
                Replay r = cur.replays.get(i);
                addRenderableWidget(Button.builder(
                        Component.literal((idx == Storage.selReplay ? "[REC] " : "") + r.label()),
                        b -> { Storage.selReplay = idx; rebuild(); })
                        .bounds(180, ry, 200, 20).build());
                addRenderableWidget(Button.builder(Component.literal("X"), b -> {
                    cur.replays.remove(idx);
                    if (Storage.selReplay >= cur.replays.size()) Storage.selReplay = -1;
                    Storage.save();
                    rebuild();
                }).bounds(384, ry, 20, 20).build());
                ry += 22;
            }
            addRenderableWidget(Button.builder(Component.literal("+ Add Replay"),
                    b -> minecraft.gui.setScreen(new PickerScreen(this, cur)))
                    .bounds(180, height - 30, 110, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(width - 100, height - 30, 80, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        g.centeredText(font, title, width / 2, 12, 0xFFFFFFFF);
        g.text(font, Component.literal("Frames"), 20, 22, 0xFFAAAAAA);
        g.text(font, Component.literal("Replays (click one to select it for recording)"), 180, 22, 0xFFAAAAAA);
        g.text(font, Component.literal("Alt = record / stop    Ctrl = view Frame    K = this menu"), 20, height - 46, 0xFFFFFF55);
    }
}
