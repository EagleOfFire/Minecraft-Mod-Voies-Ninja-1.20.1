package ros.eagleoffire.rosvoiesninjas.entity.custom;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import ros.eagleoffire.rosvoiesninjas.items.ModItems;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

/**
 * A finished seal, stuck on a block.
 * Each type and rank has its own entity type, so neither needs to be saved or sent to the client.
 */
public class SceauEntity extends AbstractSceauEntity {
    private final SceauType sceauType;
    private final SceauRank rank;

    public SceauEntity(EntityType<? extends SceauEntity> entityType, Level level, SceauType sceauType, SceauRank rank) {
        super(entityType, level);
        this.sceauType = sceauType;
        this.rank = rank;
    }

    public SceauType getSceauType() {
        return sceauType;
    }

    public SceauRank getRank() {
        return rank;
    }

    /** Gives the seal back, when it is broken or when the block behind it is removed. */
    @Override
    public void dropItem(@Nullable Entity breaker) {
        this.playSound(SoundEvents.ITEM_FRAME_BREAK, 1.0F, 1.0F);
        boolean creative = breaker instanceof Player player && player.getAbilities().instabuild;
        if (!creative && this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            this.spawnAtLocation(this.getPickResult());
        }
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(ModItems.sceau(sceauType, rank));
    }

    @Override
    protected Component getTypeName() {
        return this.getPickResult().getHoverName();
    }
}
