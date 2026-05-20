package first.elemental_emerge.common.tags;

import first.elemental_emerge.Elementalemerge;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class Tags {

    public static final TagKey<Item> Weapon = createItemTag("weapon");

    private static TagKey<Item> createItemTag(String name) {
        return TagKey.create(Registries.ITEM, Elementalemerge.rl(name));
    }

}
