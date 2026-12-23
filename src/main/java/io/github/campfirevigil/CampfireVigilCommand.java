package io.github.campfirevigil;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class CampfireVigilCommand {
    private static final int OP_PERMISSION = 2;

    private CampfireVigilCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("campfirevigil")
            .then(Commands.literal("show").executes(CampfireVigilCommand::showConfig))
            .then(Commands.literal("reload")
                .requires(source -> source.hasPermission(OP_PERMISSION))
                .executes(CampfireVigilCommand::reloadConfig))
            .then(Commands.literal("set")
                .requires(source -> source.hasPermission(OP_PERMISSION))
                .then(Commands.literal("allowBedSleeping")
                    .then(Commands.argument("value", BoolArgumentType.bool())
                        .executes(CampfireVigilCommand::setAllowBedSleeping)))
                .then(Commands.literal("restTimeSpeed")
                    .then(Commands.argument("value", LongArgumentType.longArg(1L, 100000L))
                        .executes(CampfireVigilCommand::setRestTimeSpeed)))
                .then(Commands.literal("campfireUnlitByDefault")
                    .then(Commands.argument("value", BoolArgumentType.bool())
                        .executes(CampfireVigilCommand::setCampfireUnlitByDefault)))
                .then(Commands.literal("campfireRestRadius")
                    .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.5D, 64.0D))
                        .executes(CampfireVigilCommand::setCampfireRestRadius)))));
    }

    private static int showConfig(CommandContext<CommandSourceStack> context) {
        final var config = CampfireVigilMod.config;
        final String message = "allowBedSleeping=" + config.allowBedSleeping
            + ", restTimeSpeed=" + config.restTimeSpeed
            + ", campfireUnlitByDefault=" + config.campfireUnlitByDefault
            + ", campfireRestRadius=" + config.campfireRestRadius;
        context.getSource().sendSuccess(() -> Component.literal(message), false);
        return Command.SINGLE_SUCCESS;
    }

    private static int reloadConfig(CommandContext<CommandSourceStack> context) {
        CampfireVigilMod.reloadConfig();
        context.getSource().sendSuccess(
            () -> Component.translatable("campfirevigil.command.reloaded"),
            true
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int setAllowBedSleeping(CommandContext<CommandSourceStack> context) {
        final boolean value = BoolArgumentType.getBool(context, "value");
        CampfireVigilMod.config.allowBedSleeping = value;
        return finishSetting(context, "allowBedSleeping", value);
    }

    private static int setRestTimeSpeed(CommandContext<CommandSourceStack> context) {
        final long value = LongArgumentType.getLong(context, "value");
        CampfireVigilMod.config.restTimeSpeed = value;
        return finishSetting(context, "restTimeSpeed", value);
    }

    private static int setCampfireUnlitByDefault(CommandContext<CommandSourceStack> context) {
        final boolean value = BoolArgumentType.getBool(context, "value");
        CampfireVigilMod.config.campfireUnlitByDefault = value;
        return finishSetting(context, "campfireUnlitByDefault", value);
    }

    private static int setCampfireRestRadius(CommandContext<CommandSourceStack> context) {
        final double value = DoubleArgumentType.getDouble(context, "value");
        CampfireVigilMod.config.campfireRestRadius = value;
        return finishSetting(context, "campfireRestRadius", value);
    }

    private static int finishSetting(CommandContext<CommandSourceStack> context, String name, Object value) {
        final boolean saved = CampfireVigilMod.saveConfig();
        final String key = saved
            ? "campfirevigil.command.set"
            : "campfirevigil.command.set_not_saved";
        context.getSource().sendSuccess(
            () -> Component.translatable(key, name, String.valueOf(value)),
            true
        );
        return Command.SINGLE_SUCCESS;
    }
}
