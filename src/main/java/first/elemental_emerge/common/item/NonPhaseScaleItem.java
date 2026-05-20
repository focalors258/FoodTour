package first.elemental_emerge.common.item;

import first.elemental_emerge.client.renderer.AbstractWeaponItemRenderer;
import first.elemental_emerge.common.capability.playerPower.PlayerData;
import first.elemental_emerge.common.capability.playerPower.PlayerPowerData;
import net.bettercombat.client.animation.PlayerAttackAnimatable;
import net.bettercombat.logic.AnimatedHand;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class NonPhaseScaleItem extends AbstractWeaponItem implements GeoItem {


    private static final UUID ATTACK_MODIFIER_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890");
    private static final UUID ARMOR_MODIFIER_UUID = UUID.fromString("b2c3d4e5-f6a7-8901-bcde-f12345678901");
    private static final String PASSIVE_ACTIVE_TAG = "NonPhaseScale_PassiveActive";
    private static final String DEFENSE_STATE_TAG = "NonPhaseScale_DefenseState";
    private static final String BLOCK_SUCCESS_TAG = "NonPhaseScale_BlockSuccess";
    private static final String SKILL_ACTIVE_TAG = "NonPhaseScale_SkillActive";
    private static final String MARKED_ENTITY_TAG = "NonPhaseScale_MarkedEntity";
    private static final String KILL_SKILL_ACTIVE_TAG = "NonPhaseScale_KillSkillActive";
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);


    public NonPhaseScaleItem(Tier pTier, int pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
        super(pProperties, pAttackDamageModifier, pAttackSpeedModifier);
    }


    @Override
    public ResourceKey<DamageType> getDamageType() {
        return DamageTypes.LIGHTNING_BOLT;
    }

    public double getSkillPointRecover() {
        return 2.0;
    }


    @Override
    public double getSkillPointExpend() {
        return 3;
    }

    @Override
    public int getRightCool() {
        return 300;
    }

    @Override
    public int getSuperTime() {
        return 240;
    }

    public void left(Player p, int action) {
        if (p.level().isClientSide()) return;

        checkPassive(p);

        CompoundTag data = p.getPersistentData();
        if (data.getBoolean(BLOCK_SUCCESS_TAG)) {
            data.remove(BLOCK_SUCCESS_TAG);
        }
    }

    public void leftTick(Player player) {
    }

    public void right(Player p, int action) {

        if (action == 0) PlayerData.getPowerData(p).stageCool.setLastTime(0);


        //    System.out.println(action);

        if (p.level().isClientSide()) {

            if (action == 0) {

                ((PlayerAttackAnimatable) p).stopAttackAnimation(5);

            }
        } else {

            CompoundTag data = p.getPersistentData();
            data.putBoolean(DEFENSE_STATE_TAG, true);
            data.putBoolean("NonPhaseScale_Immune", true);


        }


    }

    public void rightTick(Player p) {
        if (p.level().isClientSide()) return;

        CompoundTag data = p.getPersistentData();
        boolean isDefense = data.getBoolean(DEFENSE_STATE_TAG);

        if (!isDefense) {
            return;
        }

        if (!p.isUsingItem() || p.getUsedItemHand() != net.minecraft.world.InteractionHand.MAIN_HAND) {
            data.remove(DEFENSE_STATE_TAG);
        }
    }

    public void skill(Player p, int action) {
        if (p.level().isClientSide()) {
            if (p instanceof PlayerAttackAnimatable p1) {
              //  p1.playAttackAnimation("elemental_emerge:att2", AnimatedHand.MAIN_HAND, 34, 3);
            }
            return;
        }

        CompoundTag data = p.getPersistentData();
        data.putBoolean(SKILL_ACTIVE_TAG, true);

        int skillDuration = isSuperState(p) ? 240 : 240;
        data.putInt(SKILL_ACTIVE_TAG + "_Duration", skillDuration);

        selectRandomEnemy(p);
    }

    public void skillTick(Player p) {
        if (p.level().isClientSide()) return;

        CompoundTag data = p.getPersistentData();
        if (!data.getBoolean(SKILL_ACTIVE_TAG)) return;

        int duration = data.getInt(SKILL_ACTIVE_TAG + "_Duration");
        if (duration <= 0) {
            data.remove(SKILL_ACTIVE_TAG);
            data.remove(SKILL_ACTIVE_TAG + "_Duration");
            data.remove(MARKED_ENTITY_TAG);
            return;
        }

        data.putInt(SKILL_ACTIVE_TAG + "_Duration", duration - 1);

        if (p.tickCount % 20 == 0) {
            selectRandomEnemy(p);
        }
    }

    public void killSkill(Player p, int action) {
        if (p.level().isClientSide()) {
            if (p instanceof PlayerAttackAnimatable p1) {
                p1.playAttackAnimation("elemental_emerge:att3", AnimatedHand.MAIN_HAND, 30, 3);
            }
            return;
        }

        CompoundTag data = p.getPersistentData();
        data.putBoolean(KILL_SKILL_ACTIVE_TAG, true);
        data.putInt(KILL_SKILL_ACTIVE_TAG + "_Duration", 240);

        addSuperState(p);

        removeRightCool(p);
    }

    public void killSkillTick(Player p) {
        if (p.level().isClientSide()) return;

        CompoundTag data = p.getPersistentData();
        if (!data.getBoolean(KILL_SKILL_ACTIVE_TAG)) return;

        int duration = data.getInt(KILL_SKILL_ACTIVE_TAG + "_Duration");
        if (duration <= 0) {
            data.remove(KILL_SKILL_ACTIVE_TAG);
            data.remove(KILL_SKILL_ACTIVE_TAG + "_Duration");
            return;
        }

        data.putInt(KILL_SKILL_ACTIVE_TAG + "_Duration", duration - 1);
    }

    private void checkPassive(Player player) {
        if (player.level().isClientSide()) return;

        int cost = (int) getSkillPointExpend();
        boolean shouldActivate = (cost % 3 == 0);

        CompoundTag data = player.getPersistentData();
        boolean wasActive = data.getBoolean(PASSIVE_ACTIVE_TAG);

        if (shouldActivate && !wasActive) {
            data.putBoolean(PASSIVE_ACTIVE_TAG, true);
            applyPassiveBuff(player);
        } else if (!shouldActivate && wasActive) {
            data.remove(PASSIVE_ACTIVE_TAG);
            removePassiveBuff(player);
        }
    }

    private void applyPassiveBuff(Player player) {
        player.getAttribute(Attributes.ATTACK_DAMAGE).addPermanentModifier(
                new AttributeModifier(ATTACK_MODIFIER_UUID, "NonPhaseScale Passive Attack", 0.1, AttributeModifier.Operation.MULTIPLY_BASE)
        );
        player.getAttribute(Attributes.ARMOR).addPermanentModifier(
                new AttributeModifier(ARMOR_MODIFIER_UUID, "NonPhaseScale Passive Armor", 0.1, AttributeModifier.Operation.MULTIPLY_BASE)
        );
    }

    private void removePassiveBuff(Player player) {
        player.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(ATTACK_MODIFIER_UUID);
        player.getAttribute(Attributes.ARMOR).removeModifier(ARMOR_MODIFIER_UUID);
    }

    /**
     * 选择距离玩家最近的敌方实体进行标记。
     * 搜索范围为以玩家为中心，半径10格的球形区域。
     * 排除玩家自身、已死亡实体以及其他玩家。
     *
     * @param player 当前持有武器的玩家
     */
    private void selectRandomEnemy(Player player) {
        Level level = player.level();
        // 获取玩家周围10格内的所有LivingEntity
        List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(10));
        
        LivingEntity closestTarget = null;
        double minDistance = Double.MAX_VALUE;

        for (LivingEntity entity : nearbyEntities) {
            // 过滤条件：不是玩家自己、存活状态、不是其他玩家
            if (entity != player && entity.isAlive() && !(entity instanceof Player)) {
                double distance = player.distanceToSqr(entity); // 使用平方距离比较以提高性能
                if (distance < minDistance) {
                    minDistance = distance;
                    closestTarget = entity;
                }
            }
        }

        // 如果找到目标，将其ID存入NBT数据中进行标记
        if (closestTarget != null) {
            CompoundTag data = player.getPersistentData();
            data.putInt(MARKED_ENTITY_TAG, closestTarget.getId());
        } else {
            // 如果没有找到目标，清除标记（可选，根据逻辑需求决定）
            CompoundTag data = player.getPersistentData();
            data.remove(MARKED_ENTITY_TAG);
        }
    }

    public boolean isMarkedEntity(LivingEntity entity, Player player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(MARKED_ENTITY_TAG)) return false;
        return data.getInt(MARKED_ENTITY_TAG) == entity.getId();
    }

    public void onHitEntity(LivingEntity target, Player player, float damage) {
        if (player.level().isClientSide()) return;

        CompoundTag data = player.getPersistentData();
        boolean isKillSkill = data.getBoolean(KILL_SKILL_ACTIVE_TAG);
        boolean isSkill = data.getBoolean(SKILL_ACTIVE_TAG);
        boolean isMarked = isMarkedEntity(target, player);

        if (isSkill && isMarked) {
            int cost = (int) getSkillPointExpend();
            int extraCost = isKillSkill ? 2 : 1;

            PlayerPowerData powerData = PlayerData.getPowerData(player);
            if (powerData.getPower() >= extraCost) {
                powerData.setPower(powerData.getPower() - extraCost);

                float bonusDamage = isKillSkill ? damage * 2.0f : damage * 1.5f;
                target.hurt(player.level().damageSources().playerAttack(player), bonusDamage);
            }
        }

        if (isSkill) {
            boolean ignoreArmor = true;
            if (ignoreArmor) {
                float armorPenetration = 0.6f;
                float originalArmor = target.getArmorValue();
                float reducedArmor = originalArmor * (1 - armorPenetration);
            }
        }
    }

    private void removeRightCool(Player player) {
        PlayerData.getPowerData(player).rightCool.remove(this);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllerRegistrar) {
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {

            private AbstractWeaponItemRenderer renderer = new AbstractWeaponItemRenderer();

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (this.renderer == null) {
                    this.renderer = new AbstractWeaponItemRenderer();
                }
                return this.renderer;
            }

        });
    }

}
