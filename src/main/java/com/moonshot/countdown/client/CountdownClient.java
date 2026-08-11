package com.moonshot.countdown.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import com.moonshot.countdown.network.CountdownNetworking;

public class CountdownClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        CountdownNetworking.registerClientReceiver();
        HudRenderCallback.EVENT.register(new CountdownHudRenderer());
    }
}
