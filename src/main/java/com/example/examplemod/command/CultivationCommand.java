package com.example.examplemod.command;

import com.example.examplemod.core.capability.CultivationDataProvider;
import com.example.examplemod.cultivation.data.CultivationData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.LazyOptional;

public class CultivationCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cultivation")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("info").executes(CultivationCommand::info))
                .then(Commands.literal("setqi")
                        .then(Commands.argument("amount", LongArgumentType.longArg(0))
                                .executes(CultivationCommand::setQi)))
                .then(Commands.literal("reset").executes(CultivationCommand::reset)));
    }

    private static int info(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (CommandSyntaxException e) {
            source.sendFailure(Component.literal("§cCommand must be run by a player"));
            return 0;
        }

        LazyOptional<CultivationData> cap = player.getCapability(CultivationDataProvider.CAP);
        if (cap.isPresent()) {
            cap.ifPresent(data -> {
                source.sendSuccess(() -> Component.literal(
                        "§e=== Cultivation Data ===§r\n" +
                        "§6Realm:§r " + data.getCurrentRealm().getId() + " (tier " + data.getCurrentRealm().getTier() + ")\n" +
                        "§6Stage:§r " + data.getRealmStage() + "/9\n" +
                        "§6Current Qi:§r " + data.getCurrentQi() + " / " + data.getMaxQi() + "\n" +
                        "§6Total Qi Gained:§r " + data.getTotalQiGained() + "\n" +
                        "§6Origin:§r " + (data.hasCultivationPath()
                                ? data.getCultivationPathId() + " / " + data.getCultivationBranchId() : "unchosen") + "\n" +
                        "§6Spirit Root:§r " + data.getSpiritRootId() + "\n" +
                        "§6Physique:§r " + data.getPhysiqueId() + "\n" +
                        "§6In Breakthrough:§r " + data.isInBreakthrough() + "\n" +
                        "§6Breakthrough Cooldown:§r " + data.getBreakthroughCooldownTicks() + " ticks"
                ), false);
            });
        } else {
            source.sendFailure(Component.literal("§cNo cultivation capability found!"));
        }
        return 1;
    }

    private static int setQi(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (CommandSyntaxException e) {
            source.sendFailure(Component.literal("§cCommand must be run by a player"));
            return 0;
        }
        long amount = LongArgumentType.getLong(context, "amount");

        LazyOptional<CultivationData> cap = player.getCapability(CultivationDataProvider.CAP);
        if (cap.isPresent()) {
            cap.ifPresent(data -> {
                long oldQi = data.getCurrentQi();
                data.setCurrentQi(amount);
                source.sendSuccess(() -> Component.literal(
                        "§aSet Qi: §e" + oldQi + " §a→ §e" + data.getCurrentQi() + " §a(max: " + data.getMaxQi() + ")"
                ), false);
            });
        } else {
            source.sendFailure(Component.literal("§cNo cultivation capability found!"));
        }
        return 1;
    }

    private static int reset(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (CommandSyntaxException e) {
            source.sendFailure(Component.literal("§cCommand must be run by a player"));
            return 0;
        }

        LazyOptional<CultivationData> cap = player.getCapability(CultivationDataProvider.CAP);
        if (cap.isPresent()) {
            cap.ifPresent(data -> {
                CultivationData defaultData = new CultivationData();
                data.deserializeNBT(defaultData.serializeNBT());
                source.sendSuccess(() -> Component.literal("§aCultivation data reset to defaults"), false);
            });
        } else {
            source.sendFailure(Component.literal("§cNo cultivation capability found!"));
        }
        return 1;
    }
}
