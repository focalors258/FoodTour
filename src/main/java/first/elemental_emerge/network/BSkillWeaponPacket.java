package first.elemental_emerge.network;

import first.elemental_emerge.api.ISkillWeapon;
import first.elemental_emerge.api.PlayerSkillApi;
import first.elemental_emerge.common.capability.playerPower.IPlayerPowerData;
import first.elemental_emerge.common.capability.playerPower.PlayerPowerData;
import first.elemental_emerge.network.base.ICustomPacketPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public record BSkillWeaponPacket() implements ICustomPacketPayload {

    public BSkillWeaponPacket(){

    }

    @Override
    public void encode(FriendlyByteBuf buffer) {

    }

    @Override
    public void handle(Supplier<NetworkEvent.Context> context) {
   //  context.get().enqueueWork(() -> {
   //      ServerPlayer player = context.get().getSender();
   //      if (player != null) {
   //          if (player.getMainHandItem().getItem() instanceof ISkillWeapon iSkillWeapon) {
   //              PlayerPowerData playerData = PlayerSkillApi.getPlayerData(player);
   //              if (!playerData.isSuperActive()) {
   //                  if (playerData.getPower() > iSkillWeapon.getBChargeCost()) {
   //                      playerData.setPower(playerData.getPower() - iSkillWeapon.getBChargeCost());
   //                      iSkillWeapon.BRelease(player);
   //                      playerData.setSuperPower(playerData.getSuperPower() + iSkillWeapon.getBChargeCost());
   //                  }
   //              } else {
   //                  playerData.setSuperPower(playerData.getSuperPower() - iSkillWeapon.getBChargeCost());
   //                  iSkillWeapon.BRelease(player);
   //              }
   //          }
   //      }
   //  });
    }

}
