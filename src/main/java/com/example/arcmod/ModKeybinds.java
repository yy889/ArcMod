package com.example.arcmod;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.lwjgl.glfw.GLFW;

/**
 * A single key mapping that opens the demo screen.
 *
 * Registration goes on the mod event bus as early as possible, because
 * RegisterKeyMappingsEvent is dispatched long before client setup runs.
 * Press handling polls on the Forge event bus during the client tick;
 * Forge documents InputEvent as unsuitable for this because it only covers
 * keyboard and mouse, not every input type.
 */
final class ModKeybinds {
    static final KeyMapping OPEN_DEMO = new KeyMapping(
            "key.arcmod.open_demo",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.arcmod"
    );

    private ModKeybinds() {
    }

    /** Call once from the mod constructor on the client. */
    static void register(IEventBus modBus) {
        modBus.addListener(ModKeybinds::onRegisterKeys);
        MinecraftForge.EVENT_BUS.addListener(ModKeybinds::onClientTick);
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_DEMO);
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        // The tick event fires twice per tick; handle presses once, at the end.
        if (event.phase != TickEvent.Phase.END) return;

        // consumeClick returns true once per unhandled press, so this drains
        // queued presses without spinning.
        while (OPEN_DEMO.consumeClick()) {
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.screen == null) {
                minecraft.setScreen(new DemoScreen());
            }
        }
    }
}
