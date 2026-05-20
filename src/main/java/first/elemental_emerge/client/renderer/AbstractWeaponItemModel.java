package first.elemental_emerge.client.renderer;

import first.elemental_emerge.Elementalemerge;
import first.elemental_emerge.common.item.AbstractWeaponItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class AbstractWeaponItemModel extends GeoModel<AbstractWeaponItem> {
    @Override
    public ResourceLocation getModelResource(AbstractWeaponItem animatable) {

        //      System.out.println("4654678766");

        return Elementalemerge.rl("geo/entity/divine_sword.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(AbstractWeaponItem animatable) {

      //  System.out.println("4654678766");

        return Elementalemerge.rl("textures/entity/divine_sword.png");
    }

    @Override
    public ResourceLocation getAnimationResource(AbstractWeaponItem animatable) {
        return null;
    }
}
