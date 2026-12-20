package ru.renat.doomedmobscompat;

import net.minecraftforge.fml.common.Mod;

/**
 * The mod intentionally uses Doomed's data-driven damage profiles and Minecraft tags.
 * No global damage-event replacement is performed here.
 */
@Mod(DoomedMobsCompat.MOD_ID)
public final class DoomedMobsCompat {
    public static final String MOD_ID = "doomedmobscompat";

    public DoomedMobsCompat() {
        // Compatibility is provided by resources under data/doomedmatu and data/minecraft.
    }
}
