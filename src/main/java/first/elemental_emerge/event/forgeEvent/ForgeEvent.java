package first.elemental_emerge.event.forgeEvent;

import com.google.gson.Gson;
import first.elemental_emerge.Elementalemerge;
import first.elemental_emerge.api.ElementalState;
import first.elemental_emerge.api.ISkillWeapon;
import first.elemental_emerge.api.PlayerSkillApi;
import first.elemental_emerge.api.SkillButtom;
import first.elemental_emerge.common.blockEntity.base.ElementBlockEntity;
import first.elemental_emerge.common.capability.playerPower.IPlayerPowerData;
import first.elemental_emerge.common.capability.playerPower.PlayerData;
import first.elemental_emerge.common.capability.playerPower.PlayerPowerData;
import first.elemental_emerge.common.tags.Tags;
import first.elemental_emerge.event.modEvent.PlayerAttackHitEvent;
import first.elemental_emerge.json.AttackAttribute;
import first.elemental_emerge.network.PlayerPowerPacket;
import first.elemental_emerge.network.base.Network.NetworkEvent;
import first.elemental_emerge.network.base.Network.NetworkManager;
import first.elemental_emerge.register.ElementType;
import first.elemental_emerge.register.MobEffectRegister;
import first.elemental_emerge.utils.Utils;
import net.bettercombat.api.ComboState;
import net.bettercombat.client.animation.PlayerAttackAnimatable;
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import static first.elemental_emerge.api.ElementalAPI.*;
import static first.elemental_emerge.api.ElementalAPI.getElementalState;
import static first.elemental_emerge.api.ElementalProperties.*;
import static first.elemental_emerge.api.ElementalState.*;

@Mod.EventBusSubscriber(modid = Elementalemerge.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeEvent {


    @SubscribeEvent
    public static void registe(ServerStartingEvent event) {

        Gson gson = new Gson();
        if (Utils.getServer() != null) {

            Map
                    <ResourceLocation,
                            Resource> test = Utils.getServer().getResourceManager().listResources("attack_attributes", resourceLocation -> resourceLocation.toString().endsWith(".json"));

            test.forEach((k, v) -> {

                try {
                    AttackAttribute attackStage = gson.fromJson(v.openAsReader(), AttackAttribute.class);

                    PlayerSkillApi.AttackAttributes.put(attackStage.weapon, attackStage);


                } catch (IOException e) {
                    System.out.println("解析失败");
                }

            });

        }

    }


    @SubscribeEvent
    public static void syncClick(NetworkEvent event) {

        SkillButtom.sync(event);


    }


    @SubscribeEvent
    public static void rightClick(LivingEntityUseItemEvent.Stop event) {

        if (true) return;

        ItemStack itemStack = event.getItem();
        LivingEntity living = event.getEntity();
        if (living instanceof Player player && itemStack.getItem() instanceof ISkillWeapon iSkillWeapon) {
            int aPower = iSkillWeapon.getAPower(itemStack);
            if (aPower >= iSkillWeapon.getAMaxPower()) {
                iSkillWeapon.setAPower(itemStack, aPower - iSkillWeapon.AChargeCost());
                //    PlayerPowerData properties = (PlayerPowerData) (player);

                // player.getCapability(PlayerPowerProvider.PlayerPowerData).ifPresent(onSpecial ->{
                //     canuse[0] = canuse[0]||onSpecial.getPower()>getNeedenergy();
                // });


                //        iSkillWeapon.ARelease(player, event.getDuration(), properties.g);
            }
        }
    }

    @SubscribeEvent
    public static void hit(PlayerAttackHitEvent event) {//废弃
        Player player = event.getPlayer();
        ComboState comboState = event.getComboState();
        boolean isOffhand = event.isOffhand();
        List<LivingEntity> target = event.getTarget();
        InteractionHand hand = isOffhand ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack itemStack = player.getItemInHand(hand);
        if (itemStack.getItem() instanceof ISkillWeapon iSkillWeapon) {
            if (!iSkillWeapon.AAutoCharge()) {
                iSkillWeapon.setAPower(itemStack, Math.min(iSkillWeapon.getAPower(itemStack) + iSkillWeapon.AChargePower(), iSkillWeapon.getAMaxPower()));
            }
            IPlayerPowerData playerPowerData = PlayerSkillApi.getPlayerData(player);
            playerPowerData.setPower(playerPowerData.getPower() + iSkillWeapon.getHitPower());
            iSkillWeapon.hit(player, isOffhand, comboState, target);
        }
    }

    @SubscribeEvent
    public static void use(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        Level level = player.level();
        if (!level.isClientSide() && event.getHand().equals(player.getUsedItemHand())) {
            if (level.getBlockEntity(event.getPos()) instanceof ElementBlockEntity elementBlock) {
                ItemStack stack = event.getItemStack();
                ElementType elementType = null;
                if (stack.is(Items.SNOWBALL)) elementType = ElementType.Ice;
                if (stack.is(Items.BLAZE_ROD)) elementType = ElementType.Fire;
                if (stack.is(Items.COPPER_INGOT)) elementType = ElementType.Lightning;
                if (elementType != null) {
                    elementBlock.addElement(elementType, 100);
                }
            }
        }
    }

    @SubscribeEvent
    public static void j5(net.minecraftforge.event.TickEvent.ClientTickEvent e) {
        if (Minecraft.getInstance().player != null) {

            int tick = Utils.getTickCount();

            if (Utils.tickCount > tick) {

                Utils.repairTickCount = Utils.tickCount - Minecraft.getInstance().player.tickCount;

            }
            Utils.tickCount = tick;


            //          Utlis. repairTickCount=Utlis.tickCount-Minecraft.getInstance().player.tickCount;
        }

    }


    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {//废弃
        if (true) return;

        Player player = event.player;
        Level level = player.level();
        if (!level.isClientSide() && event.phase == TickEvent.Phase.END) {
            PlayerPowerData playerData = PlayerSkillApi.getPlayerData(player);
            int maxSuperPower = playerData.getMaxSuperPower();
            if (playerData.isPowerChanged()) {
                int superPower = playerData.getSuperPower();
                playerData.setSuperPower(Math.max(1, (int) (superPower - maxSuperPower * 0.05)));
                if (playerData.getSuperPower() == 0) {
                    // playerData.setSuperActive(false);
                }
            }
            if (playerData.isPowerChanged()) {
                playerData.setPowerChanged(false);
                new PlayerPowerPacket(player.getUUID(), playerData.getMaxPower(), playerData.getPower(), maxSuperPower, playerData.getSuperPower()).sendToAllClients();
            }
            Inventory inventory = player.getInventory();
            NonNullList<ItemStack> nonNullList = inventory.items;
            if (player.tickCount % 20 == 0) {
                for (int i = 0; i < 4; i++) {
                    ItemStack item = nonNullList.get(i);
                    if (item.getItem() instanceof ISkillWeapon iSkillWeapon) {
                        if (iSkillWeapon.AAutoCharge()) {
                            iSkillWeapon.setAPower(item, iSkillWeapon.getAPower(item) + iSkillWeapon.AChargePower());
                        }
                    }
                }
            }
            for (int i = 4; i < 8; i++) {
                ItemStack item = nonNullList.get(i).copy();
                if (item.is(Tags.Weapon)) {
                    nonNullList.set(i, ItemStack.EMPTY);
                    player.drop(item, true, true);
                }
            }
        }
    }

    private static void tickData(LivingEntity ticker) {
        CompoundTag data = ticker.getPersistentData();
        for (ElementalState state : ElementalState.values()) {
            String key = state.name();
            if (data.contains(key)) {
                int value = data.getInt(key);
                if (value > 0) {
                    data.putInt(key, value - 1);
                } else {
                    data.remove(key);
                }
            }
        }
    }

    @SubscribeEvent
    public static void LivingAttackEvent(LivingAttackEvent event) {

        if (event.getEntity().getPersistentData().contains("NonPhaseScale_Immune")) {//非相刻度 右键技能

            //  System.out.println(4567456);
            if (event.getEntity() instanceof PlayerAttackAnimatable p)
                (p).stopAttackAnimation(5);


            event.setCanceled(true);

            event.getEntity().getPersistentData().remove("NonPhaseScale_Immune");

            event.getEntity().addEffect(
                    new MobEffectInstance(
                            MobEffectRegister.NonPhaseScaleAtt.get(),
                            100, 3, false, false));
        }

    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void damage(LivingHurtEvent event) {


        LivingEntity target = event.getEntity();
        DamageSource damageSource = event.getSource();
        Level level = target.level();
        if (level.isClientSide()) return;
        //      if (damageSource.getEntity() instanceof Player)
        CompoundTag data = new CompoundTag();
        data.putFloat("amount", event.getAmount());
        data.putString("type", damageSource.getMsgId());
        data.putBoolean("crit", false);
        data.putInt("id", event.getEntity().getId());
        NetworkManager.sendAll("DamageEvent", data);


        if (event.getSource().getDirectEntity() != null && getElementalState(target, Freeze) > 0) {


            removeElementalState(target, Freeze);
        }
        if (damageSource.is(DamageTypes.IN_FIRE)) {


            if (getElementalState(target, Moist) > 0) {
                event.setCanceled(true);
            }
            if (getElementalState(target, Freeze) > 0) {
                removeElementalState(target, Freeze);
            }
            if (getElementalState(target, Moist) == 0 && !getElementalProperties(target, Ice)) {
                setElementalState(target, Burning, 100);
            }
        }
        if (damageSource.is(DamageTypes.FREEZE)) {
            if (!getElementalProperties(target, Fire) && getElementalState(target, Moist) > 0) {
                if (getElementalProperties(target, CanFreeze)) {
                    setElementalState(target, Freeze, 100);
                } else {
                    setElementalState(target, FrostErosion, 100);
                }
            }
        }
        if (damageSource.is(DamageTypes.LIGHTNING_BOLT)) {
            if (getElementalProperties(target, Metal) || getElementalState(target, EnergyStorage) > 0 && getElementalState(target, EnergyStorageCD) == 0) {
                setElementalState(target, EnergyStorageCD, 40);
                List<LivingEntity> list = level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(1));
                for (LivingEntity living : list) {
                    if (living == event.getSource().getEntity()) continue;
                    living.hurt(damageSource, event.getAmount() * 0.5f);
                }
            }
            if (getElementalState(target, Corrosion) > 0) {
                removeElementalState(target, Corrosion);
            }
            if (!getElementalProperties(target, Ice)) {
                setElementalState(target, EnergyStorage, 100);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void tick(LivingEvent.LivingTickEvent event) {


        if (event.getEntity() instanceof Player p) {
            p.getCapability(PlayerData.PowerData).ifPresent(onSpecial -> {

                if (onSpecial.tick != null)
                    onSpecial.tick.accept(p);

                if (p.getServer() == null) {
                    if (p instanceof PlayerAttackAnimatable p1 && onSpecial.stageCool.isEnd()) {
                        p1.stopAttackAnimation(5);
                    }
                    //System.out.println(onSpecial.animationCycle.isEnd());
                }
                if (onSpecial.stageCool.isEnd()) {

                    onSpecial.useSkill = null;
                }


                if (onSpecial.attTick != null)
                    onSpecial.attTick.accept(p);

            });
        }


        LivingEntity ticker = event.getEntity();
        Level level = ticker.level();
        if (level.isClientSide()) return;
        tickData(ticker);
        if (getElementalState(ticker, Burning) > 0) {
            float damage = 1;
            if (getElementalProperties(ticker, Plant)) {
                damage *= 1.5f;
            }
            ticker.hurt(level.damageSources().inFire(), damage);
        }
        if (ticker.isInWaterOrRain()) {
            setElementalState(ticker, Moist, 100);
        }
        if (getElementalState(ticker, Moist) > 0 && getElementalProperties(ticker, Ice)) {
            if (getElementalProperties(ticker, CanFreeze)) {
                setElementalState(ticker, Freeze, 100);
            } else {
                setElementalState(ticker, FrostErosion, 100);
            }
        }
        if (ticker.hasEffect(MobEffects.LEVITATION)) {
            setElementalState(ticker, Vortex, 1);
        }
        if (getElementalState(ticker, Vortex) > 0) {
            Vec3 target = ticker.getBoundingBox().getCenter();
            List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, ticker.getBoundingBox().inflate(5), living -> living != ticker && getElementalState(living, Vortex) > 0);
            for (LivingEntity living : entities) {
                target.add(living.getBoundingBox().getCenter());
            }
            ticker.addDeltaMovement(target.subtract(ticker.getBoundingBox().getCenter()).normalize().scale(0.02));
        }
        if (getElementalProperties(ticker, CanCorrosion) && getElementalState(ticker, Moist) > 0) {
            setElementalState(ticker, Corrosion, 100);
        }
        if (getElementalState(ticker, Corrosion) > 0 && getElementalState(ticker, EnergyStorage) > 0) {
            removeElementalState(ticker, Corrosion);
        }
        if (getElementalState(ticker, Freeze) > 0) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof Player) {
            PlayerData provider = new PlayerData();
            event.addCapability(Elementalemerge.rl("player_power_data"), provider);
        }
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        if (!event.isWasDeath()) return;
        event.getOriginal().reviveCaps();
        event.getOriginal().getCapability(PlayerData.PowerData).ifPresent(oldStore -> event.getEntity().getCapability(PlayerData.PowerData).ifPresent(newStore -> newStore.deserializeNBT(oldStore.serializeNBT())));
        event.getOriginal().invalidateCaps();
    }

    @SubscribeEvent
    public static void onPlayerChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        event.getEntity().getCapability(PlayerData.PowerData).invalidate();
    }

}
