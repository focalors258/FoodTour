package first.elemental_emerge.register;

import first.elemental_emerge.Elementalemerge;
import first.elemental_emerge.common.item.NonPhaseScaleItem;
import net.minecraft.world.item.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ItemRegister {

    private static final DeferredRegister<Item> Register =
            DeferredRegister.create(ForgeRegistries.ITEMS, Elementalemerge.MODID);

    public static final RegistryObject<Item> CanElementBlockItem =
            Register.register("can_element_block", () -> new BlockItem(BlockRegister.CanElementBlock.get(), new Item.Properties()));

    public static final RegistryObject<NonPhaseScaleItem> NonPhaseScale =
            Register.register("non_phase_scale", () -> new NonPhaseScaleItem(Tiers.DIAMOND, 0, -2.4F, new Item.Properties()));

    public static final RegistryObject<NonPhaseScaleItem> OvercomeEvil =
            Register.register("overcome_evil", () -> new NonPhaseScaleItem(Tiers.DIAMOND, 0, -2.4F, new Item.Properties()));





    public static void register(IEventBus eventBus) {
        Register.register(eventBus);
    }

}
