package first.elemental_emerge.common.blockEntity.base;

import first.elemental_emerge.register.BlockEntityRegister;
import first.elemental_emerge.register.ElementType;
import first.elemental_emerge.register.ParticleRegister;
import first.elemental_emerge.utils.ParticleUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public class ElementBlockEntity extends BlockEntity {

    private final Map<ElementType, Integer> ElementPower;

    public ElementBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityRegister.ElementBlockEntity.get(), blockPos, blockState);
        ElementPower = new HashMap<>();
    }

    public boolean isAllowed(ElementType elementType){
        return true;
    }

    public void addElement(ElementType elementType, int power) {
        if (isAllowed(elementType)) {
            ElementPower.put(elementType, power);
        }
    }

    public void tick() {
        animateTick();
        updateData();
    }

    public void updateData() {
        if (level != null && !level.isClientSide() && !ElementPower.isEmpty()) {
            ElementPower.replaceAll(((elementType, integer) -> --integer));
            ElementPower.entrySet().removeIf(entry -> entry.getValue() <= 0);
            setChanged();
            BlockState blockState = getBlockState();
            BlockPos blockPos = getBlockPos();
            level.sendBlockUpdated(blockPos, blockState, blockState, 3);
        }
    }

    public void animateTick() {
        BlockPos blockPos = getBlockPos();
        if (level != null && !level.isClientSide() && level.getBlockEntity(blockPos) instanceof ElementBlockEntity elementBlock) {
            for (Map.Entry<ElementType, Integer> type : elementBlock.getElementPower().entrySet()) {
                if (type.getValue() % 20 == 0) {
                    ParticleOptions particle = switch (type.getKey()) {
                        case Ice -> ParticleTypes.SNOWFLAKE;
                        case Fire -> ParticleTypes.FLAME;
                        case Lightning -> ParticleRegister.LightingParticle.get();
                    };
                    ParticleUtils.spawnParticleSphere((ServerLevel) level, blockPos.getCenter(), particle, 1, 50, 0.5F);
                }
            }
        }
    }

    public Map<ElementType, Integer> getElementPower() {
        return ElementPower;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NotNull CompoundTag getUpdateTag() {
        CompoundTag compoundtag = new CompoundTag();
        this.saveAdditional(compoundtag);
        return compoundtag;
    }

    @Override
    protected void saveAdditional(@NotNull CompoundTag tag) {
        super.saveAdditional(tag);
        CompoundTag elementTag = new CompoundTag();
        for (Map.Entry<ElementType, Integer> entry : ElementPower.entrySet()) {
            elementTag.putInt(entry.getKey().name(), entry.getValue());
        }
        tag.put("ElementPower", elementTag);
    }

    @Override
    public void load(@NotNull CompoundTag tag) {
        super.load(tag);
        ElementPower.clear();
        if (tag.contains("ElementPower")) {
            CompoundTag elementTag = tag.getCompound("ElementPower");
            for (ElementType type : ElementType.values()) {
                if (elementTag.contains(type.name())) {
                    ElementPower.put(type, elementTag.getInt(type.name()));
                }
            }
        }
    }

}
