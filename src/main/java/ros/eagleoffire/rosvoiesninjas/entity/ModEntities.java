package ros.eagleoffire.rosvoiesninjas.entity;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauEntity;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauExplosifEntity;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

public class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ROSVoiesNinjas.MODID);

    /** One entity type per seal type and rank, for example sceau_explosif_niv1 for rank D. */
    private static final Table<SceauType, SceauRank, RegistryObject<EntityType<SceauEntity>>> SCEAUX = HashBasedTable.create();

    static {
        for (SceauType type : SceauType.values()) {
            for (SceauRank rank : SceauRank.values()) {
                String name = "sceau_" + type.getId() + "_niv" + rank.getLevel();
                SCEAUX.put(type, rank, ENTITY_TYPES.register(name, () ->
                        EntityType.Builder.<SceauEntity>of((entityType, level) -> createSceau(entityType, level, type, rank), MobCategory.MISC)
                                .sized(1F, 1F).clientTrackingRange(10).updateInterval(Integer.MAX_VALUE).build(name)));
            }
        }
    }

    private static SceauEntity createSceau(EntityType<SceauEntity> entityType, Level level, SceauType type, SceauRank rank) {
        return type == SceauType.EXPLOSIF
                ? new SceauExplosifEntity(entityType, level, rank)
                : new SceauEntity(entityType, level, type, rank);
    }

    public static EntityType<SceauEntity> sceau(SceauType type, SceauRank rank) {
        return SCEAUX.get(type, rank).get();
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
