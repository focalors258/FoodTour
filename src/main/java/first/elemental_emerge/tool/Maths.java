package first.elemental_emerge.tool;


import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import first.elemental_emerge.utils.Registries;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import software.bernie.geckolib.cache.object.GeoBone;

import java.awt.geom.Point2D;
import java.util.List;
import java.util.function.Predicate;

public class Maths {


    public static Minecraft mc = Minecraft.getInstance();



    public static float segmentPointDistance(Vector3f A, Vector3f B, Vector3f P) {
        Vector3f AB = new Vector3f(B).sub(A);
        Vector3f AP = new Vector3f(P).sub(A);

        float dotAP = AP.dot(AB);
        if (dotAP <= 0f) {
            // 最近点是 A
            return AP.length();
        }

        float dotAB = AB.dot(AB);
        if (dotAP >= dotAB) {
            // 最近点是 B
            return new Vector3f(P).sub(B).length();
        }

        // 投影在线段中间
        float t = dotAP / dotAB;
        Vector3f Q = new Vector3f(A).add(new Vector3f(AB).mul(t));
        return new Vector3f(P).sub(Q).length();
    }

    /**
     * 获取：线段AB上 距离点P 最近的点 Q
     */
    public static Vector3f segmentClosestPoint(Vector3f A, Vector3f B, Vector3f P) {
        Vector3f AB = new Vector3f(B).sub(A);
        Vector3f AP = new Vector3f(P).sub(A);

        float dotAP = AP.dot(AB);
        if (dotAP <= 0f) {
            return new Vector3f(A);
        }

        float dotAB = AB.dot(AB);
        if (dotAP >= dotAB) {
            return new Vector3f(B);
        }

        float t = dotAP / dotAB;
        return new Vector3f(A).add(new Vector3f(AB).mul(t));
    }


    /**
     * 计算线段 P1-P2 到 原点(0,0,0) 的【最短距离】
     */
    public static float distanceSegmentToOrigin(Vector3f p1, Vector3f p2) {
        Vector3f dir = new Vector3f(p2).sub(p1);          // dir = P2 - P1
        float t = new Vector3f(p1).negate().dot(dir) / dir.dot(dir);
        t = Math.max(0, Math.min(1, t));                  // 限制在线段上

        Vector3f closestPoint = new Vector3f(p1).add(new Vector3f(dir).mul(t));
        return closestPoint.length();                     // 距离
    }

    /**
     * 计算线段 P1-P2 到 原点(0,0,0) 的【距离向量】
     * 向量方向：原点 → 线段上最近点
     */
    public static Vector3f distanceVectorSegmentToOrigin(Vector3f p1, Vector3f p2) {
        Vector3f dir = new Vector3f(p2).sub(p1);
        float t = new Vector3f(p1).negate().dot(dir) / dir.dot(dir);
        t = Math.max(0, Math.min(1, t));

        // 线段上最近的点 Q
        Vector3f closestPoint = new Vector3f(p1).add(new Vector3f(dir).mul(t));
        return closestPoint; // Q 就是 原点→最近点 的向量
    }







    public static Entity playerEyeline( Player player, float radius) {

Level level=player.level();
        /**@type {Internal.Entity} */
        Player player1 = player;


        /**@type {Internal.Predicate<Internal.Entity>} */
        Predicate<Entity> Predicate = entity -> {
            return true;
        };  //方法参数


        Vec3 eyePosition = player.getEyePosition(1);//眼睛坐标

        Vec3 lookVector = player.getViewVector(1);//眼睛视线向量


        double d0 = Math.pow(2, 63) - 1;
        Entity entity = null;


        List<Entity>entitys = level.getEntities(player1, new AABB(player1.getX() - radius, player1.getY() - radius, player1.getZ() - radius, player1.getX() + radius, player1.getY() + radius, player1.getZ() + radius), Predicate);




        for (Entity entity1 : entitys){

            AABB axisalignedbb = entity1.getBoundingBox();//碰撞箱
            if (axisalignedbb.getSize() < 0.3) {
                axisalignedbb = axisalignedbb.inflate(0.3);
            }
            if (axisalignedbb.contains(eyePosition)) {//当玩家在眼睛坐标在实体之中时//eyePosition1.distanceToSqr(optionalVec);
                entity = entity1;
                d0 = 0;
                break;
            }


            if (clip(axisalignedbb, eyePosition, lookVector)) {

                double d1 = player.distanceTo(entity1);
            //   if (!oldEntity ||
            //           player.distanceToSqr(oldEntity.getPos()) > player.distanceToSqr(entity1.getPos())) { }


                    if (d1 < d0 && !Registries.getId(entity1).equals("minecraft:marker")) {//取最小  排除标记实体
                        entity = entity1;
                        d0 = d1;
                    }


            }
        }
        //entity.setNbt(null)
        // tell()

        return entity;

    }


    public static boolean clip(AABB axisalignedbb, Vec3 eyePosition, Vec3 lookVector) {

        double[] axisalignedbbArray = new double[]
                {axisalignedbb.maxX,
                        axisalignedbb.maxY,
                        axisalignedbb.maxZ,
                        axisalignedbb.minX,
                        axisalignedbb.minY,
                        axisalignedbb.minZ,};


        double[] eyePositionArray = new double[]{eyePosition.x(), eyePosition.y(), eyePosition.z()};


        double[] lookVectorArray = new double[]{lookVector.x(), lookVector.y(), lookVector.z()};


        for (int i = 0; i < 6; i++) {

            int index = i > 2 ? i % 3 : i;

            int index1 = i + 1 > 2 ? (i + 1) % 3 : i + 1;

            int index2 = i + 2 > 2 ? (i + 2) % 3 : i + 2;

            double p = (axisalignedbbArray[i] - eyePositionArray[index]) / lookVectorArray[index];//通过一个数轴获取参数

            double planeX = p * lookVectorArray[index1] + eyePositionArray[index1];//获取第二轴

            double planeY = p * lookVectorArray[index2] + eyePositionArray[index2];//获取第三轴

            if (
                    planeX > axisalignedbbArray[index1 + 3] && planeX < axisalignedbbArray[index1]
                            && planeY > axisalignedbbArray[index2 + 3] && planeY < axisalignedbbArray[index2]) {
                return true;


            }

        }

        return false;


    }


    public static Matrix4f matrixStackFromModel(GeoBone geoBone) {

        PoseStack matrixStack = new PoseStack();
        matrixStack.scale(1, 1, 1);
        matrixStack.translate(0, 0, 0);
        if (geoBone != null) {
            GeoBone parent = geoBone.getParent();
            if (parent != null) matrixStackFromModel(matrixStack, parent);
            translateRotateGeckolib(geoBone, matrixStack, 1);
        }
        return matrixStack.last().pose();
    }


    public static void matrixStackFromModel(PoseStack matrixStack, GeoBone geoBone) {

        GeoBone parent = geoBone.getParent();
        if (parent != null) matrixStackFromModel(matrixStack, parent);
        translateRotateGeckolib(geoBone, matrixStack, 1);

    }

    public static void translateRotateGeckolib(GeoBone bone, PoseStack matrixStackIn, float scale) {
        GeoBone parent = bone.getParent();
        if (parent != null) {
            matrixStackIn.translate((double) scale * ((bone.getPivotX() - parent.getPivotX() - bone.getPosX()) / 16.0F),
                    (double) scale * ((bone.getPivotY() - parent.getPivotY() + bone.getPosY()) / 16.0F),
                    (double) scale * ((bone.getPivotZ() - parent.getPivotZ() + bone.getPosZ()) / 16.0F));
        } else {
            matrixStackIn.translate((double) scale * ((bone.getPivotX() - bone.getPosX()) / 16.0F),
                    (double) scale * ((bone.getPivotY() + bone.getPosY()) / 16.0F),
                    (double) scale * ((bone.getPivotZ() + bone.getPosZ()) / 16.0F));
        }


        //  System.out.println(bone.getPivotX() +"     "+ bone.getPosX());


        if (bone.getRotZ() != 0.0F) {
            matrixStackIn.mulPose(Axis.ZP.rotation(bone.getRotZ()));
        }

        if (bone.getRotY() != 0.0F) {
            matrixStackIn.mulPose(Axis.YP.rotation(bone.getRotY()));
        }

        if (bone.getRotX() != 0.0F) {
            matrixStackIn.mulPose(Axis.XP.rotation(bone.getRotX()));
        }
        // System.out.println(bone.getScaleX());
        matrixStackIn.scale(bone.getScaleX(), bone.getScaleY(), bone.getScaleZ());
    }

    public static float getCycle(float z1) {

        float z2;

        if (z1 < 0) {
            z2 = Math.abs(z1);
        } else {
            z2 = z1;
        }

        return z1 / z2 * ((z2 + 180) % 360 - 180);
    }

    public static float[] getMaxWindowAngles() {
        float fov = Minecraft.getInstance().options.fov().get() * 0.5f;
        float base = (float) 1 / mc.getWindow().getHeight() * mc.getWindow().getWidth();
        float y = (float) Math.atan(base * Math.tan(fov * Math.PI / 180));

        return new float[]{(float) (y * 180 / Math.PI), fov};

    }


    public static float getYClipAngles(Vector3f direction, Vector3f direction1) {//计算两方向向量夹角

        Vector3f direction3 = new Vector3f(direction1.x, 0, direction1.z);//注意 不统计三维y轴导致俯仰角超过+-90度后偏航角计算将错误

        Vector3f direction4 = new Vector3f(direction.x, 0, direction.z);


        //   Vector3f direction2 = new Vector3f();

        //   Quaternionf rotationQ = new Quaternionf().rotationTo(direction3, new Vector3f(0, 0, 1));

        //   direction4.rotate(rotationQ, direction2);
        //   // System.out.println(direction2.y);
        //   return getHorizontal(-direction2.x, -direction2.z);


        float counter = 1;
        float cross = direction3.x * direction4.z - direction3.z * direction4.x;

        //    System.out.println(cross);
        if (cross < 0) counter = -1;


        float legnht = (float) (Math.sqrt(direction3.x * direction3.x + direction3.z * direction3.z) * Math.sqrt(direction4.x * direction4.x + direction4.z * direction4.z));

        if (legnht == 0) return 0;

        float a = (float) ((direction3.x * direction4.x + direction3.z * direction4.z) / legnht);

        //     System.out.println(a);


        return (float) (180 / Math.PI * Math.acos(a)) * counter;

    }


    //不会导致超过90度  但正负相反
    public static float[] getClipAngles(Vector3fc direction, Vector3fc direction1) {//计算两方向向量夹角
        Vector3f direction2 = new Vector3f();

        Quaternionf rotationQ = new Quaternionf().rotationTo(direction1, new Vector3f(0, 0, 1));

        direction.rotate(rotationQ, direction2);
        // System.out.println(direction2.y);
        return new float[]{getHorizontal(-direction2.x, -direction2.z), getVertical(direction2.x, direction2.y, direction2.z)};
    }


    //会导致超过90度
    public static float[] calculateRelativeAngles(Vector3fc originalDir, Vector3fc targetDir) {
        // 1. 归一化向量（角度计算依赖单位向量）
        Vector3f normOrig = new Vector3f(originalDir).normalize();
        Vector3f normTarget = new Vector3f(targetDir).normalize();
        final float EPS = 1e-6f;

        // 2. 校验非零向量
        if (normOrig.lengthSquared() < EPS || normTarget.lengthSquared() < EPS) {
            throw new IllegalArgumentException("方向向量不能为零");
        }

        // 3. 计算原向量的绝对偏航/俯仰
        float origYaw = (float) Math.toDegrees(Math.atan2(normOrig.x(), normOrig.z()));
        origYaw = origYaw < 0 ? origYaw + 360 : origYaw; // 转[0,360)
        float origPitch = (float) Math.toDegrees(Math.atan2(normOrig.y(), Math.hypot(normOrig.x(), normOrig.z())));

        // 4. 计算目标向量的绝对偏航/俯仰
        float targetYaw = (float) Math.toDegrees(Math.atan2(normTarget.x(), normTarget.z()));
        targetYaw = targetYaw < 0 ? targetYaw + 360 : targetYaw; // 转[0,360)
        float targetPitch = (float) Math.toDegrees(Math.atan2(normTarget.y(), Math.hypot(normTarget.x(), normTarget.z())));

        // 5. 计算相对角度（偏航归一化到[-180,180]，俯仰直接差值）
        float relYaw = targetYaw - origYaw;
        relYaw = relYaw > 180 ? relYaw - 360 : (relYaw < -180 ? relYaw + 360 : relYaw);
        float relPitch = targetPitch - origPitch;

        return new float[]{relYaw, relPitch};
    }

    public static Vector3f getXYVec3(float xr, float yr) {

        float o = (float) (yr * Math.PI / 180);

        float z = (float) Math.cos(o);
        //   System.out.println(z);
        float x = (float) Math.sin(o);

        float tan = (float) Math.tan(xr * Math.PI / 180);
        float y;//= //(float) (Math.sqrt (   x*x+z*z)/tan);
        y = (float) (Math.sqrt(x * x + z * z) * tan);
        //  if(tan==0){
        //      y= Float.MAX_VALUE;
        //  }else{


        return new Vector3f(x, y, z).normalize();
    }


    private static Vector3f GetTiltVector(Vector3f vec) {
        float horizMag = (float) Math.sqrt(vec.x * vec.x + vec.z * vec.z);

        if (horizMag < 1e-6f) {
            // 竖直向量（无水平投影），直接返回y轴方向
            return new Vector3f(0, vec.y, 0);
        }

        // 水平分量合并到x轴，z轴置0，保留竖直分量y
        return new Vector3f(horizMag, vec.y, 0);
    }

    // 直接用向量求竖直方向的夹角（无需显式算仰角）
//  public static float GetVerticalAngleDirectly(Vector3f vec1, Vector3f vec2) {
//      // 1. 预处理两个向量，得到倾斜向量
//      Vector3f tilt1 = GetTiltVector(vec1);
//      Vector3f tilt2 = GetTiltVector(vec2);

//      // 2. 计算两个倾斜向量的点积和模长
//      float dot = tilt1.dot(tilt2);
//      float mag1 = tilt1.magnitude;
//      float mag2 = tilt2.magnitude;

//      // 避免零向量除零
//      if (mag1 < 1e-6f || mag2 < 1e-6f) {
//          return 0f;
//      }

//      // 3. 计算夹角（点积公式），修正精度误差
//      float cosTheta = Math.clamp(dot / (mag1 * mag2), -1f, 1f);
//      float angleDegrees = Math.acos(cosTheta) * Math.Rad2Deg;

//      return angleDegrees;
//  }


    public static float getVertical(Vector3f v) {

        return getVertical(v.x, v.y, v.z);


    }

    public static float getVertical(float x, float y, float z) {

        float distance = (float) Math.hypot(Math.hypot(x, y), z);

        if (distance == 0) {

            return Math.abs(y) / y * 180;

        }

        return (float) (180 * (Math.asin(y / distance) / Math.PI));
    }

    public static float getHorizontal(Vector3f v) {

        float x = v.x;
        float z = v.z;

        float horizontal = (float) (180 * (Math.atan2(x, z) / Math.PI));//注意 vertical1 horizontal1  这里的单位为角度

        if (horizontal > 0) {
            horizontal = 180 - horizontal;//修复坐标系方向不同
        } else if (horizontal < 0) {
            horizontal = -horizontal - 180;
        }

        if ((x < 0.00000005 && z < 0.000000005) && (x > -0.00000005 && z > -0.00000005)) {//排除距离过小的情况
            horizontal = 0;

        }


        return horizontal;
    }

    public static float getHorizontal(float x, float z) {


        float horizontal = (float) (180 * (Math.atan2(x, z) / Math.PI));//注意 vertical1 horizontal1  这里的单位为角度

        if (horizontal > 0) {
            horizontal = 180 - horizontal;//修复坐标系方向不同
        } else if (horizontal < 0) {
            horizontal = -horizontal - 180;
        }

        if ((x < 0.00000005 && z < 0.000000005) && (x > -0.00000005 && z > -0.00000005)) {//排除距离过小的情况
            horizontal = 0;

        }


        return horizontal;
    }

    public static float[] getRadian(float xRot, float yRot) {

        return new float[]{(float) (Math.PI * xRot / 180), (float) (Math.PI * yRot / 180)};


    }

    public static Vec3 eulerGetVectors(float xRot, float yRot) {

        float[] rot = getRadian(xRot, yRot);

        return new Vec3(
                -Math.cos(rot[0]) * Math.sin(rot[1]) / 5,
                Math.cos(rot[0]) * Math.cos(rot[1]) / 5,//
                -Math.sin(rot[0]) / 5
        );


    }

    /**
     * 计算两个角度的最小差值（考虑角度循环性）
     *
     * @param currentAngle 当前角度
     * @param targetAngle  目标角度
     * @return 最小角度差（范围：-180 ~ 180）
     */
    public static float calculateMinAngleDiff(float currentAngle, float targetAngle) {
        float diff = targetAngle - currentAngle;
        // 处理360度循环，将差值限制在[-180, 180]区间
        if (Math.abs(diff) > 180) {
            diff = diff > 0 ? diff - 360 : diff + 360;
        }
        return diff;
    }


//Euler pt

    /**
     * 平滑逼近目标角度（基础方法）
     *
     * @param currentAngle 当前角度
     * @param targetAngle  目标角度
     * @param step         每次逼近的步长
     * @return 处理后的角度
     */
    public static float smoothApproach(float currentAngle, float targetAngle, float step) {
        float diff = calculateMinAngleDiff(currentAngle, targetAngle);

        if (Math.abs(diff) > step) {
            // 差距大于步长时，按步长逼近
            float direction = (float) Math.signum(diff);
            return currentAngle + direction * step;
        } else {
            // 差距小于等于步长时，直接对齐目标
            return targetAngle;
        }
    }

    /**
     * 处理垂直角度（俯仰角）的平滑逼近
     *
     * @param currentVertical   当前俯仰角
     * @param targetVertical    目标俯仰角
     * @param currentHorizontal 当前水平角（用于极端情况翻转）
     * @return 处理后的角度数组 [新俯仰角, 新水平角]
     */
    public static float[] smoothVerticalAngle(float currentVertical, float targetVertical, float currentHorizontal) {
        float newVertical = currentVertical;
        float newHorizontal = currentHorizontal;
        float diff = calculateMinAngleDiff(currentVertical, targetVertical);

        // 处理极端情况：接近±90度且需要向相反方向移动时翻转水平角
        boolean isExtreme = (currentVertical <= -90 && diff > 0) ||
                (currentVertical >= 90 && diff < 0);

        if (isExtreme) {
            // 翻转水平角
            newHorizontal = currentHorizontal < 0 ? currentHorizontal + 180 : currentHorizontal - 180;
        } else {
            // 正常平滑逼近
            newVertical = smoothApproach(currentVertical, targetVertical, 20.0f);
        }

        return new float[]{newVertical, newHorizontal};
    }

    /**
     * 处理水平角度（偏航角）的平滑逼近
     *
     * @param currentHorizontal 当前偏航角
     * @param targetHorizontal  目标偏航角
     * @return 处理后的偏航角
     */
    public static float smoothHorizontalAngle(float currentHorizontal, float targetHorizontal) {
        float diff = calculateMinAngleDiff(currentHorizontal, targetHorizontal);

        // 处理极端情况：接近±180度且需要向相反方向移动时重置角度
        if ((currentHorizontal <= -180 && diff > 0)) {
            return 180.0f;
        } else if ((currentHorizontal >= 180 && diff < 0)) {
            return -180.0f;
        }

        // 正常平滑逼近
        return smoothApproach(currentHorizontal, targetHorizontal, 20.0f);
    }

    public static float[] getHV(float currentHorizontal, float targetHorizontal, float currentVertical, float targetVertical) {

        float h = smoothHorizontalAngle(currentHorizontal, targetHorizontal);

        return smoothVerticalAngle(currentVertical, targetVertical, h);


    }

    //获取最大的绝对值
    public static double mabs(double n1, double n2) {

        return Math.abs(n1) >= Math.abs(n2) ? n1 : n2;


    }

    public static Point2D.Float bessel(float t, Point2D.Float p0, Point2D.Float p1, Point2D.Float p2) {

        if (t < 0 || t > 1) {
            return new Point2D.Float(0, 0);   // throw new IllegalArgumentException("参数 t 必须在 [0, 1] 范围内。");
        }
        float mt = 1 - t;
        float x = mt * mt * p0.x + 2 * mt * t * p1.x + t * t * p2.x;
        float y = mt * mt * p0.y + 2 * mt * t * p1.y + t * t * p2.y;
        return new Point2D.Float(x, y);


        //  return (1 - t) * (1 - t) * P0 + 2 * (1 - t) * t * P1 + t * t * P2;

    }

    public enum Rotation {
        XN((f) -> {
            return (new Quaternionf()).rotationX(-f);
        }, new Vector3f(-1.0F, 0.0F, 0.0F)),
        XP((f) -> {
            return (new Quaternionf()).rotationX(f);
        }, new Vector3f(1.0F, 0.0F, 0.0F)),
        YN((f) -> {
            return (new Quaternionf()).rotationY(-f);
        }, new Vector3f(0.0F, -1.0F, 0.0F)),
        YP((f) -> {
            return (new Quaternionf()).rotationY(f);
        }, new Vector3f(0.0F, 1.0F, 0.0F)),
        ZN((f) -> {
            return (new Quaternionf()).rotationZ(-f);
        }, new Vector3f(0.0F, 0.0F, -1.0F)),
        ZP((f) -> {
            return (new Quaternionf()).rotationZ(f);
        }, new Vector3f(0.0F, 0.0F, 1.0F));

        public final Vector3f vec;
        private final Func func;

        private Rotation(Func func, Vector3f vec) {
            this.func = func;
            this.vec = vec;
        }

        public Quaternionf rad(float f) {
            return this.func.rotation(f);
        }

        public Quaternionf deg(float f) {
            return this.func.rotation(f * 0.017453292F);
        }

        private interface Func {
            Quaternionf rotation(float var1);
        }
    }


}
