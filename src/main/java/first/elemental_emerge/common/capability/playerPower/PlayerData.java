package first.elemental_emerge.common.capability.playerPower;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class PlayerData implements ICapabilityProvider, INBTSerializable<CompoundTag> {

    public static final Capability<PlayerPowerData> PowerData = CapabilityManager.get(new CapabilityToken<>() {
    });

    public static PlayerPowerData  getPowerData(Player player){
        PlayerPowerData[] powerData=new PlayerPowerData[1];
        player.getCapability(PlayerData.PowerData).ifPresent(onSpecial ->{
            powerData[0]= onSpecial;
        });
        return powerData[0];
    }







    private PlayerPowerData IPlayerPowerData =  new PlayerPowerData();
    private final LazyOptional<PlayerPowerData> optional = LazyOptional.of(() -> {
        if (IPlayerPowerData == null) {
            IPlayerPowerData = new PlayerPowerData();
        }
        return IPlayerPowerData;
    });

    @Override
    public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
        if (cap == PowerData) {
            return optional.cast();
        }
        return LazyOptional.empty();
    }

    @Override
    public CompoundTag serializeNBT() {
        return IPlayerPowerData.serializeNBT();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        IPlayerPowerData.deserializeNBT(nbt);
    }

}
