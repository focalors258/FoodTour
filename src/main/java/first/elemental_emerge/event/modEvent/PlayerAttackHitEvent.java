package first.elemental_emerge.event.modEvent;

import net.bettercombat.api.ComboState;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.eventbus.api.Event;

import java.util.List;

public class PlayerAttackHitEvent extends Event {

    private final Player player;
    private final boolean isOffhand;
    private final ComboState comboState;
    private final List<LivingEntity> target;

    public PlayerAttackHitEvent(Player player, boolean isOffhand, ComboState comboState, List<LivingEntity> targetList) {
        this.player = player;
        this.isOffhand = isOffhand;
        this.comboState = comboState;
        this.target = targetList;
    }
    public Player getPlayer() {
        return player;
    }

    public boolean isOffhand() {
        return isOffhand;
    }

    public ComboState getComboState() {
        return comboState;
    }

    public List<LivingEntity> getTarget() {
        return target;
    }

}