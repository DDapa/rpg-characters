package dev.ddapa.rpg.characters.command;

import com.mojang.brigadier.CommandDispatcher;
import dev.ddapa.rpg.characters.network.CharacterNetwork;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

public final class CharacterCommand {
    private CharacterCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("rpgcharacter").executes(context -> {
            ServerPlayer player = context.getSource().getPlayerOrException();
            CharacterNetwork.openScreen(player);
            return 1;
        }));
    }
}
