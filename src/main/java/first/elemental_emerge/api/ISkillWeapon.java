package first.elemental_emerge.api;

import first.elemental_emerge.register.KeyMappingRegister;
import net.bettercombat.api.ComboState;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface ISkillWeapon {

    /**
     * 获取武器命中恢复的玩家能量值
     *
     * @return
     */
    int getHitPower();

    /**
     * 是否处于有效武器栏
     *
     * @param player
     * @return
     */
    default boolean isActive(Player player, Item item) {
        NonNullList<ItemStack> list = player.getInventory().items;
        for (int i = 0; i < 4; i++) {
            if (list.get(i).getItem().equals(item)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 武器命中事件，在武器命中时并且恢复能量后触发调用
     *
     * @param player     玩家
     * @param isOffhand  是否为副手武器
     * @param comboState 连击状态
     * @param targetList 目标列表
     */
    default void hit(Player player, boolean isOffhand, ComboState comboState, List<LivingEntity> targetList) {

    }

    /**
     * A键释放事件，双端触发调用，在A充能达到最大值并消耗A充能值后触发调用
     *
     * @param player     玩家
     * @param duration  松开右键时，已按下的tick数
     * @param comboCount 当前连击次数
     */
    void ARelease(Player player, int duration, int comboCount);

    /**
     * 释放A技能的A充能消耗值
     * @return A充能消耗值
     */
    int AChargeCost();

    /**
     * 是否自动充能A
     * @return
     */
    boolean AAutoCharge();

    /**
     * 如果需要自动充能A，则为每秒的充能值，否则为命中时恢复的充能值
     * @return
     */
    int AChargePower();

    /**
     * A充能值上限
     */
    int getAMaxPower();

    /**
     * 获取A充能值
     * @param itemStack 武器物品栈
     * @return A充能值
     */
    default int getAPower(ItemStack itemStack) {
        if (itemStack.getItem() instanceof ISkillWeapon) {
            if (itemStack.getTag() == null) {
                itemStack.setTag(new CompoundTag());
            }
            return itemStack.getTag().getInt("APower");
        }
        return 0;
    }

     /**
      * 设置A充能值
      * @param itemStack 武器物品栈
      * @param aPower A充能值
      */
    default void setAPower(ItemStack itemStack, int aPower) {
        if (itemStack.getItem() instanceof ISkillWeapon) {
            if (itemStack.getTag() == null) {
                itemStack.setTag(new CompoundTag());
            }
            itemStack.getTag().putInt("APower", Math.max(0, Math.min(aPower, getAMaxPower())));
        }
    }

    /**
     * B键释放事件，在客户端按下B技能键，在服务端触发调用，只有主手武器会触发
     *
     * @param player 玩家
     */
    void BRelease(Player player);

    /**
     * B充能值上限
     * @return B充能值上限
     */
    int getBMaxPower();

    /**
     * 释放B技能的B充能消耗值
     * @return B充能消耗值
     */
    int getBChargeCost();

}
