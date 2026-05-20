package first.elemental_emerge.utils;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Registries {


    public static ResourceLocation[] allResourceLocation(ResourceKey<? extends Registry<?>> o){


        return    (ResourceLocation[]) Utils.getServer()  .registryAccess().registryOrThrow(o).keySet().toArray()
     ;
    }

    public static String[] allId(ResourceKey<? extends Registry<?>> o){


        Set<ResourceLocation> rl=        Utils.getServer()  .registryAccess().registryOrThrow(o).keySet();
        String[] rl1=new  String[rl.size()];


        rl.forEach((v)->{


//v.toString()

        });
        return rl1;
    }








    public static String getId(Object o) {

    //    net.minecraft.core.registries.Registries.STRUCTURE



//Minecraft.getInstance().reg
    //    BuiltInRegistries.STRUCTURE_TYPE.get()
        if (o instanceof Entity e) {

            return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString();

        } else if (o instanceof ItemStack e) {

            return BuiltInRegistries.ITEM.getKey(e.getItem()).toString();

        } else if (o instanceof Item e) {

            return BuiltInRegistries.ITEM.getKey(e).toString();

        } else if (o instanceof Block e) {

            return BuiltInRegistries.BLOCK.getKey(e).toString();


        }

        return "null";
    }


    public static ResourceLocation getResourceLocation(String id) {

        // 1. 定义正则表达式（匹配 xxx:yyy 格式）
        String regex = "^([a-z0-9_]+):([a-z0-9_]+)$";

        // 2. 编译正则表达式为 Pattern 对象
        Pattern pattern = Pattern.compile(regex);

        // 3. 创建 Matcher 对象，关联待匹配的字符串
        Matcher matcher = pattern.matcher(id);

        // 4. 检查是否匹配，并提取分组
        if (matcher.matches()) {
            // group(1) 对应第一个捕获组（xxx）
            String xxx = matcher.group(1);
            // group(2) 对应第二个捕获组（yyy）
            String yyy = matcher.group(2);

            return new ResourceLocation(xxx, yyy);
        } else {
            return null;
        }
    }


    public static Block getBlock(String id) {

        return BuiltInRegistries.BLOCK.get(getResourceLocation(id));

    }


    public static Item getItem(String id) {

        ResourceLocation rl = getResourceLocation(id);


        if (rl != null && BuiltInRegistries.ITEM.containsKey(rl)) {

            return BuiltInRegistries.ITEM.get(rl);

        }

        return null;


    }

    public static ItemStack getItemStack(String id) {

        Item item = getItem(id);

        if (item != null)
            return new ItemStack(item);
        return null;
    }

    public static ItemStack getItemStack(String id, CompoundTag nbt) {

        ItemStack i = new ItemStack(getItem(id));

        i.setTag(nbt);
        return i;
    }


}
