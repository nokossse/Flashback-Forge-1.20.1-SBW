package com.moulberry.flashback.compat;

import com.moulberry.flashback.Flashback;
import com.moulberry.flashback.record.Recorder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.simple.SimpleChannel;

import java.lang.reflect.Constructor;

/**
 * TACZ sends a shooter's shot, muzzle flash, reload and 3rd-person sounds to the players tracking him,
 * never to the shooter, whose client plays them locally. A singleplayer recording therefore never sees
 * them. When the integrated server sends them for the recording player, write them into the recording
 * as if another player had received them: playback forwards them to the viewer, whose TACZ (and TaCZ
 * Eject) plays them for the replayed player. Reflection only: TACZ is an optional mod.
 */
public final class TaczRecordCompat {

    private static SimpleChannel channel;
    private static Constructor<?> soundMessage;
    private static boolean unavailable;

    private TaczRecordCompat() {
    }

    public static void recordTrackingMessage(Object message, Entity entity) {
        if (isRecordedShooter(entity)) {
            write(message);
        }
    }

    public static void recordSound(LivingEntity entity, int distance, ResourceLocation gunId, ResourceLocation gunDisplayId,
                                   String soundName, float volume, float pitch) {
        if (!isRecordedShooter(entity) || unavailable) {
            return;
        }
        try {
            if (soundMessage == null) {
                soundMessage = Class.forName("com.tacz.guns.network.message.ServerMessageSound").getConstructor(int.class,
                    ResourceLocation.class, ResourceLocation.class, String.class, float.class, float.class, int.class);
            }
            write(soundMessage.newInstance(entity.getId(), gunId, gunDisplayId, soundName, volume, pitch, distance));
        } catch (Throwable t) {
            disable(t);
        }
    }

    private static boolean isRecordedShooter(Entity entity) {
        Recorder recorder = Flashback.RECORDER;
        if (recorder == null || recorder.isPaused() || Flashback.isInReplay() || entity == null || entity.level().isClientSide) {
            return false;
        }
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getUUID().equals(entity.getUUID());
    }

    private static void write(Object message) {
        if (unavailable) {
            return;
        }
        try {
            if (channel == null) {
                channel = (SimpleChannel) Class.forName("com.tacz.guns.network.NetworkHandler").getField("CHANNEL").get(null);
            }
            Recorder recorder = Flashback.RECORDER;
            if (recorder != null) {
                recorder.writePacketAsync(channel.toVanillaPacket(message, NetworkDirection.PLAY_TO_CLIENT), ConnectionProtocol.PLAY);
            }
        } catch (Throwable t) {
            disable(t);
        }
    }

    private static void disable(Throwable t) {
        unavailable = true;
        Flashback.LOGGER.error("TACZ recording compat disabled: shots and gun sounds of the recording player won't be recorded", t);
    }
}
