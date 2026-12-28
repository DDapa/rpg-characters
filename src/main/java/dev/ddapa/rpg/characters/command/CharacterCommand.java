package dev.ddapa.rpg.characters.command;

import com.mojang.brigadier.CommandDispatcher;
import dev.ddapa.rpg.api.RpgServices;
import dev.ddapa.rpg.api.auth.AuthenticationService;
import dev.ddapa.rpg.characters.network.CharacterNetwork;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerPlayer;

public final class CharacterCommand {
    private CharacterCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("rpgcharacter").executes(context -> {
            ServerPlayer player = context.getSource().getPlayerOrException();
            AuthenticationService auth = RpgServices.getAuthenticationService().orElse(null);
            if (auth == null || !auth.isAuthenticated(player.getUUID())) {
                player.sendMessage(new TextComponent("Сначала необходимо войти в RPG-аккаунт."), player.getUUID());
                return 0;
            }
            CharacterNetwork.openScreen(player);
            return 1;
        }));
    }
}
