package ru.renat.doomedmobscompat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = DoomedMobsCompat.MOD_ID)
public final class ProxyWeaponHandler {
    private static final String MARKER = "DoomedMobsCompatProxy";

    private ProxyWeaponHandler() {
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (!(event.getEntity() instanceof Mob mob)) {
            return;
        }
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        if (id == null) {
            return;
        }
        boolean wanted = CompatConfig.PROXY_ENABLED.get() && CompatConfig.proxyEntities().contains(id.toString());
        ItemStack held = mob.getItemBySlot(EquipmentSlot.MAINHAND);
        if (isProxy(held)) {
            if (!wanted) {
                mob.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            }
            return;
        }
        if (!wanted || !held.isEmpty()) {
            return;
        }
        ItemStack proxy = new ItemStack(Items.SHEARS);
        proxy.getOrCreateTag().putBoolean(MARKER, true);
        mob.setItemSlot(EquipmentSlot.MAINHAND, proxy);
        mob.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    private static boolean isProxy(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(MARKER);
    }
}
