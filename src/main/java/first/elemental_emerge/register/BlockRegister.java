package first.elemental_emerge.register;

import first.elemental_emerge.Elementalemerge;
import first.elemental_emerge.common.block.base.ElementBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class BlockRegister {

    private static final DeferredRegister<Block> Register =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Elementalemerge.MODID);

    public static final RegistryObject<Block> CanElementBlock =
            Register.register("can_element_block", ElementBlock::new);

    public static void register(IEventBus eventBus) {
        Register.register(eventBus);
    }

}
