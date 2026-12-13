package ros.eagleoffire.rosvoiesninjas;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import ros.eagleoffire.rosvoiesninjas.entity.ModEntities;
import ros.eagleoffire.rosvoiesninjas.items.ModCreativeModTabs;
import ros.eagleoffire.rosvoiesninjas.items.ModItems;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(ROSVoiesNinjas.MODID)
public class ROSVoiesNinjas {
    public static final String MODID = "rosvoiesninjas";

    public ROSVoiesNinjas() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModCreativeModTabs.register(modEventBus);
        ModEntities.register(modEventBus);
        ModItems.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModMessages::register);
    }
}
