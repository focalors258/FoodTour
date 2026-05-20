package first.elemental_emerge.json;

import java.util.Map;

public class AttackAttribute {//("weapon")
    public String weapon;

    // 最大阶段
    //("maxStage")
    public Map<String, String[]> stage;

    // 动态动画列表：key = att1 / att2 / attX ...
    //("animation")
    public Map<String, AttackAnimation> animation;

    // ===========================================
    // 攻击动画结构（att1, att2... 都用这个）
    // ===========================================
    public static class AttackAnimation {

        public int longPress = 0;

        //("time")
        public int time;




        //("stageCool")
        public int stageCool;

        // 动态攻击帧：4、5、6、9 ...
        //("attacks")
        public Map<Integer, AttackFrame> attacks;
    }

    // ===========================================
    // 每一帧攻击数据
    // ===========================================
    public static class AttackFrame {
        //("obb")
        public Obb obb;

        //("multiplier")
        public double multiplier;

        //("swing_sound")
        public SwingSound swingSound;
    }

    // ===========================================
    // 碰撞盒相关
    // ===========================================
    public static class Obb {
        //("deflect")
        public float[] deflect;

        //("pose")
        public float[] pose;
    }

    // ===========================================
    // 挥砍音效
    // ===========================================
    public static class SwingSound {
        //("id")
        public String id;
    }
}