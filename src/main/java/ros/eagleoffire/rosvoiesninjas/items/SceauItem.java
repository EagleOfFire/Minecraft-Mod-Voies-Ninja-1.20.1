package ros.eagleoffire.rosvoiesninjas.items;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import ros.eagleoffire.rosvoiesninjas.entity.ModEntities;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauEntity;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

/** A seal to stick on a block: a right click places it and uses up the item, like an item frame. */
public class SceauItem extends Item {
    private final SceauType type;
    private final SceauRank rank;

    public SceauItem(SceauType type, SceauRank rank, Properties properties) {
        super(properties);
        this.type = type;
        this.rank = rank;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        Direction face = context.getClickedFace();
        BlockPos pos = context.getClickedPos().relative(face);
        if (level.isOutsideBuildHeight(pos) || player != null && !player.mayUseItemAt(pos, face, stack)) {
            return InteractionResult.FAIL;
        }

        SceauEntity sceau = ModEntities.sceau(type, rank).create(level);
        if (sceau == null) return InteractionResult.FAIL;
        sceau.placeAt(pos, face);
        if (!sceau.survives()) return InteractionResult.CONSUME;

        if (!level.isClientSide) {
            sceau.playPlacementSound();
            level.gameEvent(player, GameEvent.ENTITY_PLACE, sceau.position());
            level.addFreshEntity(sceau);
        }
        stack.shrink(1);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
