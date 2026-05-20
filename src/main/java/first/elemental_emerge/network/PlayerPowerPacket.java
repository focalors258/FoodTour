package first.elemental_emerge.network;

import first.elemental_emerge.api.PlayerSkillApi;
import first.elemental_emerge.common.capability.playerPower.PlayerPowerData;
import first.elemental_emerge.network.base.ICustomPacketPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public record PlayerPowerPacket(UUID playerUUID, int maxPower, int power, int maxSuperPower, int superPower) implements ICustomPacketPayload {

    public PlayerPowerPacket(FriendlyByteBuf buffer) {
        this(buffer.readUUID(), buffer.readInt(), buffer.readInt(),buffer.readInt(),buffer.readInt());
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUUID(playerUUID);
        buffer.writeInt(maxPower);
        buffer.writeInt(power);
        buffer.writeInt(maxSuperPower);
        buffer.writeInt(superPower);
    }

    @Override
    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            ClientLevel clientLevel = Minecraft.getInstance().level;
            if (clientLevel != null) {
                Player player = clientLevel.getPlayerByUUID(playerUUID);
                if (player != null) {
                    PlayerSkillApi.getPlayerData(player).setMaxPower(maxPower);
                    PlayerSkillApi.getPlayerData(player).setPower(power);
                    PlayerSkillApi.getPlayerData(player).setMaxSuperPower(maxSuperPower);
                    PlayerSkillApi.getPlayerData(player).setSuperPower(superPower);
                }
            }
        });
    }

}
