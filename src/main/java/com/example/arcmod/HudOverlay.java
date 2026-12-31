package com.example.arcmod;

import arc.backend.minecraft.ArcRuntime;
import arc.input.KeyCode;
import arc.scene.Scene;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Table;
import com.github.squi2rel.arc.ui.ArcStyles;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;

/**
 * A persistent overlay, like an FPS counter, that can be dragged around.
 *
 * ArcLib already draws the main Arc scene every frame: its GameRendererMixin
 * calls ArcSceneHost#draw before Minecraft flushes the frame. An element added
 * to that scene therefore stays visible in game with no extra render hook.
 *
 * Layout notes:
 * <ul>
 * <li>The panel is added with {@code addChild}, not through a table cell.
 *     {@link Table#layout()} calls setBounds on every cell's element, which
 *     would undo a drag on the next layout pass.</li>
 * <li>Because it is not in a cell, nothing sizes it, so it is packed
 *     explicitly after its children are added.</li>
 * <li>The surrounding full-screen table is {@code childrenOnly}, so clicks
 *     anywhere but on the panel still reach the game. The panel itself must
 *     stay {@code enabled} to receive the drag.</li>
 * </ul>
 */
public final class HudOverlay {
    private static final float margin = 6f;

    private static Table root;
    private static Table panel;
    private static Label fpsLabel;
    private static Label posLabel;
    private static boolean placed;

    private HudOverlay() {
    }

    /** Builds the overlay once and adds it to the Arc main scene. */
    static void install() {
        if (root != null) return;

        Scene scene = ArcRuntime.scene();
        if (scene == null) {
            // ArcLib finishes its client setup before the first in-world tick,
            // so this only happens on the earliest ticks of a session.
            return;
        }

        root = new Table();
        root.setFillParent(true);
        root.touchable = Touchable.childrenOnly;

        panel = new Table();
        panel.background(ArcStyles.translucentPanel);
        panel.touchable = Touchable.enabled;
        panel.addListener(new DragListener());

        fpsLabel = new Label("FPS: --");
        posLabel = new Label("");
        panel.add(fpsLabel).left().row();
        panel.add(posLabel).left().row();

        // Sizes the panel from its contents; nothing in the parent does it.
        panel.pack();

        root.addChild(panel);
        scene.root.addChild(root);

        ArcMod.LOGGER.info("ArcMod HUD overlay installed");
    }

    /**
     * Puts the panel in the bottom-right corner the first time the scene has a
     * real size. Afterwards it stays wherever the user left it.
     */
    private static void placeInitial() {
        if (placed) return;

        float width = root.getWidth();
        float height = root.getHeight();
        if (width <= 0f || height <= 0f) return;

        panel.setPosition(width - panel.getWidth() - margin, margin);
        placed = true;
    }

    /** Refreshes the text. Called once per client tick, not per frame. */
    static void update() {
        if (root == null || fpsLabel == null) return;
        if (!ArcRuntime.initialized()) return;

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.player == null) {
            // Not in a world: hide and stop doing work.
            root.visible = false;
            return;
        }
        root.visible = true;

        placeInitial();

        fpsLabel.setText("FPS: " + minecraft.getFps());

        BlockPos pos = minecraft.player.blockPosition();
        posLabel.setText("XYZ: " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
    }

    /**
     * Drags the panel by the pointer delta in panel-local coordinates.
     *
     * Local coordinates stay continuous while the panel moves, so their
     * difference keeps the grabbed point under the cursor.
     */
    private static final class DragListener extends InputListener {
        private float lastX, lastY;

        @Override
        public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button) {
            if (button != KeyCode.mouseLeft) return false;
            lastX = x;
            lastY = y;
            // Returning true keeps this listener receiving drag and up events
            // even when the cursor leaves the panel.
            return true;
        }

        @Override
        public void touchDragged(InputEvent event, float x, float y, int pointer) {
            panel.moveBy(x - lastX, y - lastY);
            clampToScene();
            lastX = x;
            lastY = y;
        }

        @Override
        public void touchUp(InputEvent event, float x, float y, int pointer, KeyCode button) {
            placed = true;
        }
    }

    /** Keeps the whole panel inside the scene after a drag or a window resize. */
    private static void clampToScene() {
        float width = root.getWidth();
        float height = root.getHeight();
        if (width <= 0f || height <= 0f) return;

        float x = Math.max(0f, Math.min(panel.x, width - panel.getWidth()));
        float y = Math.max(0f, Math.min(panel.y, height - panel.getHeight()));
        if (x != panel.x || y != panel.y) {
            panel.setPosition(x, y);
        }
    }
}
