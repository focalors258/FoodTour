package first.elemental_emerge.register;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.settings.KeyConflictContext;

public class KeyMappingRegister {

    public static final KeyMapping AKey = new KeyMapping(
            "普通技能",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.UNKNOWN.getValue(),
            Component.translatable("武器技能").getString()
    );

    public static final KeyMapping BKey = new KeyMapping(
            "B技能",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.UNKNOWN.getValue(),
            Component.translatable("武器技能").getString()
    );

    public static final KeyMapping SuperKey = new KeyMapping(
            "必杀技能",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            InputConstants.UNKNOWN.getValue(),
            Component.translatable("武器技能").getString()
    );

}
