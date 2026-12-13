package ros.eagleoffire.rosvoiesninjas.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ROSVoiesNinjas.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ROSVoiesNinjas.MODID);

    public static final RegistryObject<DomeBlock> DOME = BLOCKS.register("dome_barriere", DomeBlock::new);
    public static final RegistryObject<BlockEntityType<DomeBlockEntity>> DOME_ENTITY = BLOCK_ENTITIES.register("dome_barriere",
            () -> BlockEntityType.Builder.of(DomeBlockEntity::new, DOME.get()).build(null));

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
        BLOCK_ENTITIES.register(eventBus);
    }
}
