package ros.eagleoffire.rosvoiesninjas.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.joml.Vector3f;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.networking.packet.SensedPlayersS2CPacket;
import ros.eagleoffire.rosvoiesninjas.screen.NameSignatureScreen;
import ros.eagleoffire.rosvoiesninjas.sensoriel.Signature;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What the sensory techniques show to the local player, and to nobody else: the outline of the people they sense, their
 * distance, and the circles on the ground. A click on a bar code in the chat also ends up here.
 */
@Mod.EventBusSubscriber(modid = ROSVoiesNinjas.MODID, value = Dist.CLIENT)
public class ClientSensoriel {
    /** The glowing outline is a flag of the entity, which only the server sets for everybody: here, it is set for this client alone. */
    private static final Method SET_SHARED_FLAG =
            ObfuscationReflectionHelper.findMethod(Entity.class, "m_20115_", int.class, boolean.class);
    private static final int GLOWING_FLAG = 6;

    private static final DustParticleOptions WAVE_DUST = new DustParticleOptions(new Vector3f(0.3F, 0.9F, 1.0F), 1.3F);
    /** Further away, the distance is written in the right direction but closer, where it can be read. */
    private static final double MAX_LABEL_DISTANCE = 40;
    /** Pixels between the head of the person and the text, whatever the distance. */
    private static final int LABEL_HEIGHT = 16;

    private static class Presence {
        private Vec3 position;
        private int ticksLeft;
        private boolean withDistance;
        private boolean madeGlow;
    }

    private static class Wave {
        private final Vec3 center;
        private final int limit;
        private int radius;

        private Wave(Vec3 center, int limit) {
            this.center = center;
            this.limit = limit;
        }
    }

    /** By entity id. */
    private static final Map<Integer, Presence> PRESENCES = new HashMap<>();
    private static final List<Wave> WAVES = new ArrayList<>();

    public static void show(List<SensedPlayersS2CPacket.Presence> people, int ticks, boolean withDistance) {
        for (SensedPlayersS2CPacket.Presence seen : people) {
            Presence presence = PRESENCES.computeIfAbsent(seen.entityId(), id -> new Presence());
            presence.position = seen.position();
            presence.ticksLeft = Math.max(presence.ticksLeft, ticks);
            presence.withDistance |= withDistance;
        }
    }

    public static boolean isSensed(Entity entity) {
        return PRESENCES.containsKey(entity.getId());
    }

    public static void startWave(Vec3 center, int radius) {
        WAVES.add(new Wave(center, radius));
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || minecraft.level == null || minecraft.isPaused()) return;

        PRESENCES.entrySet().removeIf(entry -> {
            Presence presence = entry.getValue();
            Entity entity = minecraft.level.getEntity(entry.getKey());
            boolean over = --presence.ticksLeft <= 0;
            if (entity != null) {
                presence.position = entity.position();
                // The server sends the flags again whenever the person crouches or runs.
                if (!over && !entity.isCurrentlyGlowing()) {
                    setGlowing(entity, true);
                    presence.madeGlow = true;
                } else if (over && presence.madeGlow) {
                    setGlowing(entity, false);
                }
            }
            return over;
        });

        WAVES.removeIf(wave -> {
            drawCircle(minecraft, wave);
            return ++wave.radius > wave.limit;
        });
    }

    private static void setGlowing(Entity entity, boolean glowing) {
        try {
            SET_SHARED_FLAG.invoke(entity, GLOWING_FLAG, glowing);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** On the ground where it is close in height, at the height of the center elsewhere, such as in a cave. */
    private static void drawCircle(Minecraft minecraft, Wave wave) {
        int points = Mth.clamp(6 * wave.radius, 8, 120);
        for (int i = 0; i < points; i++) {
            double angle = 2 * Math.PI * i / points;
            double x = wave.center.x + wave.radius * Math.cos(angle);
            double z = wave.center.z + wave.radius * Math.sin(angle);
            double ground = minecraft.level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
            double y = Math.abs(ground - wave.center.y) < 6 ? ground : wave.center.y;
            minecraft.level.addParticle(WAVE_DUST, true, x, y + 0.2, z, 0, 0, 0);
        }
    }

    /** Writes the distance of those who are marked or hunted, and of anybody too far for the client to draw them, through walls. */
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || PRESENCES.isEmpty()) return;

        Minecraft minecraft = Minecraft.getInstance();
        MultiBufferSource.BufferSource buffer = minecraft.renderBuffers().bufferSource();
        // Seen through walls, the background covers the text: write the text again over it.
        for (int background : new int[]{0x60000000, 0}) {
            PRESENCES.forEach((id, presence) -> {
                Entity entity = minecraft.level.getEntity(id);
                if (entity != null && !presence.withDistance) return;
                Vec3 feet = entity == null ? presence.position : entity.getPosition(event.getPartialTick());
                drawDistance(minecraft, event.getPoseStack(), event.getCamera(), buffer, feet.add(0, 1.9, 0), background);
            });
            buffer.endBatch();
        }
    }

    private static void drawDistance(Minecraft minecraft, PoseStack poseStack, Camera camera, MultiBufferSource buffer, Vec3 place, int background) {
        Vec3 offset = place.subtract(camera.getPosition());
        double distance = offset.length();
        double shownAt = Math.min(distance, MAX_LABEL_DISTANCE);
        offset = offset.scale(shownAt / Math.max(distance, 0.001));
        // Same size on the screen whatever the distance.
        float scale = (float) Math.max(0.025, 0.0035 * shownAt);

        poseStack.pushPose();
        poseStack.translate(offset.x, offset.y, offset.z);
        poseStack.mulPose(camera.rotation());
        poseStack.scale(-scale, -scale, scale);
        Component text = Component.translatable("sensoriel." + ROSVoiesNinjas.MODID + ".label",
                Math.round(place.distanceTo(minecraft.player.position())));
        Font font = minecraft.font;
        font.drawInBatch(text, -font.width(text) / 2.0F, -LABEL_HEIGHT, 0xFFE81F, false, poseStack.last().pose(), buffer,
                Font.DisplayMode.SEE_THROUGH, background, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }

    @SubscribeEvent
    public static void onClick(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getButton() != 0 || !(event.getScreen() instanceof ChatScreen)) return;
        Minecraft minecraft = Minecraft.getInstance();
        Signature.clicked(minecraft.gui.getChat().getClickedComponentStyleAt(event.getMouseX(), event.getMouseY())).ifPresent(signature -> {
            event.setCanceled(true);
            minecraft.setScreen(new NameSignatureScreen(signature));
        });
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        PRESENCES.clear();
        WAVES.clear();
    }
}
