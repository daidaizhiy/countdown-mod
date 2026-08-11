package com.moonshot.countdown.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import com.moonshot.countdown.client.CountdownClientState;

public class CountdownNetworking {
    public static final Identifier SYNC_PACKET = new Identifier("countdown", "sync");

    public static void sendSync(ServerPlayerEntity player, boolean running, long remainingTicks, String endMessage, String effectId) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeBoolean(running);
        buf.writeLong(remainingTicks);
        buf.writeString(endMessage != null ? endMessage : "");
        buf.writeString(effectId != null ? effectId : "");
        ServerPlayNetworking.send(player, SYNC_PACKET, buf);
    }

    public static void registerClientReceiver() {
        ClientPlayNetworking.registerGlobalReceiver(SYNC_PACKET, (client, handler, buf, responseSender) -> {
            boolean running = buf.readBoolean();
            long remainingTicks = buf.readLong();
            String endMessage = buf.readString();
            String effectIdStr = buf.readString();
            String effect = effectIdStr.isEmpty() ? null : effectIdStr;

            client.execute(() -> {
                CountdownClientState.update(running, remainingTicks, endMessage, effect);
            });
        });
    }
}
