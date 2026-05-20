package first.elemental_emerge.event.forgeEvent;

import first.elemental_emerge.Elementalemerge;
import first.elemental_emerge.api.ElementalState;
import first.elemental_emerge.api.ISkillWeapon;
import first.elemental_emerge.api.PlayerSkillApi;
import first.elemental_emerge.api.SkillButtom;
import first.elemental_emerge.common.blockEntity.base.ElementBlockEntity;
import first.elemental_emerge.common.capability.playerPower.IPlayerPowerData;
import first.elemental_emerge.common.capability.playerPower.PlayerPowerData;
import first.elemental_emerge.common.capability.playerPower.PlayerData;
import first.elemental_emerge.common.tags.Tags;
//import first.elemental_emerge.event.modEvent.PlayerAttackHitEvent;
import first.elemental_emerge.event.modEvent.PlayerAttackHitEvent;
import first.elemental_emerge.network.PlayerPowerPacket;
import first.elemental_emerge.network.base.Network.NetworkEvent;
import first.elemental_emerge.register.AttributeRegistry;
import first.elemental_emerge.register.ElementType;
import first.elemental_emerge.utils.Utils;
import net.bettercombat.api.ComboState;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.List;

import static first.elemental_emerge.api.ElementalAPI.*;
import static first.elemental_emerge.api.ElementalProperties.*;
import static first.elemental_emerge.api.ElementalState.*;



    @Mod.EventBusSubscriber(modid = Elementalemerge.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public  class ModEvent {







        @SubscribeEvent
        public static void p(EntityAttributeModificationEvent e) {
            //   System.out.println(AttributeRegistry.MaxToughness.isPresent());
            e.getTypes().forEach(entity -> {

                if (entity != EntityType.PLAYER) {
                 //  e.add(entity, AttributeRegistry.MaxToughness.get(), 20);//用于怪物和武器
                 //  e.add(entity, AttributeRegistry.SmashTime.get(), 200);//基础值
                 //  e.add(entity, AttributeRegistry.MaxWarn.get(), 100);





                }else{
                    e.add(entity, AttributeRegistry.SkillDamage.get(), 0);
                    e.add(entity, AttributeRegistry.LeftDamage.get(), 0);//用于玩家
                    e.add(entity, AttributeRegistry.RightDamage.get(), 0);
                    e.add(entity, AttributeRegistry.KillSkillDamage.get(), 0);//用于玩家
                }


            });

        }





        @SubscribeEvent
        public static void registerCapabilities(RegisterCapabilitiesEvent event) {
            event.register(PlayerPowerData.class);
        }

    }







