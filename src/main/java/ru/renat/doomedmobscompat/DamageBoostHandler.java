package ru.renat.doomedmobscompat;

import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = DoomedMobsCompat.MOD_ID)
public final class DamageBoostHandler {
    private DamageBoostHandler() {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!CompatConfig.BOOST_ENABLED.get()) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (attacker == null) {
            return;
        }
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(attacker.getType());
        if (id == null) {
            return;
        }
        Map<String, Double> boosts = CompatConfig.boostMap();
        Double multiplier = boosts.get(id.toString());
        if (multiplier == null || multiplier == 1.0) {
            return;
        }
        if (CompatConfig.BOOST_ONLY_DOOMED.get() && !DoomedBridge.isActive(player)) {
            return;
        }
        event.setAmount((float) (event.getAmount() * multiplier));
    }
}
