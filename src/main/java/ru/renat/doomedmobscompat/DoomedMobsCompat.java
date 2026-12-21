package ru.renat.doomedmobscompat;

import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(DoomedMobsCompat.MOD_ID)
public final class DoomedMobsCompat {
    public static final String MOD_ID = "doomedmobscompat";

    public DoomedMobsCompat() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CompatConfig.SPEC, "doomedmobscompat-common.toml");
    }
}
