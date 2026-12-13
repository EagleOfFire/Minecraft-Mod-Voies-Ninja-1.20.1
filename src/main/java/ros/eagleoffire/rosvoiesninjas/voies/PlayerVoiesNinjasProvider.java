package ros.eagleoffire.rosvoiesninjas.voies;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/** Attaches the points to the player and saves them with the rest of the player's data. */
public class PlayerVoiesNinjasProvider implements ICapabilitySerializable<CompoundTag> {
    public static final Capability<PlayerVoiesNinjas> PLAYER_VOIES_NINJAS = CapabilityManager.get(new CapabilityToken<>() {});

    private final PlayerVoiesNinjas voies = new PlayerVoiesNinjas();
    private final LazyOptional<PlayerVoiesNinjas> optional = LazyOptional.of(() -> voies);

    @Override
    public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> capability, @Nullable Direction side) {
        return PLAYER_VOIES_NINJAS.orEmpty(capability, optional);
    }

    @Override
    public CompoundTag serializeNBT() {
        return voies.saveNBTData();
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        voies.loadNBTData(tag);
    }
}
