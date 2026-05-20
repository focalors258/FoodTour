package first.elemental_emerge.network;

import first.elemental_emerge.api.PlayerSkillApi;
import first.elemental_emerge.common.capability.playerPower.PlayerPowerData;
import first.elemental_emerge.network.base.ICustomPacketPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record SuperSkillWeaponPacket() implements ICustomPacketPayload {

    public SuperSkillWeaponPacket(){

    }

    @Override
    public void encode(FriendlyByteBuf buffer) {

    }

    @Override
    public void handle(Supplier<NetworkEvent.Context> context) {
    //    context.get().enqueueWork(() -> {
    //        ServerPlayer player = context.get().getSender();
    //        if (player != null) {
    //            PlayerPowerData playerData = PlayerSkillApi.getPlayerData(player);
    //            if (!playerData.isSuperActive() && playerData.getSuperPower() == playerData.getMaxSuperPower()) {
    //                playerData.setSuperActive(true);
    //            }
    //        }
    //    });

    }

}

