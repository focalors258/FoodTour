package first.elemental_emerge.client.renderer;

import first.elemental_emerge.common.item.AbstractWeaponItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class AbstractWeaponItemRenderer extends GeoItemRenderer<AbstractWeaponItem> {

    public AbstractWeaponItemRenderer() {
        super(new AbstractWeaponItemModel());
    }





    public AbstractWeaponItemRenderer withScale(float scaleWidth, float scaleHeight) {
        this.scaleWidth = 0.5f;
        this.scaleHeight = 0.5f;

        return this;
    }





}
