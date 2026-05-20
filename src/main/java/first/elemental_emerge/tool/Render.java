package first.elemental_emerge.tool;


import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import first.elemental_emerge.Elementalemerge;
import first.elemental_emerge.mixinTool.GuiGraphicsExpant;
import first.elemental_emerge.tool.collide.Line;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.*;

import java.lang.Math;
import java.util.ArrayList;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class Render {

    public static final int NO_OVERLAY = OverlayTexture.NO_OVERLAY;
    public static final int FULL_BRIGHTNESS = 15728880; // 0xF000F0
    public static boolean allowCustomSkyColor;
    public static Vec3 customSkyColor = new Vec3(1, 1, 1);
    public static boolean allowCustomFogColor;
    public static Vec3 customFogColor = new Vec3(1, 1, 1);
    public static ResourceLocation TestTexture = new ResourceLocation(Elementalemerge.MODID, "textures/line7.png");

    public static ResourceLocation TestTexture1 = new ResourceLocation(Elementalemerge.MODID, "textures/animation_entity/trail1.png");


    public final Minecraft minecraft;
    public final MultiBufferSource.BufferSource bufferSource;
    public final GuiGraphics guiGraphics;
    public EntityRenderDispatcher Dispatcher;//(EntityRenderDispatcher)
    public RenderLevelStageEvent.Stage stage;
    public ResourceLocation texture = new ResourceLocation(Elementalemerge.MODID, "textures/air.png");
    public float u1 = 0;
    public float u2 = 512;
    public float[] color = new float[]{255, 255, 255, 255};
    public float v1 = 0;

    //public HashMap<String ,Vector3f[]> moveTraceList;
    public float v2 = 512;
    public float textureH = 512;
    public float textureW = 512;
    public String a = "";

    public Render(Minecraft pMinecraft, PoseStack pose, MultiBufferSource.BufferSource pBufferSource) {

        // this(pMinecraft, pBufferSource);
        this.minecraft = pMinecraft;

        this.bufferSource = pBufferSource;

        GuiGraphics guiGraphics = new GuiGraphics(pMinecraft, pBufferSource);

        ((GuiGraphicsExpant) guiGraphics).setPoseStack(pose);

        this.guiGraphics = guiGraphics;

        this.Dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();

    }

    public Render(Minecraft pMinecraft, MultiBufferSource.BufferSource pBufferSource) {
        this.minecraft = pMinecraft;
        this.bufferSource = pBufferSource;
        this.guiGraphics = new GuiGraphics(pMinecraft, pBufferSource);

        this.Dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
    }

    public Render(MultiBufferSource.BufferSource pBufferSource) {

        this(Minecraft.getInstance(), pBufferSource);

    }

    public Render(PoseStack pose, MultiBufferSource.BufferSource pBufferSource) {

        this(Minecraft.getInstance(), pose, pBufferSource);

    }


    public static Matrix4f clearEndRot(Matrix4f matrix) {
//Matrix4f matrix=new Matrix4f(matrix1);
        float tx = matrix.m30(); // 或 getTranslationX()，依库而定
        float ty = matrix.m31();
        float tz = matrix.m32();


        //   tell(tx+" "+ty+" "+tz)

// 2. 重置为单位矩阵（清空所有变换）
        matrix.identity(); // 或 matrix = Matrix4f.identity();

// 3. 恢复平移（坐标）
        matrix.m30(tx);
        matrix.m31(ty);
        matrix.m32(tz);

        return matrix;
    }

    public static void clearEndRot(PoseStack matrix1) {
        Matrix4f matrix = matrix1.last().pose();
        float tx = matrix.m30(); // 或 getTranslationX()，依库而定
        float ty = matrix.m31();
        float tz = matrix.m32();


        //   tell(tx+" "+ty+" "+tz)

// 2. 重置为单位矩阵（清空所有变换）
        matrix.identity(); // 或 matrix = Matrix4f.identity();

// 3. 恢复平移（坐标）
        matrix.m30(tx);
        matrix.m31(ty);
        matrix.m32(tz);

        // return matrix;
    }

    public static float toTickFPS() {

        return (float) 20 / Minecraft.getInstance().getFps();


    }

    public static Render of() {

        return new Render(Minecraft.getInstance(), Minecraft.getInstance().renderBuffers().bufferSource());
    }

    public static Render of(PoseStack poseStack, RenderLevelStageEvent.Stage stage) {

        Render r = new Render(Minecraft.getInstance(), poseStack, Minecraft.getInstance().renderBuffers().bufferSource());
        r.stage = stage;


        return r;

    }

    public static Render ofLevel(PoseStack poseStack, Vector3f v) {

        Render.levelPoseStack(poseStack, v);
        Render.bindCamera(poseStack);

        return new Render(Minecraft.getInstance(), poseStack, Minecraft.getInstance().renderBuffers().bufferSource());
    }

    public static Render of(PoseStack poseStack) {


        return new Render(Minecraft.getInstance(), poseStack, Minecraft.getInstance().renderBuffers().bufferSource());
    }

    public static void levelPoseStack(PoseStack poseStack, float x, float y, float z) {

        Vec3 position = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        poseStack.translate(x - position.x, y - position.y, z - position.z);


    }

    public static void levelPoseStack(PoseStack poseStack, Vec3 v, int a) {

        Vec3 position = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        poseStack.translate(v.x - position.x, v.y - position.y, v.z - position.z);


    }

    public static void levelPoseStack(PoseStack poseStack, Vector3f v) {

        Vec3 position = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        poseStack.translate(v.x - position.x, v.y - position.y, v.z - position.z);

    }

    public static void levelPoseStack(PoseStack poseStack) {

        levelPoseStack(poseStack, 0, 0, 0);

    }

    public static void levelPoseStack(PoseStack poseStack, Entity e) {

        Vec3 position = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double x = Mth.lerp(Minecraft.getInstance().getPartialTick(), e.xOld, e.getX());
        double y = Mth.lerp(Minecraft.getInstance().getPartialTick(), e.yOld, e.getY());
        double z = Mth.lerp(Minecraft.getInstance().getPartialTick(), e.zOld, e.getZ());


        poseStack.translate(x - position.x, y - position.y, z - position.z);


    }

    public static void bindCamera(PoseStack poseStack) {

        poseStack.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());

    }

    public static Vec3 getPos(Matrix4f matrix4f, float r) {


        Vector4f vec = new Vector4f(-0, -0, -r, 1);
        vec.mul(matrix4f);
        vec.rotateY((float) Math.PI);

        return new Vec3(vec.x(), vec.y(), vec.z());//Vec3(vec1.x(), vec1.y(), vec1.z());


    }

    /**
     * 添加单个顶点到缓冲区
     */
    public static void addVertex(VertexConsumer consumer, Matrix4f worldMatrix, Matrix3f normalMatrix,
                                 Vector3f pos, float[] color, float u, float v) {


        addVertex(consumer, worldMatrix, normalMatrix,
                new Vector3d(pos), color, u, v);


    }


    /**
     * 添加单个顶点到缓冲区
     */
    public static void addLineVertex(VertexConsumer consumer, Matrix4f worldMatrix, Matrix3f normalMatrix,
                                     Vector3d pos1,
                                     Vector3d pos2,
                                     Vector3d pos3,
                                     Vector3d pos4, float u, float v, float i) {


        BufferVertexConsumer vertexConsumer = (BufferVertexConsumer) consumer;
        //    System.out.println(vertexConsumer.currentElement().getUsage());
        vertexConsumer.vertex(worldMatrix,
                (float) pos1.x, (float) pos1.y, (float) pos1.z);//空间坐标
        vertexConsumer.vertex(worldMatrix,
                (float) pos2.x, (float) pos2.y, (float) pos2.z);//空间坐标
        vertexConsumer.vertex(worldMatrix,
                (float) pos3.x, (float) pos3.y, (float) pos3.z);//空间坐标

        //  System.out.println(vertexConsumer.currentElement().getUsage());


        vertexConsumer.vertex(worldMatrix,
                (float) pos4.x, (float) pos4.y, (float) pos4.z);//空间坐标

        //   System.out.println(vertexConsumer.currentElement().getUsage());
        //  System.out.println(vertexConsumer.currentElement().getUsage());
        //   System.out.println(vertexConsumer.currentElement().getType());


        //  vertexConsumer.vertex(worldMatrix,
        //          (float)0, (float)0, (float)0);//空间坐标

        vertexConsumer.putFloat(0, i);
        //    vertexConsumer.putFloat(4, i);
        //    vertexConsumer.putFloat(8, i);
        vertexConsumer.nextElement();


        vertexConsumer.uv(u, v) // 纹理坐标
                .overlayCoords(NO_OVERLAY)
                .uv2(FULL_BRIGHTNESS) // 最大亮度
                .normal(normalMatrix, 0.0f, 1.0f, 0.0f) // 法线方向（向上）
                .endVertex();
    }


    /**
     * 添加单个顶点到缓冲区
     */
    public static void addVertex(VertexConsumer consumer, Matrix4f worldMatrix, Matrix3f normalMatrix,
                                 Vector3d pos, float[] color, float u, float v) {


        consumer.vertex(worldMatrix,
                        (float) pos.x, (float) pos.y, (float) pos.z)//空间坐标
                .color(color[0],
                        color[1],
                        color[2],
                        color[3]) // RGBA颜色
                .uv(u, v) // 纹理坐标
                .overlayCoords(NO_OVERLAY)
                .uv2(FULL_BRIGHTNESS) // 最大亮度
                .normal(normalMatrix, 0.0f, 1.0f, 0.0f) // 法线方向（向上）
                .endVertex();
    }

    public void testBlock(Vector3f b) {

        Render t = this;

        t.getPoseStack().pushPose();
        RenderSystem.setShaderColor(1f, 1, 1f, 1);
        t.poseStack().translate(b.x, b.y, b.z);
        //    Render.levelPoseStack(t.getPoseStack(), v);
        Render.bindCamera(t.getPoseStack());
        t.getPoseStack().scale(0.05f, 0.05f, 0.05f);
        t.guiGraphics.blit(
                t.texture,
                -1,  // X坐标
                -1,                  // Y坐标
                0,            // 纹理UV X
                0,                // 纹理UV Y
                2,             // 宽度
                2,                  // 高度
                2, 2);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        t.getPoseStack().popPose();


    }

    public void swordLight(VertexConsumer vertexConsumer, Matrix4f worldMatrix, Matrix3f normalMatrix
            , Vec3 prevRight, Vec3 currRight, Vec3 currLeft, Vec3 prevLeft, float a1, float a0, float uEnd, float vTop, float vBottom, float uStart) {


        addVertex(vertexConsumer, worldMatrix, normalMatrix,
                prevRight.toVector3f(), new float[]{1, 1, 1, a0}, uStart, vBottom);

        addVertex(vertexConsumer, worldMatrix, normalMatrix,
                currRight.toVector3f(), new float[]{1, 1, 1, a1}, uEnd, vBottom);
        // 顶点3：当前帧左边界

        addVertex(vertexConsumer, worldMatrix, normalMatrix,
                currLeft.toVector3f(), new float[]{1, 1, 1, a1}, uEnd, vTop);


        addVertex(vertexConsumer, worldMatrix, normalMatrix,
                prevLeft.toVector3f(), new float[]{1, 1, 1, a0}, uStart, vTop);


    }

    public void swordLight(ArrayList<Matrix4f> TraceList, float r1, float r2, float[] color, ResourceLocation resourceLocation) {



    }

    @Deprecated
    public void swordLightSmooth(VertexConsumer vertexConsumer, Matrix4f worldMatrix, Matrix3f normalMatrix
            , Vec3 prevRight, Vec3 currRight, Vec3 currLeft, Vec3 prevLeft, float a1, float a0, float uEnd, float vTop, float vBottom, float uStart, float i) {


        if (prevLeft.distanceTo(currLeft) > 0.01) {//测试
            //  System.out.println(prevLeft.distanceTo(currLeft));
            float startEnd = uEnd - uStart;

            float a1a0 = a1 - a0;

            float middleEnd = uEnd - 0.5f * startEnd;

            float length = (float) prevRight.subtract(prevLeft).length();

            Vec3 middleRight = prevRight.add(currRight).scale(0.5);


            Vec3 middleLeft = prevLeft.add(currLeft).scale(0.5);

            float a2 = a0 + 0.5f * a1a0;
            //     a0-=0.5f*a1a0;

//
            // swordLight(vertexConsumer, worldMatrix, normalMatrix
            //         , prevRight, middleRight, middleLeft, prevLeft, a2, a0, uEnd, vTop, vBottom, uStart);

            if (i > 0) swordLightSmooth(vertexConsumer, worldMatrix, normalMatrix
                    , prevRight, middleRight, middleLeft, prevLeft, a2, a0, uEnd, vTop, vBottom, uStart, i - 1);


            uStart += 0.5f * startEnd;

            a0 += 0.5f * a1a0;

            prevLeft = middleLeft;

            prevRight = middleRight;

            //    System.out.println(34);
        }
        swordLight(vertexConsumer, worldMatrix, normalMatrix
                , prevRight, currRight, currLeft, prevLeft, a1, a0, uEnd, vTop, vBottom, uStart);


    }


    public void swordLightSmooth(
            VertexConsumer vertexConsumer,
            Matrix4f worldMatrix,
            Matrix3f normalMatrix,
            Vec3 prevRight, Vec3 currRight,
            Vec3 currLeft, Vec3 prevLeft,
            float a1, float a0,
            float uEnd, float vTop, float vBottom, float uStart,
            int recursionLevel
    ) {

        // System.out.println(recursionLevel  );

        // ==============================
        // 安全退出条件（必须加！）
        // ==============================
        if (recursionLevel <= 0) {
            // 只在这里画最终段 → 不重复、不闪烁
            swordLight(vertexConsumer, worldMatrix, normalMatrix,
                    prevRight, currRight, currLeft, prevLeft,
                    a1, a0, uEnd, vTop, vBottom, uStart);
            return;
        }

        // ==============================
        // 距离过小，停止细分
        // ==============================
        //   float leftDist = (float) prevLeft.distanceTo(currLeft);
        float rightDist = (float) prevRight.distanceTo(currRight);

        if (rightDist < 0.001F) {

            //     System.out.println(recursionLevel);

            //System.out.println(rightDist);

            swordLight(vertexConsumer, worldMatrix, normalMatrix,
                    prevRight, currRight, currLeft, prevLeft,
                    a1, a0, uEnd, vTop, vBottom, uStart);

            return;
        }

        // ==============================
        // 计算中点（不修改父级变量）
        // ==============================

        if (false) {
        }
        Vec3 curr = currRight.subtract(currLeft);

        Vec3 prev = prevRight.subtract(prevLeft);

        float ang = (float) Math.acos(curr.dot(prev) / curr.length() / prev.length());


        Vector3f normal = curr.cross(prev).toVector3f();


        Vec3 middleRight = prevRight.add(currRight).scale(0.5F);//new Vec3(prevRight.subtract(prevLeft).toVector3f().rotateAxis(-ang, normal.x, normal.y, normal.z)).add(prevLeft);// prevRight.add(currRight).scale(0.5F);
        Vec3 middleLeft = prevLeft.add(currLeft).scale(0.5F);

        middleRight.subtract(middleLeft).scale(Math.cos(ang / 2)).add(middleLeft);

        // System.out.println(Math.cos(ang));


        //Vec3 middleRight;
        //Vec3 middleLeft;
/*
        {
            Vec3 rightDir = currRight.subtract(prevRight);
            Vec3 leftDir = currLeft.subtract(prevLeft);

// 2. 安全计算夹角
            float dot = (float) rightDir.dot(leftDir);
            float len = (float) (rightDir.length() * leftDir.length());
            float ang = 0;

            if (len > 0.0001F) {
                float cos = dot / len;
                cos = Math.max(-1.0F, Math.min(1.0F, cos));
                ang = (float) Math.acos(cos);
            }

// 3. 正确法线（旋转轴）
            Vec3 normal = rightDir.cross(leftDir);
            if (normal.lengthSqr() < 0.0001F) {
                // 平行，无法叉乘 → 直接简单平均
                middleRight = prevRight.add(currRight).scale(0.5F);
                middleLeft = prevLeft.add(currLeft).scale(0.5F);
                return;
            }
            normal = normal.normalize();
            Vector3f n = normal.toVector3f();

// 4. ✅ 正确旋转：旋转向量，不是点！
            Vec3 halfRightDir =new Vec3(( rightDir).toVector3f().rotateAxis(ang / 2.0F, n.x, n.y, n.z));
            Vec3 halfLeftDir =new Vec3( leftDir.toVector3f().rotateAxis(ang / 2.0F, n.x, n.y, n.z));

// 5. ✅ 得到平滑中点（弧形插值，不是直线）
             middleRight = prevRight.add(halfRightDir);
             middleLeft = prevLeft.add(halfLeftDir);
        }
*/

        float startEnd = uEnd - uStart;
        float midU = uStart + startEnd * 0.5F;

        float aMid = a0 + (a1 - a0) * 0.5F;

        // ==============================
        // 递归：左半段 + 右半段
        // 【完全独立，不污染父变量】
        // ==============================
        // 左半段
        swordLightSmooth(
                vertexConsumer, worldMatrix, normalMatrix,
                prevRight, middleRight, middleLeft, prevLeft,
                aMid, a0,
                midU, vTop, vBottom, uStart,
                recursionLevel - 1
        );

        // 右半段
        swordLightSmooth(
                vertexConsumer, worldMatrix, normalMatrix,
                middleRight, currRight, currLeft, middleLeft,
                a1, aMid,
                uEnd, vTop, vBottom, midU,
                recursionLevel - 1
        );
    }


    public void swordLightFace(ResourceLocation resourceLocation, Vector3f Pos1, Vector3f Pos2, Vector3f Centre) {

        swordLight(poseStack(), resourceLocation, Pos1, Pos2, Centre, 0, 1, 0, 1);

    }

    public void swordLight(PoseStack t, ResourceLocation resourceLocation, Vector3f Pos1, Vector3f axis, float ang, float u1, float u2, float v1, float v2) {



    }

    public void swordLight(PoseStack t, ResourceLocation resourceLocation, Vector3f Pos1, Vector3f Pos2, Vector3f Centre, float u1, float u2, float v1, float v2) {


    }

    public PoseStack getPoseStack() {

        return poseStack();
    }

    public void setTextureUV(
            float u1,
            float u2,
            float v1,
            float v2,
            float textureW,
            float textureH) {
        this.u1 = u1;
        this.u2 = u2;
        this.v1 = v1;
        this.v2 = v2;

        this.textureW = textureW;
        this.textureH = textureH;
    }

    public void fill(int pMinX, int pMinY, int pMaxX, int pMaxY, int pColor, int aa) {

     //   guiGraphics.fill(RenderTypes.Beacon(texture), pMinX, pMinY, pMaxX, pMaxY, 0, pColor);


    }

    public void renderTooltip(Font pFont, ItemStack pStack, int pMouseX, int pMouseY) {

        guiGraphics.renderTooltip(pFont, Screen.getTooltipFromItem(this.minecraft, pStack), pStack.getTooltipImage(), pMouseX, pMouseY);

    }

    public void renderArmor(AbstractClientPlayer player, PoseStack poseStack, EquipmentSlot slot, modelHandle modelHandlePre) {

     //   renderArmor(player, poseStack, slot, modelHandlePre, null);

    }

    public void renderArmor(AbstractClientPlayer player, EquipmentSlot slot, modelHandle modelHandlePre, modelHandle modelHandlePost) {

     //   renderArmor(player, poseStack(), slot, modelHandlePre, modelHandlePost);

    }

    public void renderPlayerItem(AbstractClientPlayer player, PoseStack poseStack, HumanoidArm hand) {


        //   ItemDisplayContext DisplayContext =( () ? : ItemDisplayContext.THIRD_PERSON_LEFT_HAND);
        if (hand == HumanoidArm.RIGHT) {
            minecraft.getItemRenderer().renderStatic(
                    player.getMainHandItem(), ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                    minecraft.getEntityRenderDispatcher().getPackedLightCoords(player, minecraft.getPartialTick()), 0,
                    poseStack, Minecraft.getInstance().renderBuffers().bufferSource(), player.level(), player.getId());
        } else if (hand == HumanoidArm.LEFT) {

            minecraft.getItemRenderer().renderStatic(
                    player.getMainHandItem(), ItemDisplayContext.THIRD_PERSON_LEFT_HAND,//无法使用左手
                    minecraft.getEntityRenderDispatcher().getPackedLightCoords(player, minecraft.getPartialTick()), 0,
                    poseStack, Minecraft.getInstance().renderBuffers().bufferSource(), player.level(), player.getId() + ItemDisplayContext.THIRD_PERSON_LEFT_HAND.ordinal());


        }

    }

    public void renderPlayerItem(AbstractClientPlayer player, PoseStack poseStack, HumanoidArm hand, modelHandle modelHandlePre, modelHandle modelHandlePost) {


    }

    public void unglazedBlit(ResourceLocation pAtlasLocation, int pX1, int pX2, int pY1, int pY2, float pMinU, float pMaxU, float pMinV, float pMaxV) {

        unglazedBlit(pAtlasLocation, pX1, pX2, pY1, pY2, 0, pMinU, pMaxU, pMinV, pMaxV);


    }


    public void unglazedBlit(ResourceLocation pAtlasLocation, int pX1, int pX2, int pY1, int pY2, int pBlitOffset, float pMinU, float pMaxU, float pMinV, float pMaxV) {


    }


    public void renderItem(AbstractClientPlayer player, PoseStack poseStack, HumanoidArm hand, modelHandle modelHandlePre, ItemStack itemStack) {



    }


    public PoseStack poseStack() {


        return guiGraphics.pose();
        //    guiGraphics.drawString(minecraft.font,text,);

    }

    public void fill(int pMinX, int pMinY, int pMaxX, int pMaxY, int pColor) {

        guiGraphics.fill(pMinX, pMinY, pMaxX, pMaxY, pColor);

    }

    public void fill(Vector3d[] pos, float[] color) {

        fill(poseStack(), pos, color);

    }

    public void line(Vector3d pos1, Vector3d pos2, float wide) {

        line(texture, poseStack(), pos1, pos2, wide, 1, u1 / textureW, u2 / textureW, v1 / textureH, v2 / textureH, RenderSystem.getShaderColor(), RenderSystem.getShaderColor());
    }

    public void line1(ResourceLocation texture, PoseStack poseStack, Vector3f pos1, Vector3f pos2, float wide, float height, float textureW, float textureH, float u1, float u2, float v1, float v2) {

        line(texture, poseStack, new Vector3d(pos1), new Vector3d(pos2), wide, height, u1 / textureW, u2 / textureW, v1 / textureH, v2 / textureH, new float[]{1, 1, 1, 1}, new float[]{1, 1, 1, 1});

    }

    public void line(ResourceLocation texture, PoseStack poseStack, Vector3f pos1, Vector3f pos2, float wide, float height, float u1, float u2, float v1, float v2) {

        line(texture, poseStack, new Vector3d(pos1), new Vector3d(pos2), wide, height, u1, u2, v1, v2, new float[]{1, 1, 1, 1}, new float[]{1, 1, 1, 1});

    }

    public void line(ResourceLocation texture, PoseStack poseStack, Vector3f pos1, Vector3f pos2, float wide, float height, float s, float u1, float u2, float v1, float v2) {

        line(texture, poseStack, new Vector3d(pos1), new Vector3d(pos2), wide, height, s, u1, u2, v1, v2, new float[]{1, 1, 1, 1}, new float[]{1, 1, 1, 1});

    }

    public void line(ResourceLocation texture, PoseStack poseStack, Vector3d pos1, Vector3d pos2, float wide, float height, float s, float u1, float u2, float v1, float v2) {

        line(texture, poseStack, new Vector3d(pos1), new Vector3d(pos2), wide, height, s, u1, u2, v1, v2, new float[]{1, 1, 1, 1}, new float[]{1, 1, 1, 1});

    }

    public void line(ResourceLocation texture, PoseStack poseStack, Vector3d pos1, Vector3d pos2, float wide, float height, float u1, float u2, float v1, float v2) {

        line(texture, poseStack, new Vector3d(pos1), new Vector3d(pos2), wide, height, u1, u2, v1, v2, new float[]{1, 1, 1, 1}, new float[]{1, 1, 1, 1});

    }

    public void line(ResourceLocation texture, PoseStack poseStack, Vector3f pos1, Vector3f pos2, float wide, float height, float u1, float u2, float v1, float v2, float[] color1, float[] color2) {

        line(texture, poseStack, new Vector3d(pos1), new Vector3d(pos2), wide, height, u1, u2, v1, v2, color1, color2);

    }

    public void line(ResourceLocation texture, PoseStack poseStack, Vector3d pos1, Vector3d pos2, float wide, float height, float u1, float u2, float v1, float v2, float[] color1, float[] color2) {

        line(texture, poseStack, new Vector3d(pos1), new Vector3d(pos2), wide, height, 1, u1, u2, v1, v2, color1, color2);
    }

    public void line(ResourceLocation texture, PoseStack poseStack, Vector3f pos1, Vector3f pos2, float wide, float height, float scale, float u1, float u2, float v1, float v2, float[] color1, float[] color2) {

        line(texture, poseStack, new Vector3d(pos1), new Vector3d(pos2), wide, height, scale, u1, u2, v1, v2, color1, color2);
    }


    public void lines(ResourceLocation texture, PoseStack poseStack,
                      List<Vector3f> tracePoints,
                      float w, float h, float s, float[] color1, float[] color2, String renderTypes) {
        if (tracePoints.size() < 2) {
            return; // 至少需要2个点才能形成线段
        }
        //      long time = System.nanoTime();

        //  RenderType.lines()


        //  RenderTypes.TranslucentEntity(texture);


        // 关闭混合（恢复默认状态）
        //   RenderSystem.disableBlend();
    }

    public void shock(ResourceLocation texture, PoseStack poseStack,
                      List<Vector3f> tracePoints,
                      float w, float h, float s, float[] color1, float[] color2) {

        lines(texture, poseStack,
                tracePoints,
                w, h, s, color1, color2, "shock_wave");


    }

    public void lines(ResourceLocation texture, PoseStack poseStack,
                      List<Vector3f> tracePoints,
                      float w, float h, float s, float[] color1, float[] color2) {

        lines(texture, poseStack,
                tracePoints,
                w, h, s, color1, color2, "rendertype_lines");


    }


    public void line(ResourceLocation texture, PoseStack poseStack, Vector3d pos1, Vector3d pos2, float wide, float height, float scale, float u1, float u2, float v1, float v2, float[] color1, float[] color2) {
        PoseStack.Pose pose = poseStack.last();
        Matrix4f worldMatrix = pose.pose();       // 世界坐标变换矩阵
        Matrix3f normalMatrix = pose.normal();    // 顶点法线矩阵（光照计算）
        //System.out.println(345);


    }

    public void fill(PoseStack poseStack, Vector3d[] pos, float[] color) {

        ResourceLocation trailTexture = texture;


        VertexConsumer vertexConsumer =null;// bufferSource.getBuffer(RenderType.TranslucentEntity(trailTexture));

        //  vertexConsumer = bufferSource.getBuffer(
        //          ShaderManager.getRenderType(
        //                  new ResourceLocation(IPC.MODID, "rendertype_lines"),
        //                  DefaultVertexFormat.NEW_ENTITY,
        //                  VertexFormat.Mode.QUADS).apply(EntityBar.EntityBar_TEXTURE));

        //  vertexConsumer = bufferSource.getBuffer(RenderTypes.TranslucentEntity(EntityBar.EntityBar_TEXTURE));


        PoseStack.Pose pose = poseStack.last();
        Matrix4f worldMatrix = pose.pose();       // 世界坐标变换矩阵
        Matrix3f normalMatrix = pose.normal();    // 顶点法线矩阵（光照计算）

//顺时针

        addVertex(vertexConsumer, worldMatrix, normalMatrix, pos[0], color, u1 / textureW, v1 / textureH);//左上
        addVertex(vertexConsumer, worldMatrix, normalMatrix, pos[1], color, u1 / textureW, v2 / textureH);//右上
        addVertex(vertexConsumer, worldMatrix, normalMatrix, pos[2], color, u2 / textureW, v2 / textureH);
        addVertex(vertexConsumer, worldMatrix, normalMatrix, pos[3], color, u2 / textureW, v1 / textureH);//左下


    }

    public void renderTrace(ArrayList<Matrix4f> TraceList, MultiBufferSource bufferSource, PoseStack poseStack, float[] color, float r1, float r2) {


        //  System.out.println(TraceList.size());
        // System.out.println(TraceList);

        if (TraceList.size() < 2) {
            return; // 轨迹点不足时直接返回
        }


        // 1. 选择半透明渲染类型（适合轨迹效果，可替换为你的发光类型）
        ResourceLocation trailTexture = texture;
        VertexConsumer vertexConsumer =null;// bufferSource.getBuffer(RenderTypes.Beacon(trailTexture));

        // 2. 遍历轨迹点，绘制连续四边形
        for (int i = 1; i < TraceList.size(); i++) {
            Matrix4f currMatrix = TraceList.get(i);       // 当前帧矩阵
            Matrix4f prevMatrix = TraceList.get(i - 1);   // 上一帧矩阵

            if (currMatrix == null || prevMatrix == null) {
                continue; // 跳过空矩阵
            }
            //System.out.println(r1);

            //System.out.println(r2);
            // 3. 从矩阵中获取轨迹的前后位置（左右边界，控制轨迹宽度）
            Vec3 prevLeft = getPos(prevMatrix, r1);  // 上一帧左边界
            Vec3 prevRight = getPos(prevMatrix, r2); // 上一帧右边界
            Vec3 currLeft = getPos(currMatrix, r1);  // 当前帧左边界
            Vec3 currRight = getPos(currMatrix, r2); // 当前帧右边界


            // 4. 获取PoseStack当前变换矩阵（用于坐标转换）
            PoseStack.Pose pose = poseStack.last();
            Matrix4f worldMatrix = pose.pose();       // 世界坐标变换矩阵
            Matrix3f normalMatrix = pose.normal();    // 法线矩阵（光照计算）

            // 5. 计算纹理坐标（让纹理沿轨迹连续分布）
            float totalSegments = TraceList.size() - 1; // 总段数
            float uStart = (i - 1) / totalSegments;    // 起始纹理U
            float uEnd = i / totalSegments;            // 结束纹理U
            float vTop = 0.0f;                         // 纹理上边界V
            float vBottom = 1.0f;                      // 纹理下边界V

            RenderSystem.enableBlend();
            // RenderSystem.setShaderColor(
            //         color[0],
            //         color[1],
            //         color[2],
            //         color[3]);
            // 6. 绘制四边形（按顺时针顺序添加顶点，避免背面剔除）


            // 顶点1：上一帧右边界
            {
                vertexConsumer.vertex(worldMatrix,
                                (float) prevRight.x, (float) prevRight.y, (float) prevRight.z)//<------------
                        .color(color[0],
                                color[1],
                                color[2],
                                color[3]) // 白色半透明
                        .uv(uStart, vBottom)      // 纹理坐标
                        .overlayCoords(NO_OVERLAY)
                        .uv2(15728880) // 最大亮度（不受环境光影响）
                        .normal(normalMatrix, 0.0f, 1.0f, 0.0f)//<---------
                        .endVertex();
            }

            // 顶点2：当前帧右边界
            {
                vertexConsumer.vertex(worldMatrix,
                                (float) currRight.x, (float) currRight.y, (float) currRight.z)
                        .color(color[0],
                                color[1],
                                color[2],
                                color[3])
                        .uv(uEnd, vBottom)
                        .overlayCoords(NO_OVERLAY)
                        .uv2(15728880)
                        .normal(normalMatrix, 0.0f, 1.0f, 0.0f)
                        .endVertex();
            }

            // 顶点3：当前帧左边界
            {
                vertexConsumer.vertex(worldMatrix,
                                (float) currLeft.x, (float) currLeft.y, (float) currLeft.z)
                        .color(color[0],
                                color[1],
                                color[2],
                                color[3])
                        .uv(uEnd, vTop)
                        .overlayCoords(NO_OVERLAY)
                        .uv2(15728880)
                        .normal(normalMatrix, 0.0f, 1.0f, 0.0f)
                        .endVertex();
            }

            // 顶点4：上一帧左边界
            {
                vertexConsumer.vertex(worldMatrix,
                                (float) prevLeft.x, (float) prevLeft.y, (float) prevLeft.z)
                        .color(color[0],
                                color[1],
                                color[2],
                                color[3])
                        .uv(uStart, vTop)
                        .overlayCoords(NO_OVERLAY)
                        .uv2(15728880)
                        .normal(normalMatrix, 0.0f, 1.0f, 0.0f)
                        .endVertex();
            }


            //  RenderSystem.setShaderColor(1, 1, 1, 1);
        }


    }

    public void setTexture(ResourceLocation rl) {

        texture = rl;

    }

    public void renderTraceLine(ResourceLocation texture, PoseStack poseStack,
                                List<Vector3f> tracePoints,
                                float w, float h, float[] color1, float[] color2) {

        lines(texture, poseStack,
                tracePoints,
                w, h, 1, color1, color2);

    }

    /**
     * 渲染轨迹线
     *
     * @param poseStack   矩阵堆栈（用于坐标变换）
     * @param tracePoints 轨迹点列表（按时间顺序排列）
     *                    //  * @param color       轨迹颜色（RGBA，0~1范围）
     *                    //  * @param lineWidth   轨迹宽度（单位：方块）
     *                    //  * @param renderType  渲染类型（指定纹理等）
     */
    public void renderTraceLine(ResourceLocation texture, PoseStack poseStack,
                                List<Vector3f> tracePoints,
                                float w, float h, float s, float[] color1, float[] color2) {
        if (tracePoints.size() < 2) {
            return; // 至少需要2个点才能形成线段
        }

        lines(texture, poseStack,
                tracePoints,
                w, h, s, color1, color2);

        if (false) {

            for (int i = 1; i < tracePoints.size(); i++) {

                float t = (float) i / tracePoints.size();
                float t0 = (float) (i - 1) / tracePoints.size();
                float r = Mth.lerp(t0, color1[0], color2[0]);
                float g = Mth.lerp(t0, color1[1], color2[1]);
                float b = Mth.lerp(t0, color1[2], color2[2]);
                float a = Mth.lerp(t0, color1[3], color2[3]);


                float r1 = Mth.lerp(t, color1[0], color2[0]);
                float g1 = Mth.lerp(t, color1[1], color2[1]);
                float b1 = Mth.lerp(t, color1[2], color2[2]);
                float a1 = Mth.lerp(t, color1[3], color2[3]);

                line(texture, poseStack, tracePoints.get(i - 1), tracePoints.get(i), w, h, s, (float) t0, (float) t, 0, 1, new float[]{r1, g1, b1, a1}, new float[]{r, g, b, a});

            }
        }
        // 关闭混合（恢复默认状态）
        RenderSystem.disableBlend();
    }

    public void renderTraceLine(ResourceLocation texture, PoseStack poseStack,
                                List<Vector3f> tracePoints,
                                float w, float h) {

        renderTraceLine(texture, poseStack,
                tracePoints,
                w, h, 1);

    }

    /**
     * 渲染轨迹线
     *
     * @param poseStack   矩阵堆栈（用于坐标变换）
     * @param tracePoints 轨迹点列表（按时间顺序排列）
     *                    //  * @param color       轨迹颜色（RGBA，0~1范围）
     *                    //  * @param lineWidth   轨迹宽度（单位：方块）
     *                    //  * @param renderType  渲染类型（指定纹理等）
     */
    public void renderTraceLine(ResourceLocation texture, PoseStack poseStack,
                                List<Vector3f> tracePoints,
                                float w, float h, float s) {

        lines(texture, poseStack,
                tracePoints,
                w, h, s, new float[]{1, 1, 1, 1}, new float[]{1, 1, 1, 1});

        if (false) {

            if (tracePoints.size() < 2) {
                return; // 至少需要2个点才能形成线段
            }

            for (int i = 1; i < tracePoints.size(); i++) {

                float t = (float) i / tracePoints.size();
                float t0 = (float) (i - 1) / tracePoints.size();


                line(texture, poseStack, tracePoints.get(i - 1), tracePoints.get(i), w, h, s, (float) t0, (float) t, 0, 1);

            }
        }

        // 关闭混合（恢复默认状态
        RenderSystem.disableBlend();
    }

    /**
     * 渲染轨迹线
     *
     * @param poseStack   矩阵堆栈（用于坐标变换）
     * @param tracePoints 轨迹点列表（按时间顺序排列）
     *                    //  * @param color       轨迹颜色（RGBA，0~1范围）
     *                    //  * @param lineWidth   轨迹宽度（单位：方块）
     *                    //  * @param renderType  渲染类型（指定纹理等）
     */
    public void renderTraceLine(ResourceLocation texture, PoseStack poseStack,
                                List<Vector3f> tracePoints,
                                float w) {
        renderTraceLine(texture, poseStack,
                tracePoints,
                w, 0);
    }

    public void renderLaserV(float[] poss1, float[] poss2, float r) {

        poseStack().pushPose();
        Vector3d npos1 = new Vector3d(poss1[0] - poss2[0], poss1[1] - poss2[1], poss1[2] - poss2[2]);

        Vector3d npos2 = new Vector3d(0, 0, 0);

        Vector3d ePos1;
        Vector3d ePos2;

        ePos1 = new Vector3d(0, -0.5, 0);
        ePos2 = new Vector3d(0, 0.5, 0);

        //   Vector3d ePos3 = new Vector3d(0.1, 0, 0);
//
        //   Vector3d ePos4 = new Vector3d(-0.1, 0, 0);

        float levelDistance = (float) Math.pow((npos1.x - npos2.x) * (npos1.x - npos2.x) + (npos1.y - npos2.y) * (npos1.y - npos2.y), 0.5);
        float distance = (float) Math.pow((npos1.x - npos2.x) * (npos1.x - npos2.x) + (npos1.z - npos2.z) * (npos1.z - npos2.z) + (npos1.y - npos2.y) * (npos1.y - npos2.y), 0.5);

        float horizontalAngle = (float) ((npos1.x - npos2.x) / levelDistance);

        //  System.out.println(horizontalAngle);

        if ((float) Math.min(npos2.z, npos1.z) < 0) {
            horizontalAngle = (float) (Math.PI - (Math.asin(horizontalAngle)));
        } else {
            horizontalAngle = (float) ((Math.asin(horizontalAngle)));
        }
        //  System.out.println(horizontalAngle / Math.PI + "pi");
        //
        //   ePos1.rotateX((npos1.z - npos2.z)/distance);
        //   ePos2.rotateX((npos1.z - npos2.z)/distance);
        ePos1.rotateX(horizontalAngle);
        ePos2.rotateX(horizontalAngle);


        float x = (poss1[0] - poss2[0]) / distance;
        float z = (poss1[2] - poss2[2]) / distance;
        float y = (poss1[1] - poss2[1]) / distance;

        //  System.out.println(x+"  "+y+"  "+z);
        // System.out.println((poss1[1] - poss2[1]));
        // System.out.println(levelDistance);
        // ============================ ePos1.rotateAxis(90, x, y, z);
        // ============================ ePos2.rotateAxis(90, x, y, z);


        Vector3d[] a = new Vector3d[]{

                new Vector3d(npos1.x + ePos1.x, npos1.y + ePos1.y, npos1.z + ePos1.z),
                new Vector3d(npos1.x + ePos2.x, npos1.y + ePos2.y, npos1.z + ePos2.z),
                new Vector3d(npos2.x + ePos2.x, npos2.y + ePos2.y, npos2.z + ePos2.z),
                new Vector3d(npos2.x + ePos1.x, npos2.y + ePos1.y, npos2.z + ePos1.z),

        };


        poseStack().translate(poss2[0], poss2[1], poss2[2]);

        fill(poseStack(), a, new float[]{1, 1, 1, 1});

        poseStack().popPose();
    }

    public void renderLaser(Vector3f poss1, Vector3f poss2, float r, float slanting) {

        renderLaser(new float[]{poss1.x, poss1.y, poss1.z}, new float[]{poss2.x, poss2.y, poss2.z}, r, slanting);

    }


    public void renderLaser(float[] poss1, float[] poss2, float r) {

        renderLaser(new Vector3f(poss1[0], poss1[1], poss1[2]), new Vector3f(poss2[0], poss2[1], poss2[2]), r);

    }


    public void renderLaser(Vector3f poss1, Vector3f poss2, float r) {

        if (poss1.y < poss2.y) {//因为第二点高于第一点 无法旋转  未知原因

            Vector3f cy = poss1;
            poss1 = poss2;
            poss2 = cy;
        }

        Vector3f v1 = minecraft.gameRenderer.getMainCamera().getPosition().toVector3f();
        Vector3f p1 = new Vector3f();
        poss1.sub(v1, p1);
        Vector3f p2 = new Vector3f();
        poss2.sub(v1, p2);
        Vector3f v2 = Line.crossProduct(p1, p2);//横向180度法向量
        Vector3f p3 = new Vector3f();
        poss1.sub(v2, p3);
        Vector3f p4 = new Vector3f();
        poss2.sub(v2, p4);
        Vector3f v4 = Line.crossProduct(p3, p4);//竖向180度法向量

        float dx = poss1.x - poss2.x();
        float dy = poss1.y - poss2.y();
        float dz = poss1.z - poss2.z();

        float y2 = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);//poss1.distance(poss2);

        float d = y2;
        float yy = dy;

        float y1 = (float) Math.pow(Math.max(0.000001, (Math.pow(d * d / yy, 2)) - 2 * d * d + yy * yy), 0.5);
        Vector3f v3 = new Vector3f(//默认角度线朝向
                (float) (-(poss1.x - poss2.x)),
                dy > 0 ? (y1) : -y1,
                (float) (-((poss1.z - poss2.z))));

        //  DeBug.tell(v3.x+"  "+v3.y+"  "+v3.z);
        //  DeBug.tell(v4.x+"  "+v4.y+"  "+v4.z);
        //  getPoseStack().pushPose();
        //  Render.levelPoseStack(getPoseStack(),  poss1.x - poss2.x,
        //          y1,
        //          poss1.z - poss2.z);
        //   Render.bindCamera(getPoseStack());
        //  guiGraphics.blit(texture, 0, 0, 0, 0, (int) u1, (int) u2);
        //  getPoseStack().popPose();

        float angle1 = (float) (Math.PI * ((Line.dot(v4, v3)) / 180));

        float angle2 = (float) (Math.PI * ((Line.dot(v2, v3)) / 180));
        // System.out.println(angle1);
        if (angle2 < Math.PI * 0.5) {
            angle1 *= -1;
        }
        renderLaser(new float[]{poss1.x, poss1.y, poss1.z}, new float[]{poss2.x, poss2.y, poss2.z}, r, angle1);
    }

    public void renderLaser(float[] poss1, float[] poss2, float r, float slanting) {
        //   System.out.println(456);

        poseStack().pushPose();
        Vector3d npos1 = new Vector3d(poss1[0] - poss2[0], poss1[1] - poss2[1], poss1[2] - poss2[2]);

        Vector3d npos2 = new Vector3d(0, 0, 0);

        Vector3d ePos1;
        Vector3d ePos2;

        float levelDistance = (float) Math.pow((npos1.x - npos2.x) * (npos1.x - npos2.x) + (npos1.z - npos2.z) * (npos1.z - npos2.z), 0.5);
        float distance = (float) Math.pow((npos1.x - npos2.x) * (npos1.x - npos2.x) + (npos1.z - npos2.z) * (npos1.z - npos2.z) + (npos1.y - npos2.y) * (npos1.y - npos2.y), 0.5);

        float horizontalAngle = (float) ((npos1.x - npos2.x) / levelDistance);


        if ((float) Math.min(npos2.x, npos1.x) < 0) {
            horizontalAngle = (float) (Math.PI - (Math.asin(horizontalAngle)));
        } else {
            horizontalAngle = (float) ((Math.asin(horizontalAngle)));
        }
        if ((npos1.x > 0 && npos1.z > 0) || (npos1.x < 0 && npos1.z < 0)) {

            ePos1 = new Vector3d(-r * Math.cos(Math.PI - horizontalAngle), 0, -r * Math.sin(Math.PI - horizontalAngle));
            ePos2 = new Vector3d(r * Math.cos(Math.PI - horizontalAngle), 0, r * Math.sin(Math.PI - horizontalAngle));
        } else {
            ePos1 = new Vector3d(-r * Math.cos(horizontalAngle), 0, -r * Math.sin(horizontalAngle));
            ePos2 = new Vector3d(r * Math.cos(horizontalAngle), 0, r * Math.sin(horizontalAngle));


        }

        Quaternionf q = Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation();


        float x = (poss1[0] - poss2[0]) / distance;
        float z = (poss1[2] - poss2[2]) / distance;
        float y = (poss1[1] - poss2[1]) / distance;

        // npos1.normalize()

        ePos1.rotateAxis(slanting, x, y, z);

        ePos2.rotateAxis(slanting, x, y, z);

        Vector3d[] a = new Vector3d[]{

                new Vector3d(npos1.x + ePos1.x, npos1.y + ePos1.y, npos1.z + ePos1.z),
                new Vector3d(npos1.x + ePos2.x, npos1.y + ePos2.y, npos1.z + ePos2.z),
                new Vector3d(npos2.x + ePos2.x, npos2.y + ePos2.y, npos2.z + ePos2.z),
                new Vector3d(npos2.x + ePos1.x, npos2.y + ePos1.y, npos2.z + ePos1.z),

        };

        poseStack().translate(poss2[0], poss2[1], poss2[2]);
        //   System.out.println(texture+"4554");
        fill(poseStack(), a, new float[]{1, 1, 1, 1});

        poseStack().popPose();
    }

    public void renderLaserss(float[] poss1, float[] poss2, float r) {

        poseStack().pushPose();
        Vector3d npos1 = new Vector3d(poss1[0] - poss2[0], poss1[1] - poss2[1], poss1[2] - poss2[2]);

        Vector3d npos2 = new Vector3d(0, 0, 0);


        //Vector3d.distance()

        Vector3d ePos1;
        Vector3d ePos2;
        ePos1 = new Vector3d(-0.5, 0, 0);
        ePos2 = new Vector3d(0.5, 0, 0);
        //   Vector3d ePos3 = new Vector3d(0.1, 0, 0);
        //   Vector3d ePos4 = new Vector3d(-0.1, 0, 0);
        float levelDistance = (float) Math.pow((npos1.x - npos2.x) * (npos1.x - npos2.x) + (npos1.z - npos2.z) * (npos1.z - npos2.z), 0.5);
        float distance = (float) Math.pow((npos1.x - npos2.x) * (npos1.x - npos2.x) + (npos1.z - npos2.z) * (npos1.z - npos2.z) + (npos1.y - npos2.y) * (npos1.y - npos2.y), 0.5);

        float horizontalAngle = (float) ((npos1.x - npos2.x) / levelDistance);

        //  System.out.println(horizontalAngle);

        if ((float) Math.min(npos2.x, npos1.x) < 0) {
            horizontalAngle = (float) (Math.PI - (Math.asin(horizontalAngle)));
        } else {
            horizontalAngle = (float) ((Math.asin(horizontalAngle)));
        }

        Quaternionf q = Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation();

        ePos1.rotateY(horizontalAngle);
        ePos2.rotateY(horizontalAngle);


        //  float x = (poss1[0] - poss2[0]) / distance;
        //  float z = (poss1[2] - poss2[2]) / distance;
        //  float y = (poss1[1] - poss2[1]) / distance;


        Vector3d[] a = new Vector3d[]{

                new Vector3d(npos1.x + ePos1.x, npos1.y + ePos1.y, npos1.z + ePos1.z),
                new Vector3d(npos1.x + ePos2.x, npos1.y + ePos2.y, npos1.z + ePos2.z),
                new Vector3d(npos2.x + ePos2.x, npos2.y + ePos2.y, npos2.z + ePos2.z),
                new Vector3d(npos2.x + ePos1.x, npos2.y + ePos1.y, npos2.z + ePos1.z),

        };


        poseStack().translate(poss2[0], poss2[1], poss2[2]);

        fill(poseStack(), a, new float[]{1, 1, 1, 1});

        poseStack().popPose();
    }

    public interface modelHandle {

        void InternalHandle(PlayerModel<AbstractClientPlayer> model);

    }
    /**
     * 激光渲染工具类
     * 特性：连接两点的长方体激光，自发光、半透明、全角度可见
     */

    // 常量：无叠加层、最大亮度（自发光）

}

// Field newPose = GuiGraphics.class.getDeclaredField("pose");

//newPose.setAccessible(true);

//  newPose.set(this.guiGraphics, pose);
// 使用反射获取私有字段
// 设置可访问性为true，绕过Java的访问控制
// 获取私有字段的值
// String value = (String) privateField.get(this.guiGraphics);
//  System.out.println("获取到的私有字段值: " + value);
// 修改私有字段的值
//    System.out.println("修改后的私有字段值: " + privateField.get(this.guiGraphics));
// p.sendSystemMessage(Component.literal(playerRenderer.toString()));
//  p.sendSystemMessage(Component.literal("a.toString()"));
//p.sendSy
//
//                            // m.leftArmPose
//\


/*
        ResourceLocation trailTexture = texture;
        PoseStack.Pose pose = poseStack.last();
        Matrix4f worldMatrix = pose.pose();       // 世界坐标变换矩阵
        Matrix3f normalMatrix = pose.normal();    // 顶点法线矩阵（光照计算）

        VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderTypes.TranslucentEntity(trailTexture));

        RenderType renderType = ShaderManager
                .ofRenderType(new ResourceLocation(IPC.MODID, "rendertype_lines"))
                .setTexture(new ResourceLocation(IPC.MODID, "textures/animation_entity/trail1.png"))
                .setVertexFormat(DefaultVertexFormat.POSITION_TEX)
                .setVertexFormatMode(VertexFormat.Mode.QUADS)
                .build(shader -> {
                    if (minecraft.player != null) {
                        shader.getAttribute("Wide").set(0.1f);


                           Vector4f v1=worldMatrix.transform(new Vector4f((float) (pos[0].x+pos[1].x)/2, (float) (pos[0].y+pos[1].y)/2, (float) (pos[0].z+pos[1].z)/2,1));

                        Vector4f v2=worldMatrix.transform(new Vector4f((float) (pos[2].x+pos[3].x)/2, (float) (pos[2].y+pos[3].y)/2, (float) (pos[2].z+pos[3].z)/2,1));
                        shader.getAttribute("Pos1").set(v1.x,v1.y,v1.z);//0位置
                        shader.getAttribute("Pos2").set(v2.x,v2.y,v2.z);//实体位置


                     //   shader.getAttribute("Pos1").set((float) (pos[0].x+pos[1].x)/2, (float) (pos[0].y+pos[1].y)/2, (float) (pos[0].z+pos[1].z)/2);

                     //  System.out.println("aaa");
                     //  System.out.println((float) (pos[0].x+pos[1].x)+"    "+ (float) (pos[0].y+pos[1].y)+"    "+ (float) (pos[0].z+pos[1].z));
                     //  System.out.println((float) (pos[2].x+pos[3].x)+"    "+ (float) (pos[2].x+pos[3].x)+"    "+ (float) (pos[2].x+pos[3].x));
                    }


                });


    //    vertexConsumer = bufferSource.getBuffer(
    //            ShaderManager.getRenderType(
    //                    new ResourceLocation(IPC.MODID, "rendertype_lines"),
    //                    DefaultVertexFormat.POSITION_TEX,
    //                    VertexFormat.Mode.QUADS).apply(new ResourceLocation(IPC.MODID, "textures/animation_entity/rendertype_lines.png")));
//

      //  ShaderManager.Shader shader = ShaderManager.getShader(new ResourceLocation(IPC.MODID, "rendertype_lines"));


        vertexConsumer = bufferSource.getBuffer(renderType);







//顺时针

        addVertex(vertexConsumer, worldMatrix, normalMatrix, pos[0], color, 0, 0);//左上
        addVertex(vertexConsumer, worldMatrix, normalMatrix, pos[1], color, 0, 1);//右上
        addVertex(vertexConsumer, worldMatrix, normalMatrix, pos[2], color, 1, 1);
        addVertex(vertexConsumer, worldMatrix, normalMatrix, pos[3], color, 1, 0);//左下

*/
//
//                           // p.sendSystemMessage(Component.literal(m.body.xRot + "   " + a.getParentModel().body.xRot  + "   " + "aaa"));stemMessage(Component.literal(c.getLayer().toString()));
//  p.sendSystemMessage(Component.literal("aaaa"));
//   m.leftArm.zRot = 0;
//   m.leftArm.xRot = 0;
//   m.leftArm.yRot = 0;
//m  //   p.sendSystemMessage(Component.literal(a.toString()));
//   m.body.yRot = 0;
/*
            PlayerRenderer playerRenderer = (PlayerRenderer) Dispatcher.getRenderer(Minecraft.getInstance().player);


            List<RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>> layers = (List<RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>>) ReflectionUtils.get("layers", playerRenderer);

            if (layers != null) {


                Method renderArmorPieceMethod = HumanoidArmorLayer.class.getDeclaredMethod(
                        "renderArmorPiece",
                        PoseStack.class,
                        MultiBufferSource.class,
                        LivingEntity.class,
                        EquipmentSlot.class,
                        int.class,
                        HumanoidModel.class
                );

                Method getArmorModelMethod = HumanoidArmorLayer.class.getDeclaredMethod(
                        "getArmorModel",
                        EquipmentSlot.class
                );

                // 3. 设置私有方法可访问
                renderArmorPieceMethod.setAccessible(true);
                getArmorModelMethod.setAccessible(true);


                HumanoidArmorLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>, ? extends HumanoidModel<AbstractClientPlayer>> a
                        = (HumanoidArmorLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>, ? extends HumanoidModel<AbstractClientPlayer>>) layers.get(0);//ReflectionUtils.get(" renderArmorPiece", layers.get(0));(HumanoidArmorLayer<Player, ? extends HumanoidModel<Player>, ? extends HumanoidModel<Player>>)


                System.out.println(getArmorModelMethod.invoke(a, EquipmentSlot.CHEST));
                // 4. 调用方法，传入对应参数
                renderArmorPieceMethod.invoke(
                        a,
                        pStack,
                        bufferSource,
                        Minecraft.getInstance().player,
                        EquipmentSlot.CHEST,
                        100,
                        (HumanoidModel<AbstractClientPlayer>)
                                getArmorModelMethod.invoke(a, slot)

                );




        }

*/
