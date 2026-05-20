package first.elemental_emerge.event.forgeEvent;

import com.mojang.blaze3d.vertex.PoseStack;
import first.elemental_emerge.Elementalemerge;
import first.elemental_emerge.api.SkillButtom;
import first.elemental_emerge.client.LevelSubtitle;
import first.elemental_emerge.common.capability.playerPower.PlayerData;
import first.elemental_emerge.common.capability.playerPower.PlayerPowerData;
import first.elemental_emerge.common.item.AbstractWeaponItem;
import first.elemental_emerge.common.item.SkillWeaponItem;
import first.elemental_emerge.common.particle.LightingParticle;
import first.elemental_emerge.event.modEvent.MouseEvent;
import first.elemental_emerge.network.BSkillWeaponPacket;
import first.elemental_emerge.network.SuperSkillWeaponPacket;
import first.elemental_emerge.network.base.Network.NetworkEvent;
import first.elemental_emerge.network.base.Network.NetworkManager;
import first.elemental_emerge.register.KeyMappingRegister;
import first.elemental_emerge.register.ParticleRegister;

import first.elemental_emerge.tool.Render;
import first.elemental_emerge.tool.TempEffect;
import first.elemental_emerge.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.*;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.EventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.xml.transform.Source;
import java.util.Objects;

@OnlyIn(Dist.CLIENT)
public class ClientEvent {


    @Mod.EventBusSubscriber(modid = Elementalemerge.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static class ForgeEvent {


        @OnlyIn(Dist.CLIENT)
        @SubscribeEvent
        public static void p457(MouseEvent e) {

            ////  System.out.println(e.getButton());
            int key = e.getButton();
            boolean setCanceled = false;

            ////  System.out.println(e.getAction());

      //      System.out.println(434546);
            setCanceled = SkillButtom.click(key, e.getAction());

            e.setCanceled(setCanceled);

        }

        @OnlyIn(Dist.CLIENT)
        @SubscribeEvent
        public static void p45(TickEvent.ClientTickEvent e) {


            MouseEvent.Mouse.MouseList.forEach((k, v) -> {

                if (v.action == 1 && e.phase == TickEvent.Phase.START) {
                    if (v.time == Utils.getTickCount()) {
                        MinecraftForge.EVENT_BUS.post(new MouseEvent(k, 3, v.modifiers));
                    } else if (v.time < Utils.getTickCount()) {
                        MinecraftForge.EVENT_BUS.post(new MouseEvent(k, 2, v.modifiers));
                    }
                }


            });


            //   if (MouseEvent.Right)


        }


        @OnlyIn(Dist.CLIENT)
        @SubscribeEvent
        public static void p(InputEvent.MouseButton.Pre e) {


            boolean setCanceled = false;

            setCanceled = MinecraftForge.EVENT_BUS.post(new MouseEvent(e.getButton(), e.getAction(), e.getModifiers()));


            e.setCanceled(setCanceled);

        }

        @OnlyIn(Dist.CLIENT)
        @SubscribeEvent
        public static void p674(RenderGuiEvent.Pre e) {
            if (Minecraft.getInstance().player != null) {

                if (Minecraft.getInstance().player.getRemovalReason() == Entity.RemovalReason.KILLED)
                    TempEffect.renderGuI.clear();

                if (TempEffect.renderGuI.size() > 60) TempEffect.renderGuI.remove(0);
                TempEffect.renderGuI.removeIf(e1 -> {
                    return (Utils.getTickCount() > e1.end);
                });

                TempEffect.renderGuI.forEach(eff -> {
                    e.getGuiGraphics().pose().pushPose();

                    PoseStack poseStack = e.getGuiGraphics().pose();


                    eff.render(Render.of(poseStack));
                    e.getGuiGraphics().pose().popPose();
                });
            }
        }


        @OnlyIn(Dist.CLIENT)
        @SubscribeEvent
        public static void p(RenderLevelStageEvent e) {

            if (Minecraft.getInstance().player != null) {

                if (Minecraft.getInstance().player.getRemovalReason() == Entity.RemovalReason.KILLED)
                    TempEffect.renderLevel.clear();

                if (TempEffect.renderLevel.size() > 60) TempEffect.renderLevel.remove(0);
                TempEffect.renderLevel.removeIf(e1 -> {
                    return (Utils.getTickCount() > e1.end);
                });

                TempEffect.renderLevel.forEach(eff -> {

                    //System.out.println("bbb");
                    e.getPoseStack().pushPose();

                    PoseStack poseStack = e.getPoseStack();

                    //  System.out.println(1+"  "+poseStack.$poseStack());
                    //  System.out.println(2+"  "+poseStack.toNoSlopPoseStack().poseStack());
//
                    eff.render(Render.of(poseStack, e.getStage()));

                    e.getPoseStack().popPose();

                });
                //Minecraft.getInstance().renderBuffers().bufferSource().endBatch();


            }


        }

        @OnlyIn(Dist.CLIENT)
        @SubscribeEvent
        public static void p(NetworkEvent e) {

            if (Objects.equals(e.key, "DamageEvent")) {

            //  System.out.println(345);
                //     e.level.getEntity(e.data.getInt("id"))
                float[] color = null;
            //  System.out.println(e.data.getString("type"));
                if (e.data.getString("type").equals("inFire")) {

                    color = new float[]{255, 150, 0};


                } else if (e.data.getString("type").equals("freeze")) {
                    color = new float[]{0, 255, 255};
                } else if (e.data.getString("type").equals("lightningBolt")) {
                    color = new float[]{112, 46, 185};
                }


                if (color != null) {
                    LevelSubtitle.text(String.valueOf(e.data.getFloat("amount")),
                            Objects.requireNonNull(e.level.getEntity(e.data.getInt("id"))), color[0] / 255, color[1] / 255, color[2] / 255, Math.random() > 0.5 ? 0 : 1);
                } else {


                    LevelSubtitle.text(String.valueOf(e.data.getFloat("amount")),
                            Objects.requireNonNull(e.level.getEntity(e.data.getInt("id"))), 1, 1, 1, 1);


                }


            }


        }


        @SubscribeEvent
        public static void keyInput(InputEvent.Key event) {
            int key = event.getKey();
            //       if(event.getAction()==0){  }

            if (event.getAction() != 2)      MinecraftForge.EVENT_BUS.post(new MouseEvent(event.getKey(), event.getAction(), event.getModifiers()));


        //    SkillButtom.click(key, event.getAction());

            //  System.out.println(event.getAction());
        }
    }

    @Mod.EventBusSubscriber(modid = Elementalemerge.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModEvent {

        @SubscribeEvent
        public static void registerParticle(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(ParticleRegister.LightingParticle.get(), LightingParticle.Provider::new);
        }

        @SubscribeEvent
        public static void registerKeyMappingsEvent(RegisterKeyMappingsEvent event) {
            event.register(KeyMappingRegister.AKey);
            event.register(KeyMappingRegister.BKey);
            event.register(KeyMappingRegister.SuperKey);
        }

    }

}
