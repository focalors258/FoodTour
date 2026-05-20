package first.elemental_emerge.mixinTool;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Shadow;

public interface DamageSourcesMember {

     DamageSource $source(ResourceKey<DamageType> p_270957_);

 DamageSource $source(ResourceKey<DamageType> p_270142_,  Entity p_270696_);

DamageSource $source(ResourceKey<DamageType> p_270076_,  Entity p_270656_,  Entity p_270242_);





}
