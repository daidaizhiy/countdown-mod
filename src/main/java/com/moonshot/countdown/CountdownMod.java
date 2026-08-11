package com.moonshot.countdown;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import com.moonshot.countdown.command.CountdownCommand;
import com.moonshot.countdown.network.CountdownNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CountdownMod implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("countdown");

    @Override
    public void onInitialize() {
        LOGGER.info("Countdown Mod initializing...");

        CountdownState.init();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            CountdownCommand.register(dispatcher);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> CountdownState.tick(server));

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            CountdownNetworking.sendSync(
                handler.player,
                CountdownState.isRunning(),
                CountdownState.getRemainingTicks(),
                CountdownState.getEndMessage(),
                CountdownState.getEffectId()
            );
        });
    }
}
