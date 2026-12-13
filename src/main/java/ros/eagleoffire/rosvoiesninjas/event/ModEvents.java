package ros.eagleoffire.rosvoiesninjas.event;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.commands.VoiesNinjasCommand;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauExplosifEntity;
import ros.eagleoffire.rosvoiesninjas.items.SceauItem;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.VoiesNinjasDataSyncS2CPacket;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRules;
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

    /** Checked every second. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && player.tickCount % 20 == 0) {
            SceauRules.dropExtra(player);
        }
    }

    @SubscribeEvent
    public static void onItemPickup(EntityItemPickupEvent event) {
        if (event.getItem().getItem().getItem() instanceof SceauItem && !SceauRules.canCarryMore(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    /** The left click of some seals does something else than breaking the block, see ClientForgeHandler. */
    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (SceauItem.hasLeftClick(event.getItemStack())) {
            event.setCanceled(true);
        }
    }

    /** Nor does it hit anybody. It still breaks the seals stuck on a block. */
    @SubscribeEvent
    public static void onAttack(AttackEntityEvent event) {
        if (event.getTarget() instanceof LivingEntity && SceauItem.hasLeftClick(event.getEntity().getMainHandItem())) {
            event.setCanceled(true);
        }
    }

    /** An explosive seal already hurt those around it, with the numbers of the config: its explosion only breaks blocks. */
    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate event) {
        if (event.getExplosion().getDirectSourceEntity() instanceof SceauExplosifEntity) {
            event.getAffectedEntities().clear();
        }
    }

    @SubscribeEvent
    public static void onPlayerJoinWorld(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            player.getCapability(PlayerVoiesNinjasProvider.PLAYER_VOIES_NINJAS).ifPresent(voies ->
                    ModMessages.sendToPlayer(new VoiesNinjasDataSyncS2CPacket(voies), player));
        }
    }
}
