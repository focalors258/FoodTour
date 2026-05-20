package first.elemental_emerge.register;

import first.elemental_emerge.Elementalemerge;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;


public class CreativeModeTabRegister {

    public static final DeferredRegister<CreativeModeTab> Register =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Elementalemerge.MODID);

    public static final RegistryObject<CreativeModeTab> FargoSoulTab =
            Register.register(Elementalemerge.MODID, () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.elementalemerge"))
                    .icon(Items.ICE::getDefaultInstance)
                    .displayItems((parameters, output) -> {
                        output.accept(ItemRegister.CanElementBlockItem.get());
                        output.accept(ItemRegister.NonPhaseScale.get());
                        output.accept(ItemRegister.OvercomeEvil.get());




                    }).build()
            );

    public static void register(IEventBus eventBus) {
        Register.register(eventBus);
    }

}
