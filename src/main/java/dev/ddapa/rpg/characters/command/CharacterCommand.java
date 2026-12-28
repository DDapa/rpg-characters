package dev.ddapa.rpg.characters.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

public final class CharacterCommand {
    private CharacterCommand() {}
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("rpgcharacter").executes(context -> {
            ServerPlayer player = context.getSource().getPlayerOrException();
            player.sendMessage(new TextComponent("Открой экран создания персонажа командой /rpgcharacter на клиенте."), player.getUUID());
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> dev.ddapa.rpg.characters.client.CharacterCreationScreen.open());
            return 1;
        }));
    }
}
