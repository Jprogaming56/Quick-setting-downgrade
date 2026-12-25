package com.jprogaming.quicksettingdowngrade;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.network.NetworkConstants;

@Mod(QuickSettingDowngrade.MOD_ID)
public class QuickSettingDowngrade {
    public static final String MOD_ID = "quicksettingdowngrade";

    public QuickSettingDowngrade() {
        // Client-only mod: don't require it on servers.
        ModLoadingContext.get().registerExtensionPoint(IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(
                        () -> NetworkConstants.IGNORESERVERONLY, (remote, isServer) -> true));

        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(new FirstLaunch());
            MinecraftForge.EVENT_BUS.register(new FreezeLogger());
        }
    }
}
