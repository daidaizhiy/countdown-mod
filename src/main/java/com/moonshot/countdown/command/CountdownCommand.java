package com.moonshot.countdown.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.command.CommandSource;
import net.minecraft.command.argument.IdentifierArgumentType;
import net.minecraft.registry.Registries;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import com.moonshot.countdown.CountdownState;

public class CountdownCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("countdown")
            .requires(source -> source.hasPermissionLevel(2))
            .then(CommandManager.literal("set")
                .then(CommandManager.argument("hours", IntegerArgumentType.integer(0))
                    .then(CommandManager.argument("minutes", IntegerArgumentType.integer(0, 59))
                        .then(CommandManager.argument("seconds", IntegerArgumentType.integer(0, 59))
                            .executes(context -> {
                                int hours = IntegerArgumentType.getInteger(context, "hours");
                                int minutes = IntegerArgumentType.getInteger(context, "minutes");
                                int seconds = IntegerArgumentType.getInteger(context, "seconds");
                                CountdownState.setTime(hours, minutes, seconds);
                                CountdownState.syncToAll(context.getSource().getServer());
                                context.getSource().sendFeedback(() -> Text.literal(
                                    "\u00a7a\u5012\u8ba1\u65f6\u5df2\u8bbe\u7f6e\u4e3a \u00a7f" + hours + "\u00a7a\u5c0f\u65f6 \u00a7f" + minutes + "\u00a7a\u5206 \u00a7f" + seconds + "\u00a7a\u79d2"
                                ), true);
                                return 1;
                            })
                        )
                    )
                )
            )
            .then(CommandManager.literal("start")
                .executes(context -> {
                    if (CountdownState.getInitialTicks() <= 0) {
                        context.getSource().sendFeedback(() -> Text.literal("\u00a7c\u8bf7\u5148\u4f7f\u7528 /countdown set \u8bbe\u7f6e\u5012\u8ba1\u65f6\u65f6\u95f4"), false);
                        return 0;
                    }
                    if (CountdownState.isRunning()) {
                        context.getSource().sendFeedback(() -> Text.literal("\u00a7e\u5012\u8ba1\u65f6\u5df2\u7ecf\u5728\u8fd0\u884c\u4e2d"), false);
                        return 0;
                    }
                    CountdownState.start();
                    CountdownState.syncToAll(context.getSource().getServer());
                    context.getSource().sendFeedback(() -> Text.literal("\u00a7a\u5012\u8ba1\u65f6\u5f00\u59cb\uff01"), true);
                    return 1;
                })
            )
            .then(CommandManager.literal("stop")
                .executes(context -> {
                    CountdownState.stop();
                    CountdownState.syncToAll(context.getSource().getServer());
                    context.getSource().sendFeedback(() -> Text.literal("\u00a7c\u5012\u8ba1\u65f6\u5df2\u505c\u6b62"), true);
                    return 1;
                })
            )
            .then(CommandManager.literal("reset")
                .executes(context -> {
                    CountdownState.reset();
                    CountdownState.syncToAll(context.getSource().getServer());
                    context.getSource().sendFeedback(() -> Text.literal("\u00a7a\u5012\u8ba1\u65f6\u5df2\u91cd\u7f6e"), true);
                    return 1;
                })
            )
            .then(CommandManager.literal("message")
                .executes(context -> {
                    CountdownState.setEndMessage("");
                    CountdownState.syncToAll(context.getSource().getServer());
                    context.getSource().sendFeedback(() -> Text.literal("\u00a7a\u5012\u8ba1\u65f6\u7ed3\u675f\u6d88\u606f\u5df2\u6e05\u9664\uff08\u5c06\u4e0d\u663e\u793a\u6807\u9898\uff09"), true);
                    return 1;
                })
                .then(CommandManager.argument("message", StringArgumentType.greedyString())
                    .executes(context -> {
                        String msg = StringArgumentType.getString(context, "message");
                        CountdownState.setEndMessage(msg);
                        CountdownState.syncToAll(context.getSource().getServer());
                        context.getSource().sendFeedback(() -> Text.literal("\u00a7a\u5012\u8ba1\u65f6\u7ed3\u675f\u6d88\u606f\u5df2\u8bbe\u7f6e\u4e3a\uff1a\u00a7f" + msg), true);
                        return 1;
                    })
                )
            )
            .then(CommandManager.literal("effect")
                .then(CommandManager.literal("clear")
                    .executes(context -> {
                        CountdownState.clearEffect();
                        CountdownState.syncToAll(context.getSource().getServer());
                        context.getSource().sendFeedback(() -> Text.literal("\u00a7a\u5012\u8ba1\u65f6\u7ed3\u675f\u836f\u6c34\u6548\u679c\u5df2\u6e05\u9664"), true);
                        return 1;
                    })
                )
                .then(CommandManager.argument("effect", IdentifierArgumentType.identifier())
                    .suggests((context, builder) -> CommandSource.suggestIdentifiers(Registries.STATUS_EFFECT.getIds(), builder))
                    .executes(context -> {
                        Identifier id = IdentifierArgumentType.getIdentifier(context, "effect");
                        if (!Registries.STATUS_EFFECT.containsId(id)) {
                            context.getSource().sendFeedback(() -> Text.literal("\u00a7c\u65e0\u6548\u7684\u836f\u6c34\u6548\u679c\uff1a\u00a7f" + id), false);
                            return 0;
                        }
                        CountdownState.setEffectId(id.toString());
                        CountdownState.syncToAll(context.getSource().getServer());
                        context.getSource().sendFeedback(() -> Text.literal("\u00a7a\u5012\u8ba1\u65f6\u7ed3\u675f\u836f\u6c34\u6548\u679c\u5df2\u8bbe\u7f6e\u4e3a\uff1a\u00a7f" + id), true);
                        return 1;
                    })
                )
            )
        );
    }
}
