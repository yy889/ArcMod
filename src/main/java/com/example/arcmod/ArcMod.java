package com.example.arcmod;

import com.mojang.logging.LogUtils;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Entry point of the mod.
 *
 * ArcLib performs its own Arc setup during client startup, so Core, ArcRuntime
 * and the main Arc scene exist by the time a screen or overlay is created.
 *
 * Key bindings are registered immediately rather than from FMLClientSetupEvent:
 * RegisterKeyMappingsEvent is dispatched before client setup, so a listener
 * added later would never see it.
 */
@Mod(ArcMod.MOD_ID)
public final class ArcMod {
    public static final String MOD_ID = "arcmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    @SuppressWarnings("removal")
    public ArcMod(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();

        // Client-only: these classes touch client APIs and must not load on a server.
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.init(modBus));

        LOGGER.info("ArcMod constructed");
    }

    /** Holds every client-only hook so a dedicated server never loads these classes. */
    private static final class ClientHooks {
        static void init(IEventBus modBus) {
            ModKeybinds.register(modBus);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(ClientHooks::onClientTick);
        }

        private static void onClientTick(net.minecraftforge.event.TickEvent.ClientTickEvent event) {
            if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;

            // The Arc scene only exists once ArcLib finished client setup.
            HudOverlay.install();
            HudOverlay.update();
        }
    }
}
