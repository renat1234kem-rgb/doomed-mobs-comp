package ru.renat.doomedmobscompat;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import net.minecraftforge.common.ForgeConfigSpec;

public final class CompatConfig {
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue PROXY_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> PROXY_ENTITIES;
    public static final ForgeConfigSpec.BooleanValue BULLET_ENABLED;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BULLET_ENTITIES;
    public static final ForgeConfigSpec.BooleanValue BOOST_ENABLED;
    public static final ForgeConfigSpec.BooleanValue BOOST_ONLY_DOOMED;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> BOOST_ENTRIES;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Invisible cutting weapon for mobs whose chainsaw/knife/sword exists only in the model.",
                "Doomed sees the item in the main hand and treats hits as cutting (lacerations) instead of blunt.",
                "The held item is not rendered (checked for psycho, nwmdmobs:flare, nwmdmobs:cursedsoul).")
                .push("proxy_weapon");
        PROXY_ENABLED = b.define("enabled", true);
        PROXY_ENTITIES = b.comment("Entity IDs that get the cutting weapon when their main hand is empty")
                .defineListAllowEmpty("entities",
                        List.of("psycho:murder_chase", "nwmdmobs:flare", "nwmdmobs:cursedsoul"),
                        o -> o instanceof String);
        b.pop();

        b.comment("Projectiles that extend AbstractArrow are treated by Doomed as arrows (an arrow stays in the body).",
                "Listed projectile entities are processed as bullets instead: gunshot wound, bullet fragment or exit wound,",
                "and the hit location is taken from the shooter's aim line.")
                .push("projectile_as_bullet");
        BULLET_ENABLED = b.define("enabled", true);
        BULLET_ENTITIES = b.comment("Projectile entity IDs to process as bullets")
                .defineListAllowEmpty("entities",
                        List.of("nwmdmobs:pyrrha_bullet", "psycho:thrown_knife"),
                        o -> o instanceof String);
        b.pop();

        b.comment("Damage multiplier for mob attacks against players. Doomed wounds scale linearly with damage.",
                "Entry format: \"modid:entity=multiplier\", for example \"psycho:murder_chase=1.5\".")
                .push("damage_boost");
        BOOST_ENABLED = b.define("enabled", true);
        BOOST_ONLY_DOOMED = b.comment("Apply only to players with Doomed active (/doom)")
                .define("only_for_active_doomed_players", true);
        BOOST_ENTRIES = b.comment("List of multipliers")
                .defineListAllowEmpty("multipliers",
                        List.of("psycho:murder_chase=1.5", "nwmdmobs:furfour=2.0"),
                        o -> o instanceof String);
        b.pop();

        SPEC = b.build();
    }

    private CompatConfig() {
    }

    public static Set<String> proxyEntities() {
        Set<String> out = new HashSet<>();
        for (Object o : PROXY_ENTITIES.get()) {
            if (o instanceof String s) {
                out.add(s.trim());
            }
        }
        return out;
    }

    public static Set<String> bulletEntities() {
        Set<String> out = new HashSet<>();
        for (Object o : BULLET_ENTITIES.get()) {
            if (o instanceof String s) {
                out.add(s.trim());
            }
        }
        return out;
    }

    public static Map<String, Double> boostMap() {
        Map<String, Double> out = new HashMap<>();
        for (Object o : BOOST_ENTRIES.get()) {
            if (!(o instanceof String s)) {
                continue;
            }
            int eq = s.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            try {
                double value = Double.parseDouble(s.substring(eq + 1).trim());
                if (value > 0.0 && Double.isFinite(value)) {
                    out.put(s.substring(0, eq).trim(), value);
                }
            } catch (NumberFormatException ignored) {
            }
        }
        return out;
    }
}
