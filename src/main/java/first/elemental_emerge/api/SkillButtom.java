package first.elemental_emerge.api;

import first.elemental_emerge.common.capability.playerPower.PlayerData;
import first.elemental_emerge.common.capability.playerPower.PlayerPowerData;
import first.elemental_emerge.common.item.AbstractWeaponItem;
import first.elemental_emerge.network.base.Network.NetworkEvent;
import first.elemental_emerge.network.base.Network.NetworkManager;
import first.elemental_emerge.register.KeyMappingRegister;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.Objects;

public class SkillButtom {

    public static void killSkill(PlayerPowerData pdata, Player player, AbstractWeaponItem sw, int action, boolean server) {

        //   System.out.println(action);

        int isLongPress = pdata.isLongPress("killSkill");
        if ((action == isLongPress)) {

            //System.out.println(898785675);

            if (sw.canUseKillSkill(player)) {

                if (pdata.updateTick(player, sw::killSkillTick)) {

                    pdata.useSkill="killSkill";

                    if (server) pdata.updateServer(player, "killSkill", action);
                    else pdata.updateClient("killSkill", action);

                    pdata.setSuperPower(0);

                    sw.addSuperState(player);

                }

            }


        }
        if(Objects.equals(pdata.useSkill, "killSkill"))  sw.killSkill(player, action);

        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putInt("action", action);
        if (!server) NetworkManager.send("UseKillSkill", compoundTag);
    }

    public static void right(PlayerPowerData pdata, Player player, AbstractWeaponItem sw, int action, boolean server) {


        int isLongPress = pdata.isLongPress("right");
        if ((action == isLongPress)) {

            //    System.out.println(546);
            //  System.out.println(PlayerData.getPowerData(player).rightCool.containsKey(sw) );
            if (sw.canUseRight(player)) {

                if (pdata.updateTick(player, sw::rightTick)) {
                    // System.out.println(server);
//
                    pdata.setPower((int) (pdata.getPower()+sw.getSkillPointRecover()));

                    if (server) pdata.updateServer(player, "right", action);
                    else pdata.updateClient("right", action);

                    pdata.useSkill="right";

                    sw.addRightCool(player);
                    //     System.out.println(PlayerData.getPowerData(Minecraft.getInstance().player).rightCool.get(sw));
                }

            }


        }
        if(Objects.equals(pdata.useSkill, "right"))   sw.right(player, action);

        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putInt("action", action);
        if (!server) NetworkManager.send("UseRight", compoundTag);
        //     System.out.println(456);
        //     System.out.println(action);

    }


    public static void skill(PlayerPowerData pdata, Player player, AbstractWeaponItem sw, int action, boolean server) {
        int isLongPress = pdata.isLongPress("skill");
        if ((action == isLongPress)) {
            boolean isSuperState = sw.isSuperState(Minecraft.getInstance().player);

            if (sw.canUseSkill(player) || isSuperState) {

                if (pdata.updateTick(player, sw::skillTick)) {

                    if (server) pdata.updateServer(player, "skill", action);
                    else pdata.updateClient("skill", action);

                    pdata.useSkill="skill";


                    if (isSuperState) {

                        pdata.superTimeEnd -= (int) sw.getSkillPointExpend();//在必杀状态时 消耗的能量改为消耗必杀值

                    } else {
                        System.out.println(pdata.getPower());
                        pdata.setPower((int) (pdata.getPower() - sw.getSkillPointExpend()));
                        System.out.println(pdata.getPower());
                    }
                }

            }
        }

        if(Objects.equals(pdata.useSkill, "skill"))    sw.skill(player, action);

        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putInt("action", action);
        if (!server) NetworkManager.send("UseSkill", compoundTag);

    }


    public static void left(PlayerPowerData pdata, Player player, AbstractWeaponItem sw, int action, boolean server) {
        int isLongPress = pdata.isLongPress("left");
        boolean use = pdata.canAtt(player);



        if ((action == isLongPress)) {

            if (pdata.stageCool.isEnd()) pdata.setSuperPower((int) (pdata.getSuperPower() + sw.getEnergyRecover()));

            pdata.useSkill="left";

            if (pdata.updateTick(player, sw::leftTick) && use) {

                if (server) pdata.updateServer(player, "left", action);
                else
                    pdata.updateClient("left", action);

            }

        }
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putInt("action", action);
        if (!server) NetworkManager.send("UseLeft", compoundTag);

 if(Objects.equals(pdata.useSkill, "left"))sw.left(player, action);


    }


    public static boolean click(int key, int action) {


        if (Minecraft.getInstance().screen != null) return false;
        Player player = Minecraft.getInstance().player;
        if (Minecraft.getInstance().player == null) return false;
        PlayerPowerData pdata = PlayerData.getPowerData(player);

    //
        if (Minecraft.getInstance().player.getMainHandItem().getItem() instanceof AbstractWeaponItem sw&&  pdata.canAtt(player)) {
            //          System.out.println("465676586746");
            String animation = null;
         //   System.out.println(63435);
            if (key == Minecraft.getInstance().options.keyAttack.getKey().getValue()) {
                left(pdata, player, sw, action, false);
                return true;
            }


            if (key == KeyMappingRegister.AKey.getKey().getValue()) {
                skill(pdata, player, sw, action, false);
                return true;
            }

            if (key == Minecraft.getInstance().options.keyUse.getKey().getValue()) {
                right(pdata, player, sw, action, false);

                return true;
            }

            //System.out.println(key);


            if (key == KeyMappingRegister.SuperKey.getKey().getValue()) {


                killSkill(pdata, player, sw, action, false);

                return true;
                //     new SuperSkillWeaponPacket().sendToServer();
            }

            if (action == 2) pdata.longPress = false;


        } else {

            pdata.longPress = false;

        }

        return false;
    }


    public static void sync(NetworkEvent event) {

        if (event.player.getMainHandItem().getItem() instanceof AbstractWeaponItem sw) {

            PlayerPowerData pdata = PlayerData.getPowerData(event.player);

            Player player = event.player;

            String animation = null;

            if (Objects.equals(event.getKey(), "UseSkill")) {

                skill(pdata, player, sw, event.data.getInt("action"), true);


            } else if (Objects.equals(event.getKey(), "UseRight")) {

                //   System.out.println(34);
                right(pdata, player, sw, event.data.getInt("action"), true);


            } else if (Objects.equals(event.getKey(), "UseKillSkill")) {

                killSkill(pdata, player, sw, event.data.getInt("action"), true);
            } else if (Objects.equals(event.getKey(), "UseLeft")) {

                left(pdata, player, sw, event.data.getInt("action"), true);

            }


        }


    }


}
