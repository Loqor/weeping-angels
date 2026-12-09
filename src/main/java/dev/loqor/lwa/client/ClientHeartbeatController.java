package dev.loqor.lwa.client;

import dev.loqor.lwa.client.config.LWAClientConfig;
import dev.loqor.lwa.core.entities.WeepingAngelEntity;
import dev.loqor.lwa.core.world.LWASounds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

import java.util.List;

public class ClientHeartbeatController {
    private int ticksUntilNextBeat = 0;
    private int secondBeatDelayTicks = -1;

    public void tick(MinecraftClient client) {
        LWAClientConfig config = LWAClientConfig.INSTANCE.instance();

        if (client.world == null || client.player == null || !config.doHeartbeat) {
            secondBeatDelayTicks = -1;
            ticksUntilNextBeat = 0;
            return;
        }

        if (ticksUntilNextBeat > 0) {
            ticksUntilNextBeat--;
        }

        double effectDistance = Math.max(1.0D, config.heartbeatDistance);
        float volume = (float) Math.max(0.0D, Math.min(1.0D, config.heartbeatVolume));
        PlayerEntity player = client.player;

        if (secondBeatDelayTicks == 0) {
            playBeat(client, volume, 0.95f);
            secondBeatDelayTicks = -1;
        } else if (secondBeatDelayTicks > 0) {
            secondBeatDelayTicks--;
        }

        double closestDistance = getClosestAngelDistance(player, effectDistance);
        if (closestDistance > effectDistance) {
            return;
        }

        if (ticksUntilNextBeat > 0) {
            return;
        }

        ticksUntilNextBeat = (int) Math.max(8L, Math.round((closestDistance / effectDistance) * 40.0D));
        playBeat(client, volume, 1.0f);
        secondBeatDelayTicks = 6;
    }

    // Non-positional, so the heartbeat sounds like it is in the player's head rather than at a point in the world.
    private static void playBeat(MinecraftClient client, float volume, float pitch) {
        if (volume <= 0.0f) return;
        client.getSoundManager().play(PositionedSoundInstance.master(LWASounds.HEART_BEAT, pitch, volume));
    }

    private static double getClosestAngelDistance(PlayerEntity player, double radius) {
        Vec3d pos = player.getPos();
        Box range = new Box(pos.subtract(radius, radius, radius), pos.add(radius, radius, radius));
        List<WeepingAngelEntity> angels = player.getWorld().getEntitiesByClass(WeepingAngelEntity.class, range, angel -> true);

        return angels.stream()
                .mapToDouble(angel -> angel.getPos().distanceTo(pos))
                .min()
                .orElse(Double.MAX_VALUE);
    }
}
