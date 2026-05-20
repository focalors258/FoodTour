package first.elemental_emerge.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;

public class LifeCycle {

    public int lastTime;

    ;
    public int endTime;


    public LifeCycle() {
    }

    public LifeCycle(int time) {


        setLastTime(time);

    }

    public float getFrameTick() {

        float t = getTime();

        return Mth.lerp(Minecraft.getInstance().getPartialTick(), t, t + 1);


    }

    public float getTick() {

        return this.lastTime - (this.endTime - Utils.getTickCount());

    }


    public float getTime() {

        int tick = (lastTime - (endTime - Utils.getTickCount()));

        return Mth.clamp(Mth.lerp(Minecraft.getInstance().getPartialTick(), Math.max(0, tick - 1), tick) / lastTime,0,1);

    }

    public void setLastTime(int time) {
        this.lastTime = time;

        this.endTime = time + Utils.getTickCount();
    }


    public boolean isEnd() {
        return Utils.getTickCount() >= endTime;
    }


}
