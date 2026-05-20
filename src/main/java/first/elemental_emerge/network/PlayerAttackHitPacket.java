package first.elemental_emerge.network;

import first.elemental_emerge.event.modEvent.PlayerAttackHitEvent;
import first.elemental_emerge.network.base.ICustomPacketPayload;
import net.bettercombat.api.ComboState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public record PlayerAttackHitPacket(UUID playerUUID, boolean isOffhand, ComboState comboState, List<Integer> targetIdList) implements ICustomPacketPayload {

    public PlayerAttackHitPacket(FriendlyByteBuf buffer) {
        this(buffer.readUUID(), buffer.readBoolean(), new ComboState(buffer.readInt(), buffer.readInt()), buffer.readList(FriendlyByteBuf::readInt));
    }

    @Override
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeUUID(playerUUID);
        buffer.writeBoolean(isOffhand);
       buffer.writeInt(comboState.current());
       buffer.writeInt(comboState.total());
        buffer.writeCollection(targetIdList, FriendlyByteBuf::writeInt);
    }

    @Override
    public void handle(Supplier<NetworkEvent.Context> context) {
        context.get().enqueueWork(() -> {
            Player player = context.get().getSender();
            if (player != null && player.getUUID().equals(playerUUID)) {
                Level level = player.level();
                List<LivingEntity> targetList = targetIdList.stream().map(level::getEntity)
                        .filter(entity -> entity instanceof LivingEntity)
                        .map(entity -> (LivingEntity) entity)
                        .toList();
                MinecraftForge.EVENT_BUS.post(new PlayerAttackHitEvent(player, isOffhand, comboState, targetList));
            }
        });
    }

}
