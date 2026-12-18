package ros.eagleoffire.rosvoiesninjas;

import net.minecraft.server.MinecraftServer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.server.ServerLifecycleHooks;
import ros.eagleoffire.rosvoiesninjas.block.ModBlocks;
import ros.eagleoffire.rosvoiesninjas.config.ModClientConfigs;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.entity.ModEntities;
import ros.eagleoffire.rosvoiesninjas.items.ModCreativeModTabs;
import ros.eagleoffire.rosvoiesninjas.items.ModItems;
import ros.eagleoffire.rosvoiesninjas.magicspells.SpellCastListener;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(ROSVoiesNinjas.MODID)
public class ROSVoiesNinjas {
    public static final String MODID = "rosvoiesninjas";

    public ROSVoiesNinjas() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ModCommonConfigs.SPEC, MODID + "/" + MODID + "-common.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, ModClientConfigs.SPEC, ModClientConfigs.FILE);

        ModBlocks.register(modEventBus);
        ModCreativeModTabs.register(modEventBus);
        ModEntities.register(modEventBus);
        ModItems.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ModCommonConfigs::onLoad);
        modEventBus.addListener(this::onConfigChange);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ModMessages::register);
        event.enqueueWork(SpellCastListener::register);
    }

    /** Forge noticed that the file changed while the server runs: the menus of the players follow. */
    private void onConfigChange(final ModConfigEvent.Reloading event) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null && event.getConfig().getSpec() == ModCommonConfigs.SPEC) {
            server.execute(() -> ModMessages.syncEverybody(server));
        }
    }
}
