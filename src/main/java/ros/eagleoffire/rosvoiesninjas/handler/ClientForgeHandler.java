package ros.eagleoffire.rosvoiesninjas.handler;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.ClientHooks;
import ros.eagleoffire.rosvoiesninjas.client.Keybindings;
import ros.eagleoffire.rosvoiesninjas.items.SceauItem;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.UseSceauC2SPacket;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.screen.SceauTimerScreen;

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

    @SubscribeEvent
    public static void onLeftClickEmpty(PlayerInteractEvent.LeftClickEmpty event) {
        leftClick(event.getItemStack());
    }

    /** ModEvents cancels this event and the next one afterwards, so that nothing is broken or hit. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getLevel().isClientSide && event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START) {
            leftClick(event.getItemStack());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onAttack(AttackEntityEvent event) {
        if (event.getEntity().level().isClientSide && event.getTarget() instanceof LivingEntity) {
            leftClick(event.getEntity().getMainHandItem());
        }
    }

    private static void leftClick(ItemStack stack) {
        if (!(stack.getItem() instanceof SceauItem sceau)) return;
        if (sceau.getType() == SceauType.EXPLOSIF) {
            Minecraft.getInstance().setScreen(new SceauTimerScreen(SceauItem.getTimer(stack)));
        } else if (sceau.getType() == SceauType.FUMIGENE) {
            ModMessages.sendToServer(new UseSceauC2SPacket());
        }
    }
}
