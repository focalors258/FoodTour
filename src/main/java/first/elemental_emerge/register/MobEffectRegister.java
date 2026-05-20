package first.elemental_emerge.register;

import first.elemental_emerge.Elementalemerge;
import first.elemental_emerge.common.block.base.ElementBlock;
import first.elemental_emerge.common.entity.effect.BaseMobEffect;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import software.bernie.geckolib.core.object.Color;

public class MobEffectRegister extends MobEffects {

    public static final DeferredRegister<MobEffect> Register =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, Elementalemerge.MODID);


    public static final RegistryObject<MobEffect> NonPhaseScaleAtt =
            Register.register("nonphasescale_att",()->new BaseMobEffect(MobEffectCategory.NEUTRAL, Color.ofRGB(255,255,255).getColor())
                    .addAttributeModifier(AttributeRegistry.LeftDamage.get(),"a1b2c3d4-e5f6-7890-abcd-ef1234567890",0.1f, AttributeModifier.Operation.ADDITION));








    public static void register(IEventBus eventBus) {
        Register.register(eventBus);
    }

}
