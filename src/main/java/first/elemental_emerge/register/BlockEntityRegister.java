package first.elemental_emerge.register;

import first.elemental_emerge.Elementalemerge;
import first.elemental_emerge.common.blockEntity.base.ElementBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class BlockEntityRegister {

    private static final DeferredRegister<BlockEntityType<?>> Register =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Elementalemerge.MODID);

    public static final RegistryObject<BlockEntityType<ElementBlockEntity>> ElementBlockEntity = Register.register(
            "element_block_entity",
            () -> BlockEntityType.Builder.of(
                    ElementBlockEntity::new,
                    BlockRegister.CanElementBlock.get()
            ).build(null)
    );

    public static void register(IEventBus eventBus) {
        Register.register(eventBus);
    }


}
