package first.elemental_emerge;

import com.mojang.logging.LogUtils;
import first.elemental_emerge.network.PlayerAttackHitPacket;
import first.elemental_emerge.register.*;
import net.bettercombat.api.client.BetterCombatClientEvents;
import net.bettercombat.logic.PlayerAttackProperties;
import net.minecraft.client.renderer.entity.ZombieRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(Elementalemerge.MODID)
public class Elementalemerge {

    public static final String MODID = "elemental_emerge";
    private static final Logger Logger = LogUtils.getLogger();

    public static ResourceLocation rl(String path) {
        return new ResourceLocation(MODID, path);
    }

    @SuppressWarnings("removal")
    public Elementalemerge() {














        IEventBus eventBus = FMLJavaModLoadingContext.get().getModEventBus();
        BlockRegister.register(eventBus);
        BlockEntityRegister.register(eventBus);
        ItemRegister.register(eventBus);
        CreativeModeTabRegister.register(eventBus);
        NetworkRegistry.registerPackets();
        ParticleRegister.register(eventBus);
        MobEffectRegister.Register.register(eventBus);
        AttributeRegistry.ATTRIBUTE.register(eventBus);
        NetworkPacketRegister.register();



        BetterCombatClientEvents.ATTACK_HIT.register((player, attackHand, targetList, target) -> {
            PlayerAttackHitPacket packet = new PlayerAttackHitPacket(player.getUUID(), attackHand.isOffHand(), attackHand.combo(), targetList.stream().map(Entity::getId).toList());
            packet.sendToServer();
        });








    }

}
