package first.elemental_emerge.register;

import first.elemental_emerge.Elementalemerge;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ParticleRegister {

    private static final DeferredRegister<ParticleType<?>> Register =
            DeferredRegister.create(Registries.PARTICLE_TYPE, Elementalemerge.MODID);

    public static final RegistryObject<SimpleParticleType> LightingParticle =
            Register.register("lighting_particle", () -> new SimpleParticleType(true));

    public static void register(IEventBus eventBus){
        Register.register(eventBus);
    }

}
