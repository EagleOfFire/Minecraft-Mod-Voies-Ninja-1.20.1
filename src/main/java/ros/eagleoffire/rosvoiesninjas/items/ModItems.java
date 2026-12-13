package ros.eagleoffire.rosvoiesninjas.items;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, ROSVoiesNinjas.MODID);

    /** One item per seal type and rank, for example sceau_explosif_item_rank_d. */
    private static final Table<SceauType, SceauRank, RegistryObject<Item>> SCEAUX = HashBasedTable.create();

    static {
        for (SceauType type : SceauType.values()) {
            for (SceauRank rank : SceauRank.values()) {
                SCEAUX.put(type, rank, ITEMS.register("sceau_" + type.getId() + "_item_rank_" + rank.getId(),
                        () -> new SceauItem(type, rank, new Item.Properties())));
            }
        }
    }

    public static Item sceau(SceauType type, SceauRank rank) {
        return SCEAUX.get(type, rank).get();
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
