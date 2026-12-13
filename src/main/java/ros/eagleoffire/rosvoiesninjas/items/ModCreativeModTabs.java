package ros.eagleoffire.rosvoiesninjas.items;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

public class ModCreativeModTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TAB =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ROSVoiesNinjas.MODID);

    public static final RegistryObject<CreativeModeTab> ROS_VOIES_NINJAS_TAB = CREATIVE_MODE_TAB.register("ros_voies_ninjas_tab",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItems.sceau(SceauType.EXPLOSIF, SceauRank.S)))
                    .title(Component.translatable("creativetab.ros_voies_ninjas_tab"))
                    .displayItems((pParameters, pOutput) -> {
                        for (SceauType type : SceauType.values()) {
                            for (SceauRank rank : SceauRank.values()) {
                                pOutput.accept(ModItems.sceau(type, rank));
                            }
                        }
                    })
                    .build());


    public static void register(IEventBus eventBus){
        CREATIVE_MODE_TAB.register(eventBus);
    }
}
