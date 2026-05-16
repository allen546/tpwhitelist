package com.example.tpwhitelist.commands;

import com.example.tpwhitelist.TpWhitelistModule;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import meteordevelopment.meteorclient.commands.Command;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.command.CommandSource;

import java.util.Set;
import java.util.stream.Collectors;

public class TpWhitelistCommand extends Command {
    public TpWhitelistCommand() {
        super("tpwhitelist", "Manage the TP whitelist.");
    }

    @Override
    public void build(LiteralArgumentBuilder<CommandSource> builder) {
        TpWhitelistModule module = Modules.get().get(TpWhitelistModule.class);

        builder.then(literal("add")
                .then(argument("player", StringArgumentType.word())
                        .executes(ctx -> addPlayer(ctx, module))
                )
        );

        builder.then(literal("remove")
                .then(argument("player", StringArgumentType.word())
                        .executes(ctx -> removePlayer(ctx, module))
                )
        );

        builder.then(literal("list")
                .executes(ctx -> listPlayers(module))
        );
    }

    private int addPlayer(CommandContext<CommandSource> ctx, TpWhitelistModule module) {
        String player = StringArgumentType.getString(ctx, "player");
        if (module.getWhitelistManager().addPlayer(player)) {
            module.getWhitelistManager().save();
            info("Added " + player + " to whitelist.");
        } else {
            warning(player + " is already in the whitelist.");
        }
        return 1;
    }

    private int removePlayer(CommandContext<CommandSource> ctx, TpWhitelistModule module) {
        String player = StringArgumentType.getString(ctx, "player");
        if (module.getWhitelistManager().removePlayer(player)) {
            module.getWhitelistManager().save();
            info("Removed " + player + " from whitelist.");
        } else {
            warning(player + " is not in the whitelist.");
        }
        return 1;
    }

    private int listPlayers(TpWhitelistModule module) {
        Set<String> players = module.getWhitelistManager().getWhitelist();
        if (players.isEmpty()) {
            info("Whitelist is empty.");
        } else {
            String list = players.stream().collect(Collectors.joining(", "));
            info("Whitelist: " + list);
        }
        return 1;
    }
}
