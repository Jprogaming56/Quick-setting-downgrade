package com.jprogaming.quicksettingdowngrade;

import com.mojang.logging.LogUtils;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.PrioritizeChunkUpdates;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Runs once per instance, as soon as the game has finished loading. */
public class FirstLaunch {
    private static final Logger LOGGER = LogUtils.getLogger();

    private final Path marker = FMLPaths.CONFIGDIR.get().resolve("quicksettingdowngrade-1.1.done");
    private boolean finished;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (finished || event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        // Wait for the loading overlay to go away. Works with custom main menus too.
        if (mc.getOverlay() != null || (mc.screen == null && mc.level == null)) return;
        finished = true;

        if (Files.exists(marker)) return;

        try {
            lowerVanillaSettings(mc);
            List<String> changed = ModConfigs.lower(
                    FMLPaths.CONFIGDIR.get(), id -> ModList.get().isLoaded(id), LOGGER::warn);
            Files.writeString(marker, "Low settings applied. Delete this file to apply them again.\n"
                    + "Mod configs changed: " + changed + "\n");
            LOGGER.info("Applied lowest graphics settings. Mod configs changed: {}", changed);

            SystemToast.add(mc.getToasts(), SystemToast.SystemToastIds.PERIODIC_NOTIFICATION,
                    Component.literal("Graphics set to lowest"),
                    Component.literal(changed.isEmpty() ? "Vanilla settings updated" : "Restart to finish mod settings"));
        } catch (IOException | RuntimeException e) {
            // No marker is written, so it tries again on the next launch.
            LOGGER.error("Could not apply low graphics settings", e);
        }
    }

    private static void lowerVanillaSettings(Minecraft mc) {
        Options options = mc.options;
        options.graphicsMode().set(GraphicsStatus.FAST);
        options.renderDistance().set(2);
        options.simulationDistance().set(5);
        options.cloudStatus().set(CloudStatus.OFF);
        options.particles().set(ParticleStatus.MINIMAL);
        options.ambientOcclusion().set(false);
        options.entityShadows().set(false);
        options.entityDistanceScaling().set(0.5);
        options.biomeBlendRadius().set(0);
        // A steady cap leaves spare CPU for chunk loading and memory cleanup.
        options.framerateLimit().set(60);
        options.enableVsync().set(false);
        options.prioritizeChunkUpdates().set(PrioritizeChunkUpdates.NONE);

        if (options.mipmapLevels().get() != 0) {
            options.mipmapLevels().set(0);
            mc.updateMaxMipLevel(0);
            mc.delayTextureReload();
        }
        options.save();
    }
}
