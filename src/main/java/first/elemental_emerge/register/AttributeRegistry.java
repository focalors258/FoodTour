package first.elemental_emerge.register;


import first.elemental_emerge.Elementalemerge;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Supplier;

public  class AttributeRegistry {


    //注意 DeferredRegister类型需写在开头
    public static final DeferredRegister<Attribute> ATTRIBUTE = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, Elementalemerge.MODID);

    public static final RegistryObject<Attribute> LeftDamage = registryAttribute("left_damage", () -> new RangedAttribute("attribute.left_damage", 0.0D, 0.0D, 2000D).setSyncable(true));

    public static final RegistryObject<Attribute> RightDamage = registryAttribute("right_damage", () -> new RangedAttribute("attribute.right_damage", 0.0D, 0.0D, 2000D).setSyncable(true));

    public static final RegistryObject<Attribute> SkillDamage = registryAttribute("skill_damage", () -> new RangedAttribute("attribute.skill_damage", 0.0D, 0.0D, 2000D).setSyncable(true));

    public static final RegistryObject<Attribute> KillSkillDamage = registryAttribute("kill_skill_damage", () -> new RangedAttribute("attribute.kill_skill_damage", 0.0D, 0.0D, 2000D).setSyncable(true));

    //玩家使用
//   public static final RegistryObject<Attribute> PlayerMaxToughness = registryAttribute("left_damage", () -> new RangedAttribute("attribute.entity_bar.max_toughness", 0.0D, 0.0D, 2000D).setSyncable(true));

//   //韧性值 怪物和武器使用
//   public static final RegistryObject<Attribute> MaxToughness = registryAttribute("max_toughness", () -> new RangedAttribute("attribute.entity_bar.max_toughness", 0.0D, 0.0D, 2000D).setSyncable(true));

//   //倒地时间
//   public static final RegistryObject<Attribute> SmashTime = registryAttribute("smash_time", () -> new RangedAttribute("attribute.entity_bar.smash_time", 0.0D, 0.0D, 999999D).setSyncable(true));

//   //警戒值
//   public static final RegistryObject<Attribute> MaxWarn = registryAttribute("warn", () -> new RangedAttribute("attribute.entity_bar.warn", 0.0D, 0.0D, 1000).setSyncable(true));

//   public static final RegistryObject<Attribute> Hidden = registryAttribute("hidden", () -> new RangedAttribute("attribute.entity_bar.hidden", 0.0D, 0.0D, 1000).setSyncable(true));




//   public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES,
//           IPC.MODID);hidden


    //   public static final DeferredRegister<Attribute> KUBEJS_ATTRIBUTE= DeferredRegister.create(ForgeRegistries.ATTRIBUTES, "kubejs");

    public static RegistryObject<Attribute> registryAttribute(String name, Supplier<? extends Attribute> sup) {


      //  System.out.println(47543);

        return ATTRIBUTE.register(name, sup);


    }


}
