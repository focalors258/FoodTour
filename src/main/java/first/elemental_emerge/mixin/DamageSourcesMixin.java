package first.elemental_emerge.mixin;

import first.elemental_emerge.mixinTool.DamageSourcesMember;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import javax.annotation.Nullable;


@Mixin(DamageSources.class)
public abstract class DamageSourcesMixin implements DamageSourcesMember {


    @Shadow
    protected abstract DamageSource source(ResourceKey<DamageType> p_270957_);

    @Shadow
    protected abstract DamageSource source(ResourceKey<DamageType> p_270142_, @org.jetbrains.annotations.Nullable Entity p_270696_);

    @Shadow protected abstract DamageSource source(ResourceKey<DamageType> p_270076_, @org.jetbrains.annotations.Nullable Entity p_270656_, @org.jetbrains.annotations.Nullable Entity p_270242_);

    public DamageSource $source(ResourceKey<DamageType> p_270957_) {

        return source(p_270957_);


    }

    public DamageSource $source(ResourceKey<DamageType> p_270142_, @Nullable Entity p_270696_) {
        return source(p_270142_, p_270696_);
    }

    public DamageSource $source(ResourceKey<DamageType> p_270076_, @Nullable Entity p_270656_, @Nullable Entity p_270242_) {
    return   source(p_270076_,p_270656_,p_270242_);
    }


}
