package com.odeclient;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.odeclient.modules.StaffList;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class Commands {
    private Commands() {}

    public static void register(CommandDispatcher<FabricClientCommandSource> d) {
        d.register(literal("ode")
                .then(literal("staff")
                        .then(literal("add").then(argument("name", StringArgumentType.word()).executes(c -> {
                            String n = StringArgumentType.getString(c, "name");
                            StaffList.add(n);
                            c.getSource().sendFeedback(Text.literal("[OdeClient] Added " + n + " to staff list"));
                            return 1;
                        })))
                        .then(literal("remove").then(argument("name", StringArgumentType.word()).executes(c -> {
                            String n = StringArgumentType.getString(c, "name");
                            StaffList.remove(n);
                            c.getSource().sendFeedback(Text.literal("[OdeClient] Removed " + n + " from staff list"));
                            return 1;
                        })))
                        .then(literal("list").executes(c -> {
                            c.getSource().sendFeedback(Text.literal("[OdeClient] Staff: " + String.join(", ", StaffList.names())));
                            return 1;
                        })))
                .then(literal("bases")
                        .then(literal("clear").executes(c -> {
                            ModuleManager.baseFinder.clear();
                            c.getSource().sendFeedback(Text.literal("[OdeClient] Base finder results cleared"));
                            return 1;
                        }))));
    }
}
