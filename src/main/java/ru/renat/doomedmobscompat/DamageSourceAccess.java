package ru.renat.doomedmobscompat;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

final class DamageSourceAccess {
    private static final Logger LOGGER = LogManager.getLogger(DoomedMobsCompat.MOD_ID);
    private static Field directField;
    private static boolean broken;

    private DamageSourceAccess() {
    }

    static boolean clearDirectEntity(DamageSource source) {
        if (broken) {
            return false;
        }
        Entity direct = source.getDirectEntity();
        if (direct == null) {
            return false;
        }
        try {
            Field field = directField;
            if (field == null) {
                if (source.getEntity() == direct) {
                    return false;
                }
                for (Field candidate : DamageSource.class.getDeclaredFields()) {
                    if (Modifier.isStatic(candidate.getModifiers()) || !Entity.class.isAssignableFrom(candidate.getType())) {
                        continue;
                    }
                    candidate.setAccessible(true);
                    if (candidate.get(source) == direct) {
                        field = candidate;
                        break;
                    }
                }
                if (field == null) {
                    broken = true;
                    LOGGER.warn("Could not locate the direct entity field of DamageSource; projectile_as_bullet is disabled");
                    return false;
                }
                directField = field;
            }
            field.set(source, null);
            return true;
        } catch (Throwable t) {
            broken = true;
            LOGGER.warn("Could not edit DamageSource; projectile_as_bullet is disabled", t);
            return false;
        }
    }
}
