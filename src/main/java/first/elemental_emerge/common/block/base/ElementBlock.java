package first.elemental_emerge.common.block.base;

import first.elemental_emerge.common.blockEntity.base.ElementBlockEntity;
import first.elemental_emerge.register.BlockEntityRegister;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ElementBlock extends BaseEntityBlock {

    public ElementBlock() {
        super(Properties.of().mapColor(MapColor.STONE));
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NotNull Level level, @NotNull BlockState state, @NotNull BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, BlockEntityRegister.ElementBlockEntity.get(), (lvl, blockPos, blockState, cosmicCrucibleBlock) -> cosmicCrucibleBlock.tick());
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NotNull BlockPos pos, @NotNull BlockState state) {
        return new ElementBlockEntity(pos, state);
    }

}
