package ru.renat.doomedmobscompat;

import java.lang.reflect.Method;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;

final class DoomedBridge {
    private static boolean initialised;
    private static Method getData;
    private static Method isActive;

    private DoomedBridge() {
    }

    static boolean isActive(Player player) {
        try {
            if (!initialised) {
                initialised = true;
                Class<?> util = Class.forName("net.mattlives.doomedmatu.capability.DoomedDataUtil");
                Class<?> data = Class.forName("net.mattlives.doomedmatu.capability.DoomedData");
                getData = util.getMethod("get", Player.class);
                isActive = data.getMethod("isActive");
            }
            if (getData == null || isActive == null) {
                return true;
            }
            Object result = getData.invoke(null, player);
            if (!(result instanceof Optional<?> optional) || optional.isEmpty()) {
                return false;
            }
            return Boolean.TRUE.equals(isActive.invoke(optional.get()));
        } catch (Throwable t) {
            getData = null;
            isActive = null;
            return true;
        }
    }
}
