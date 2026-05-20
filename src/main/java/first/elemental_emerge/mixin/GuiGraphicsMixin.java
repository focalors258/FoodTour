package first.elemental_emerge.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import first.elemental_emerge.mixinTool.GuiGraphicsExpant;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiGraphics.class)
public class GuiGraphicsMixin implements GuiGraphicsExpant ,net.minecraftforge.client.extensions.IForgeGuiGraphics{

    @Mutable
    @Shadow @Final private PoseStack pose;

    public  void setPoseStack(PoseStack pose){


        this.pose=pose;

    }



}
