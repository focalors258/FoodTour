package first.elemental_emerge.utils;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

public class Utils {
    //  @OnlyIn(Dist.DEDICATED_SERVER)
    public static MinecraftServer server;//= ServerLifecycleHooks.getCurrentServer();

    public static int tickCount = 0;
    public static int repairTickCount = 0;
    public static CompoundTag syncData = new CompoundTag();

    public static MinecraftServer getServer() {
        try {

            return    ServerLifecycleHooks.getCurrentServer();

            //     return (MinecraftServer) Utlis.class.getField("server").get(null);


        } catch (Exception e) {

            return null;

        }


    }

    public static int getTickCount() {

        if (Minecraft.getInstance() != null && Minecraft.getInstance().player != null) {

            //  System.out.println(456);

            return repairTickCount + Minecraft.getInstance().player.tickCount;

        } else if (getServer() != null) {

            //  System.out.println(455676);

            return getServer().getTickCount();
        }

        //  System.out.println(456766363);
        return 0;
    }

    public static CompoundTag getNbt(ResourceLocation resourceLocation) throws IOException {
        ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();

        Resource resource = resourceManager.getResource(resourceLocation).get();


        DataInputStream dataInput = new DataInputStream(resource.open());
        return NbtIo.read(dataInput);


    }

    public static JsonObject getJson(ResourceLocation resourceLocation)  {


        //     ResourceLocation shaderLoc = new ResourceLocation(resourceLocation.getNamespace(), SHADER_RESOURCE_PATH + resourceLocation.getPath() + "." + suffix);


        //    Resource resource = resourceManager.getResource(resourceLocation).get();

        //   DataInputStream dataInput = new DataInputStream(resource.open());

        ResourceManager resourceManager = Minecraft.getInstance().getResourceManager();

        try {
            // 2. 检查资源是否存在（避免空指针）

            // 3. 获取资源对象（打开输入流）
            Resource resource = resourceManager.getResource(resourceLocation).get();
            InputStream inputStream = new DataInputStream(resource.open());

            BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8));

            // 4. 读取并解析 JSON（两种方式可选）
            // 方式1：解析为 JsonObject（灵活，可按需读取字段）
            JsonObject jsonObject = new Gson().fromJson(reader, JsonObject.class);

            // 方式2：若有自定义实体类，可直接解析（示例）
            // BlockStateJson blockState = GSON.fromJson(reader, BlockStateJson.class);

            return jsonObject;



            //  e.printStackTrace();

        } catch (Exception e) {





            System.err.println("获取 JSON 资源失败：" + e.getMessage());
            //    e.printStackTrace();
        }

        return null;

    }


    public static File getModExternalDir(String modId) {


        // 方式1：通过 ModList 获取 ModContainer（推荐，全版本兼容）
        ModContainer modContainer = ModList.get().getModContainerById(modId)
                .orElseThrow(() -> new RuntimeException("找不到模组：" + modId));

        // 获取模组的配置目录（.minecraft/config/modId/）
        //  Path configDir = FMLPaths.CONFIGDIR.get().resolve(modId);
        // 获取模组的根目录（.minecraft/mods/modId/，如果不存在会自动创建）
        Path modsDir = FMLPaths.MODSDIR.get();// modContainer.getModInfo().getOwningFile().getFile().getFilePath();

        Path modRootDir = modsDir.resolve(modId);


        // 转为File对象（方便操作），并确保目录存在
        File modDir = modRootDir.toFile();
        if (!modDir.exists()) {
            modDir.mkdirs();
        }
        return modDir;
    }


}


