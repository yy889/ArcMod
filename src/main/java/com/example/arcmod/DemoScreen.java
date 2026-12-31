package com.example.arcmod;

import arc.backend.minecraft.ArcScreen;
import arc.input.KeyCode;
import arc.scene.Scene;
import arc.scene.event.InputEvent;
import arc.scene.event.InputListener;
import arc.scene.event.Touchable;
import arc.scene.ui.CheckBox;
import arc.scene.ui.Label;
import arc.scene.ui.Slider;
import arc.scene.ui.TextButton;
import arc.scene.ui.TextField;
import arc.scene.ui.layout.Table;
import com.github.squi2rel.arc.ui.ArcStyles;

/**
 * A demo screen built with Arc's scene graph, with a draggable panel.
 *
 * Everything here is plain Arc API; no Minecraft widgets are involved.
 * ArcLib's ArcScreen hosts the scene and forwards mouse, keyboard and scroll
 * events into it.
 *
 * Dragging notes:
 * <ul>
 * <li>ArcScreen's constructor passes the scene to
 *     {@link arc.backend.minecraft.ArcRuntime#buildInContainer}, which moves
 *     whatever the builder adds to the stage into a plain container via
 *     addChild. A Table added there is therefore not inside a cell and its
 *     position survives the container's layout pass.</li>
 * <li>The panel is packed so it has a size without a cell to size it.</li>
 * <li>Only the header row of the panel is a drag handle, so the slider and
 *     the text field keep working normally.</li>
 * </ul>
 */
public class DemoScreen extends ArcScreen {
    private final Panel panel;

    public DemoScreen() {
        super("ArcMod Demo", scene -> {
            // A placeholder builder; the real panel is created below because it
            // needs to be reachable from the screen instance.
            Table root = new Table();
            root.setFillParent(true);
            root.touchable = Touchable.childrenOnly;
            scene.add(root);
        });
        panel = new Panel();
        root().addChild(panel);
        panel.pack();
        // Centring happens on the first draw: the container has no size yet.
    }

    /**
     * The demo widgets, draggable by its title row.
     *
     * Buttons, slider and text field are added through cells, which is fine:
     * the table lays out its own children and the panel itself is the element
     * that moves.
     */
    private static final class Panel extends Table {
        private final State state = new State();

        Panel() {
            background(ArcStyles.panel);
            defaults().pad(4f).growX();
            touchable = Touchable.enabled;

            // -- Title row, used as the drag handle -------------------------
            Table header = new Table();
            header.background(ArcStyles.panel);
            header.touchable = Touchable.enabled;
            header.addListener(new DragListener(this));

            Label title = new Label("ArcMod Demo", ArcStyles.label);
            title.setColor(ArcStyles.accent);
            header.add(title).left().pad(4f);

            add(header).width(420f).padBottom(8f).row();

            // -- Counter ----------------------------------------------------
            Label counter = new Label("Clicked 0 times", ArcStyles.label);
            add(counter).row();
            TextButton clickButton = new TextButton("Click me", ArcStyles.textButton);
            clickButton.clicked(() -> {
                state.clicks++;
                counter.setText("Clicked " + state.clicks + " time" + (state.clicks == 1 ? "" : "s"));
            });
            add(clickButton).height(36f).row();

            // -- Slider controlled by a checkbox -----------------------------
            Slider slider = new Slider(0f, 100f, 1f, false, ArcStyles.slider);
            slider.setValue(50f);

            Label volume = new Label("Volume: 50", ArcStyles.label);
            slider.changed(() -> volume.setText("Volume: " + (int) slider.getValue()));

            CheckBox box = new CheckBox("Enable slider", ArcStyles.checkBox);
            box.setChecked(true);
            box.changed(() -> {
                slider.setDisabled(!box.isChecked());
                volume.setText(box.isChecked()
                        ? "Volume: " + (int) slider.getValue()
                        : "Slider disabled");
            });

            add(box).padTop(8f).row();
            add(slider).height(30f).row();
            add(volume).row();

            // -- Text field with a live echo ---------------------------------
            Label echo = new Label("Type something above", ArcStyles.label);
            TextField field = new TextField("", ArcStyles.textField);
            field.setMessageText("your text here");
            field.changed(() -> echo.setText(
                    field.getText().isEmpty() ? "Type something above" : "You typed: " + field.getText()));

            add(field).height(32f).padTop(10f).row();
            add(echo).row();

            // -- Close -------------------------------------------------------
            TextButton close = new TextButton("Close", ArcStyles.textButton);
            close.clicked(() -> net.minecraft.client.Minecraft.getInstance().setScreen(null));
            add(close).height(36f).padTop(12f).row();
        }

        /** Places the panel in the middle of the screen once it has been sized. */
        void centerOnScreen() {
            arc.scene.Element parent = this.parent;
            if (parent == null) return;
            setPosition(
                    (parent.getWidth() - getWidth()) / 2f,
                    (parent.getHeight() - getHeight()) / 2f);
        }

        /**
         * Centres the panel the first time it actually draws.
         *
         * The container is empty during the screen constructor: ArcScreen sets
         * fillParent only after building, and a fillParent element takes its
         * size from the parent inside validate(). By draw time that has run, so
         * the container finally has the screen size.
         */
        @Override
        public void draw() {
            if (!placed && parent != null && parent.getWidth() > 0f) {
                centerOnScreen();
                clamp(this);
                placed = true;
            }
            super.draw();
        }

        private boolean placed;
    }

    /**
     * Moves the panel by the pointer delta in handle-local coordinates.
     *
     * Returning true from touchDown keeps the listener receiving drag and up
     * events after the cursor leaves the header, which is what makes fast
     * drags feel natural.
     */
    private static final class DragListener extends InputListener {
        private final Panel target;
        private float lastX, lastY;

        DragListener(Panel target) {
            this.target = target;
        }

        @Override
        public boolean touchDown(InputEvent event, float x, float y, int pointer, KeyCode button) {
            if (button != KeyCode.mouseLeft) return false;
            lastX = x;
            lastY = y;
            return true;
        }

        @Override
        public void touchDragged(InputEvent event, float x, float y, int pointer) {
            target.moveBy(x - lastX, y - lastY);
            clamp(target);
            lastX = x;
            lastY = y;
        }
    }

    /** Keeps the panel inside its parent after a drag. */
    private static void clamp(Panel panel) {
        arc.scene.Element parent = panel.parent;
        if (parent == null) return;

        float width = parent.getWidth();
        float height = parent.getHeight();
        if (width <= 0f || height <= 0f) return;

        float x = Math.max(0f, Math.min(panel.x, width - panel.getWidth()));
        float y = Math.max(0f, Math.min(panel.y, height - panel.getHeight()));
        if (x != panel.x || y != panel.y) panel.setPosition(x, y);
    }

    /** Per-screen widget state. */
    private static final class State {
        int clicks;
    }
}
