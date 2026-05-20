package first.elemental_emerge.api;

import first.elemental_emerge.common.capability.playerPower.PlayerPowerData;
import first.elemental_emerge.common.capability.playerPower.PlayerData;
import first.elemental_emerge.json.AttackAttribute;
import first.elemental_emerge.register.AttributeRegistry;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;

public class PlayerSkillApi {

    public static HashMap<String , AttackAttribute> AttackAttributes =new HashMap<>();


    public static HashMap<String , Attribute>Attributes=new HashMap<>();


    static {

        Attributes.put("skill", AttributeRegistry.SkillDamage.get())      ;
        Attributes.put("left", AttributeRegistry.LeftDamage.get())      ;
        Attributes.put("right", AttributeRegistry.RightDamage.get())      ;
        Attributes.put("killSkill", AttributeRegistry.KillSkillDamage.get())      ;



    }



    public static PlayerPowerData getPlayerData(Player player) {
        return player.getCapability(PlayerData.PowerData).resolve().orElse(null);
    }

}
