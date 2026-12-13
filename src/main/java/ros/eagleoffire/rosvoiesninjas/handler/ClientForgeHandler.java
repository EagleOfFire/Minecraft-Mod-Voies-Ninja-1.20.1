package ros.eagleoffire.rosvoiesninjas.handler;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.ClientHooks;
import ros.eagleoffire.rosvoiesninjas.client.Keybindings;

@Mod.EventBusSubscriber(modid = ROSVoiesNinjas.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientForgeHandler {
    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (Keybindings.INSTANCE.OpenVoiesNinjasScreen.consumeClick() && minecraft.player != null) {
            ClientHooks.openVoiesNinjas();
        }
        if (Keybindings.INSTANCE.OpenFuinjutsuScreen.consumeClick() && minecraft.player != null) {
            ClientHooks.openFuinjutsu();
        }
    }
}
