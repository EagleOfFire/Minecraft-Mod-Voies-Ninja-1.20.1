package ros.eagleoffire.rosvoiesninjas.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;

/** Damage of the seals, described in data/rosvoiesninjas/damage_type. It ignores armor: the config gives the hearts really lost. */
public class ModDamageTypes {
    public static final ResourceKey<DamageType> MINE_CHAKRA = key("mine_chakra");
    public static final ResourceKey<DamageType> EXPLOSIF = key("explosif");

    private static ResourceKey<DamageType> key(String name) {
        return ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(ROSVoiesNinjas.MODID, name));
    }

    public static DamageSource source(ResourceKey<DamageType> type, Entity sceau, @Nullable Entity owner) {
        return new DamageSource(sceau.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(type), sceau, owner);
    }
}
