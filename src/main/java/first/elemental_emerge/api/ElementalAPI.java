package first.elemental_emerge.api;

import first.elemental_emerge.Elementalemerge;
import first.elemental_emerge.client.LevelSubtitle;
import first.elemental_emerge.mixinTool.DamageSourcesMember;
import first.elemental_emerge.tool.collide.OBB;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * 元素属性API
 * 火属性伤害：DamageTypes.IN_FIRE
 * 冰属性伤害：DamageTypes.FREEZE
 * 雷属性伤害：DamageTypes.LIGHTNING_BOLT
 */
public abstract class ElementalAPI {


    public static void att(Player player, OBB obb, float damage, ResourceKey<DamageType> state) {

        List<Entity> list = player.level().getEntities(player, AABB.ofSize(player.position(), obb.pose.x * 4, obb.pose.y * 4, obb.pose.z * 4));

        list.forEach(v -> {

            if (obb.collide(OBB.ofEntity(v))) {

                v.hurt(((DamageSourcesMember) player.level().damageSources()).$source(state, player), damage);





            }

        });

    }


    /**
     * 获取实体的元素属性
     *
     * @param target   目标实体
     * @param property 元素属性
     * @return 是否具有该元素属性
     */
    public static boolean getElementalProperties(LivingEntity target, ElementalProperties property) {
        return target.getTags().contains(Elementalemerge.MODID + property.name().toLowerCase());
    }

    /**
     * 移除实体的元素状态
     *
     * @param target 目标实体
     * @param state  元素状态
     */
    public static void removeElementalState(LivingEntity target, ElementalState state) {
        CompoundTag data = target.getPersistentData();
        data.remove(state.name());
    }

    /**
     * 设置实体的元素状态
     *
     * @param target 目标实体
     * @param state  元素状态
     * @param tick   状态持续时间
     */
    public static void setElementalState(LivingEntity target, ElementalState state, int tick) {
        CompoundTag data = target.getPersistentData();
        data.putInt(state.name(), tick);
    }

    /**
     * 获取实体的元素状态持续时间
     *
     * @param target 目标实体
     * @param state  元素状态
     * @return 状态持续时间
     */
    public static int getElementalState(LivingEntity target, ElementalState state) {
        CompoundTag data = target.getPersistentData();
        return data.getInt(state.name());
    }

}
