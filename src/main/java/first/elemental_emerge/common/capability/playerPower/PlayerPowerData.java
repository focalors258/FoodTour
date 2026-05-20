package first.elemental_emerge.common.capability.playerPower;

import first.elemental_emerge.api.ElementalAPI;
import first.elemental_emerge.api.PlayerSkillApi;
import first.elemental_emerge.common.item.AbstractWeaponItem;

import first.elemental_emerge.json.AttackAttribute;
import first.elemental_emerge.tool.collide.OBB;
import first.elemental_emerge.utils.LifeCycle;
import net.bettercombat.client.animation.PlayerAttackAnimatable;
import net.bettercombat.logic.AnimatedHand;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.util.INBTSerializable;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.function.Consumer;

public class PlayerPowerData implements IPlayerPowerData, INBTSerializable<CompoundTag> {

    public Consumer<Player> tick;

    public  String useSkill = null;

    public Consumer<Player> attTick;

    public LifeCycle stageCool = new LifeCycle();

    public LifeCycle animationCycle = new LifeCycle();

    public boolean longPress = false;

    public HashMap<Item, Integer> rightCool = new HashMap<>();
    public int attStage = 0;

    public int maxAttStage = 1;

    public int startTickCount = 0;
    public int superTimeEnd = 0;

    public int superTime = 1;


    private int maxPower = 100;
    private int power = 0;
    private int maxSuperPower = 100;
    private int superPower = 0;


    // private boolean superActive = false;


    private boolean isPowerChanged = true;

    public int getAttStage() {
        return attStage % maxAttStage;
    }


    public int isLongPress(String animation) {
        PlayerPowerData pdata = this;
        if (animation != null && Minecraft.getInstance().player instanceof PlayerAttackAnimatable p1 && Minecraft.getInstance().player.getMainHandItem().getItem() instanceof AbstractWeaponItem sw) {

            if (PlayerSkillApi.AttackAttributes.containsKey(sw.getId())) {
                AttackAttribute attackAttribute = PlayerSkillApi.AttackAttributes.get(sw.getId());

                //    attackAttribute.maxStage;
                //     System.out.println(attackAttribute.stage);
                if (attackAttribute.stage.containsKey(animation)) {

                    String[] attackAnimation = attackAttribute.stage.get(animation);

                    pdata.maxAttStage = attackAnimation.length;

                    if (attackAttribute.animation.containsKey(attackAnimation[pdata.getAttStage()])) {

                        AttackAttribute.AttackAnimation attackAnimation1 = attackAttribute.animation.get(attackAnimation[pdata.getAttStage()]);


                        return attackAnimation1.longPress;


                    }
                }
            }
        }
        return 0;

    }

    public void updateClient(String animation, int action) {

        PlayerPowerData pdata = this;

        if (animation != null && Minecraft.getInstance().player instanceof PlayerAttackAnimatable p1 && Minecraft.getInstance().player.getMainHandItem().getItem() instanceof AbstractWeaponItem sw) {

            if (PlayerSkillApi.AttackAttributes.containsKey(sw.getId())) {
                AttackAttribute attackAttribute = PlayerSkillApi.AttackAttributes.get(sw.getId());

                //    attackAttribute.maxStage;
                //     System.out.println(attackAttribute.stage);
                if (attackAttribute.stage.containsKey(animation)) {

                    String[] attackAnimation = attackAttribute.stage.get(animation);

                    pdata.maxAttStage = attackAnimation.length;

                    if (attackAttribute.animation.containsKey(attackAnimation[pdata.getAttStage()])) {

                        AttackAttribute.AttackAnimation attackAnimation1 = attackAttribute.animation.get(attackAnimation[pdata.getAttStage()]);
                        //  System.out.println(pdata.stageCool.isEnd());

                        System.out.println(pdata.stageCool.isEnd());

                        if (pdata.stageCool.isEnd()) {
                            initTickCount(Minecraft.getInstance().player);

                            //     System.out.println(attackAnimation1.longPress);

                            if (attackAnimation1.longPress != action ) return;//

                            System.out.println(attackAnimation1.time);
                            System.out.println(attackAnimation[pdata.getAttStage()]);
                            System.out.println(action);
                            p1.stopAttackAnimation(0);

                         //   System.out.println(attackAnimation[pdata.getAttStage()]);

                            //  animationCycle.setLastTime((int) (attackAnimation1.stageCool));
                           p1.playAttackAnimation(attackAnimation[pdata.getAttStage()], AnimatedHand.MAIN_HAND, attackAnimation1.time, 0f);
                            pdata.stageCool.setLastTime(attackAnimation1.stageCool);

                            pdata.attStage++;
                        }

                    }

                }
            }

        }

    }


    public void updateServer(Player player, String animation, int action) {


        PlayerPowerData pdata = this;

        if (animation != null && player.getMainHandItem().getItem() instanceof AbstractWeaponItem sw) {

            if (PlayerSkillApi.AttackAttributes.containsKey(sw.getId())) {
                AttackAttribute attackAttribute = PlayerSkillApi.AttackAttributes.get(sw.getId());

                //    attackAttribute.maxStage;

                if (attackAttribute.stage.containsKey(animation)) {

                    String[] attackAnimation = attackAttribute.stage.get(animation);

                    pdata.maxAttStage = attackAnimation.length;

                    if (attackAttribute.animation.containsKey(attackAnimation[pdata.getAttStage()])) {

                        AttackAttribute.AttackAnimation attackAnimation1 = attackAttribute.animation.get(attackAnimation[pdata.getAttStage()]);

                        if (attackAnimation1.longPress  !=action ) return;//----------------------

                 //       System.out.println("servse"+pdata.stageCool.isEnd()+"servse");


                        if (pdata.stageCool.isEnd()) {
                            initTickCount(player);
                            //     System.out.println(attackAnimation[pdata.getAttStage()] + "567657");
                            pdata.attTick = p -> {
                                int t = pdata.getTickCount(player);

                                if (attackAnimation1.attacks.containsKey(t)) {

                                    AttackAttribute.AttackFrame attackFrame = attackAnimation1.attacks.get(t);
                                    if (attackFrame.obb.deflect.length > 2 && attackFrame.obb.pose.length > 2) {
                                        OBB obb = OBB.ofPlayer(p,
                                                new Vector3f(attackFrame.obb.deflect),
                                                new Vector3f(attackFrame.obb.pose), false);

                                      //  System.out.println(p.getAttributeValue(PlayerSkillApi.Attributes.get(animation)));
                                        ElementalAPI.att(p, obb,
                                                (float) ( (p.getAttributeValue(PlayerSkillApi.Attributes.get(animation))+1)*
                                                p.getAttributeValue(Attributes.ATTACK_DAMAGE)), sw.getDamageType());
                                    }
                                }

                            };

                            pdata.stageCool.setLastTime(attackAnimation1.stageCool);

                            pdata.attStage++;
                        }

                    }

                }
            }

        }

    }


    public boolean updateTick(Player player, Consumer<Player> tick) {
        if (player.getMainHandItem().getItem() instanceof AbstractWeaponItem sw) {
            if (sw.isActive(player)) {

                this.tick = tick;

                return true;
            }

        }
        return false;
    }

    public boolean canAtt(Player player) {
        if (player.getMainHandItem().getItem() instanceof AbstractWeaponItem sw) {
            return sw.isActive(player);
        }
        return false;
    }


    public int initTickCount(Player player) {

        return startTickCount = player.tickCount;
    }

    public int getTickCount(Player player) {

        return player.tickCount - startTickCount;
    }


    // public boolean isSuperActive() {
    //     return superActive;
    // }
//
    // public void setSuperActive(boolean superActive) {
    //     if (this.superActive != superActive) {
    //         this.superActive = superActive;
    //         isPowerChanged = true;
    //     }
    // }

    @Override
    public int getMaxPower() {
        return maxPower;
    }

    @Override
    public void setMaxPower(int maxPower) {
        if (maxPower < 0) {
            maxPower = 0;
        }
        if (this.maxPower != maxPower) {
            this.maxPower = maxPower;
            isPowerChanged = true;
        }
    }

    public int getMaxSuperPower() {
        return maxSuperPower;
    }

    public void setMaxSuperPower(int maxSuperPower) {
        if (maxSuperPower < 0) {
            maxSuperPower = 0;
        }
        if (this.maxSuperPower != maxSuperPower) {
            this.maxSuperPower = maxSuperPower;
            isPowerChanged = true;
        }
    }

    public int getSuperPower() {
        return superPower;
    }

    public void setSuperPower(int superPower) {
        int targetSuperPower = Math.max(0, Math.min(maxSuperPower, superPower));
        if (this.superPower != targetSuperPower) {
            this.superPower = targetSuperPower;
            isPowerChanged = true;
        }
    }

    @Override
    public int getPower() {
        return power;
    }

    @Override
    public void setPower(int power) {
        int targetPower = Math.max(0, Math.min(maxPower, power));
        if (this.power != targetPower) {
            this.power = targetPower;
            isPowerChanged = true;
        }
    }

    public boolean isPowerChanged() {
        return isPowerChanged;
    }

    public void setPowerChanged(boolean powerChanged) {
        isPowerChanged = powerChanged;
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("superPower", superPower);
        tag.putInt("power", power);

        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {

        System.out.println(34534);

        superPower = nbt.getInt("superPower");
        power = nbt.getInt("power");
    }
}
