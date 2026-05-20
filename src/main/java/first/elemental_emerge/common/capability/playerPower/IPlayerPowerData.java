package first.elemental_emerge.common.capability.playerPower;

import net.minecraftforge.common.capabilities.AutoRegisterCapability;

@AutoRegisterCapability
public interface IPlayerPowerData {
    int getMaxPower();
    void setMaxPower(int maxPower);
    int getPower();
    void setPower(int power);
}
