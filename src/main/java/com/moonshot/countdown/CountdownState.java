package com.moonshot.countdown;

import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import com.moonshot.countdown.network.CountdownNetworking;

public class CountdownState {
    private static long remainingTicks = 0;
    private static long initialTicks = 0;
    private static boolean running = false;
    private static String endMessage = "时间结束";
    private static String effectId = null;
    private static int tickCounter = 0;

    public static void init() {}

    public static void tick(MinecraftServer server) {
        if (running && remainingTicks > 0) {
            remainingTicks--;
            tickCounter++;

            if (tickCounter % 20 == 0) {
                syncToAll(server);
            }

            if (remainingTicks <= 0) {
                remainingTicks = 0;
                running = false;
                onFinish(server);
                syncToAll(server);
            }
        }
    }

    private static void onFinish(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            if (!endMessage.isEmpty()) {
                player.networkHandler.sendPacket(new TitleFadeS2CPacket(10, 70, 20));
                player.networkHandler.sendPacket(new TitleS2CPacket(Text.literal(endMessage)));
            }

            if (effectId != null) {
                Identifier id = Identifier.tryParse(effectId);
                if (id != null) {
                    StatusEffect effect = Registries.STATUS_EFFECT.get(id);
                    if (effect != null) {
                        player.addStatusEffect(new StatusEffectInstance(
                            effect,
                            600,
                            0,
                            false,
                            true,
                            true
                        ));
                    }
                }
            }
        }
    }

    public static void syncToAll(MinecraftServer server) {
        for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
            CountdownNetworking.sendSync(
                player,
                running,
                remainingTicks,
                endMessage,
                effectId
            );
        }
    }

    public static void setTime(int hours, int minutes, int seconds) {
        initialTicks = ((long) hours * 3600 + (long) minutes * 60 + seconds) * 20;
        remainingTicks = initialTicks;
        running = false;
    }

    public static void start() {
        if (remainingTicks <= 0 && initialTicks > 0) {
            remainingTicks = initialTicks;
        }
        if (remainingTicks > 0) {
            running = true;
        }
    }

    public static void stop() {
        running = false;
    }

    public static void reset() {
        running = false;
        remainingTicks = initialTicks;
    }

    public static void setEndMessage(String message) {
        endMessage = message;
    }

    public static void setEffectId(String id) {
        effectId = id;
    }

    public static void clearEffect() {
        effectId = null;
    }

    public static boolean isRunning() {
        return running;
    }

    public static long getRemainingTicks() {
        return remainingTicks;
    }

    public static String getEndMessage() {
        return endMessage;
    }

    public static String getEffectId() {
        return effectId;
    }

    public static long getInitialTicks() {
        return initialTicks;
    }
}
