package first.elemental_emerge.tool;

import com.google.common.collect.Lists;

import first.elemental_emerge.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@OnlyIn(Dist.CLIENT)
public class TempEffect  {


    public static List<TempEffect> renderGuI = Collections.synchronizedList(Lists.newArrayList());

    public static List<TempEffect> renderLevel = Collections.synchronizedList(Lists.newArrayList());


    public static List<TempEffect> tickLevel = Collections.synchronizedList(Lists.newArrayList());


    public BiConsumer<Render, TempEffect> render;

    public Consumer<TempEffect> tick;

    public int tickCount = 0;
    public int time = 0;
    public int end = 0;


    public TempEffect(int time, Consumer<TempEffect> r) {

        this.tick = r;
        this.time = time;
        tickLevel.add(this);
        if (Minecraft.getInstance().player != null) {
            this.end = Utils.getTickCount() + time;
        }

    }

    public TempEffect(String type, int time, BiConsumer<Render, TempEffect> r) {


        this.render = r;
        this.time = time;
        if (Minecraft.getInstance().player != null) {
            this.end = Utils.getTickCount() + time;
        }

        if (Objects.equals(type, "gui")) {

            renderGuI.add(this);

            // if (renderGuI.size() > 60) renderGuI.remove(0);

        } else if (Objects.equals(type, "level")) {

            renderLevel.add(this);

            //  if (renderGuI.size() > 60) renderGuI.remove(0);
        }


    }

    public static void addLevelRender(int time, BiConsumer<Render, TempEffect> r) {
        new TempEffect("level", time, r);

    }

    public static void addGuiRender(int time, BiConsumer<Render, TempEffect> r) {
        new TempEffect("gui", time, r);

    }

    public static void addLevelTick(int time, Consumer<TempEffect> r) {
        new TempEffect(time, r);

    }

    public void tick() {
        try {
            tick.accept(this);
        } catch (Exception a) {
        //    DeBug.error("TempEffectTickError", a);
        }

    }

    public float getTime() {

        if (Minecraft.getInstance().player != null) {

            int tick = (time - (end - Utils.getTickCount()));

            return (Mth.lerp(Minecraft.getInstance().getPartialTick(), Math.max(0, tick - 1), tick) / time);
        }
        return 0;
    }


    public boolean isEnd() {
        return true;
    }


    public void render(Render r) {

       // int i = ((PoseStackExpand) r.poseStack()).$size();

        try {

            if (Minecraft.getInstance().player != null) {
                render.accept(r, this);
            }
        } catch (Exception a) {
          //  DeBug.error("TempEffectTickError", a);
        }


// else if (i>i1) {

//     System.out.println(676788);

//     for (int j = 0; j < i-i1; j++) {
//         r.poseStack().pushPose();
//     }

//     DeBug.error("TempEffectPoseStackError", new Throwable());
// }

        //  if (tickCount > time) {
        //      renderGuI.remove(this);
        //      renderLevel.remove(this);
        //  }

    }


}
