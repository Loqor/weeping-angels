package dev.loqor.lwa.core.util;

import net.fabricmc.loader.api.FabricLoader;

public class DependencyChecker {

    private static final boolean HAS_AIT = doesModExist("ait");

    public static boolean doesModExist(String modid) {
        return FabricLoader.getInstance().isModLoaded(modid);
    }

    public static boolean isAITPresent() {
        return HAS_AIT;
    }
}
