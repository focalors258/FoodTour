package first.elemental_emerge.common.item;


//import com.goldkl.soymilk.capability.skillenergy.PlayerSkillEnergyProvider;
//import com.goldkl.soymilk.item.SkillWeaponItem;
//import com.whisent.soymilk_weapon.client.renderer.AbstractWeaponItemRenderer;

import first.elemental_emerge.common.capability.playerPower.PlayerData;
import first.elemental_emerge.utils.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 没用
 */
public class AbstractWeaponItem extends SwordItem implements GeoItem, first.elemental_emerge.common.item.SkillWeaponItem {
    protected final String id = "abstract_weapon";
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);


    public ResourceKey<DamageType>getDamageType(){

     return    DamageTypes.PLAYER_ATTACK;
    }

    public AbstractWeaponItem(Properties properties, int damage, float attack_speed) {
        super(Tiers.IRON, damage, attack_speed, properties);
        // 注册为可同步动画对象
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

//    public void castSkill(Player player) {
//        if (canUseSkill(player)) {
//            skillRight(player);
//        }
//    }


    public boolean canUseSkill(Player player) {//释放普通技能  消耗能量
        final boolean[] canuse = {true};
        player.getCapability(PlayerData.PowerData).ifPresent(onSpecial -> {
            canuse[0] = canuse[0] && onSpecial.getPower() >= getSkillPointExpend();
        });

        return canuse[0];
    }


    public boolean canUseKillSkill(Player player) {//释放必杀技能  需要能量达到上限
        final boolean[] canuse = {true};
        player.getCapability(PlayerData.PowerData).ifPresent(onSpecial -> {
            canuse[0] = canuse[0] && onSpecial.getMaxSuperPower() <= onSpecial.getSuperPower();
        });

        return canuse[0];
    }

    public boolean canUseRight(Player player) {
        final boolean[] canuse = {true};

        player.getCapability(PlayerData.PowerData).ifPresent(skillEnergy -> {
            canuse[0] = canuse[0] && isRightCool(player);
        });


        return canuse[0];
    }


    public int getRightCool() {
        return 0;
    }


    public void addRightCool(Player player) {
        PlayerData.getPowerData(player).rightCool.put(this, getRightCool() + player.tickCount);
    }


    public void addSuperState(Player player) {

        PlayerData.getPowerData(player).superTimeEnd = getSuperTime() + player.tickCount;
        PlayerData.getPowerData(player).superTime=getSuperTime();
    }

    public boolean isSuperState(Player player) {

        return PlayerData.getPowerData(player).superTimeEnd - player.tickCount > 0;

    }


    public boolean isRightCool(Player player) {
        if (!PlayerData.getPowerData(player).rightCool.containsKey(this)) return true;




        return PlayerData.getPowerData(player).rightCool.get(this) < player.tickCount;
    }


    public void left(Player player,int  action) {

    }

    public void leftTick(Player player) {

    }



    public void right(Player player,int  action) {

    }

    public void killSkill(Player player,int  action) {

    }

    public void skill(Player player,int  action) {

    }

    public void skillTick(Player player) {


    }

    public void killSkillTick(Player player) {


    }

    public void rightTick(Player player) {


    }


    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {

    }

//   @Override
//   public boolean canUseSkill(Player player) {
//       if (EnergyHelper.getPlayerEnergy(player) >= getNeedenergy()) {
//           return true;
//       } else if (EnergyHelper.getOnSpecial(player)) {
//           return true;
//       }
//       return false;
//   }

//  @Override
//  public void SpendEnergy(Player player) {
//      SkillWeaponItem.super.SpendEnergy(player);
//  }

    //  @Override
    //  public void initializeClient(Consumer<IClientItemExtensions> consumer) {
    //      consumer.accept(new IClientItemExtensions() {
    //          private AbstractWeaponItemRenderer renderer;

    //          public BlockEntityWithoutLevelRenderer getCustomRenderer() {
    //              if (this.renderer == null) {
    //                  this.renderer = new AbstractWeaponItemRenderer();
    //              }

    //              return this.renderer;
    //          }
    //      });
    //  }

    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (hand == InteractionHand.OFF_HAND) {


            return InteractionResultHolder.fail(itemstack);


        }
        if (!this.canUseSkill(player)) {
            return InteractionResultHolder.fail(itemstack);
        }


        // 允许主手使用物品并开始使用动画
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(itemstack);


    }


    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

    public String getId() {
        return Registries.getId(this);
    }


    @Override
    public double getEnergyRecover() {
        return 1;
    }//普攻恢复能量

    @Override
    public double getSkillPointExpend() {
        return 3;
    }//消耗能量

    public int getSuperTime() {
        return 90;
    }//必杀时间


}