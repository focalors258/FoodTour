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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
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

public class OvercomeEvilItem extends AbstractWeaponItem implements GeoItem {


    private static final UUID ATTACK_MODIFIER_UUID = UUID.fromString("c3d4e5f6-a7b8-9012-cdef-123456789abc");
    private static final String EVIL_CONTROL_STACKS_TAG = "OvercomeEvil_EvilControlStacks";
    private static final String SKILL_ACTIVE_TAG = "OvercomeEvil_SkillActive";
    private static final String ULTIMATE_STATE_TAG = "OvercomeEvil_UltimateState";
    private static final String CHARGE_TIME_TAG = "OvercomeEvil_ChargeTime";
    private static final int MAX_EVIL_CONTROL_STACKS = 4;
    private static final int BASE_WEAPON_COST = 2;
    private static final int MIN_OTHER_WEAPON_COST = 4;

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);


    public OvercomeEvilItem(Tier pTier, int pAttackDamageModifier, float pAttackSpeedModifier, Properties pProperties) {
        super(pProperties, pAttackDamageModifier, pAttackSpeedModifier);
    }


    @Override
    public ResourceKey<DamageType> getDamageType() {
        return DamageTypes.ON_FIRE;
    }

    @Override
    public double getSkillPointRecover() {
        return 2.0;
    }

    @Override
    public double getSkillPointExpend() {
        return BASE_WEAPON_COST;
    }

    public double getActualSkillCost(Player player) {
        if (player == null) return BASE_WEAPON_COST;
        int stacks = getEvilControlStacks(player);
        return BASE_WEAPON_COST + (stacks * 2);
    }

    public void updateOtherWeaponCost(Player player) {
        CompoundTag data = player.getPersistentData();
        int stacks = data.getInt(EVIL_CONTROL_STACKS_TAG);

        if (stacks > 0) {
            int reduction = Math.min(stacks * 2, 10);
            player.getPersistentData().putInt("OtherWeaponCostReduction", reduction);
        } else {
            player.getPersistentData().remove("OtherWeaponCostReduction");
        }
    }

    @Override
    public int getRightCool() {
        return 240;
    }

    @Override
    public int getSuperTime() {
        return 240;
    }

    public void left(Player p, int action) {
        if (p.level().isClientSide()) return;

        checkPassive(p);
    }

    public void leftTick(Player player) {
    }

    public void right(Player p, int action) {
        if (p.level().isClientSide()) {
            if (action == 0) {
                ((PlayerAttackAnimatable) p).stopAttackAnimation(5);
            }
            return;
        }

        CompoundTag data = p.getPersistentData();
        data.putBoolean("OvercomeEvil_RightActive", true);
        data.putInt("OvercomeEvil_RightDuration", 20);

        pullEnemiesToPlayer(p);
        smeltNearbyItems(p);
    }

    public void rightTick(Player p) {
        if (p.level().isClientSide()) return;

        CompoundTag data = p.getPersistentData();
        if (!data.getBoolean("OvercomeEvil_RightActive")) return;

        int duration = data.getInt("OvercomeEvil_RightDuration");
        if (duration <= 0) {
            data.remove("OvercomeEvil_RightActive");
            data.remove("OvercomeEvil_RightDuration");
            return;
        }

        data.putInt("OvercomeEvil_RightDuration", duration - 1);
    }

    public void skill(Player p, int action) {
        if (p.level().isClientSide()) {
            if (p instanceof PlayerAttackAnimatable p1) {
                p1.playAttackAnimation("elemental_emerge:oe_skill", AnimatedHand.MAIN_HAND, 40, 3);
            }
            return;
        }

        CompoundTag data = p.getPersistentData();
        data.putBoolean(SKILL_ACTIVE_TAG, true);
        data.putInt(SKILL_ACTIVE_TAG + "_Duration", 20);

        addEvilControlStack(p);
        applySkillDamage(p);
    }

    public void skillTick(Player p) {
        if (p.level().isClientSide()) return;

        CompoundTag data = p.getPersistentData();
        if (!data.getBoolean(SKILL_ACTIVE_TAG)) return;

        int duration = data.getInt(SKILL_ACTIVE_TAG + "_Duration");
        if (duration <= 0) {
            data.remove(SKILL_ACTIVE_TAG);
            data.remove(SKILL_ACTIVE_TAG + "_Duration");
            return;
        }

        data.putInt(SKILL_ACTIVE_TAG + "_Duration", duration - 1);
    }

    public void killSkill(Player p, int action) {
        if (p.level().isClientSide()) {
            if (p instanceof PlayerAttackAnimatable p1) {
                p1.playAttackAnimation("elemental_emerge:oe_ultimate", AnimatedHand.MAIN_HAND, 60, 3);
            }
            return;
        }

        CompoundTag data = p.getPersistentData();
        int stacks = data.getInt(EVIL_CONTROL_STACKS_TAG);

        if (stacks >= MAX_EVIL_CONTROL_STACKS) {
            data.putBoolean(ULTIMATE_STATE_TAG, true);
            data.putInt(CHARGE_TIME_TAG, 40);
            clearEvilControlStacks(p);

            addSuperState(p);
            removeRightCool(p);
        }
    }

    public void killSkillTick(Player p) {
        if (p.level().isClientSide()) return;

        CompoundTag data = p.getPersistentData();
        if (!data.getBoolean(ULTIMATE_STATE_TAG)) return;

        int chargeTime = data.getInt(CHARGE_TIME_TAG);
        if (chargeTime > 0) {
            data.putInt(CHARGE_TIME_TAG, chargeTime - 1);

            if (chargeTime == 1) {
                executeUltimateAttack(p);
            }
        } else {
            data.remove(ULTIMATE_STATE_TAG);
            data.remove(CHARGE_TIME_TAG);
        }
    }

    private void checkPassive(Player player) {
        if (player.level().isClientSide()) return;

        CompoundTag data = player.getPersistentData();
        int stacks = data.getInt(EVIL_CONTROL_STACKS_TAG);

        if (stacks > 0) {
            applyPassiveBuff(player, stacks);
        }

        updateOtherWeaponCost(player);
    }

    private void applyPassiveBuff(Player player, int stacks) {
        player.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(ATTACK_MODIFIER_UUID);

        double attackBonus = stacks * 0.5;
        player.getAttribute(Attributes.ATTACK_DAMAGE).addPermanentModifier(
                new AttributeModifier(ATTACK_MODIFIER_UUID, "OvercomeEvil EvilControl Attack", attackBonus, AttributeModifier.Operation.MULTIPLY_BASE)
        );
    }

    private void addEvilControlStack(Player player) {
        CompoundTag data = player.getPersistentData();
        int stacks = data.getInt(EVIL_CONTROL_STACKS_TAG);

        if (stacks < MAX_EVIL_CONTROL_STACKS) {
            data.putInt(EVIL_CONTROL_STACKS_TAG, stacks + 1);
            applyPassiveBuff(player, stacks + 1);
            updateOtherWeaponCost(player);
        }
    }

    private void clearEvilControlStacks(Player player) {
        CompoundTag data = player.getPersistentData();
        data.putInt(EVIL_CONTROL_STACKS_TAG, 0);
        player.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(ATTACK_MODIFIER_UUID);
        updateOtherWeaponCost(player);
    }

    private int getEvilControlStacks(Player player) {
        if (player == null) return 0;
        return player.getPersistentData().getInt(EVIL_CONTROL_STACKS_TAG);
    }

    private void pullEnemiesToPlayer(Player player) {
        Level level = player.level();
        List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(8));

        for (LivingEntity entity : nearbyEntities) {
            if (entity != player && entity.isAlive() && !(entity instanceof Player)) {
                double distance = player.distanceTo(entity);
                if (distance <= 8.0) {
                    double directionX = player.getX() - entity.getX();
                    double directionZ = player.getZ() - entity.getZ();
                    double normalizedX = directionX / distance;
                    double normalizedZ = directionZ / distance;

                    entity.setDeltaMovement(
                            normalizedX * 0.8,
                            0.2,
                            normalizedZ * 0.8
                    );
                    entity.hurt(level.damageSources().playerAttack(player), 2.0f);
                    entity.setSecondsOnFire(3);
                }
            }
        }
    }

    private void smeltNearbyItems(Player player) {
        Level level = player.level();
        List<LivingEntity> entities = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5));

        for (LivingEntity entity : entities) {
            if (entity.isOnFire()) {
                entity.setSecondsOnFire(entity.getRemainingFireTicks() + 40);
            }
        }
    }

    private void applySkillDamage(Player player) {
        Level level = player.level();
        List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(5));

        for (LivingEntity entity : nearbyEntities) {
            if (entity != player && entity.isAlive() && !(entity instanceof Player)) {
                float damage = (float) (player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.8);
                entity.hurt(level.damageSources().playerAttack(player), damage);
                entity.setSecondsOnFire(5);
            }
        }
    }

    private void executeUltimateAttack(Player player) {
        Level level = player.level();
        List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(10));

        for (LivingEntity entity : nearbyEntities) {
            if (entity != player && entity.isAlive() && !(entity instanceof Player)) {
                float damage = (float) (player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 5.0);
                entity.hurt(level.damageSources().playerAttack(player), damage);
                entity.setSecondsOnFire(8);
            }
        }

        CompoundTag data = player.getPersistentData();
        data.remove(ULTIMATE_STATE_TAG);
        data.remove(CHARGE_TIME_TAG);
    }

    public void onHitEntity(LivingEntity target, Player player, float damage) {
        if (player.level().isClientSide()) return;

        CompoundTag data = player.getPersistentData();
        boolean isUltimate = data.getBoolean(ULTIMATE_STATE_TAG);

        if (isUltimate) {
            target.setSecondsOnFire(10);
            float bonusDamage = damage * 0.5f;
            target.hurt(player.level().damageSources().playerAttack(player), bonusDamage);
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
