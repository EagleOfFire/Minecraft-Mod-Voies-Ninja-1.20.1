package ros.eagleoffire.rosvoiesninjas.event;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.commands.VoiesNinjasCommand;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.VoiesNinjasDataSyncS2CPacket;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjasProvider;

@Mod.EventBusSubscriber(modid = ROSVoiesNinjas.MODID)
public class ModEvents {
    @SubscribeEvent
    public static void onCommandsRegister(RegisterCommandsEvent event) {
        VoiesNinjasCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onAttachCapabilitiesPlayer(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            event.addCapability(new ResourceLocation(ROSVoiesNinjas.MODID, "voies_ninjas"), new PlayerVoiesNinjasProvider());
        }
    }

    /** The game creates a new player after a death and after a return from the End: the points have to follow. */
    @SubscribeEvent
    public static void onPlayerCloned(PlayerEvent.Clone event) {
        Player original = event.getOriginal();
        original.reviveCaps();
        original.getCapability(PlayerVoiesNinjasProvider.PLAYER_VOIES_NINJAS).ifPresent(oldVoies ->
                event.getEntity().getCapability(PlayerVoiesNinjasProvider.PLAYER_VOIES_NINJAS).ifPresent(newVoies ->
                        newVoies.copyFrom(oldVoies)));
        original.invalidateCaps();
    }

    @SubscribeEvent
    public static void onPlayerJoinWorld(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getCapability(PlayerVoiesNinjasProvider.PLAYER_VOIES_NINJAS).ifPresent(voies ->
                    ModMessages.sendToPlayer(new VoiesNinjasDataSyncS2CPacket(voies), player));
        }
    }
}
