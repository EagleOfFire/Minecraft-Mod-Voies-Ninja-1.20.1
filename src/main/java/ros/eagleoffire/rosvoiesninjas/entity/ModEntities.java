package ros.eagleoffire.rosvoiesninjas.entity;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.entity.custom.MarqueEntity;
import ros.eagleoffire.rosvoiesninjas.entity.custom.NuageFumigeneEntity;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauDessinEntity;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauEntity;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauExplosifEntity;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauFumigeneEntity;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauMineEntity;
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
                SCEAUX.put(type, rank, register("sceau_" + type.getId() + "_niv" + rank.getLevel(),
                        (entityType, level) -> createSceau(entityType, level, type, rank), 1F));
            }
        }
    }

    public static final RegistryObject<EntityType<SceauDessinEntity>> SCEAU_DESSIN = register("sceau_dessin", SceauDessinEntity::new, 1F);
    public static final RegistryObject<EntityType<NuageFumigeneEntity>> NUAGE_FUMIGENE = register("nuage_fumigene", NuageFumigeneEntity::new, 0.5F);

    public static final RegistryObject<EntityType<MarqueEntity>> MARQUE = ENTITY_TYPES.register("marque", () ->
            EntityType.Builder.<MarqueEntity>of(MarqueEntity::new, MobCategory.MISC).sized(0.5F, 0.5F).noSave().clientTrackingRange(4).build("marque"));

    /** None of these entities moves: their position is only sent once. */
    private static <T extends Entity> RegistryObject<EntityType<T>> register(
            String name, EntityType.EntityFactory<T> factory, float size) {
        return ENTITY_TYPES.register(name, () -> EntityType.Builder.of(factory, MobCategory.MISC)
                .sized(size, size).clientTrackingRange(10).updateInterval(Integer.MAX_VALUE).build(name));
    }

    private static SceauEntity createSceau(EntityType<SceauEntity> entityType, Level level, SceauType type, SceauRank rank) {
        return switch (type) {
            case EXPLOSIF -> new SceauExplosifEntity(entityType, level, rank);
            case MINE_CHAKRA -> new SceauMineEntity(entityType, level, rank);
            case FUMIGENE -> new SceauFumigeneEntity(entityType, level, rank);
            default -> new SceauEntity(entityType, level, type, rank);
        };
    }

    public static EntityType<SceauEntity> sceau(SceauType type, SceauRank rank) {
        return SCEAUX.get(type, rank).get();
    }

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}
