package ros.eagleoffire.rosvoiesninjas.dome;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.DomesS2CPacket;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * The domes of a level. They are saved with it, and every player who is there receives them, to draw them: the blocks
 * alone do not tell where a sphere starts, nor when it ends.
 */
public class Domes extends SavedData {
    private static final String FILE_NAME = ROSVoiesNinjas.MODID + "_domes";

    private final List<Dome> domes = new ArrayList<>();

    private static Domes of(ServerLevel level) {
        Domes known = level.getDataStorage().computeIfAbsent(Domes::load, Domes::new, FILE_NAME);
        known.domes.removeIf(dome -> dome.end() <= level.getGameTime());
        return known;
    }

    /** Adds a dome. Raised again at the same place, it goes on without a break, and never gets shorter. */
    public static void add(ServerLevel level, Dome dome) {
        Domes known = of(level);
        Dome older = known.domes.stream().filter(other -> other.isAt(dome.center(), dome.radius())).findFirst().orElse(dome);
        known.domes.remove(older);
        known.domes.add(new Dome(dome.center(), dome.radius(), dome.rank(), older.start(), Math.max(older.end(), dome.end())));
        known.setDirty();
        level.players().forEach(Domes::sync);
    }

    /** The dome whose surface is the closest to this position, if there is one within this distance. */
    static Optional<Dome> closest(ServerLevel level, Vec3 position, double distance) {
        return of(level).domes.stream()
                .filter(dome -> dome.distanceToSurface(position) <= distance)
                .min(Comparator.comparingDouble(dome -> dome.distanceToSurface(position)));
    }

    /** Sends a player the domes of the level where they are. */
    public static void sync(ServerPlayer player) {
        ModMessages.sendToPlayer(new DomesS2CPacket(List.copyOf(of(player.serverLevel()).domes)), player);
    }

    private static Domes load(CompoundTag tag) {
        Domes loaded = new Domes();
        for (Tag dome : tag.getList("Domes", Tag.TAG_COMPOUND)) loaded.domes.add(Dome.load((CompoundTag) dome));
        return loaded;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        domes.forEach(dome -> list.add(dome.save()));
        tag.put("Domes", list);
        return tag;
    }
}
