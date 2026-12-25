package com.jprogaming.quicksettingdowngrade;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.slf4j.Logger;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;

/** Reports freezes during gameplay, and how much of each one was Java memory cleanup. */
public class FreezeLogger {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final long FREEZE_MS = 500;
    private static final long CHAT_COOLDOWN_MS = 30_000;

    private long lastFrame;
    private long lastGc;
    private long lastMessage;

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getInstance();
        // Ignore menus, pause, loading and alt-tab, where long gaps are normal.
        if (mc.level == null || mc.player == null || mc.screen != null || !mc.isWindowActive()) {
            lastFrame = 0;
            return;
        }

        long now = System.nanoTime() / 1_000_000;
        long gc = gcMillis();
        if (lastFrame != 0 && now - lastFrame >= FREEZE_MS) {
            long frozen = now - lastFrame;
            long cleanup = gc - lastGc;
            long maxMb = Runtime.getRuntime().maxMemory() >> 20;
            long usedMb = (Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory()) >> 20;
            String report = String.format("Freeze %d ms, memory cleanup %d ms, memory %d/%d MB",
                    frozen, cleanup, usedMb, maxMb);
            LOGGER.warn(report);
            if (now - lastMessage >= CHAT_COOLDOWN_MS) {
                lastMessage = now;
                mc.player.displayClientMessage(Component.literal("[Quick Setting Downgrade] " + report), false);
            }
        }
        lastFrame = now;
        lastGc = gc;
    }

    private static long gcMillis() {
        long total = 0;
        for (GarbageCollectorMXBean bean : ManagementFactory.getGarbageCollectorMXBeans()) {
            total += Math.max(0, bean.getCollectionTime());
        }
        return total;
    }
}
