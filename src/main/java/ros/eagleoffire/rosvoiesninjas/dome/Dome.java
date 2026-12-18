package ros.eagleoffire.rosvoiesninjas.dome;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.phys.Vec3;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;

/** A dome raised by a barrier seal. It starts and ends at a game time. */
public record Dome(BlockPos center, int radius, SceauRank rank, long start, long end) {
    public static Dome load(CompoundTag tag) {
        return new Dome(NbtUtils.readBlockPos(tag.getCompound("Center")), tag.getInt("Radius"),
                SceauRank.valueOf(tag.getString("Rank")), tag.getLong("Start"), tag.getLong("End"));
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.put("Center", NbtUtils.writeBlockPos(center));
        tag.putInt("Radius", radius);
        tag.putString("Rank", rank.name());
        tag.putLong("Start", start);
        tag.putLong("End", end);
        return tag;
    }

    /** Center of the sphere. */
    public Vec3 middle() {
        return Vec3.atCenterOf(center);
    }

    public boolean isAt(BlockPos center, int radius) {
        return this.center.equals(center) && this.radius == radius;
    }

    public double distanceToSurface(Vec3 position) {
        return Math.abs(position.distanceTo(this.middle()) - radius);
    }
}
