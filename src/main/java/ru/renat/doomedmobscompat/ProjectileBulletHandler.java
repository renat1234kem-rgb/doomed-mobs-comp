package ru.renat.doomedmobscompat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = DoomedMobsCompat.MOD_ID)
public final class ProjectileBulletHandler {
    private ProjectileBulletHandler() {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!CompatConfig.BULLET_ENABLED.get()) {
            return;
        }
        DamageSource source = event.getSource();
        Entity direct = source.getDirectEntity();
        if (direct == null) {
            return;
        }
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(direct.getType());
        if (id == null || !CompatConfig.bulletEntities().contains(id.toString())) {
            return;
        }
        if (!DoomedBridge.isActive(player)) {
            return;
        }
        DamageSourceAccess.clearDirectEntity(source);
    }
}
