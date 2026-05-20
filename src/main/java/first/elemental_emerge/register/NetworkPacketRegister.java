package first.elemental_emerge.register;

import first.elemental_emerge.Elementalemerge;
import first.elemental_emerge.network.PlayerAttackHitPacket;
import first.elemental_emerge.network.base.ICustomPacketPayload;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class NetworkPacketRegister {

    public static final String Version = "1";
    public static final SimpleChannel Instance = NetworkRegistry.newSimpleChannel(Elementalemerge.rl("main"), () -> Version, Version::equals, Version::equals);
    public static int id = 1;

    public static void register() {
        ICustomPacketPayload.register(PlayerAttackHitPacket.class);
    }

}
