package ros.eagleoffire.rosvoiesninjas.entity.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.magicspells.MagicSpellsCommands;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

/** A smoke seal left as a trap: it releases its cloud when somebody comes close. */
public class SceauFumigeneEntity extends SceauPiegeEntity {
    public SceauFumigeneEntity(EntityType<? extends SceauEntity> entityType, Level level, SceauRank rank) {
        super(entityType, level, SceauType.FUMIGENE, rank);
    }

    @Override
    protected double triggerSize() {
        return 2 * ModCommonConfigs.FUMIGENE_TRIGGER_DISTANCE.get();
    }

    @Override
    protected int armingTicks() {
        return 0;
    }

    @Override
    protected void goOff(ServerLevel level) {
        if (MagicSpellsCommands.castAt(level, this.position(), ModCommonConfigs.FUMIGENE.get(this.getRank()).spell().get())) return;
        NuageFumigeneEntity.release(level, this.position(), this.getRank(), this.getOwnerId());
    }
}
