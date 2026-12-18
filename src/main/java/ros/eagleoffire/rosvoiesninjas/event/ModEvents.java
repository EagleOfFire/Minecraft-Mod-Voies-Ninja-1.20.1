package ros.eagleoffire.rosvoiesninjas.event;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.block.ModBlocks;
import ros.eagleoffire.rosvoiesninjas.commands.VoiesNinjasCommand;
import ros.eagleoffire.rosvoiesninjas.dome.DomeImpacts;
import ros.eagleoffire.rosvoiesninjas.dome.Domes;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauExplosifEntity;
import ros.eagleoffire.rosvoiesninjas.items.SceauItem;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.HiddenPlayerS2CPacket;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRules;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;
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
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 == 0) SceauRules.dropExtra(player);

        PlayerVoiesNinjas voies = PlayerVoiesNinjas.of(player);
        voies.getInfiltration().tick(player, voies);
        voies.getSensoriel().tick(player);
    }

    /** Somebody comes into view: their new neighbour has to know if a technique hides them. */
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            boolean hidden = PlayerVoiesNinjas.of(target).getInfiltration().isHidden();
            ModMessages.sendToPlayer(new HiddenPlayerS2CPacket(target.getUUID(), hidden), viewer);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) PlayerVoiesNinjas.of(player).getInfiltration().onLogout(player);
    }

    /** Both the one who is hurt and the one who strikes, by hand or with a projectile, can become visible again. */
    @SubscribeEvent
    public static void onDamage(LivingDamageEvent event) {
        if (event.getAmount() <= 0) return;
        if (event.getEntity() instanceof ServerPlayer player) PlayerVoiesNinjas.of(player).getInfiltration().onDamage(player);

        Entity striker = event.getSource().getEntity();
        Entity weapon = event.getSource().getDirectEntity();
        if (striker instanceof ServerPlayer player && (weapon == striker || weapon instanceof Projectile)) {
            PlayerVoiesNinjas.of(player).getInfiltration().onAttack(player);
        }
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) PlayerVoiesNinjas.of(player).getInfiltration().onJump(player);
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

    /** Runs last: another mod can make the projectile go through. The particle projectiles of MagicSpells do not come here. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onProjectileImpact(ProjectileImpactEvent event) {
        if (event.getProjectile().level() instanceof ServerLevel level && event.getRayTraceResult() instanceof BlockHitResult hit
                && level.getBlockState(hit.getBlockPos()).is(ModBlocks.DOME.get())) {
            DomeImpacts.stop(level, event.getProjectile(), hit.getLocation());
        }
    }

    /** Also called when a player changes dimension: they need what the new one contains. */
    @SubscribeEvent
    public static void onPlayerJoinWorld(EntityJoinLevelEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ModMessages.sync(player);
            Domes.sync(player);
        }
    }
}
