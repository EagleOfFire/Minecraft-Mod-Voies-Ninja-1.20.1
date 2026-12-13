package ros.eagleoffire.rosvoiesninjas.items;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.entity.ModEntities;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauEntity;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauExplosifEntity;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauEffects;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRules;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.utils.Messages;

import java.util.List;

/**
 * A finished seal. A right click sticks it on a block, or uses it at once for the chakra and barrier seals.
 * A left click sets the timer of an explosive seal, and releases a smoke seal (see ClientForgeHandler).
 */
public class SceauItem extends Item {
    /** Timer of an explosive seal, in seconds. */
    private static final String TIMER = "Minuterie";

    private final SceauType type;
    private final SceauRank rank;

    public SceauItem(SceauType type, SceauRank rank, Properties properties) {
        super(properties);
        this.type = type;
        this.rank = rank;
    }

    public SceauType getType() {
        return type;
    }

    public SceauRank getRank() {
        return rank;
    }

    public static int getTimer(ItemStack stack) {
        return stack.hasTag() ? stack.getTag().getInt(TIMER) : 0;
    }

    public static void setTimer(ItemStack stack, int seconds) {
        if (seconds > 0) {
            stack.getOrCreateTag().putInt(TIMER, seconds);
        } else {
            stack.removeTagKey(TIMER);
        }
    }

    /** The chakra and barrier seals are never stuck on a block. */
    private boolean isUsedInHand() {
        return type == SceauType.CHAKRA || type == SceauType.BARRIERE;
    }

    /** A left click sets the timer of an explosive seal, and releases a smoke seal. */
    public static boolean hasLeftClick(ItemStack stack) {
        return stack.getItem() instanceof SceauItem sceau && (sceau.type == SceauType.EXPLOSIF || sceau.type == SceauType.FUMIGENE);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!this.isUsedInHand()) return InteractionResultHolder.pass(stack);
        if (player instanceof ServerPlayer serverPlayer) SceauEffects.useInHand(serverPlayer, hand);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    /** The server decides alone: only it knows the rules, and it sends the new stack to the client. */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (this.isUsedInHand()) return InteractionResult.PASS;
        Level level = context.getLevel();
        if (level.isClientSide) return InteractionResult.SUCCESS;

        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        Direction face = context.getClickedFace();
        BlockPos pos = context.getClickedPos().relative(face);
        if (level.isOutsideBuildHeight(pos) || player != null && !player.mayUseItemAt(pos, face, stack)) {
            return InteractionResult.FAIL;
        }
        if (player != null && !SceauRules.canUse(player, type, rank)) {
            if (player instanceof ServerPlayer serverPlayer) {
                Messages.say(serverPlayer, "sceau_level", SceauRules.requiredLevel(type, rank));
            }
            return InteractionResult.FAIL;
        }

        SceauEntity sceau = ModEntities.sceau(type, rank).create(level);
        if (sceau == null) return InteractionResult.FAIL;
        sceau.placeAt(pos, face);
        if (player != null) sceau.setOwner(player);
        if (!sceau.survives()) return InteractionResult.CONSUME;

        if (sceau instanceof SceauExplosifEntity explosif) explosif.light(getTimer(stack));
        sceau.playPlacementSound();
        level.gameEvent(player, GameEvent.ENTITY_PLACE, sceau.position());
        level.addFreshEntity(sceau);
        stack.shrink(1);
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        if (getTimer(stack) > 0) {
            tooltip.add(Component.translatable("tooltip." + ROSVoiesNinjas.MODID + ".timer", getTimer(stack)).withStyle(ChatFormatting.GRAY));
        }
    }
}
