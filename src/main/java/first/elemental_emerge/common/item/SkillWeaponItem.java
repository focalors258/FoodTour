package first.elemental_emerge.common.item;


//import com.goldkl.soymilk.capability.onspecial.PlayerOnSpecialProvider;
//import com.goldkl.soymilk.capability.skillenergy.PlayerSkillEnergyProvider;
//import com.goldkl.soymilk.tracking.ForgeEventTracker;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface SkillWeaponItem  {


    /**
     * 是否处于有效武器栏
     *
     * @param player
     * @return
     */
    default boolean isActive(Player player) {
        NonNullList<ItemStack> list = player.getInventory().items;



        for (int i = 0; i < 4; i++) {
          //  System.out.println(i);

            if (list.get(i).equals(player.getMainHandItem())) {
                return true;
            }
        }
        return false;
    }




    public boolean canUseSkill(Player player);


    public boolean canUseKillSkill(Player player);

    public boolean canUseRight(Player player);


    public void leftTick(Player player) ;
    public void skillTick(Player player) ;
    public void killSkillTick(Player player) ;
    public void rightTick(Player player) ;

    public void left(Player player,int  action);
    public void right(Player player,int  action);

    public void killSkill(Player player,int  action) ;

    public void skill(Player player,int  action) ;








//  default void SpendEnergy(Player player){
//      if(player.level().isClientSide)return;
//      if(!player.isCreative()){
//          player.getCapability(PlayerOnSpecialProvider.PLAYER_ON_SPECIAL_CAPABILITY).ifPresent(onSpecial ->{
//              if(onSpecial.getOnSpecial()){
//                  ForgeEventTracker.addPlayerSkillEnergy(player, -getNeedenergy());
//              }
//              else {
//                  ForgeEventTracker.addPlayerSpecialEnergy(player, -getNeedenergy());
//              }
//          });
//      }
//  }
    default double getSkillPointRecover(){
        return 0.0;
    }

    default double getEnergyRecover(){
        return 0.0;
    }

    default double getSkillPointExpend(){
        return 0.0;
    }
    default int getSuperTime(){return 80;}

    default int getRightCool(){return 0;}
    default boolean isRightCool(Player player){

        return false;

    }


    public void addSuperState(Player player) ;

    public boolean isSuperState(Player player) ;





    default void addRightCool(Player player){


      //   PlayerData.getPowerData(player).rightCool.put(this,getRightCool()+player.tickCount)   ;
    }



}
